package app.stillgrove.focus.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.ScreenHeader

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Privacy details", "Plain-language information about your data.", onBack)
        PrivacySection("On-device by default", "Solo focus sessions, planted trees, tags, wallet entries, schedules, mindful breaks, and app selections are stored in the app’s local database. You can export or permanently delete them from Profile.")
        PrivacySection("Accessibility", "Deep Focus and Time Guard use Android Accessibility only to observe the package name of the foreground app. Still Grove does not request window content and does not read messages, passwords, keystrokes, or displayed text. A blocking overlay can appear through this service if the phone restricts background activities. Block events record only package name, time, and the relevant session or schedule.")
        PrivacySection("Permissions", "Notifications support the visible timer, completion alerts, and return reminders for blocked apps. Internet access is used only for optional GitHub release checks and APK downloads. No broad file, contacts, location, camera, or microphone permission is requested.")
        PrivacySection("Private by design", "There are no accounts, social rooms, leaderboards, ads, analytics, subscriptions, or purchases. All content is included, and the app works entirely on this device.")
        PrivacySection("Real-tree pledges", "A pledge is not a confirmed donation. Still Grove does not transmit it. Export your data to share a pledge with an environmental organization you trust, and request its real receipt or planting reference.")
        PrivacySection("Delete your data", "Use Profile → Delete all local data to erase the local database and preferences. Android may separately manage device backups of your local database; account tokens are never backed up.")
    }
}

@Composable
private fun PrivacySection(title: String, text: String) {
    GroveCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
