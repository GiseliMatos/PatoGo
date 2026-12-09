package br.edu.utfpr.patogo.data.model








data class TelemetryPayload(
    val userId: String,
    val userName: String,
    val timestamp: Long,
    val activityScore: Int
)