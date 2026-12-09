package br.edu.utfpr.patogo.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import br.edu.utfpr.patogo.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task

class FirestoreUserProfileRepository : UserProfileRepository {
    private val firestore: FirebaseFirestore?
        get() = runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    override fun observeProfiles(userIds: List<String>): Flow<Map<String, PublicUserProfile>> {
        val ids = userIds.distinct()
        if (ids.isEmpty()) return flowOf(emptyMap())
        return combine(ids.map { id -> observeProfile(id) }) { profiles ->
            profiles.filterNotNull().toMap()
        }
    }

    private fun observeProfile(userId: String): Flow<Pair<String, PublicUserProfile>?> = callbackFlow {
        val database = firestore ?: error("Firebase não configurado.")
        val registration = database.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else {
                    val name = snapshot?.getString("name")?.takeIf { it.isNotBlank() }
                    val photoUrl = snapshot?.getString("photoUrl")?.takeIf { it.isNotBlank() }
                    trySend(name?.let { userId to PublicUserProfile(it, photoUrl) })
                }
            }
        awaitClose { registration.remove() }
    }

    override suspend fun save(user: User): Result<Unit> = runCatching {
        val database = firestore
            ?: error("Firebase não configurado. Adicione o google-services.json ao módulo app.")
        val data = mapOf(
            "id" to user.id,
            "name" to user.name,
            "email" to user.email,
            "photoUrl" to user.photoUrl,
            "lastLoginAt" to FieldValue.serverTimestamp()
        )

        database.collection("users")
            .document(user.id)
            .set(data, SetOptions.merge())
            .awaitResult()
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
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
