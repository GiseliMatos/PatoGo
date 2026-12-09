package br.edu.utfpr.patogo.data.model

data class RankingEntry(
    val userId: String,
    val userName: String,
    val totalScore: Int,
    val lastUpdate: Long
)

enum class RankingFilter {

    GENERAL,


    MY_GROUPS,


    TODAY
}


fun List<RankingEntry>.positionOf(userId: String): Int? =
    indexOfFirst { it.userId == userId }.takeIf { it >= 0 }?.plus(1)
