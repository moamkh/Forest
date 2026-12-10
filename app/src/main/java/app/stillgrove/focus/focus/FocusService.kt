package app.stillgrove.focus.focus

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import app.stillgrove.focus.MainActivity
import app.stillgrove.focus.R
import app.stillgrove.focus.StillGroveApp
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.domain.SessionClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FocusService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundWith(notification("Focus in progress", "Your tree is growing"))
        if (timerJob?.isActive != true) timerJob = runTimer()
        return START_STICKY
    }

    private fun runTimer() = scope.launch {
        val repository = (application as StillGroveApp).container.repository
        while (isActive) {
            val session = repository.activeSession.first()
            if (session == null || session.status != SessionStatus.RUNNING) {
                stopSelf()
                break
            }
            val remaining = SessionClock.remainingMillis(session)
            if (remaining == 0L) {
                repository.completeSession(session.id)
                if ((application as StillGroveApp).container.settings.settings.first().notifications) {
                    notifyCompletion()
                }
                stopSelf()
                break
            }
            startForegroundWith(
                notification(
                    SessionClock.formatRemaining(remaining),
                    "${session.tag} · Stay present, your tree is growing",
                ),
            )
            delay(1000)
        }
    }

    private fun notification(title: String, text: String): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, FOCUS_CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setShowWhen(false)
            .build()
    }

    private fun startForegroundWith(notification: Notification) {
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, FOCUS_NOTIFICATION_ID, notification, type)
    }

    private fun notifyCompletion() {
        val notification = NotificationCompat.Builder(this, COMPLETION_CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Your tree is ready")
            .setContentText("Focus complete. A new tree has joined your grove.")
            .setAutoCancel(true)
            .build()
        getSystemService(android.app.NotificationManager::class.java)
            .notify(COMPLETION_NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val FOCUS_CHANNEL = "focus_active"
        const val COMPLETION_CHANNEL = "focus_results"
        private const val FOCUS_NOTIFICATION_ID = 41
        private const val COMPLETION_NOTIFICATION_ID = 42
        const val ACTION_STOP = "app.stillgrove.focus.action.STOP"

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, FocusService::class.java))
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, FocusService::class.java).setAction(ACTION_STOP),
            )
        }
    }
}
