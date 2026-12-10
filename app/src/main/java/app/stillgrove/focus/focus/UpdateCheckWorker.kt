package app.stillgrove.focus.focus

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.stillgrove.focus.BuildConfig
import app.stillgrove.focus.MainActivity
import app.stillgrove.focus.R
import app.stillgrove.focus.StillGroveApp
import app.stillgrove.focus.data.ReleaseVersion
import app.stillgrove.focus.util.SystemPermissions
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class UpdateCheckWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = try {
        val app = applicationContext as StillGroveApp
        val update = app.container.updateRepository.latestRelease()
        val dismissed = app.container.settings.dismissedUpdateTag.first()
        if (ReleaseVersion.isNewer(update.tagName, BuildConfig.VERSION_NAME) && dismissed != update.tagName) {
            val settings = app.container.settings.settings.first()
            if (settings.notifications && SystemPermissions.notificationsGranted(applicationContext)) {
                notifyUpdate(update.title, update.releaseNotes)
            }
        }
        Result.success()
    } catch (_: Exception) {
        Result.retry()
    }

    private fun notifyUpdate(title: String, notes: String) {
        val openApp = PendingIntent.getActivity(
            applicationContext,
            61,
            Intent(applicationContext, MainActivity::class.java).putExtra("check_updates", true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(applicationContext, UPDATE_CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText("A new Still Grove release is available")
            .setStyle(NotificationCompat.BigTextStyle().bigText(notes))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        applicationContext.getSystemService(NotificationManager::class.java).notify(61, notification)
    }

    companion object {
        const val UPDATE_CHANNEL = "app_updates"
        private const val WORK_NAME = "daily_release_check"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val work = PeriodicWorkRequestBuilder<UpdateCheckWorker>(24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, work)
        }
    }
}
