package app.stillgrove.focus.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.TreeArtwork
import app.stillgrove.focus.util.SystemPermissions

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onComplete() }
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Grow a quieter mind.", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
        Text("Turn focused minutes into a living grove—without giving up your privacy.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        TreeArtwork(TreeCatalog.get("oak"), 1f, modifier = Modifier.fillMaxWidth().height(230.dp))
        GroveCard {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BenefitRow("Plant", "Choose a tree and a focus length. It grows even with your screen off.")
                BenefitRow("Protect", "Optional Deep Focus and Time Guard block only the apps you choose.")
                BenefitRow("Reflect", "Private, on-device history shows your tags, streaks, and forest over time.")
            }
        }
        Text(
            "App blocking requires Android Accessibility access. Still Grove detects foreground app names only; it never reads messages, screen content, or keystrokes.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GroveButton(text = "Start growing", onClick = {
            if (Build.VERSION.SDK_INT >= 33 && !SystemPermissions.notificationsGranted(context)) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onComplete()
            }
        })
    }
}

@Composable
private fun BenefitRow(title: String, description: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth(0.24f))
        Text(description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
