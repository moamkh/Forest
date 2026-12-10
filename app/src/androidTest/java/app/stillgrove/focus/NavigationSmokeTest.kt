package app.stillgrove.focus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationSmokeTest : GroveInstrumentedTest() {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun tabsAndMindfulSpaceAreUsable() {
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Start growing").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Start growing").performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Stats").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Stats").performClick()
        compose.onNodeWithText("Your progress").assertIsDisplayed()
        compose.onNodeWithText("Grove").performClick()
        compose.onNodeWithText("Your grove").assertIsDisplayed()
        compose.onNodeWithText("Journey").performClick()
        compose.onNodeWithText("Tree journey").assertIsDisplayed()
        compose.onNodeWithText("Level 1").assertIsDisplayed()
        compose.onNodeWithText("Reward track").assertIsDisplayed()
        compose.onNodeWithText("Profile").performClick()
        compose.onNodeWithText("Profile & settings").assertIsDisplayed()
        compose.onNodeWithText("Mindful Space").performScrollTo().performClick()
        compose.onNodeWithText("A short pause between the things that matter.").assertIsDisplayed()
        compose.onNodeWithText("Begin breathing").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 3000) {
            compose.onAllNodesWithText("0:01").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Pause").assertIsDisplayed().performClick()
        compose.waitUntil(timeoutMillis = 3000) {
            compose.onAllNodesWithText("Continue").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Continue").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performScrollTo().performClick()
        compose.onNodeWithText("Profile & settings").assertIsDisplayed()
    }
}
