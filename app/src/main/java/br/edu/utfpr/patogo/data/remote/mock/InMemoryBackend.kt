package br.edu.utfpr.patogo.data.remote.mock


import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.TelemetryPayload
import br.edu.utfpr.patogo.data.repository.ScoreAggregator
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * "Servidor" em memória usado enquanto o Firebase não está pronto.
 * Os 3 repositórios mock compartilham a MESMA instância, então um pacote enviado
 * pelo Dev 3 aparece no ranking do Dev 5 e muda a média dos grupos.
 */
class InMemoryBackend(seed: Boolean = true) {
    private val _packets = MutableStateFlow(if (seed) SeedData.packets() else emptyList())
    private val _groups = MutableStateFlow(if (seed) SeedData.groups() else emptyList())

    val packets: StateFlow<List<TelemetryPayload>> = _packets.asStateFlow()
    val groups: StateFlow<List<Group>> = _groups.asStateFlow()

    fun addPacket(packet: TelemetryPayload) = _packets.update { it + packet }
    fun addGroup(group: Group) = _groups.update { it + group }
    fun replaceGroup(group: Group) =
        _groups.update { list -> list.map { if (it.id == group.id) group else it } }
}

private object SeedData {
    private val users = listOf(
        "seed-1" to ("Camila Rocha" to 12_450),
        "seed-2" to ("Lucas Prado" to 11_890),
        "seed-3" to ("Rodrigo M." to 10_920),
        "seed-4" to ("Beatriz Fagundes" to 10_430),
        "seed-5" to ("Thiago Albuquerque" to 9_910),
        "seed-6" to ("Fernanda Souza" to 9_580)
    )

    fun packets(): List<TelemetryPayload> {
        val now = System.currentTimeMillis()
        val today = ScoreAggregator.startOfToday(now)
        val yesterday = today - 60 * 60 * 1000L
        return users.mapIndexed { i, (id, nameScore) ->
            TelemetryPayload(id, nameScore.first, maxOf(today, now - i * 60_000L), nameScore.second)
        } + listOf(
            // pontos de ontem: aparecem no ranking GERAL, mas não no filtro HOJE
            TelemetryPayload("seed-1", "Camila Rocha", yesterday, 2_000),
            TelemetryPayload("seed-5", "Thiago Albuquerque", yesterday, 3_000)
        )
    }

    fun groups(): List<Group> = listOf(
        Group(UUID.randomUUID().toString(), "Equipe UTFPR", "PATO01", "seed-1", listOf("seed-1", "seed-2", "seed-3")),
        Group(UUID.randomUUID().toString(), "Academia Pato Branco", "GYM123", "seed-4", listOf("seed-4", "seed-5", "seed-6"))
    )
}