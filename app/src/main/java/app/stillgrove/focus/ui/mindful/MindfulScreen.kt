package app.stillgrove.focus.ui.mindful

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import app.stillgrove.focus.R
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.ScreenHeader
import kotlinx.coroutines.delay

private data class BreathPattern(val name: String, val phases: List<Pair<String, Int>>)
private val patterns = listOf(
    BreathPattern("Balanced", listOf("Breathe in" to 4, "Hold" to 4, "Breathe out" to 6)),
    BreathPattern("Box", listOf("Breathe in" to 4, "Hold" to 4, "Breathe out" to 4, "Hold" to 4)),
    BreathPattern("Deep calm", listOf("Breathe in" to 4, "Hold" to 7, "Breathe out" to 8)),
)
private val sounds = mapOf("Forest rain" to R.raw.rain, "Woodland" to R.raw.forest, "Quiet café" to R.raw.cafe)

@Composable
fun MindfulScreen(
    selectedSoundscape: String,
    soundEnabled: Boolean,
    reducedMotion: Boolean,
    onSoundscapeChange: (String) -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
    onRecord: (Long, String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var pattern by remember { mutableStateOf(patterns.first()) }
    var minutes by remember { mutableIntStateOf(3) }
    var running by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableLongStateOf(0) }
    var saved by remember { mutableStateOf(false) }
    val player = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(Unit) { onDispose { player.release() } }
    LaunchedEffect(running, selectedSoundscape, soundEnabled) {
        if (running && soundEnabled) {
            val resource = sounds[selectedSoundscape] ?: R.raw.rain
            player.setMediaItem(MediaItem.fromUri("android.resource://${context.packageName}/$resource"))
            player.repeatMode = Player.REPEAT_MODE_ONE
            player.prepare()
            player.play()
        } else {
            player.pause()
        }
    }
    LaunchedEffect(running, minutes, pattern) {
        if (!running) return@LaunchedEffect
        while (elapsedSeconds < minutes * 60L) {
            delay(1000)
            elapsedSeconds++
        }
        if (elapsedSeconds >= minutes * 60L) {
            running = false
            onRecord(minutes * 60L, pattern.name)
            saved = true
        }
    }

    val cycle = pattern.phases.sumOf { it.second }
    val cycleSecond = (elapsedSeconds % cycle).toInt()
    var cursor = 0
    var phase = pattern.phases.first()
    for (candidate in pattern.phases) {
        if (cycleSecond < cursor + candidate.second) { phase = candidate; break }
        cursor += candidate.second
    }
    val phaseProgress = (cycleSecond - cursor).toFloat() / phase.second
    val scale = if (reducedMotion) 0.82f else when (phase.first) {
        "Breathe in" -> 0.58f + phaseProgress * 0.34f
        "Breathe out" -> 0.92f - phaseProgress * 0.34f
        else -> if (cycleSecond < pattern.phases[0].second + pattern.phases.getOrElse(1) { "" to 0 }.second) 0.92f else 0.58f
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader("Mindful Space", "A short pause between the things that matter.", onBack)
        BreathCircle(scale, phase.first, reducedMotion)
        Text("%d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60), style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            patterns.forEach { item -> FilterChip(selected = pattern == item, onClick = { pattern = item; elapsedSeconds = 0; running = false }, label = { Text(item.name) }) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { item -> FilterChip(selected = minutes == item, onClick = { minutes = item; elapsedSeconds = 0; running = false }, label = { Text("$item min") }) }
        }
        GroveButton(if (running) "Pause" else if (elapsedSeconds > 0) "Continue" else "Begin breathing", onClick = { running = !running; saved = false })
        if (elapsedSeconds > 0 && !saved) {
            GroveOutlinedButton("Finish and save", onClick = { onRecord(elapsedSeconds, pattern.name); running = false; elapsedSeconds = 0; saved = true })
        }
        if (saved) Text("Break saved to your achievements.", color = MaterialTheme.colorScheme.primary)
        GroveCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Soundscape", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sounds.keys.forEach { name -> FilterChip(selected = selectedSoundscape == name, onClick = { onSoundscapeChange(name) }, label = { Text(name) }) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Play during this break", modifier = Modifier.weight(1f))
                    Switch(checked = soundEnabled, onCheckedChange = onSoundEnabledChange)
                }
            }
        }
        Text("Follow a pace that feels comfortable. This is a relaxation exercise, not medical guidance.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BreathCircle(scale: Float, phase: String, reducedMotion: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier = Modifier.fillMaxWidth().height(250.dp).semantics { contentDescription = "$phase breathing guide${if (reducedMotion) ", reduced motion" else ""}" }) {
        val center = Offset(size.width / 2, size.height / 2)
        drawCircle(container, radius = size.height * 0.42f, center = center)
        drawCircle(primary.copy(alpha = 0.82f), radius = size.height * 0.4f * scale, center = center)
    }
    Text(phase, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 0.dp))
}
