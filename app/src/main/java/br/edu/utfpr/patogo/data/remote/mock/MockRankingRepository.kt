package br.edu.utfpr.patogo.data.remote.mock

import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.repository.RankingRepository
import br.edu.utfpr.patogo.data.repository.ScoreAggregator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class MockRankingRepository(private val backend: InMemoryBackend) : RankingRepository {

    override fun observeRanking(filter: RankingFilter, currentUserId: String): Flow<List<RankingEntry>> =
        combine(backend.packets, backend.groups) { packets, groups ->
            val scoped = when (filter) {
                RankingFilter.GENERAL -> packets
                RankingFilter.TODAY -> {
                    val start = ScoreAggregator.startOfToday()
                    packets.filter { it.timestamp >= start }
                }
                RankingFilter.MY_GROUPS -> {
                    val ids = ScoreAggregator.groupParticipantIds(groups, currentUserId)
                    packets.filter { it.userId in ids }
                }
            }
            ScoreAggregator.ranking(scoped)
        }
}
