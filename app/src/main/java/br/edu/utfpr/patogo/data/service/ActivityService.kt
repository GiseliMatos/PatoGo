package br.edu.utfpr.patogo.data.service

import br.edu.utfpr.patogo.data.model.ActivitySession

class ActivityService {
    fun sendSession(session: ActivitySession): Result<ActivitySession> = Result.success(session)
}
