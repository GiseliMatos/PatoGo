package br.edu.utfpr.patogo.data.model

data class ActivitySession(
    val userId: String = "",
    val userName: String,
    val activityLevel: ActivityLevel,
    val steps: Int,
    val timestamp: Long,
    val durationSeconds: Long = 0L
)

enum class ActivityLevel {
    LOW,
    MODERATE,
    HIGH
}
