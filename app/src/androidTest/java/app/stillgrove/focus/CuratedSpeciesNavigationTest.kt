package app.stillgrove.focus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CuratedSpeciesNavigationTest : GroveInstrumentedTest() {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun curatedSpeciesAreReachableInRealCatalog() {
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Start growing").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Start growing").performClick()
        compose.waitUntil(timeoutMillis = 5000) {
            compose.onAllNodesWithText("Grove").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Grove").performClick()
        compose.onNodeWithText("Species").performClick()
        compose.onNodeWithTag("GroveSpeciesGrid").performScrollToNode(hasText("Japanese Maple"))
        compose.onNodeWithText("Japanese Maple").assertIsDisplayed()
        compose.onNodeWithTag("GroveSpeciesGrid").performScrollToNode(hasText("Hinoki Cypress"))
        compose.onNodeWithText("Hinoki Cypress").assertIsDisplayed()
    }
}
