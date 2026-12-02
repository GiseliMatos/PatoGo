package br.edu.utfpr.patogo.data.remote.mock

import br.edu.utfpr.patogo.data.model.TelemetryPayload
import br.edu.utfpr.patogo.data.model.UplinkStatus
import br.edu.utfpr.patogo.data.repository.TelemetryRepository
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MockTelemetryRepository(
    private val backend: InMemoryBackend,
    private val latencyMs: Long = 400
) : TelemetryRepository {

    /** Ligue para simular falta de conexão (demo e testes). */
    @Volatile
    var simulateOffline = false

    private val _status = MutableStateFlow<UplinkStatus>(UplinkStatus.Idle)
    override val uplinkStatus: StateFlow<UplinkStatus> = _status.asStateFlow()

    override suspend fun send(payload: TelemetryPayload): Result<Unit> {
        _status.value = UplinkStatus.Sending
        delay(latencyMs)
        if (simulateOffline) {
            _status.value = UplinkStatus.Failure("Sem conexão (simulado)")
            return Result.failure(IOException("Sem conexão (simulado)"))
        }
        backend.addPacket(payload)
        _status.value = UplinkStatus.Success(httpCode = 200, timestamp = System.currentTimeMillis())
        return Result.success(Unit)
    }
}