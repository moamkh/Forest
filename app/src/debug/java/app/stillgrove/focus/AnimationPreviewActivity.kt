package app.stillgrove.focus

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.TreeArtwork
import app.stillgrove.focus.ui.theme.StillGroveTheme
import kotlinx.coroutines.isActive

class AnimationPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StillGroveTheme(darkTheme = intent.getBooleanExtra("dark", false)) {
                Surface(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
                    GrowthStudio(
                        initialProgress = intent.getFloatExtra("progress", 0.04f),
                        initialSpecies = intent.getStringExtra("species") ?: "oak",
                        initiallyReduced = intent.getBooleanExtra("reduced", false),
                    )
                }
            }
        }
    }
}

@Composable
private fun GrowthStudio(initialProgress: Float, initialSpecies: String, initiallyReduced: Boolean) {
    var progress by remember { mutableFloatStateOf(initialProgress.coerceIn(0.04f, 1f)) }
    var speciesId by remember { mutableStateOf(initialSpecies) }
    var reduced by remember { mutableStateOf(initiallyReduced) }
    var playing by remember { mutableStateOf(false) }
    var withered by remember { mutableStateOf(false) }
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        progress = 0.04f
        val started = SystemClock.elapsedRealtime()
        while (isActive && progress < 1f) {
            progress = ((SystemClock.elapsedRealtime() - started) / 12000f).coerceIn(0.04f, 1f)
            kotlinx.coroutines.delay(32)
        }
        playing = false
    }
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Growth studio", style = MaterialTheme.typography.headlineLarge)
        Text("Seed → roots → branches → canopy", color = MaterialTheme.colorScheme.onSurfaceVariant)
        TreeArtwork(
            species = TreeCatalog.get(speciesId),
            progress = progress,
            withered = withered,
            reducedMotion = reduced,
            modifier = Modifier.fillMaxWidth().height(390.dp),
        )
        Text("${(progress * 100).toInt()}% grown", style = MaterialTheme.typography.titleLarge)
        Slider(value = progress, onValueChange = { progress = it; playing = false }, valueRange = 0.04f..1f)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("oak", "pine", "cherry", "willow").forEach { id ->
                FilterChip(selected = speciesId == id, onClick = { speciesId = id }, label = { Text(TreeCatalog.get(id).name.split(' ').last()) })
            }
        }
        GroveButton(if (playing) "Growing…" else "Play 12-second growth", onClick = { playing = true })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Reduced motion", modifier = Modifier.weight(1f))
            Switch(checked = reduced, onCheckedChange = { reduced = it })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Withered state", modifier = Modifier.weight(1f))
            Switch(checked = withered, onCheckedChange = { withered = it })
        }
    }
}
