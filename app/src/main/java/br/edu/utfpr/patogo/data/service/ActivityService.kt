package br.edu.utfpr.patogo.data.service

import br.edu.utfpr.patogo.data.model.ActivitySession
import br.edu.utfpr.patogo.data.model.ActivityLevel
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class ActivityService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun sendSession(session: ActivitySession): Result<ActivitySession> = runCatching {
        require(session.userId.isNotBlank()) { "A sessão precisa estar associada a um usuário" }
        val documentId = "${session.userId}_${session.timestamp}"
        firestore.collection("activitySessions").document(documentId).set(
            mapOf(
                "userId" to session.userId,
                "userName" to session.userName,
                "activityLevel" to session.activityLevel.name,
                "steps" to session.steps,
                "timestamp" to session.timestamp,
                "durationSeconds" to session.durationSeconds
            )
        )
        session
    }

    suspend fun getSessions(userId: String): Result<List<ActivitySession>> = runCatching {
        require(userId.isNotBlank()) { "O usuário precisa estar autenticado para consultar os treinos" }
        val snapshot = firestore.collection("activitySessions")
            .whereEqualTo("userId", userId)
            .get()
            .awaitResult()
        snapshot.documents.mapNotNull { document ->
            val storedUserId = document.getString("userId") ?: return@mapNotNull null
            val activityLevel = document.getString("activityLevel")
                ?.let { value -> runCatching { ActivityLevel.valueOf(value) }.getOrNull() }
                ?: return@mapNotNull null
            ActivitySession(
                userId = storedUserId,
                userName = document.getString("userName") ?: "Usuário",
                activityLevel = activityLevel,
                steps = document.getLong("steps")?.toInt() ?: 0,
                timestamp = document.getLong("timestamp") ?: 0L,
                durationSeconds = document.getLong("durationSeconds") ?: 0L
            )
        }.sortedByDescending { it.timestamp }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            continuation.resume(task.result)
        } else {
            continuation.resumeWithException(
                task.exception ?: IllegalStateException("Não foi possível consultar os treinos")
            )
        }
    }
}
