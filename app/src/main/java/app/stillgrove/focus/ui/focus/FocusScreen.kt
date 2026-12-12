package app.stillgrove.focus.ui.focus

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.data.AppSettings
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.domain.SessionClock
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.domain.treeOrigin
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.StatusChip
import app.stillgrove.focus.ui.components.TreeArtwork
import kotlinx.coroutines.delay

@Composable
fun FocusScreen(
    activeSession: FocusSessionEntity?,
    settings: AppSettings,
    selectedTree: String,
    balance: Int,
    onStart: (Long, String) -> Unit,
    onAbandon: () -> Unit,
    onDeepFocusChange: (Boolean) -> Unit,
    onOpenGrove: () -> Unit,
    onOpenMindful: () -> Unit,
    onAddTag: (String) -> Unit,
) {
    if (activeSession != null) {
        ActiveFocusScreen(
            session = activeSession,
            reducedMotion = settings.reducedMotion,
            onAbandon = onAbandon,
            onOpenMindful = onOpenMindful,
        )
    } else {
        FocusSetupScreen(
            settings = settings,
            selectedTree = selectedTree,
            balance = balance,
            onStart = onStart,
            onDeepFocusChange = onDeepFocusChange,
            onOpenGrove = onOpenGrove,
            onAddTag = onAddTag,
        )
    }
}

@Composable
private fun FocusSetupScreen(
    settings: AppSettings,
    selectedTree: String,
    balance: Int,
    onStart: (Long, String) -> Unit,
    onDeepFocusChange: (Boolean) -> Unit,
    onOpenGrove: () -> Unit,
    onAddTag: (String) -> Unit,
) {
    var duration by remember { mutableIntStateOf(25) }
    var tag by remember { mutableStateOf("Study") }
    var showAddTag by remember { mutableStateOf(false) }
    var newTag by remember { mutableStateOf("") }
    val species = TreeCatalog.get(selectedTree)
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("Still Grove", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
                Text("Make room for what matters.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusChip("$balance coins")
        }
        TreeArtwork(species = species, progress = 0.82f, reducedMotion = settings.reducedMotion, modifier = Modifier.fillMaxWidth().height(210.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(species.name, style = MaterialTheme.typography.titleLarge)
            Text(treeOrigin(species), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            TextButton(onClick = onOpenGrove) { Text("Choose another tree") }
        }
        GroveCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Focus length", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    listOf(15, 25, 45, 60).forEach { minutes ->
                        FilterChip(
                            selected = duration == minutes,
                            onClick = { duration = minutes },
                            label = { Text("$minutes min") },
                        )
                    }
                }
                Text("$duration minutes", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = duration.toFloat(),
                    onValueChange = { duration = (it / 5).toInt() * 5 },
                    valueRange = 5f..180f,
                    modifier = Modifier.semantics { contentDescription = "Custom focus length, $duration minutes" },
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("What are you focusing on?", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                settings.customTags.forEach { item ->
                    FilterChip(selected = tag == item, onClick = { tag = item }, label = { Text(item, maxLines = 1) })
                }
                FilterChip(selected = false, onClick = { showAddTag = true }, label = { Text("+ New tag") })
            }
        }
        GroveCard {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Deep Focus", style = MaterialTheme.typography.titleMedium)
                    Text("Block apps outside your allowlist while this tree grows.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = settings.deepFocus, onCheckedChange = onDeepFocusChange)
            }
        }
        GroveButton(text = "Plant for $duration minutes", onClick = { onStart(duration * 60L, tag) })
    }
    if (showAddTag) {
        AlertDialog(
            onDismissRequest = { showAddTag = false },
            title = { Text("Create a focus tag") },
            text = {
                OutlinedTextField(
                    value = newTag,
                    onValueChange = { newTag = it.take(24) },
                    label = { Text("Tag name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTag.isNotBlank()) {
                        onAddTag(newTag)
                        tag = newTag.trim()
                        newTag = ""
                        showAddTag = false
                    }
                }) { Text("Add tag") }
            },
            dismissButton = { TextButton(onClick = { showAddTag = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ActiveFocusScreen(
    session: FocusSessionEntity,
    reducedMotion: Boolean,
    onAbandon: () -> Unit,
    onOpenMindful: () -> Unit,
) {
    var tick by remember(session.id) { mutableLongStateOf(0) }
    var showGiveUp by remember { mutableStateOf(false) }
    LaunchedEffect(session.id) {
        while (true) {
            delay(250)
            tick++
        }
    }
    val remaining = remember(tick, session) { SessionClock.remainingMillis(session) }
    val progress = SessionClock.progress(session, remaining)
    val species = TreeCatalog.get(session.speciesId)
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Stay with this moment", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
        Text(session.tag, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TreeArtwork(species = species, progress = progress, reducedMotion = reducedMotion, modifier = Modifier.fillMaxWidth().height(280.dp))
        Text(
            SessionClock.formatRemaining(remaining),
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.semantics { contentDescription = "${SessionClock.formatRemaining(remaining)} remaining" },
        )
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text(
            "Your tree keeps growing when the screen is off. Leaving for a blocked app will bring you back here.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GroveOutlinedButton(text = "Open Mindful Space", onClick = onOpenMindful)
        TextButton(onClick = { showGiveUp = true }) { Text("Give up on this tree", color = MaterialTheme.colorScheme.error) }
    }
    if (showGiveUp) {
        AlertDialog(
            onDismissRequest = { showGiveUp = false },
            title = { Text("Let this tree wither?") },
            text = { Text("This session will end without coins. The withered tree stays in your history so your progress remains honest.") },
            confirmButton = { TextButton(onClick = { showGiveUp = false; onAbandon() }) { Text("End and wither", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showGiveUp = false }) { Text("Keep focusing") } },
        )
    }
}
