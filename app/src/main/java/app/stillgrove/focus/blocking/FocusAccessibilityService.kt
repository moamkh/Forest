package app.stillgrove.focus.blocking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import app.stillgrove.focus.BuildConfig
import app.stillgrove.focus.MainActivity
import app.stillgrove.focus.StillGroveApp
import app.stillgrove.focus.data.AppSettings
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.ScheduleEntity
import app.stillgrove.focus.domain.BlockPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class FocusAccessibilityService : AccessibilityService() {
    private var scope: CoroutineScope? = null
    @Volatile private var activeSession: FocusSessionEntity? = null
    @Volatile private var schedules: List<ScheduleEntity> = emptyList()
    @Volatile private var settings = AppSettings()
    private val recentBlocks = mutableMapOf<String, Long>()
    private var protectedPackages = ALWAYS_PROTECTED
    internal val overlay by lazy { BlockingOverlay(this) }
    private val fallbackHandler = Handler(Looper.getMainLooper())
    @Volatile private var currentOverlayPackage = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        if (BuildConfig.DEBUG) Log.d("FocusBlocking", "Accessibility connected")
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        protectedPackages = ALWAYS_PROTECTED + packageManager.queryIntentActivities(homeIntent, PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName }
        val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope = serviceScope
        val container = (application as StillGroveApp).container
        serviceScope.launch {
            combine(
                container.repository.activeSession,
                container.database.schedules().observeEnabled(),
                container.settings.settings,
            ) { session, enabledSchedules, appSettings ->
                activeSession = session
                schedules = enabledSchedules
                settings = appSettings
                if (!BlockPolicy.evaluate(currentOverlayPackage, session, enabledSchedules, appSettings).shouldBlock) {
                    fallbackHandler.post { overlay.dismiss() }
                }
            }.collect { }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) return
        val packageName = event.packageName?.toString() ?: return
        if (packageName == this.packageName) {
            if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) clearBlockingDisplay()
            return
        }
        if (isProtected(packageName)) {
            if (packageName != "com.android.systemui") clearBlockingDisplay()
            return
        }

        val session = activeSession
        val decision = BlockPolicy.evaluate(packageName, session, schedules, settings)
        if (BuildConfig.DEBUG) Log.d("FocusBlocking", "Event $packageName session=${session?.id} blocked=${settings.blockedPackages} decision=${decision.shouldBlock}")
        if (!decision.shouldBlock) return

        val now = System.currentTimeMillis()
        if (now - (recentBlocks[packageName] ?: 0) < 750) return
        recentBlocks[packageName] = now

        val container = (application as StillGroveApp).container
        scope?.launch {
            container.repository.recordBlockedApp(
                packageName = packageName,
                sessionId = decision.sessionId,
                scheduleId = decision.scheduleId,
            )
        }
        val scheduleLabel = schedules.firstOrNull { it.id == decision.scheduleId }?.label
        val appLabel = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName
        }
        currentOverlayPackage = packageName
        BlockedNotifier.show(this, appLabel, packageName, decision.sessionId, scheduleLabel)
        try {
            startActivity(
                Intent(this, BlockedActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(BlockedActivity.EXTRA_PACKAGE, packageName)
                    putExtra(BlockedActivity.EXTRA_SESSION_ID, decision.sessionId)
                    putExtra(BlockedActivity.EXTRA_SCHEDULE, scheduleLabel)
                },
            )
        } catch (_: RuntimeException) {
        }
        fallbackHandler.postDelayed({
            if (!BlockedActivity.isShowing &&
                BlockPolicy.evaluate(packageName, activeSession, schedules, settings).shouldBlock
            ) {
                overlay.show(appLabel, decision.sessionId, scheduleLabel)
            }
        }, 400)
    }

    private fun isProtected(packageName: String): Boolean = packageName in protectedPackages

    private fun clearBlockingDisplay() {
        fallbackHandler.removeCallbacksAndMessages(null)
        overlay.dismiss()
        currentOverlayPackage = ""
    }

    internal fun returnToFocusFromOverlay() {
        overlay.dismiss()
        currentOverlayPackage = ""
        BlockedNotifier.dismiss(this)
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
        )
    }

    override fun onInterrupt() {
        fallbackHandler.removeCallbacksAndMessages(null)
        overlay.dismiss()
    }

    override fun onDestroy() {
        fallbackHandler.removeCallbacksAndMessages(null)
        overlay.dismiss()
        scope?.cancel()
        super.onDestroy()
    }

    companion object {
        private val ALWAYS_PROTECTED = setOf(
            "com.android.systemui",
            "com.android.settings",
            "com.android.phone",
            "com.android.dialer",
            "com.google.android.dialer",
            "com.samsung.android.incallui",
            "com.samsung.android.dialer",
            "com.android.emergency",
        )
    }
}
