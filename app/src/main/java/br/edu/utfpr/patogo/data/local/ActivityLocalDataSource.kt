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

    fun getLastSession(): ActivitySession? = _sessions.value.firstOrNull()
}
