package br.edu.utfpr.patogo.data.model

data class Group(
    val id: String,
    val name: String,
    val code: String,
    val ownerId: String,
    val memberIds: List<String>
)

/** Grupo + estatísticas já calculadas para a tela de Grupos (Dev 5). */
data class GroupSummary(
    val group: Group,
    val memberCount: Int,
    /** Média de pontos dos integrantes (quem ainda não pontuou conta como 0). */
    val averageScore: Int,
    val totalScore: Int
)