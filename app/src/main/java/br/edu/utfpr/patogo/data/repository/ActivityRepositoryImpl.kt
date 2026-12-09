package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.local.ActivityLocalDataSource
import br.edu.utfpr.patogo.data.model.ActivitySession
import br.edu.utfpr.patogo.data.service.ActivityService
import kotlinx.coroutines.flow.StateFlow

class ActivityRepositoryImpl(
    private val localDataSource: ActivityLocalDataSource,
    private val activityService: ActivityService
) : ActivityRepository {

    override fun saveSession(session: ActivitySession): Result<ActivitySession> {
        localDataSource.saveSession(session)
        return activityService.sendSession(session)
    }

    override fun getLastSession(): ActivitySession? = localDataSource.getLastSession()

    override fun observeSessions(): StateFlow<List<ActivitySession>> = localDataSource.sessions

    override suspend fun refreshSessions(userId: String): Result<List<ActivitySession>> =
        activityService.getSessions(userId).map { sessions ->
            localDataSource.replaceSessions(userId, sessions)
            localDataSource.sessions.value
        }
}
