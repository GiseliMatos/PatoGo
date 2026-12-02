package br.edu.utfpr.patogo.data.local

import br.edu.utfpr.patogo.data.model.ActivitySession

class ActivityLocalDataSource {
    private var lastSession: ActivitySession? = null

    fun saveSession(session: ActivitySession) {
        lastSession = session
    }

    fun getLastSession(): ActivitySession? = lastSession
}
