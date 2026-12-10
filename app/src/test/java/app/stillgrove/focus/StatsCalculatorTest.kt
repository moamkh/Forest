package app.stillgrove.focus

import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.domain.StatsCalculator
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class StatsCalculatorTest {
    private fun session(daysAgo: Long, status: SessionStatus): FocusSessionEntity {
        val started = LocalDate.now().minusDays(daysAgo).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return FocusSessionEntity(
            id = "$daysAgo-$status", startedAt = started, endAt = started + 1500000,
            startElapsedRealtime = 0, endElapsedRealtime = 0, durationSeconds = 1500,
            tag = "Study", speciesId = "oak", status = status,
        )
    }

    @Test
    fun totalsRatesAndStreaksExcludeFailedTime() {
        val sessions = listOf(
            session(0, SessionStatus.COMPLETED),
            session(1, SessionStatus.COMPLETED),
            session(2, SessionStatus.WITHERED),
            session(4, SessionStatus.COMPLETED),
        )
        assertEquals(4500, StatsCalculator.totalFocusSeconds(sessions))
        assertEquals(75, StatsCalculator.successRate(sessions))
        assertEquals(2, StatsCalculator.currentStreak(sessions))
    }

    @Test
    fun yesterdayStillCountsAsCurrentStreak() {
        val sessions = listOf(session(1, SessionStatus.COMPLETED), session(2, SessionStatus.COMPLETED))
        assertEquals(2, StatsCalculator.currentStreak(sessions))
    }
}
