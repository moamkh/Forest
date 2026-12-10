package app.stillgrove.focus.blocking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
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

    override fun onServiceConnected() {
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
            }.collect { }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        if (packageName == this.packageName || isProtected(packageName)) return

        val session = activeSession
        val decision = BlockPolicy.evaluate(packageName, session, schedules, settings)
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
        startActivity(
            Intent(this, BlockedActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(BlockedActivity.EXTRA_PACKAGE, packageName)
                putExtra(BlockedActivity.EXTRA_SESSION_ID, decision.sessionId)
                putExtra(BlockedActivity.EXTRA_SCHEDULE, schedules.firstOrNull { it.id == decision.scheduleId }?.label)
            },
        )
    }

    private fun isProtected(packageName: String): Boolean = packageName in protectedPackages

    override fun onInterrupt() = Unit

    override fun onDestroy() {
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
