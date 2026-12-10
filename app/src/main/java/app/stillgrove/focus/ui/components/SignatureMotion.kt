package app.stillgrove.focus.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import app.stillgrove.focus.domain.MotionStyle
import app.stillgrove.focus.domain.TreeShape
import app.stillgrove.focus.domain.TreeSpecies
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawSignatureMotion(
    species: TreeSpecies,
    leaves: List<TreeLeaf>,
    progress: Float,
    breezePhase: Float,
) {
    if (progress < 0.34f || leaves.isEmpty()) return
    val style = species.animation?.motionStyle ?: when (species.shape) {
        TreeShape.PINE, TreeShape.FLAT_TOP, TreeShape.COLUMNAR -> MotionStyle.NEEDLE_CANDLES
        TreeShape.BLOSSOM -> MotionStyle.PETAL_BURST
        TreeShape.WILLOW -> MotionStyle.CASCADING_BLOOM
        else -> MotionStyle.SPIRAL_LEAVES
    }
    val color = species.animation?.accent ?: species.foliage
    when (style) {
        MotionStyle.SPIRAL_LEAVES -> drawSpiralLeaves(species, leaves, progress, breezePhase)
        MotionStyle.PETAL_BURST -> drawPetalBurst(leaves, progress, breezePhase, color)
        MotionStyle.BUD_HEARTBEAT -> drawBudHeartbeat(leaves, progress, breezePhase, color)
        MotionStyle.NEEDLE_CANDLES -> drawNeedleCandles(leaves, progress, breezePhase, color)
        MotionStyle.CASCADING_BLOOM -> drawCascadingBloom(leaves, progress, breezePhase, color)
        MotionStyle.SPRAY_RIPPLE -> drawSprayRipple(leaves, progress, breezePhase, color)
        MotionStyle.DOVE_FLUTTER -> drawDoveFlutter(leaves, progress, breezePhase, color)
        MotionStyle.CONE_BOUNCE -> drawConeBounce(leaves, progress, color)
        MotionStyle.FOLDING_LEAFLETS -> Unit
    }
}

private fun DrawScope.drawSpiralLeaves(species: TreeSpecies, leaves: List<TreeLeaf>, progress: Float, breezePhase: Float) {
    val event = ((progress - 0.36f) / 0.56f).coerceIn(0f, 1f)
    val eased = 1f - (1f - event) * (1f - event)
    leaves.take(10).forEachIndexed { index, leaf ->
        val angle = eased * (2 * PI).toFloat() * 1.4f + index * 0.7f + breezePhase * 0.2f
        val radius = (1f - eased) * size.minDimension * 0.2f
        val target = point(leaf.center)
        val center = target + Offset(cos(angle) * radius, sin(angle) * radius * 0.65f)
        val leafSize = size.minDimension * 0.025f * eased
        withTransform({ rotate(degrees = angle * 57.3f, pivot = center) }) {
            drawOval(
                color = species.foliage.copy(alpha = 0.45f + eased * 0.55f),
                topLeft = Offset(center.x - leafSize / 2, center.y - leafSize * 0.35f),
                size = Size(leafSize, leafSize * 0.7f),
            )
        }
    }
}

private fun DrawScope.drawPetalBurst(leaves: List<TreeLeaf>, progress: Float, breezePhase: Float, color: Color) {
    val event = ((progress - 0.38f) / 0.48f).coerceIn(0f, 1f)
    val eased = 1f - (1f - event) * (1f - event) * (1f - event)
    leaves.take(8).forEachIndexed { index, leaf ->
        val angle = (index * (2 * PI / 8) + event * 0.9f).toFloat()
        val distance = size.minDimension * 0.055f * eased
        val center = point(leaf.center) + Offset(cos(angle).toFloat() * distance, sin(angle).toFloat() * distance)
        drawPetal(center, size.minDimension * 0.025f * eased, color.copy(alpha = 0.9f), angle * 57.3f)
    }
    if (progress > 0.76f) {
        leaves.take(5).forEachIndexed { index, leaf ->
            val cycle = (breezePhase / (2 * PI).toFloat() + index * 0.19f) % 1f
            val center = point(leaf.center) + Offset(cycle * size.width * 0.08f, cycle * size.height * 0.16f)
            drawPetal(center, size.minDimension * 0.016f, color.copy(alpha = 1f - cycle), cycle * 160f)
        }
    }
}

private fun DrawScope.drawBudHeartbeat(leaves: List<TreeLeaf>, progress: Float, breezePhase: Float, color: Color) {
    val event = ((progress - 0.3f) / 0.35f).coerceIn(0f, 1f)
    val pulse = 1f + sin(breezePhase * 2f) * 0.16f
    leaves.take(9).forEachIndexed { index, leaf ->
        val center = point(leaf.center)
        val radius = size.minDimension * 0.018f * event * pulse
        drawCircle(color.copy(alpha = 0.82f), radius, center)
        drawCircle(color.copy(alpha = 0.3f), radius * 1.65f, center, style = Stroke(width = size.minDimension * 0.003f))
    }
}

