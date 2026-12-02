package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.ActivitySession

interface ActivityRepository {
    fun saveSession(session: ActivitySession): Result<ActivitySession>

    fun getLastSession(): ActivitySession?
}
