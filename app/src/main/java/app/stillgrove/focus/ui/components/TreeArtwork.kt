package app.stillgrove.focus.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.stillgrove.focus.domain.TreeSpecies
import kotlin.math.PI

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
    val breeze by if (reducedMotion) {
        rememberInfiniteTransition(label = "Still breeze").animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(species.animation?.swayDuration ?: 5200), RepeatMode.Restart),
            label = "Still breeze value",
        )
    } else {
        rememberInfiniteTransition(label = "Canopy breeze").animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(species.animation?.swayDuration ?: 5200, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "Canopy breeze value",
        )
    }
    val halo by rememberInfiniteTransition(label = "Completion light").animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "Completion light value",
    )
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
            breezePhase = if (reducedMotion) 0f else breeze,
            haloPhase = if (reducedMotion) 0.65f else halo,
            withered = withered,
        )
    }
}
