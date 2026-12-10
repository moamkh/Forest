package app.stillgrove.focus.domain

import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.SessionStatus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object StatsCalculator {
    fun completed(sessions: List<FocusSessionEntity>): List<FocusSessionEntity> =
        sessions.filter { it.status == SessionStatus.COMPLETED }

    fun totalFocusSeconds(sessions: List<FocusSessionEntity>): Long =
        completed(sessions).sumOf(FocusSessionEntity::durationSeconds)

    fun successRate(sessions: List<FocusSessionEntity>): Int {
        val finished = sessions.filter { it.status != SessionStatus.RUNNING }
        if (finished.isEmpty()) return 0
        return (finished.count { it.status == SessionStatus.COMPLETED } * 100) / finished.size
    }

    fun currentStreak(sessions: List<FocusSessionEntity>, today: LocalDate = LocalDate.now()): Int {
        val days = completed(sessions).mapTo(mutableSetOf()) {
            Instant.ofEpochMilli(it.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
        }
        var cursor = if (today in days) today else today.minusDays(1)
        if (cursor !in days) return 0
        var streak = 0
        while (cursor in days) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun between(sessions: List<FocusSessionEntity>, start: Long, endExclusive: Long): List<FocusSessionEntity> =
        sessions.filter { it.startedAt >= start && it.startedAt < endExclusive }
}
