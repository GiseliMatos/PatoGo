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
import br.edu.utfpr.patogo.data.remote.firestore.FirestoreGroupRepository
import br.edu.utfpr.patogo.data.remote.firestore.FirestoreRankingRepository
import br.edu.utfpr.patogo.data.remote.firestore.FirestoreTelemetryRepository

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

    // true = servidor real (Firestore). false = dados de exemplo em memória (demo sem internet).
    private val useFirestore = true

    private val backend by lazy { InMemoryBackend() }
    val telemetryRepository: TelemetryRepository =
        if (useFirestore) FirestoreTelemetryRepository() else MockTelemetryRepository(backend)
    val rankingRepository: RankingRepository =
        if (useFirestore) FirestoreRankingRepository() else MockRankingRepository(backend)
    val groupRepository: GroupRepository =
        if (useFirestore) FirestoreGroupRepository() else MockGroupRepository(backend)

    val telemetrySyncManager = TelemetrySyncManager(telemetryRepository, applicationScope)

    fun currentUser(): User = authRepository.currentUser()
        ?: User(id = "local-user", name = "Usuário Local")
}
