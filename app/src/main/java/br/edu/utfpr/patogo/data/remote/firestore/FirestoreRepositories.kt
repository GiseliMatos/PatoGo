package br.edu.utfpr.patogo.data.remote.firestore

import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.model.TelemetryPayload
import br.edu.utfpr.patogo.data.model.UplinkStatus
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.GroupCodes
import br.edu.utfpr.patogo.data.repository.GroupRepository
import br.edu.utfpr.patogo.data.repository.RankingRepository
import br.edu.utfpr.patogo.data.repository.ScoreAggregator
import br.edu.utfpr.patogo.data.repository.TelemetryRepository
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val TELEMETRY = "telemetry"
private const val GROUPS = "groups"

private suspend fun <T> Task<T>.awaitFirestore(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            continuation.resume(task.result)
        } else {
            continuation.resumeWithException(
                task.exception ?: IllegalStateException("A operação do Firestore falhou.")
            )
        }
    }
}

private fun Query.observeSnapshots(): Flow<QuerySnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            close(error)
            return@addSnapshotListener
        }
        if (snapshot != null) trySend(snapshot)
    }
    awaitClose { registration.remove() }
}

private fun DocumentSnapshot.toPacket(): TelemetryPayload? {
    val userId = getString("userId") ?: return null
    val userName = getString("userName") ?: return null
    val timestamp = getLong("timestamp") ?: return null
    val activityScore = getLong("activityScore")?.toInt() ?: return null
    return TelemetryPayload(userId, userName, timestamp, activityScore)
}

