package br.edu.utfpr.patogo.data

import br.edu.utfpr.patogo.data.local.ActivityLocalDataSource
import br.edu.utfpr.patogo.data.remote.mock.InMemoryBackend
import br.edu.utfpr.patogo.data.remote.mock.MockGroupRepository
import br.edu.utfpr.patogo.data.remote.mock.MockRankingRepository
import br.edu.utfpr.patogo.data.remote.mock.MockTelemetryRepository
import br.edu.utfpr.patogo.data.repository.ActivityRepository
import br.edu.utfpr.patogo.data.repository.ActivityRepositoryImpl
import br.edu.utfpr.patogo.data.repository.AuthRepository
import br.edu.utfpr.patogo.data.repository.FirebaseAuthRepository
import br.edu.utfpr.patogo.data.repository.FirestoreUserProfileRepository
import br.edu.utfpr.patogo.data.repository.GroupRepository
import br.edu.utfpr.patogo.data.repository.RankingRepository
import br.edu.utfpr.patogo.data.repository.TelemetryRepository
import br.edu.utfpr.patogo.data.repository.UserProfileRepository
import br.edu.utfpr.patogo.data.service.ActivityService
import br.edu.utfpr.patogo.data.sync.TelemetrySyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import br.edu.utfpr.patogo.data.model.User

class AppContainer {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val localDataSource = ActivityLocalDataSource()
    private val activityService = ActivityService()

    val activityRepository: ActivityRepository = ActivityRepositoryImpl(
        localDataSource = localDataSource,
        activityService = activityService
    )

    val authRepository: AuthRepository = FirebaseAuthRepository()
    val userProfileRepository: UserProfileRepository = FirestoreUserProfileRepository()

    private val backend = InMemoryBackend()
    val telemetryRepository: TelemetryRepository = MockTelemetryRepository(backend)
    val rankingRepository: RankingRepository = MockRankingRepository(backend)
    val groupRepository: GroupRepository = MockGroupRepository(backend)

    val telemetrySyncManager = TelemetrySyncManager(telemetryRepository, applicationScope)

    fun currentUser(): User = authRepository.currentUser()
        ?: User(id = "local-user", name = "Usuário Local")
}
