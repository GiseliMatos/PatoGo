package br.edu.utfpr.patogo.data.model

data class ActivitySession(
    val userName: String,
    val activityLevel: ActivityLevel,
    val steps: Int,
    val timestamp: Long
)

enum class ActivityLevel {
    LOW,
    MODERATE,
    HIGH
}
