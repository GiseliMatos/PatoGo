package br.edu.utfpr.patogo.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import br.edu.utfpr.patogo.data.model.User
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task

class FirestoreUserProfileRepository : UserProfileRepository {
    private val firestore: FirebaseFirestore?
        get() = runCatching { FirebaseFirestore.getInstance() }.getOrNull()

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
