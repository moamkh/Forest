package app.stillgrove.focus.blocking

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import app.stillgrove.focus.R
import app.stillgrove.focus.util.SystemPermissions

object BlockedNotifier {
    const val CHANNEL_ID = "blocked_apps"
    private const val NOTIFICATION_ID = 44

    fun show(
        context: Context,
        appLabel: String,
        packageName: String,
        sessionId: String?,
        scheduleLabel: String?,
    ) {
        if (!SystemPermissions.notificationsGranted(context)) return
        val openBlockedScreen = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            Intent(context, BlockedActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(BlockedActivity.EXTRA_PACKAGE, packageName)
                putExtra(BlockedActivity.EXTRA_SESSION_ID, sessionId)
                putExtra(BlockedActivity.EXTRA_SCHEDULE, scheduleLabel)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val message = if (sessionId != null) {
            "$appLabel is blocked. Return to keep your tree growing."
        } else {
            "$appLabel is blocked by ${scheduleLabel ?: "Time Guard"}. Return to your quiet space."
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Go back to Still Grove")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openBlockedScreen)
            .setFullScreenIntent(openBlockedScreen, true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
    }

    fun dismiss(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
    }
}
