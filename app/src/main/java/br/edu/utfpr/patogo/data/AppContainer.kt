package br.edu.utfpr.patogo.data

import br.edu.utfpr.patogo.data.local.ActivityLocalDataSource
import br.edu.utfpr.patogo.data.repository.ActivityRepository
import br.edu.utfpr.patogo.data.repository.ActivityRepositoryImpl
import br.edu.utfpr.patogo.data.service.ActivityService

class AppContainer {
    private val localDataSource = ActivityLocalDataSource()
    private val activityService = ActivityService()

    val activityRepository: ActivityRepository = ActivityRepositoryImpl(
        localDataSource = localDataSource,
        activityService = activityService
    )
}
