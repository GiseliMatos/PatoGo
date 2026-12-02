package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.RankingFilter
import kotlinx.coroutines.flow.Flow

interface RankingRepository {
    /** Lista já ordenada (maior pontuação primeiro), atualizada em tempo real. */
    fun observeRanking(filter: RankingFilter, currentUserId: String): Flow<List<RankingEntry>>
}