package app.stillgrove.focus.ui.blocking

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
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
import app.stillgrove.focus.data.AppSettings
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.ScreenHeader
import app.stillgrove.focus.util.SystemPermissions

@Composable
fun AppListsScreen(
    settings: AppSettings,
    onAllowlistChange: (Set<String>) -> Unit,
    onBlockedChange: (Set<String>) -> Unit,
    onDeepFocusChange: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val apps by rememberInstalledApps()
    val context = LocalContext.current
    var showAllowlist by remember { mutableStateOf(true) }
    var search by remember { mutableStateOf("") }
    val filteredApps = apps.filter { it.label.contains(search, true) || it.packageName.contains(search, true) }
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenHeader("App controls", "Choose what stays available and what distracts you.", onBack) }
        item {
            GroveCard {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Deep Focus", style = MaterialTheme.typography.titleMedium)
                        Text("During a session, block every app not on your allowlist.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.deepFocus, onCheckedChange = onDeepFocusChange)
                }
            }
        }
        item {
            val enabled = SystemPermissions.accessibilityGranted(context)
            GroveCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (enabled) "App blocking is ready" else "Accessibility access is off", style = MaterialTheme.typography.titleMedium)
                    Text("Used only to detect foreground app names. No screen content, messages, or keystrokes are collected.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!enabled) GroveOutlinedButton("Enable app blocking", onClick = { SystemPermissions.openAccessibilitySettings(context) })
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = showAllowlist, onClick = { showAllowlist = true }, label = { Text("Allowlist (${settings.allowlist.size})") })
                FilterChip(selected = !showAllowlist, onClick = { showAllowlist = false }, label = { Text("Blocked apps (${settings.blockedPackages.size})") })
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search installed apps") },
                singleLine = true,
            )
        }
        if (filteredApps.isEmpty()) {
            item { Text(if (apps.isEmpty()) "Loading installed apps…" else "No apps match your search.", modifier = Modifier.padding(24.dp)) }
        }
        items(filteredApps, key = LauncherApp::packageName) { app ->
            val selected = if (showAllowlist) app.packageName in settings.allowlist else app.packageName in settings.blockedPackages
            GroveCard {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(app.label, style = MaterialTheme.typography.titleMedium)
                        Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    Switch(
                        checked = selected,
                        onCheckedChange = {
                            val current = if (showAllowlist) settings.allowlist else settings.blockedPackages
                            val updated = if (selected) current - app.packageName else current + app.packageName
                            if (showAllowlist) onAllowlistChange(updated) else onBlockedChange(updated)
                        },
                    )
                }
            }
        }
        item { TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) { Text("Optional: review Android usage-access settings") } }
    }
}
