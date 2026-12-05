package br.edu.utfpr.patogo.data

import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.model.TelemetryPayload
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.remote.mock.InMemoryBackend
import br.edu.utfpr.patogo.data.remote.mock.MockGroupRepository
import br.edu.utfpr.patogo.data.remote.mock.MockRankingRepository
import br.edu.utfpr.patogo.data.remote.mock.MockTelemetryRepository
import br.edu.utfpr.patogo.data.sync.TelemetrySyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackendMockTest {
    private val now = System.currentTimeMillis()

    @Test
    fun ranking_soma_pacotes_e_ordena() = runBlocking {
        val backend = InMemoryBackend(seed = false)
        val telemetry = MockTelemetryRepository(backend, latencyMs = 0)
        val ranking = MockRankingRepository(backend)

        telemetry.send(TelemetryPayload("a", "Ana", now, 10))
        telemetry.send(TelemetryPayload("b", "Beto", now, 30))
        telemetry.send(TelemetryPayload("a", "Ana", now + 1, 25))

        val list = ranking.observeRanking(RankingFilter.GENERAL, "a").first()
        assertEquals(listOf("Ana", "Beto"), list.map { it.userName })
        assertEquals(35, list.first().totalScore)
    }

    @Test
    fun filtro_hoje_ignora_pacotes_de_ontem() = runBlocking {
        val backend = InMemoryBackend(seed = false)
        val ranking = MockRankingRepository(backend)
        backend.addPacket(TelemetryPayload("a", "Ana", now - 48L * 3600 * 1000, 999))
        backend.addPacket(TelemetryPayload("b", "Beto", now, 5))

        val today = ranking.observeRanking(RankingFilter.TODAY, "a").first()
        assertEquals(listOf("Beto"), today.map { it.userName })
    }

    @Test
    fun grupo_criar_entrar_e_media() = runBlocking {
        val backend = InMemoryBackend(seed = false)
        val groups = MockGroupRepository(backend, latencyMs = 0)
        val ana = User("a", "Ana")
        val beto = User("b", "Beto")
        backend.addPacket(TelemetryPayload("a", "Ana", now, 100))
        backend.addPacket(TelemetryPayload("b", "Beto", now, 50))

        val group = groups.createGroup("Equipe", ana).getOrThrow()
        groups.joinByCode(group.code.lowercase(), beto).getOrThrow()

        val summary = groups.observeGroups("a", onlyMine = true).first().single()
        assertEquals(2, summary.memberCount)
        assertEquals(75, summary.averageScore)
        assertTrue(groups.joinByCode("XXXXXX", beto).isFailure)
    }

    @Test
    fun sync_mantem_pacote_na_fila_offline_e_reenvia() = runBlocking {
        val backend = InMemoryBackend(seed = false)
        val repo = MockTelemetryRepository(backend, latencyMs = 0)
        val sync = TelemetrySyncManager(repo, CoroutineScope(SupervisorJob()))
        val ana = User("a", "Ana")

        repo.simulateOffline = true
        sync.flushNow(ana, 30)
        assertEquals(1, sync.pendingPackets.value)

        repo.simulateOffline = false
        sync.flushNow(ana, 50)
        assertEquals(0, sync.pendingPackets.value)
        assertEquals(listOf(30, 20), backend.packets.value.map { it.activityScore })
    }

    @Test
    fun sync_finish_zera_acumulado_para_a_proxima_sessao() = runBlocking {
        val backend = InMemoryBackend(seed = false)
        val repo = MockTelemetryRepository(backend, latencyMs = 0)
        val sync = TelemetrySyncManager(repo, CoroutineScope(SupervisorJob()))
        val ana = User("a", "Ana")

        sync.flushNow(ana, 30)          // pausa no meio da sessão
        sync.flushNow(ana, 30)          // nada novo: não deve duplicar
        sync.finish(ana, 50)            // finaliza com +20
        sync.flushNow(ana, 10)          // nova sessão começa do 0

        assertEquals(listOf(30, 20, 10), backend.packets.value.map { it.activityScore })
    }
}