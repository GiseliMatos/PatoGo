package br.edu.utfpr.patogo.data

import br.edu.utfpr.patogo.data.local.ActivityLocalDataSource
import br.edu.utfpr.patogo.data.remote.mock.InMemoryBackend
import br.edu.utfpr.patogo.data.remote.mock.MockGroupRepository
import br.edu.utfpr.patogo.data.remote.mock.MockRankingRepository
import br.edu.utfpr.patogo.data.remote.mock.MockTelemetryRepository
import br.edu.utfpr.patogo.data.repository.ActivityRepository
import br.edu.utfpr.patogo.data.repository.ActivityRepositoryImpl
import br.edu.utfpr.patogo.data.repository.GroupRepository
import br.edu.utfpr.patogo.data.repository.RankingRepository
import br.edu.utfpr.patogo.data.repository.TelemetryRepository
import br.edu.utfpr.patogo.data.service.ActivityService
import br.edu.utfpr.patogo.data.sync.TelemetrySyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val localDataSource = ActivityLocalDataSource()
    private val activityService = ActivityService()

    val activityRepository: ActivityRepository = ActivityRepositoryImpl(
        localDataSource = localDataSource,
        activityService = activityService
    )

    // ---- Backend remoto (Dev 4) ----
    // FASE 1: mock em memória. FASE 3: trocar as 3 linhas abaixo pelas versões Firestore.
    private val backend = InMemoryBackend()
    val telemetryRepository: TelemetryRepository = MockTelemetryRepository(backend)
    val rankingRepository: RankingRepository = MockRankingRepository(backend)
    val groupRepository: GroupRepository = MockGroupRepository(backend)

    val telemetrySyncManager = TelemetrySyncManager(telemetryRepository, applicationScope)
}