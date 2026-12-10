package app.stillgrove.focus.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.stillgrove.focus.domain.TreeSpecies
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TreeArtwork(
    species: TreeSpecies,
    progress: Float,
    modifier: Modifier = Modifier,
    withered: Boolean = false,
    reducedMotion: Boolean = false,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.04f, 1f),
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing),
        label = "Tree growth",
    )
    val motionTime = rememberMotionTime(reducedMotion)
    val breeze = if (reducedMotion) {
        0f
    } else {
        motionTime * (2 * PI).toFloat() / (species.animation?.swayDuration ?: 5200) * 1000f
    }
    val halo = if (reducedMotion) {
        0.65f
    } else {
        0.65f + sin(motionTime * (2 * PI).toFloat() / 3.2f) * 0.35f
    }
    val branches = remember(species.id) { buildTreeBranches(species) }
    val leaves = remember(species.id) { buildTreeLeaves(species, branches) }
    Canvas(
        modifier = modifier.semantics {
            contentDescription = if (withered) {
                "Withered ${species.name}"
            } else {
                "${species.name}, ${(animatedProgress * 100).toInt()} percent grown"
            }
        },
    ) {
        drawOrganicTree(
            species = species,
            branches = branches,
            leaves = leaves,
            progress = if (withered) 1f else animatedProgress,
            breezePhase = breeze,
            haloPhase = halo,
            withered = withered,
        )
    }
}

@Composable
private fun rememberMotionTime(reducedMotion: Boolean): Float {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reducedMotion) {
        while (!reducedMotion) {
            delay(42L)
            time.floatValue += 0.041666666f
        }
    }
    return time.floatValue
}
