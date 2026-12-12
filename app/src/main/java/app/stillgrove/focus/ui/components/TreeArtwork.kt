package app.stillgrove.focus.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import app.stillgrove.focus.domain.TreeSpecies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun TreeArtwork(species: TreeSpecies, progress: Float, modifier: Modifier = Modifier, withered: Boolean = false, reducedMotion: Boolean = false, showGround: Boolean = true) {
    val animatedProgress by animateFloatAsState(progress.coerceIn(.04f, 1f), tween(if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing), label = "Tree growth")
    val identity = remember(species.id) { species.id.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7fffffff } }
    val context = LocalContext.current
    val sprite by produceState<TreeSprite?>(null, species.id, withered) {
        value = if (withered) null else withContext(Dispatchers.IO) { loadTreeSprite(context.applicationContext, species.id) }
    }
    val branches = remember(species.id) { buildTreeBranches(species) }
    val leaves = remember(species.id) { buildTreeLeaves(species, branches) }
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reducedMotion) { while (!reducedMotion) { delay(42); time.floatValue += .041666f } }
    val breeze = if (reducedMotion) 0f else time.floatValue * (2 * PI).toFloat() / (species.animation?.swayDuration ?: (4200 + identity % 2600)) * 1000f
    val halo = if (reducedMotion) .65f else .65f + sin(time.floatValue * (2 * PI).toFloat() / 3.2f) * .35f
    val growthCurve = remember(identity) { .82f + (identity.toDouble() / Int.MAX_VALUE * .36).toFloat() }
    Canvas(modifier.semantics { contentDescription = if (withered) "Withered ${species.name}" else "${species.name}, ${(animatedProgress * 100).toInt()} percent grown" }) {
        val image = sprite
        if (image != null && !withered) {
            val ground = Offset(size.width / 2f, size.height * .855f)
            if (showGround) drawOval(Color(0xFF294A38).copy(alpha = .12f), Offset(size.width * .2f, ground.y - size.height * .025f), Size(size.width * .6f, size.height * .075f))
            val frameWidth = image.image.width / 3
            val frameHeight = image.image.height
            val side = size.minDimension
            val destination = IntSize(side.toInt().coerceAtLeast(1), side.toInt().coerceAtLeast(1))
            fun position(frame: Int) = IntOffset(((size.width - side) / 2f).toInt(), (ground.y - side * image.baselines[frame] / frameHeight).toInt())
            val stage = ((animatedProgress.pow(growthCurve) - .04f) / .86f).coerceIn(0f, 1f) * 2f
            val first = stage.toInt().coerceIn(0, 2)
            val second = (first + 1).coerceAtMost(2)
            val blend = if (first == second) 0f else stage - first
            withTransform({ rotate(if (reducedMotion) 0f else sin(breeze) * .7f, ground) }) {
                drawImage(image.image, srcOffset = IntOffset(first * frameWidth, 0), srcSize = IntSize(frameWidth, frameHeight), dstOffset = position(first), dstSize = destination, alpha = 1f - blend)
                if (blend > 0f) drawImage(image.image, srcOffset = IntOffset(second * frameWidth, 0), srcSize = IntSize(frameWidth, frameHeight), dstOffset = position(second), dstSize = destination, alpha = blend)
            }
        } else {
            drawOrganicTree(species, branches, leaves, if (withered) 1f else animatedProgress.pow(growthCurve), breeze, halo, withered, showGround)
        }
    }
}

private data class TreeSprite(val image: ImageBitmap, val baselines: IntArray)
private val spriteCache = object : LruCache<String, TreeSprite>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: TreeSprite): Int = value.image.width * value.image.height * 4
}

private fun loadTreeSprite(context: Context, id: String): TreeSprite? {
    spriteCache.get(id)?.let { return it }
    val sprite = runCatching {
        context.assets.open("trees/$id.webp").use { stream ->
            val bitmap = requireNotNull(BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = 2 }))
            val frameWidth = bitmap.width / 3
            val baselines = IntArray(3) { frame ->
                var bottom = bitmap.height - 1
                var found = false
                val row = IntArray(frameWidth)
                while (bottom > 0 && !found) {
                    bitmap.getPixels(row, 0, frameWidth, frame * frameWidth, bottom, frameWidth, 1)
                    var x = 0
                    while (x < frameWidth) {
                        if (android.graphics.Color.alpha(row[x]) >= 224) { found = true; break }
                        x += 2
                    }
                    if (!found) bottom--
                }
                bottom
            }
            TreeSprite(bitmap.asImageBitmap(), baselines)
        }
    }.getOrNull()
    if (sprite != null) spriteCache.put(id, sprite)
    return sprite
}
