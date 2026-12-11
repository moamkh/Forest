package app.stillgrove.focus.ui.profile

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.blocking.BlockedNotifier
import app.stillgrove.focus.data.AppSettings
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.ScreenHeader
import app.stillgrove.focus.ui.components.StatusChip
import app.stillgrove.focus.util.SystemPermissions

@Composable
fun ProfileScreen(
    settings: AppSettings,
    balance: Int,
    onUserName: (String) -> Unit,
    onNotifications: (Boolean) -> Unit,
    onReminderEnabled: (Boolean) -> Unit,
    onReminderHour: (Int) -> Unit,
    onSound: (Boolean) -> Unit,
    onReducedMotion: (Boolean) -> Unit,
    onDarkTheme: (Boolean) -> Unit,
    onOpenApps: () -> Unit,
    onOpenTimeGuard: () -> Unit,
    onOpenMindful: () -> Unit,
    onOpenImpact: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onExport: (android.net.Uri) -> Unit,
    onDeleteAll: () -> Unit,
    updateMessage: String,
    updateChecking: Boolean,
    onCheckUpdates: () -> Unit,
) {
    val context = LocalContext.current
    var name by remember(settings.userName) { mutableStateOf(settings.userName) }
    var showDelete by remember { mutableStateOf(false) }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(onExport)
    }
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Profile & settings", "Your practice, your choices.")
        GroveCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your identity", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display name") }, singleLine = true, modifier = androidx.compose.ui.Modifier.fillMaxWidth())
                GroveOutlinedButton("Save display name", onClick = { onUserName(name) })
                Row { StatusChip("$balance coins"); TextButton(onClick = onOpenWallet) { Text("View coin history") } }
            }
        }
        Text("Focus tools", style = MaterialTheme.typography.titleLarge)
        SettingsLink("App allowlist & blocklist", "Control Deep Focus behavior", onOpenApps)
        SettingsLink("Time Guard", "Recurring quiet hours", onOpenTimeGuard)
        SettingsLink("Blocking alerts", "Enable floating and lock-screen return reminders") {
            context.startActivity(
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    putExtra(Settings.EXTRA_CHANNEL_ID, BlockedNotifier.CHANNEL_ID)
                },
            )
        }
        SettingsLink("Mindful Space", "Breathing and offline soundscapes", onOpenMindful)
        GroveCard {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Notifications", style = MaterialTheme.typography.titleMedium)
                    Text("Active timer and completion alerts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = settings.notifications && SystemPermissions.notificationsGranted(context), onCheckedChange = { checked ->
                    onNotifications(checked)
                    if (checked && !SystemPermissions.notificationsGranted(context)) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                })
            }
        }
        SettingsSwitch(
            "Daily planting reminder",
            "A gentle prompt at ${"%02d".format(settings.reminderHour)}:00",
            settings.reminderEnabled,
            onReminderEnabled,
        )
        if (settings.reminderEnabled) {
            TextButton(onClick = {
                android.app.TimePickerDialog(context, { _, hour, _ -> onReminderHour(hour) }, settings.reminderHour, 0, true).show()
            }) { Text("Change reminder time") }
        }
        Text("Experience", style = MaterialTheme.typography.titleLarge)
        SettingsSwitch("Sound", "Focus and mindful audio", settings.sound, onSound)
        SettingsSwitch("Reduced motion", "Use still breathing and tree artwork", settings.reducedMotion, onReducedMotion)
        SettingsSwitch("Dark theme", "A quieter palette in low light", settings.darkTheme, onDarkTheme)
        Text("Included & impact", style = MaterialTheme.typography.titleLarge)
        GroveCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Everything is included", style = MaterialTheme.typography.titleMedium)
                Text("All 151 species and every soundscape are available without ads, accounts, or subscriptions. Completed sessions earn 3× coins.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        SettingsLink("Real-world impact", "Private planting pledges you can share", onOpenImpact)
        Text("App updates", style = MaterialTheme.typography.titleLarge)
        GroveCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Stay current with GitHub releases", style = MaterialTheme.typography.titleMedium)
                Text("Still Grove checks GitHub releases once a day and uses its GitHub Pages mirror when the API is unavailable. No analytics or account tracking is used.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                GroveOutlinedButton(if (updateChecking) "Checking…" else "Check for updates", onClick = onCheckUpdates)
                if (updateMessage.isNotBlank()) {
                    Text(updateMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Text("Privacy & data", style = MaterialTheme.typography.titleLarge)
        GroveCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Stored on this device", style = MaterialTheme.typography.titleMedium)
                Text("Your focus history, tags, app lists, and schedules stay only on this device. Still Grove has no accounts, ads, or analytics. Internet access is used only for optional GitHub update checks and APK downloads. Accessibility never reads screen content.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                GroveOutlinedButton("Export my data as JSON", onClick = { exportLauncher.launch("still-grove-export.json") })
                GroveOutlinedButton("Read privacy details", onClick = onOpenPrivacy)
                TextButton(onClick = { showDelete = true }) { Text("Delete all local data", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete everything on this device?") },
            text = { Text("This removes sessions, trees, coins, schedules, settings, and pledges. This cannot be undone. Export first if you need a copy.") },
            confirmButton = { TextButton(onClick = { showDelete = false; onDeleteAll() }) { Text("Delete permanently", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun SettingsLink(title: String, subtitle: String, onClick: () -> Unit) {
    GroveCard {
        TextButton(onClick = onClick, modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun SettingsSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    GroveCard {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}
