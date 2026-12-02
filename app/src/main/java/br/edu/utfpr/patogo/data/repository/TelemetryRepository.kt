package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.TelemetryPayload
import br.edu.utfpr.patogo.data.model.UplinkStatus
import kotlinx.coroutines.flow.StateFlow

interface TelemetryRepository {
    val uplinkStatus: StateFlow<UplinkStatus>

    /** Envia um pacote ao servidor remoto. Nunca lança: erros vêm em Result.failure. */
    suspend fun send(payload: TelemetryPayload): Result<Unit>
}