private fun DrawScope.drawNeedleCandles(leaves: List<TreeLeaf>, progress: Float, breezePhase: Float, color: Color) {
    val event = ((progress - 0.4f) / 0.42f).coerceIn(0f, 1f)
    leaves.take(10).forEachIndexed { index, leaf ->
        val center = point(leaf.center)
        val height = size.minDimension * 0.065f * event * (0.85f + (index % 3) * 0.1f)
        val width = size.minDimension * 0.012f
        val alpha = 0.72f + sin(breezePhase + index) * 0.18f
        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(center.x - width / 2, center.y - height),
            size = Size(width, height),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(width / 2),
        )
        drawCircle(Color(0xFFF0E6C9).copy(alpha = alpha), width * 0.55f, Offset(center.x, center.y - height))
    }
}

private fun DrawScope.drawCascadingBloom(leaves: List<TreeLeaf>, progress: Float, breezePhase: Float, color: Color) {
    val event = ((progress - 0.38f) / 0.48f).coerceIn(0f, 1f)
    leaves.take(8).forEachIndexed { index, leaf ->
        val start = point(leaf.center)
        val sway = sin(breezePhase + index * 0.7f) * size.width * 0.012f
        val length = size.minDimension * 0.14f * event * (0.85f + (index % 3) * 0.12f)
        drawLine(color.copy(alpha = 0.45f), start, start + Offset(sway, length), size.minDimension * 0.003f, StrokeCap.Round)
        repeat(6) { flower ->
            val center = start + Offset(sway * flower / 6f, length * flower / 6f)
            drawCircle(color.copy(alpha = 0.85f), size.minDimension * 0.013f * event, center)
        }
    }
}

private fun DrawScope.drawSprayRipple(leaves: List<TreeLeaf>, progress: Float, breezePhase: Float, color: Color) {
    val event = ((progress - 0.42f) / 0.4f).coerceIn(0f, 1f)
    leaves.take(12).forEachIndexed { index, leaf ->
        val center = point(leaf.center) + Offset(0f, sin(breezePhase * 1.5f + index * 0.55f) * size.height * 0.012f)
        val radius = size.minDimension * 0.012f * event
        drawCircle(color.copy(alpha = 0.65f + sin(breezePhase + index) * 0.2f), radius, center)
    }
}

private fun DrawScope.drawDoveFlutter(leaves: List<TreeLeaf>, progress: Float, breezePhase: Float, color: Color) {
    val event = ((progress - 0.42f) / 0.42f).coerceIn(0f, 1f)
    val flap = sin(breezePhase * 2f) * 0.35f
    leaves.take(4).forEachIndexed { index, leaf ->
        val origin = point(leaf.center)
        val center = origin + Offset((index - 1.5f) * size.width * 0.055f * event, -size.height * 0.04f * event)
        val wing = size.minDimension * 0.055f * event
        val left = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(center.x - wing * 0.35f, center.y - wing * (0.3f + flap), center.x - wing, center.y - wing * 0.4f, center.x - wing * 0.75f, center.y + wing * 0.15f)
            cubicTo(center.x - wing * 0.4f, center.y + wing * 0.2f, center.x - wing * 0.15f, center.y + wing * 0.1f, center.x, center.y)
        }
        val right = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(center.x + wing * 0.35f, center.y - wing * (0.3f - flap), center.x + wing, center.y - wing * 0.4f, center.x + wing * 0.75f, center.y + wing * 0.15f)
            cubicTo(center.x + wing * 0.4f, center.y + wing * 0.2f, center.x + wing * 0.15f, center.y + wing * 0.1f, center.x, center.y)
        }
        drawPath(left, color.copy(alpha = 0.9f))
        drawPath(right, color.copy(alpha = 0.9f))
    }
}

private fun DrawScope.drawConeBounce(leaves: List<TreeLeaf>, progress: Float, color: Color) {
    val event = ((progress - 0.44f) / 0.46f).coerceIn(0f, 1f)
    leaves.take(5).forEachIndexed { index, leaf ->
        val start = point(leaf.center)
        val groundY = size.height * 0.84f
        val fall = (event * 1.25f).coerceIn(0f, 1f)
        val bounce = if (event > 0.8f) sin((event - 0.8f) / 0.2f * PI).toFloat() * size.height * 0.035f else 0f
        val center = Offset(start.x, start.y + (groundY - start.y) * fall - bounce)
        val width = size.minDimension * 0.025f
        val squash = if (event > 0.8f) 1.25f else 1f
        drawOval(
            color = color.copy(alpha = 0.9f),
            topLeft = Offset(center.x - width * squash / 2, center.y - width * 0.65f / squash),
            size = Size(width * squash, width * 1.3f / squash),
        )
    }
}

private fun DrawScope.drawPetal(center: Offset, radius: Float, color: Color, rotation: Float) {
    withTransform({ rotate(degrees = rotation, pivot = center) }) {
        val path = Path().apply {
            moveTo(center.x, center.y + radius * 0.5f)
            cubicTo(center.x - radius, center.y, center.x - radius * 0.6f, center.y - radius, center.x, center.y - radius * 0.7f)
            cubicTo(center.x + radius * 0.6f, center.y - radius, center.x + radius, center.y, center.x, center.y + radius * 0.5f)
        }
        drawPath(path, color)
    }
}

private fun DrawScope.point(value: Offset): Offset = Offset(value.x * size.width, value.y * size.height)
