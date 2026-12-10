package app.stillgrove.focus.domain

import app.stillgrove.focus.data.local.ScheduleEntity
import java.util.Calendar

object ScheduleLogic {
    fun activeSchedule(
        schedules: List<ScheduleEntity>,
        calendar: Calendar = Calendar.getInstance(),
    ): ScheduleEntity? {
        val minute = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val previousDayIndex = (dayIndex + 6) % 7
        val dayBit = 1 shl dayIndex
        val previousDayBit = 1 shl previousDayIndex
        return schedules.firstOrNull { schedule ->
            if (!schedule.enabled) return@firstOrNull false
            if (schedule.startMinute == schedule.endMinute) {
                schedule.daysMask and dayBit != 0
            } else if (schedule.startMinute < schedule.endMinute) {
                schedule.daysMask and dayBit != 0 &&
                    minute >= schedule.startMinute && minute < schedule.endMinute
            } else {
                (schedule.daysMask and dayBit != 0 && minute >= schedule.startMinute) ||
                    (schedule.daysMask and previousDayBit != 0 && minute < schedule.endMinute)
            }
        }
    }
}
