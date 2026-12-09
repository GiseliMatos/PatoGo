package br.edu.utfpr.patogo.data.remote.mock

import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.GroupCodes
import br.edu.utfpr.patogo.data.repository.GroupRepository
import br.edu.utfpr.patogo.data.repository.ScoreAggregator
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class MockGroupRepository(
    private val backend: InMemoryBackend,
    private val latencyMs: Long = 300
) : GroupRepository {

    override fun observeGroups(currentUserId: String, onlyMine: Boolean): Flow<List<GroupSummary>> =
        combine(backend.groups, backend.packets) { groups, packets ->
            val visible = if (onlyMine) groups.filter { currentUserId in it.memberIds } else groups
            ScoreAggregator.summarize(visible, ScoreAggregator.ranking(packets))
        }

    override suspend fun createGroup(name: String, owner: User): Result<Group> {
        delay(latencyMs)
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Informe um nome para o grupo"))
        }
        var code: String
        do {
            code = GroupCodes.generate()
        } while (backend.groups.value.any { it.code == code })

        val group = Group(UUID.randomUUID().toString(), cleanName, code, owner.id, listOf(owner.id))
        backend.addGroup(group)
        return Result.success(group)
    }

    override suspend fun joinByCode(code: String, user: User): Result<Group> {
        delay(latencyMs)
        val normalized = GroupCodes.normalize(code)
        val group = backend.groups.value.firstOrNull { it.code == normalized }
            ?: return Result.failure(IllegalArgumentException("Código de grupo inválido"))
        if (user.id in group.memberIds) return Result.success(group)

        val updated = group.copy(memberIds = group.memberIds + user.id)
        backend.replaceGroup(updated)
        return Result.success(updated)
    }

    private suspend fun changeGroup(groupId: String, change: (Group) -> Group?): Result<Unit> {
        delay(latencyMs)
        return runCatching { backend.changeGroup(groupId, change) }
    }

    override suspend fun renameGroup(groupId: String, name: String, actor: User): Result<Unit> =
        changeGroup(groupId) { group ->
            require(group.ownerId == actor.id) { "Somente o administrador pode editar o grupo" }
            val cleanName = name.trim()
            require(cleanName.isNotEmpty()) { "Informe o nome do grupo" }
            group.copy(name = cleanName)
        }

    override suspend fun updateGroupGoals(groupId: String, goalSteps: Int?, goalMonitoredMinutes: Int?, actor: User): Result<Unit> =
        changeGroup(groupId) { group ->
            require(group.ownerId == actor.id) { "Somente o administrador pode alterar as metas" }
            require((goalSteps == null || goalSteps > 0) && (goalMonitoredMinutes == null || goalMonitoredMinutes > 0)) {
                "As metas devem ser maiores que zero"
            }
            group.copy(goalSteps = goalSteps, goalMonitoredMinutes = goalMonitoredMinutes)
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