private fun DocumentSnapshot.toGroup(): Group? {
    val name = getString("name") ?: return null
    val code = getString("code") ?: return null
    val ownerId = getString("ownerId") ?: return null
    val memberIds = (get("memberIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
    return Group(id, name, code, ownerId, memberIds)
}

/** Envia cada pacote como um documento da coleção "telemetry". */
class FirestoreTelemetryRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : TelemetryRepository {
    private val _status = MutableStateFlow<UplinkStatus>(UplinkStatus.Idle)
    override val uplinkStatus: StateFlow<UplinkStatus> = _status.asStateFlow()

    override suspend fun send(payload: TelemetryPayload): Result<Unit> {
        _status.value = UplinkStatus.Sending
        // ID determinístico: se o Firestore já enfileirou a escrita offline e o app reenviar,
        // o mesmo documento é sobrescrito em vez de duplicar pontos.
        val docId = "${payload.userId}_${payload.timestamp}"
        val data = mapOf(
            "userId" to payload.userId,
            "userName" to payload.userName,
            "timestamp" to payload.timestamp,
            "activityScore" to payload.activityScore.toLong()
        )
        // Sem internet, o Firestore guarda a escrita local e a tarefa nunca termina:
        // o timeout transforma isso em falha, e o SyncManager reenvia depois.
        val ok = runCatching {
            withTimeoutOrNull(15_000) {
                db.collection(TELEMETRY).document(docId).set(data).awaitFirestore()
                true
            }
        }.getOrNull()

        return if (ok == true) {
            _status.value = UplinkStatus.Success(httpCode = 200, timestamp = System.currentTimeMillis())
            Result.success(Unit)
        } else {
            _status.value = UplinkStatus.Failure("Sem resposta do servidor")
            Result.failure(java.io.IOException("Sem resposta do servidor"))
        }
    }
}

/** Ranking calculado no app, somando os pacotes da coleção "telemetry". */
class FirestoreRankingRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : RankingRepository {

    private fun packets(since: Long?): Flow<List<TelemetryPayload>> {
        val base: Query = db.collection(TELEMETRY)
        val query = if (since != null) base.whereGreaterThanOrEqualTo("timestamp", since) else base
        return query.observeSnapshots().map { snap -> snap.documents.mapNotNull { it.toPacket() } }
    }

    private fun groups(): Flow<List<Group>> =
        db.collection(GROUPS).observeSnapshots().map { snap -> snap.documents.mapNotNull { it.toGroup() } }

    override fun observeRanking(filter: RankingFilter, currentUserId: String): Flow<List<RankingEntry>> =
        when (filter) {
            RankingFilter.GENERAL -> packets(null).map { ScoreAggregator.ranking(it) }
            RankingFilter.TODAY -> packets(ScoreAggregator.startOfToday()).map { ScoreAggregator.ranking(it) }
            RankingFilter.FRIENDS -> combine(packets(null), groups()) { packets, groups ->
                val ids = ScoreAggregator.friendIds(groups, currentUserId)
                ScoreAggregator.ranking(packets.filter { it.userId in ids })
            }
        }
}

class FirestoreGroupRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : GroupRepository {

    override fun observeGroups(currentUserId: String, onlyMine: Boolean): Flow<List<GroupSummary>> =
        combine(
            db.collection(GROUPS).observeSnapshots().map { s -> s.documents.mapNotNull { it.toGroup() } },
            db.collection(TELEMETRY).observeSnapshots().map { s -> s.documents.mapNotNull { it.toPacket() } }
        ) { groups, packets ->
            val visible = if (onlyMine) groups.filter { currentUserId in it.memberIds } else groups
            ScoreAggregator.summarize(visible, ScoreAggregator.ranking(packets))
        }

    override suspend fun createGroup(name: String, owner: User): Result<Group> = runCatching {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Informe um nome para o grupo" }

        var code: String
        do {
            code = GroupCodes.generate()
            val taken = !db.collection(GROUPS).whereEqualTo("code", code).limit(1).get()
                .awaitFirestore().isEmpty
        } while (taken)

        val ref = db.collection(GROUPS).document()
        val data = mapOf(
            "name" to cleanName,
            "code" to code,
            "ownerId" to owner.id,
            "memberIds" to listOf(owner.id)
        )
        ref.set(data).awaitFirestore()
        Group(ref.id, cleanName, code, owner.id, listOf(owner.id))
    }

    override suspend fun joinByCode(code: String, user: User): Result<Group> = runCatching {
        val normalized = GroupCodes.normalize(code)
        val doc = db.collection(GROUPS).whereEqualTo("code", normalized).limit(1).get()
            .awaitFirestore().documents.firstOrNull()
            ?: throw IllegalArgumentException("Código de grupo inválido")

        doc.reference.update("memberIds", FieldValue.arrayUnion(user.id)).awaitFirestore()
        doc.reference.get().awaitFirestore().toGroup()
            ?: throw IllegalStateException("Não foi possível ler o grupo")
    }

    private suspend fun changeGroup(
        groupId: String,
        change: (Group) -> Group?
    ): Result<Unit> {
        return try {
            val ref = db.collection(GROUPS).document(groupId)
            db.runTransaction { transaction ->
                val group = transaction.get(ref).toGroup()
                    ?: throw IllegalStateException("Grupo indisponível")
                val updated = change(group)
                if (updated == null) {
                    transaction.delete(ref)
                } else if (updated.name != group.name) {
                    transaction.update(ref, "name", updated.name)
                } else if (updated.memberIds != group.memberIds) {
                    transaction.update(ref, "memberIds", updated.memberIds)
                }
                true
            }.awaitFirestore()
            Result.success(Unit)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    override suspend fun renameGroup(groupId: String, name: String, actor: User): Result<Unit> =
        changeGroup(groupId) { group ->
            require(group.ownerId == actor.id) { "Somente o administrador pode editar o grupo" }
            val cleanName = name.trim()
            require(cleanName.isNotEmpty()) { "Informe o nome do grupo" }
            group.copy(name = cleanName)
        }

    override suspend fun deleteGroup(groupId: String, actor: User): Result<Unit> =
        changeGroup(groupId) { group ->
            require(group.ownerId == actor.id) { "Somente o administrador pode excluir o grupo" }
            null
        }

    override suspend fun leaveGroup(groupId: String, actor: User): Result<Unit> =
        changeGroup(groupId) { group ->
            require(group.ownerId != actor.id) { "O administrador não pode sair do grupo" }
            require(actor.id in group.memberIds) { "Você não participa deste grupo" }
            group.copy(memberIds = group.memberIds - actor.id)
        }

    override suspend fun removeMember(groupId: String, memberId: String, actor: User): Result<Unit> =
        changeGroup(groupId) { group ->
            require(group.ownerId == actor.id) { "Somente o administrador pode remover integrantes" }
            require(memberId != group.ownerId) { "O administrador não pode ser removido" }
            require(memberId in group.memberIds) { "O integrante não participa mais do grupo" }
            group.copy(memberIds = group.memberIds - memberId)
        }
}
