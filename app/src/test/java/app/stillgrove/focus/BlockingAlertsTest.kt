package app.stillgrove.focus

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.stillgrove.focus.blocking.BlockedActivity
import app.stillgrove.focus.blocking.BlockedNotifier
import app.stillgrove.focus.blocking.FocusAccessibilityService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BlockingAlertsTest {
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
    }

    @Test
    fun blockedNotificationHasHighPriorityAndWorkingReturnAction() {
        val manager = context.getSystemService(NotificationManager::class.java)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, manager.getNotificationChannel(BlockedNotifier.CHANNEL_ID).importance)

        BlockedNotifier.show(context, "Messages", "com.example.messages", "session", null)
        val notification = manager.activeNotifications.single { it.id == 44 }.notification
        assertEquals(BlockedNotifier.CHANNEL_ID, notification.channelId)
        assertEquals(NotificationCompat.PRIORITY_MAX, notification.priority)
        assertEquals("Go back to Still Grove", notification.extras.getCharSequence("android.title"))
        assertNotNull(notification.fullScreenIntent)
        notification.contentIntent.send()
        val intent = shadowOf(context.applicationContext as Application).nextStartedActivity
        assertEquals(BlockedActivity::class.java.name, intent.component?.className)
        assertEquals("com.example.messages", intent.getStringExtra("blocked_package"))
        assertEquals("session", intent.getStringExtra("session_id"))

        BlockedNotifier.dismiss(context)
        assertTrue(manager.activeNotifications.none { it.id == 44 })
    }

    @Test
    fun accessibilityOverlayReturnsToStillGrove() {
        val service = Robolectric.buildService(FocusAccessibilityService::class.java).create().get()
        val overlay = service.overlay
        overlay.show("Messages", "session", null)
        assertTrue(overlay.isShowing)
        val button = (overlay.root as LinearLayout).getChildAt(2) as Button
        assertEquals("Return to my tree", button.text.toString())

        button.performClick()
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(overlay.isShowing)
        assertEquals(MainActivity::class.java.name, shadowOf(service).nextStartedActivity.component?.className)
    }
}
