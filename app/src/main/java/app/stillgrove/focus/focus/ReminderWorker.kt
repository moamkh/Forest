package app.stillgrove.focus.focus

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.stillgrove.focus.MainActivity
import app.stillgrove.focus.R
import app.stillgrove.focus.StillGroveApp
import app.stillgrove.focus.util.SystemPermissions
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class ReminderWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val settings = (applicationContext as StillGroveApp).container.settings.settings.first()
        if (!settings.reminderEnabled || !settings.notifications || !SystemPermissions.notificationsGranted(applicationContext)) {
            return Result.success()
        }
        val openApp = PendingIntent.getActivity(
            applicationContext,
            12,
            Intent(applicationContext, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(applicationContext, FocusService.COMPLETION_CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("A small space to focus")
            .setContentText("Plant a tree and give one thing your full attention.")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        applicationContext.getSystemService(android.app.NotificationManager::class.java)
            .notify(43, notification)
        return Result.success()
    }
}

object ReminderScheduler {
    private const val WORK_NAME = "daily_planting_reminder"

    fun schedule(context: Context, hour: Int) {
        val now = ZonedDateTime.now()
        var next = now.withHour(hour.coerceIn(0, 23)).withMinute(0).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delay = now.until(next, ChronoUnit.MILLIS)
        val work = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, work)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
