package br.edu.utfpr.patogo.data.model

data class Group(
    val id: String,
    val name: String,
    val code: String,
    val ownerId: String,
    val memberIds: List<String>,
    val goalSteps: Int? = null,
    val goalMonitoredMinutes: Int? = null
)


data class GroupSummary(
    val group: Group,
    val memberCount: Int,

    val averageScore: Int,
    val totalScore: Int,
    val todaySteps: Int = 0,
    val todayMonitoredSeconds: Long = 0
)
