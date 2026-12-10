package app.stillgrove.focus

import app.stillgrove.focus.data.local.ScheduleEntity
import app.stillgrove.focus.domain.ScheduleLogic
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleLogicTest {
    private val schedule = ScheduleEntity(
        id = "sleep", label = "Sleep", startMinute = 22 * 60, endMinute = 6 * 60,
        daysMask = 0b0000001, blockedPackages = setOf("example.app"),
    )

    private fun calendar(day: Int, hour: Int): Calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, day)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 30)
    }

    @Test
    fun overnightScheduleWorksAfterMidnight() {
        assertEquals(schedule, ScheduleLogic.activeSchedule(listOf(schedule), calendar(Calendar.MONDAY, 23)))
        assertEquals(schedule, ScheduleLogic.activeSchedule(listOf(schedule), calendar(Calendar.TUESDAY, 5)))
        assertNull(ScheduleLogic.activeSchedule(listOf(schedule), calendar(Calendar.WEDNESDAY, 5)))
        assertNull(ScheduleLogic.activeSchedule(listOf(schedule), calendar(Calendar.MONDAY, 12)))
    }

    @Test
    fun disabledAndEqualBoundarySchedulesAreHandled() {
        assertNull(ScheduleLogic.activeSchedule(listOf(schedule.copy(enabled = false)), calendar(Calendar.MONDAY, 23)))
        val allDay = schedule.copy(startMinute = 600, endMinute = 600)
        assertEquals(allDay, ScheduleLogic.activeSchedule(listOf(allDay), calendar(Calendar.MONDAY, 12)))
    }
}
