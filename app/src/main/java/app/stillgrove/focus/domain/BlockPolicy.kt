package app.stillgrove.focus.domain

import app.stillgrove.focus.data.AppSettings
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.ScheduleEntity
import java.util.Calendar

data class BlockDecision(val sessionId: String? = null, val scheduleId: String? = null) {
    val shouldBlock get() = sessionId != null || scheduleId != null
}

object BlockPolicy {
    fun evaluate(
        packageName: String,
        session: FocusSessionEntity?,
        schedules: List<ScheduleEntity>,
        settings: AppSettings,
        calendar: Calendar = Calendar.getInstance(),
    ): BlockDecision {
        if (packageName in settings.allowlist) return BlockDecision()
        val sessionId = session?.id.takeIf {
            session != null && (settings.deepFocus || packageName in settings.blockedPackages)
        }
        val activeSchedule = ScheduleLogic.activeSchedule(schedules, calendar)
        val scheduleId = activeSchedule?.id.takeIf {
            activeSchedule?.blockedPackages?.contains(packageName) == true
        }
        return BlockDecision(sessionId, scheduleId)
    }
}
