package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.TelemetryPayload
import java.time.Instant
import java.time.ZoneId

/**
 * Regras de cálculo compartilhadas pelo mock e pela implementação Firestore,
 * para o app se comportar igual nos dois.
 */
object ScoreAggregator {

    fun ranking(packets: List<TelemetryPayload>): List<RankingEntry> =
        packets.groupBy { it.userId }
            .map { (userId, list) ->
                val latest = list.maxBy { it.timestamp }
                RankingEntry(
                    userId = userId,
                    userName = latest.userName,
                    totalScore = list.sumOf { it.activityScore },
                    lastUpdate = latest.timestamp
                )
            }
            .sortedWith(compareByDescending<RankingEntry> { it.totalScore }.thenBy { it.userName })

    fun startOfToday(
        now: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault()
    ): Long = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        .atStartOfDay(zone).toInstant().toEpochMilli()

    fun friendIds(groups: List<Group>, userId: String): Set<String> =
        groups.filter { userId in it.memberIds }.flatMap { it.memberIds }.toSet() + userId

    fun summarize(groups: List<Group>, ranking: List<RankingEntry>): List<GroupSummary> {
        val scores = ranking.associate { it.userId to it.totalScore }
        return groups.map { g ->
            val total = g.memberIds.sumOf { scores[it] ?: 0 }
            val avg = if (g.memberIds.isEmpty()) 0 else total / g.memberIds.size
            GroupSummary(g, g.memberIds.size, avg, total)
        }.sortedByDescending { it.averageScore }
    }
}