package app.stillgrove.focus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FocusFlowTest : GroveInstrumentedTest() {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun onboardingFocusAndWitheredTreeFlow() {
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Start growing").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Start growing").performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Plant for 25 minutes").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Plant for 25 minutes").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Stay with this moment").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Stay with this moment").assertIsDisplayed()
        compose.onNodeWithText("Give up on this tree").performScrollTo().performClick()
        compose.onNodeWithText("End and wither").performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Plant for 25 minutes").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Grove").performClick()
        compose.onNodeWithText("Your grove").assertIsDisplayed()
        compose.onNodeWithText("Withered").assertIsDisplayed()
    }
}
