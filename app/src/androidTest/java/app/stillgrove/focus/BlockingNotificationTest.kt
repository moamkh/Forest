package app.stillgrove.focus

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import app.stillgrove.focus.blocking.BlockedNotifier
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BlockingNotificationTest : GroveInstrumentedTest() {
    private val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @After
    fun clearBlockingAlert() {
        BlockedNotifier.dismiss(InstrumentationRegistry.getInstrumentation().targetContext)
        device.pressHome()
    }

    @Test
    fun blockedNotificationAppearsAndReturnsToApp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        BlockedNotifier.show(context, "Messages", "com.example.messages", "session", null)
        device.openNotification()
        check(device.wait(Until.hasObject(By.text("Go back to Still Grove")), 10000)) {
            "The blocking return notification was not visible"
        }
        device.findObject(By.text("Go back to Still Grove")).click()
        check(device.wait(Until.hasObject(By.text("Return to my tree")), 10000)) {
            "The notification did not open the blocking screen"
        }
        device.findObject(By.text("Return to my tree")).click()
        check(device.wait(Until.hasObject(By.text("Start growing")), 10000)) {
            "The blocking screen did not return to Still Grove"
        }
    }
}
