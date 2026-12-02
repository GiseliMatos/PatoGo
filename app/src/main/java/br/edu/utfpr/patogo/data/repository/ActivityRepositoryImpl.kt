package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.local.ActivityLocalDataSource
import br.edu.utfpr.patogo.data.model.ActivitySession
import br.edu.utfpr.patogo.data.service.ActivityService

class ActivityRepositoryImpl(
    private val localDataSource: ActivityLocalDataSource,
    private val activityService: ActivityService
) : ActivityRepository {

    override fun saveSession(session: ActivitySession): Result<ActivitySession> {
        localDataSource.saveSession(session)
        return activityService.sendSession(session)
    }

    override fun getLastSession(): ActivitySession? = localDataSource.getLastSession()
}
