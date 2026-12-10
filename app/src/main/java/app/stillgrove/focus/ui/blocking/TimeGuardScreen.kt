package app.stillgrove.focus.ui.blocking

import android.app.TimePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.stillgrove.focus.data.local.ScheduleEntity
import app.stillgrove.focus.ui.components.EmptyState
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.ScreenHeader

@Composable
fun TimeGuardScreen(
    schedules: List<ScheduleEntity>,
    onSave: (String?, String, Int, Int, Int, Set<String>, Boolean) -> Unit,
    onToggle: (ScheduleEntity) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
) {
    var editing by remember { mutableStateOf<ScheduleEntity?>(null) }
    var creating by remember { mutableStateOf(false) }
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenHeader("Time Guard", "Recurring quiet hours, independent of focus sessions.", onBack) }
        item { GroveButton("Create schedule", onClick = { creating = true }) }
        if (schedules.isEmpty()) {
            item { EmptyState("No scheduled blocks", "Create a school, work, or bedtime schedule. You can pause it at any time.") }
        }
        items(schedules, key = ScheduleEntity::id) { schedule ->
            GroveCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(schedule.label, style = MaterialTheme.typography.titleLarge)
                            Text("${formatMinute(schedule.startMinute)}–${formatMinute(schedule.endMinute)} · ${schedule.blockedPackages.size} apps", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = schedule.enabled, onCheckedChange = { onToggle(schedule) })
                    }
                    Text(formatDays(schedule.daysMask), style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        TextButton(onClick = { editing = schedule }) { Text("Edit") }
                        TextButton(onClick = { onDelete(schedule.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
    }
    if (creating || editing != null) {
        ScheduleEditor(
            existing = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { label, start, end, days, apps ->
                onSave(editing?.id, label, start, end, days, apps, editing?.enabled ?: true)
                creating = false
                editing = null
            },
        )
    }
}

@Composable
private fun ScheduleEditor(existing: ScheduleEntity?, onDismiss: () -> Unit, onSave: (String, Int, Int, Int, Set<String>) -> Unit) {
    val context = LocalContext.current
    val apps by rememberInstalledApps()
    var label by remember { mutableStateOf(existing?.label ?: "Quiet hours") }
    var start by remember { mutableIntStateOf(existing?.startMinute ?: 22 * 60) }
    var end by remember { mutableIntStateOf(existing?.endMinute ?: 7 * 60) }
    var days by remember { mutableIntStateOf(existing?.daysMask ?: 127) }
    var blocked by remember { mutableStateOf(existing?.blockedPackages ?: emptySet()) }
    var search by remember { mutableStateOf("") }
    var confirmDiscard by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = { confirmDiscard = true }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        GroveCard(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ScreenHeader(if (existing == null) "New Time Guard" else "Edit Time Guard")
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Schedule name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GroveOutlinedButton("Starts ${formatMinute(start)}", modifier = Modifier.weight(1f), onClick = {
                        TimePickerDialog(context, { _, hour, minute -> start = hour * 60 + minute }, start / 60, start % 60, true).show()
                    })
                    GroveOutlinedButton("Ends ${formatMinute(end)}", modifier = Modifier.weight(1f), onClick = {
                        TimePickerDialog(context, { _, hour, minute -> end = hour * 60 + minute }, end / 60, end % 60, true).show()
                    })
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    dayNames.forEachIndexed { index, name ->
                        val bit = 1 shl index
                        FilterChip(selected = days and bit != 0, onClick = { days = days xor bit }, label = { Text(name) })
                    }
                }
                OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Find apps to block") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(apps.filter { it.label.contains(search, true) }, key = LauncherApp::packageName) { app ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Checkbox(checked = app.packageName in blocked, onCheckedChange = { blocked = if (app.packageName in blocked) blocked - app.packageName else blocked + app.packageName })
                            Text("${app.label}\n${app.packageName}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = { confirmDiscard = true }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    GroveButton("Save · ${blocked.size} apps", modifier = Modifier.weight(1.5f), onClick = { onSave(label, start, end, days, blocked) })
                }
            }
        }
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Discard changes?") },
            confirmButton = { TextButton(onClick = { confirmDiscard = false; onDismiss() }) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Keep editing") } },
        )
    }
}

private val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private fun formatMinute(value: Int) = "%02d:%02d".format(value / 60, value % 60)
private fun formatDays(mask: Int): String = if (mask == 127) "Every day" else dayNames.filterIndexed { index, _ -> mask and (1 shl index) != 0 }.joinToString()
