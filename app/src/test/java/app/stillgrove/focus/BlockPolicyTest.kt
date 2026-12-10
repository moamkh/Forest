package app.stillgrove.focus

import app.stillgrove.focus.data.AppSettings
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.ScheduleEntity
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.domain.BlockPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockPolicyTest {
    private val session = FocusSessionEntity(
        "session", 0, 1, 0, 1, 1500, "Study", "oak", SessionStatus.RUNNING,
    )

    @Test
    fun deepFocusBlocksExceptAllowlist() {
        val blocked = BlockPolicy.evaluate("social.app", session, emptyList(), AppSettings(deepFocus = true))
        assertTrue(blocked.shouldBlock)
        assertEquals("session", blocked.sessionId)
        val allowed = BlockPolicy.evaluate("social.app", session, emptyList(), AppSettings(deepFocus = true, allowlist = setOf("social.app")))
        assertFalse(allowed.shouldBlock)
    }

    @Test
    fun selectedAppsStillBlockWhenDeepFocusIsOff() {
        val settings = AppSettings(deepFocus = false, blockedPackages = setOf("video.app"))
        assertTrue(BlockPolicy.evaluate("video.app", session, emptyList(), settings).shouldBlock)
        assertFalse(BlockPolicy.evaluate("maps.app", session, emptyList(), settings).shouldBlock)
    }

    @Test
    fun allowlistOverridesActiveSchedule() {
        val schedule = ScheduleEntity("quiet", "Quiet", 0, 0, 127, setOf("social.app"))
        val blocked = BlockPolicy.evaluate("social.app", null, listOf(schedule), AppSettings())
        assertEquals("quiet", blocked.scheduleId)
        val allowed = BlockPolicy.evaluate("social.app", null, listOf(schedule), AppSettings(allowlist = setOf("social.app")))
        assertFalse(allowed.shouldBlock)
    }
}
