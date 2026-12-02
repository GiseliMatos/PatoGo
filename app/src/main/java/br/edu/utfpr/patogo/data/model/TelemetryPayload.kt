package br.edu.utfpr.patogo.data.model

/**
 * Pacote enviado ao servidor remoto (requisito: nome do usuário + data/hora + informação).
 *
 * @param timestamp   epoch em milissegundos do momento da medição
 * @param activityScore pontos ganhos NESTE pacote (delta desde o último envio).
 *                    O ranking é a soma dos pacotes de cada usuário.
 */
data class TelemetryPayload(
    val userId: String,
    val userName: String,
    val timestamp: Long,
    val activityScore: Int
)