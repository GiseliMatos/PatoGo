package br.edu.utfpr.patogo.data.model

data class RankingEntry(
    val userId: String,
    val userName: String,
    val totalScore: Int,
    val lastUpdate: Long
)

enum class RankingFilter {
    /** Todos os usuários, todos os pacotes. */
    GENERAL,

    /** Só quem compartilha algum grupo com o usuário logado (e o próprio usuário). */
    FRIENDS,

    /** Só pacotes enviados desde 00:00 de hoje. */
    TODAY
}

/** Posição (1-based) do usuário na lista já ordenada, ou null se ele ainda não pontuou. */
fun List<RankingEntry>.positionOf(userId: String): Int? =
    indexOfFirst { it.userId == userId }.takeIf { it >= 0 }?.plus(1)