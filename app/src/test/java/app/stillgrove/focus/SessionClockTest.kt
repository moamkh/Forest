package app.stillgrove.focus

import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.domain.SessionClock
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionClockTest {
    private val session = FocusSessionEntity(
        id = "one", startedAt = 1_000_000, endAt = 1_060_000,
        startElapsedRealtime = 500_000, endElapsedRealtime = 560_000,
        durationSeconds = 60, tag = "Study", speciesId = "oak", status = SessionStatus.RUNNING,
    )

    @Test
    fun monotonicClockIgnoresManualWallClockChanges() {
        val remaining = SessionClock.remainingMillis(session, wallNow = 999_999_999, elapsedNow = 530_000)
        assertEquals(30_000, remaining)
    }

    @Test
    fun rebootFallsBackToWallClock() {
        val remaining = SessionClock.remainingMillis(session, wallNow = 1_020_000, elapsedNow = 1_000)
        assertEquals(40_000, remaining)
    }

    @Test
    fun progressAndFormattingAreCorrect() {
        assertEquals(0.5f, SessionClock.progress(session, 30_000))
        assertEquals("01:00", SessionClock.formatRemaining(60_000))
        assertEquals("1:00:01", SessionClock.formatRemaining(3_601_000))
        assertEquals("00:01", SessionClock.formatRemaining(1))
    }
}
