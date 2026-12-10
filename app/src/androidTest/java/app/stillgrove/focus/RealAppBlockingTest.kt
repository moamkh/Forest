package app.stillgrove.focus

import android.content.Intent
import android.os.ParcelFileDescriptor
import android.provider.Settings
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import app.stillgrove.focus.ui.AppViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RealAppBlockingTest : GroveInstrumentedTest() {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private lateinit var previousServices: String
    private var previouslyEnabled = 0

    @Before
    fun enableAccessibility() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        previousServices = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        previouslyEnabled = Settings.Secure.getInt(context.contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 0)
        shellSetting(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, "app.stillgrove.focus/app.stillgrove.focus.blocking.FocusAccessibilityService")
        shellSetting(Settings.Secure.ACCESSIBILITY_ENABLED, "1")
    }

    @After
    fun restoreAccessibility() {
        shellSetting(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, previousServices)
        shellSetting(Settings.Secure.ACCESSIBILITY_ENABLED, previouslyEnabled.toString())
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressHome()
    }

    @Test
    fun selectedAppIsBlockedAndReturnsToFocus() {
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Start growing").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Start growing").performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Plant for 25 minutes").fetchSemanticsNodes().isNotEmpty()
        }
        val model = ViewModelProvider(compose.activity)[AppViewModel::class.java]
        compose.runOnUiThread { model.setBlockedPackages(setOf(BLOCKED_PACKAGE)) }
        compose.onNodeWithText("Plant for 25 minutes").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Stay with this moment").fetchSemanticsNodes().isNotEmpty()
        }

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.startActivity(
            context.packageManager.getLaunchIntentForPackage(BLOCKED_PACKAGE)!!.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        check(device.wait(Until.hasObject(By.text("Your tree is still growing")), 10000)) {
            "The real Accessibility service did not block the selected app. " +
                "Services=${Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)}, " +
                "enabled=${Settings.Secure.getInt(context.contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 0)}, " +
                "session=${model.state.value.activeSession?.id}, blocked=${model.state.value.settings.blockedPackages}"
        }
        device.findObject(By.text("Return to my tree")).click()
        check(device.wait(Until.hasObject(By.text("Stay with this moment")), 10000)) {
            "The blocking screen did not return to the active focus session"
        }
    }

    private fun shellSetting(name: String, value: String) {
        val command = InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("settings put secure $name $value")
        val error = ParcelFileDescriptor.AutoCloseInputStream(command).bufferedReader().use { it.readText() }
        check(error.isBlank()) { "Could not update $name: $error" }
    }

    private companion object {
        const val BLOCKED_PACKAGE = "com.android.messaging"
    }
}
