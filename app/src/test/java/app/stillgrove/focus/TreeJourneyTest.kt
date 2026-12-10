package app.stillgrove.focus

import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.domain.TreeJourney
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeJourneyTest {
    @Test
    fun rewardsAreSortedAndNextDependsOnlyOnTotalMinutes() {
        val rewards = TreeJourney.rewards()
        assertTrue(rewards.isNotEmpty())
        assertTrue(rewards.zipWithNext().all { (a, b) -> a.requiredMinutes <= b.requiredMinutes })
        assertEquals(30, TreeJourney.nextReward(0)?.requiredMinutes)
        assertEquals(1, TreeJourney.currentLevel(0))
        assertEquals(2, TreeJourney.currentLevel(60))
        assertEquals(0.5f, TreeJourney.progress(15, TreeJourney.nextReward(0)))
        assertEquals(15, TreeJourney.remainingMinutes(15, TreeJourney.nextReward(0)))
    }

    @Test
    fun onlyCompletedFocusCountsTowardJourney() {
        val sessions = listOf(
            FocusSessionEntity("done", 0, 1, 0, 1, 1500, "Study", "oak", SessionStatus.COMPLETED),
            FocusSessionEntity("failed", 0, 1, 0, 1, 1500, "Study", "oak", SessionStatus.WITHERED),
        )
        assertEquals(25, TreeJourney.totalMinutes(sessions))
    }
}
