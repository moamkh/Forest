package app.stillgrove.focus.ui.update

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.stillgrove.focus.ui.UpdateUiState

@Composable
fun UpdateDialog(
    state: UpdateUiState,
    onMaybeLater: () -> Unit,
    onDownloadAndInstall: () -> Unit,
    onOpenInstallSettings: () -> Unit,
) {
    val update = state.available ?: return
    AlertDialog(
        onDismissRequest = onMaybeLater,
        title = { Text("Still Grove ${update.versionName} available") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(update.title, style = MaterialTheme.typography.titleMedium)
                Text(update.releaseNotes, style = MaterialTheme.typography.bodyMedium)
                if (state.downloading) {
                    Text("Downloading update…", style = MaterialTheme.typography.titleSmall)
                    state.progress?.let { progress ->
                        LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
                        Text("$progress%")
                    } ?: LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (state.needsInstallPermission) {
                    Text(
                        "Android requires your permission before Still Grove can install an APK. Allow installation, then return to this screen.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            if (state.needsInstallPermission) {
                TextButton(onClick = onOpenInstallSettings) { Text("Allow installation") }
            } else {
                TextButton(onClick = onDownloadAndInstall, enabled = !state.downloading) {
                    Text(if (state.downloading) "Downloading…" else "Download & install")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onMaybeLater, enabled = !state.downloading) { Text("Maybe later") }
        },
    )
}
