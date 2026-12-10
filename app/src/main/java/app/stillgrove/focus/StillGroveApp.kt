package app.stillgrove.focus

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import app.stillgrove.focus.focus.FocusService
import app.stillgrove.focus.focus.ReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class StillGroveApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                FocusService.FOCUS_CHANNEL,
                "Focus sessions",
                NotificationManager.IMPORTANCE_LOW,
            ).apply { description = "Shows the remaining time during focus sessions" },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                FocusService.COMPLETION_CHANNEL,
                "Planting results",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Focus completion and planting reminders" },
        )
        runBlocking {
            container.repository.initialize()
            val settings = container.settings.settings.first()
            if (settings.reminderEnabled) ReminderScheduler.schedule(this@StillGroveApp, settings.reminderHour)
        }
    }
}
