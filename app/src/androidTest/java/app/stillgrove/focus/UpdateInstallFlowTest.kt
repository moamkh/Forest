package app.stillgrove.focus

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import app.stillgrove.focus.data.AppUpdate
import app.stillgrove.focus.data.UpdateRepository
import app.stillgrove.focus.ui.AppViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UpdateInstallFlowTest : GroveInstrumentedTest() {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun realApkDownloadPermissionAndInstallerOpen() {
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Start growing").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Start growing").performClick()
        val model = ViewModelProvider(compose.activity)[AppViewModel::class.java]
        model.updateRepository = object : UpdateRepository {
            override suspend fun latestRelease() = AppUpdate(
                tagName = "v99.0.1",
                versionName = "99.0.1",
                title = "Still Grove 99.0.1",
                releaseNotes = "Update pipeline verification release.",
                apkUrl = "https://github.com/moamkh/Forest/releases/download/v1.0.0/StillGrove-universal.apk",
                publishedAt = "2026-12-11T00:00:00Z",
            )
        }
        compose.runOnUiThread { model.checkForUpdates(manual = true) }
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Still Grove 99.0.1 available").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Download & install").performClick()
        compose.waitUntil(timeoutMillis = 120000) {
            model.updateState.value.needsInstallPermission ||
                model.updateState.value.installPromptShown ||
                (!model.updateState.value.downloading && model.updateState.value.message == "APK download failed")
        }
        check(model.updateState.value.needsInstallPermission || model.updateState.value.installPromptShown) {
            model.updateState.value.message
        }
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        if (model.updateState.value.needsInstallPermission) {
            compose.onNodeWithText("Allow installation").performClick()
            check(device.wait(Until.hasObject(By.text("Allow from this source")), 10000))
            device.findObject(By.text("Allow from this source")).click()
            device.pressBack()
        }
        check(device.wait(Until.hasObject(By.text("INSTALL")), 15000)) {
            "Android installer did not open"
        }
        device.findObject(By.text("CANCEL")).click()
    }
}
