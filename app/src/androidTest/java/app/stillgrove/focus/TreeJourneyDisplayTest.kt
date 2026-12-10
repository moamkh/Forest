package app.stillgrove.focus

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TreeJourneyDisplayTest : GroveInstrumentedTest() {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun everyVisibleRewardPreviewShowsFullGrownTree() {
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Start growing").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Start growing").performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Journey").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Journey").performClick()
        compose.onAllNodesWithContentDescription("Highland Pine, 100 percent grown").assertCountEquals(2)
        compose.onAllNodesWithContentDescription("Japanese Maple, 100 percent grown").assertCountEquals(1)
    }
}
