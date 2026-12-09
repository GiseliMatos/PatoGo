package br.edu.utfpr.patogo.data.local

import br.edu.utfpr.patogo.data.model.ActivitySession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ActivityLocalDataSource {
    private val _sessions = MutableStateFlow<List<ActivitySession>>(emptyList())
    val sessions: StateFlow<List<ActivitySession>> = _sessions.asStateFlow()

    fun saveSession(session: ActivitySession) {
        _sessions.value = listOf(session) + _sessions.value
    }

    fun replaceSessions(userId: String, fetchedSessions: List<ActivitySession>) {
        val localSessions = _sessions.value.filter { it.userId == userId }
        _sessions.value = (fetchedSessions + localSessions)
            .distinctBy { it.userId to it.timestamp }
            .sortedByDescending { it.timestamp }
    }

    fun getLastSession(): ActivitySession? = _sessions.value.firstOrNull()
}
