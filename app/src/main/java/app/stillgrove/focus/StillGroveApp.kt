package app.stillgrove.focus

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import app.stillgrove.focus.blocking.BlockedNotifier
import app.stillgrove.focus.focus.FocusService
import app.stillgrove.focus.focus.ReminderScheduler
import app.stillgrove.focus.focus.UpdateCheckWorker
import androidx.work.Configuration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class StillGroveApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration = Configuration.Builder().build()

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
        manager.createNotificationChannel(
            NotificationChannel(
                BlockedNotifier.CHANNEL_ID,
                "Blocked apps",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = "Reminds you to return when a selected app is blocked" },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                UpdateCheckWorker.UPDATE_CHANNEL,
                "App updates",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "New Still Grove releases and their features" },
        )
        runBlocking {
            container.repository.initialize()
            val settings = container.settings.settings.first()
            if (settings.reminderEnabled) ReminderScheduler.schedule(this@StillGroveApp, settings.reminderHour)
            UpdateCheckWorker.schedule(this@StillGroveApp)
        }
    }
}
