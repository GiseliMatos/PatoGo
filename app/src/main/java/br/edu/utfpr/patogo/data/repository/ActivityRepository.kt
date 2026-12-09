package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.ActivitySession
import kotlinx.coroutines.flow.StateFlow

interface ActivityRepository {
    fun saveSession(session: ActivitySession): Result<ActivitySession>

    fun getLastSession(): ActivitySession?

    fun observeSessions(): StateFlow<List<ActivitySession>>

    suspend fun refreshSessions(userId: String): Result<List<ActivitySession>>
}
