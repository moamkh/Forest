package app.stillgrove.focus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.stillgrove.focus.data.AppUpdate
import app.stillgrove.focus.ui.AppViewModel
import app.stillgrove.focus.data.UpdateRepository
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UpdateDialogTest : GroveInstrumentedTest() {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun releaseNotesAndMaybeLaterWork() {
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Start growing").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Start growing").performClick()
        val model = ViewModelProvider(compose.activity)[AppViewModel::class.java]
        model.updateRepository = object : UpdateRepository {
            override suspend fun latestRelease() = AppUpdate(
                tagName = "v99.0.0",
                versionName = "99.0.0",
                title = "Still Grove 99.0.0",
                releaseNotes = "New animated species, focus tools, and offline improvements.",
                apkUrl = "https://github.com/moamkh/Forest/releases/download/v99.0.0/StillGrove-universal.apk",
                publishedAt = "2026-12-11T00:00:00Z",
            )
        }
        compose.runOnUiThread { model.checkForUpdates(manual = true) }
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Still Grove 99.0.0 available").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Still Grove 99.0.0 available").assertIsDisplayed()
        compose.onNodeWithText("New animated species, focus tools, and offline improvements.").assertIsDisplayed()
        compose.onNodeWithText("Download & install").assertIsDisplayed()
        compose.onNodeWithText("Maybe later").performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Still Grove 99.0.0 available").fetchSemanticsNodes().isEmpty()
        }
    }
}
