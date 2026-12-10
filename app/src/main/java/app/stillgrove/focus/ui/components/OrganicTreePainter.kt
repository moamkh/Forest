package app.stillgrove.focus.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import app.stillgrove.focus.domain.LeafForm
import app.stillgrove.focus.domain.MotionStyle
import app.stillgrove.focus.domain.TreeShape
import app.stillgrove.focus.domain.TreeSpecies
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class TreeBranch(
    val start: Offset,
    val control: Offset,
    val end: Offset,
    val order: Float,
    val width: Float,
    val depth: Int,
)

internal data class TreeLeaf(
    val center: Offset,
    val order: Float,
    val width: Float,
    val height: Float,
    val angle: Float,
    val phase: Float,
    val tone: Int,
)

internal fun buildTreeBranches(species: TreeSpecies): List<TreeBranch> {
    val branches = mutableListOf<TreeBranch>()
    var index = 0
    fun grow(start: Offset, angle: Float, length: Float, depth: Int) {
        val crownWidth = species.animation?.crownWidth ?: 1f
        val crownHeight = species.animation?.crownHeight ?: 1f
        val end = start + Offset(cos(angle) * length * 0.82f * crownWidth, sin(angle) * length * crownHeight)
        val order = when (depth) { 0 -> 0.025f; 1 -> 0.2f; 2 -> 0.42f; else -> 0.6f } + index * 0.008f
        val width = when (depth) { 0 -> 0.048f; 1 -> 0.027f; 2 -> 0.015f; else -> 0.008f }
        val bend = if (index % 2 == 0) 0.028f else -0.028f
        val control = (start + end) / 2f + Offset(bend, -0.012f)
        branches += TreeBranch(start, control, end, order.coerceAtMost(0.78f), width, depth)
        index++
        if (depth >= 3) return
        val spread = species.animation?.branchSpread ?: if (species.shape == TreeShape.TALL) 0.36f else 0.5f
        val nextLength = length * when (species.shape) {
            TreeShape.TALL, TreeShape.COLUMNAR -> 0.5f
            TreeShape.FLAT_TOP -> 0.52f
            else -> 0.58f
        }
        if (depth == 0) {
            grow(end, angle - spread, nextLength, 1)
            if (species.shape != TreeShape.PINE) grow(end, angle, nextLength * 0.9f, 1)
            grow(end, angle + spread, nextLength, 1)
        } else {
            grow(end, angle - spread * 0.85f, nextLength, depth + 1)
            grow(end, angle + spread * 0.85f, nextLength, depth + 1)
        }
    }
    val trunkLength = when (species.shape) {
        TreeShape.TALL -> 0.4f
        TreeShape.PINE -> 0.38f
        TreeShape.COLUMNAR -> 0.44f
        TreeShape.FLAT_TOP -> 0.32f
        else -> 0.36f
    }
    grow(Offset(0.5f, 0.855f), (-PI / 2).toFloat(), trunkLength, 0)
    return branches
}

internal fun buildTreeLeaves(species: TreeSpecies, branches: List<TreeBranch>): List<TreeLeaf> {
    val leaves = mutableListOf<TreeLeaf>()
    branches.filter { it.depth >= 2 }.forEachIndexed { index, branch ->
        val positions = when (species.shape) {
            TreeShape.TALL, TreeShape.COLUMNAR -> listOf(Offset(-0.025f, 0.015f), Offset(0.022f, -0.005f))
            TreeShape.PINE, TreeShape.FLAT_TOP -> listOf(Offset.Zero)
            else -> listOf(Offset(-0.028f, 0.018f), Offset(0.026f, 0.012f), Offset(0f, -0.025f))
        }
        positions.forEachIndexed { leafIndex, offset ->
            val elongated = species.shape == TreeShape.TALL || species.shape == TreeShape.COLUMNAR
            val conifer = species.shape == TreeShape.PINE || species.shape == TreeShape.FLAT_TOP
            val leafScale = species.animation?.leafScale ?: 1f
            leaves += TreeLeaf(
                center = branch.end + offset,
                order = (branch.order + 0.075f + leafIndex * 0.018f).coerceAtMost(0.9f),
                width = (if (conifer) 0.065f else if (elongated) 0.025f else 0.042f) * leafScale,
                height = (if (conifer) 0.05f else if (elongated) 0.068f else 0.032f) * leafScale,
                angle = branch.end.x.let { if (it < 0.5f) -32f else 32f } + leafIndex * 18f,
                phase = index * 0.73f + leafIndex * 1.9f,
                tone = (index + leafIndex) % 3,
            )
        }
    }
    return leaves
}

internal fun DrawScope.drawOrganicTree(
    species: TreeSpecies,
    branches: List<TreeBranch>,
    leaves: List<TreeLeaf>,
    progress: Float,
    breezePhase: Float,
    haloPhase: Float,
    withered: Boolean,
) {
    val ground = Offset(size.width / 2, size.height * 0.855f)
    val foliage = if (withered) Color(0xFF8B806B) else species.foliage
    val trunk = if (withered) Color(0xFF756658) else species.animation?.bark ?: Color(0xFF76573E)
    drawOval(
        color = Color(0xFF294A38).copy(alpha = 0.1f),
        topLeft = Offset(size.width * 0.2f, size.height * 0.82f),
        size = Size(size.width * 0.6f, size.height * 0.085f),
    )
    drawOval(
        color = Color(0xFFD9E2D0),
        topLeft = Offset(size.width * 0.25f, size.height * 0.825f),
        size = Size(size.width * 0.5f, size.height * 0.065f),
    )
    if (!withered && progress > 0.76f) {
        val canopy = Offset(size.width / 2, size.height * 0.35f)
        val alpha = (progress - 0.76f) * 0.18f * haloPhase
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(foliage.copy(alpha = alpha), Color.Transparent),
                center = canopy,
                radius = size.minDimension * 0.46f,
            ),
            radius = size.minDimension * 0.46f,
            center = canopy,
        )
    }
    drawRoots(progress, ground, trunk)
    if (!withered && progress < 0.24f) drawSeed(progress, ground)
    val sway = if (withered) 0f else sin(breezePhase) * 0.7f
    withTransform({
        rotate(degrees = sway, pivot = ground)
    }) {
        branches.forEach { branch ->
            val local = if (withered) 1f else ((progress - branch.order) / 0.2f).coerceIn(0f, 1f)
            if (local <= 0f) return@forEach
            val start = point(branch.start)
            val control = point(branch.start.lerp(branch.control, local))
            val end = point(branch.start.lerp(branch.end, local))
            val path = Path().apply {
                moveTo(start.x, start.y)
                cubicTo(control.x, control.y, control.x, control.y, end.x, end.y)
            }
            val strokeWidth = size.minDimension * branch.width * (0.35f + local * 0.65f)
            drawPath(path, trunk, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
            if (branch.depth == 0 && local > 0.2f) {
                val highlight = Path().apply {
                    moveTo(start.x - strokeWidth * 0.18f, start.y)
                    cubicTo(control.x - strokeWidth * 0.18f, control.y, control.x - strokeWidth * 0.18f, control.y, end.x - strokeWidth * 0.18f, end.y)
                }
                drawPath(highlight, Color(0xFFAA8660).copy(alpha = 0.32f), style = Stroke(width = strokeWidth * 0.22f, cap = StrokeCap.Round))
            }
        }
        if (!withered) {
            leaves.forEach { leaf ->
                val local = ((progress - leaf.order) / 0.17f).coerceIn(0f, 1f)
                if (local <= 0f) return@forEach
                val eased = 1f - (1f - local) * (1f - local) * (1f - local)
                val drift = sin(breezePhase + leaf.phase) * 0.006f * progress
                val center = point(leaf.center + Offset(drift, 0f))
                val leafForm = species.animation?.leafForm ?: when (species.shape) {
                    TreeShape.PINE, TreeShape.FLAT_TOP, TreeShape.COLUMNAR -> LeafForm.NEEDLE
                    else -> LeafForm.BROAD
                }
                when (leafForm) {
                    LeafForm.NEEDLE -> drawNeedleFan(center, leaf, eased, foliage)
                    LeafForm.SCALE -> drawScaleSpray(
                        center,
                        leaf,
                        eased,
                        foliage,
                        wavePhase = if (species.animation?.motionStyle == MotionStyle.SPRAY_RIPPLE) breezePhase else 0f,
                    )
                    LeafForm.FEATHER -> drawFeatherLeaf(
                        center,
                        leaf,
                        eased,
                        foliage,
                        openness = if (species.animation?.motionStyle == MotionStyle.FOLDING_LEAFLETS) {
                            0.35f + (sin(breezePhase) + 1f) * 0.325f
                        } else 1f,
                    )
                    LeafForm.PALMATE -> drawPalmateLeaf(center, leaf, eased, foliage)
                    LeafForm.HEART -> drawHeartLeaf(center, leaf, eased, foliage)
                    else -> if (species.shape == TreeShape.WILLOW) {
                        drawWillowTendril(center, leaf, eased, foliage)
                    } else {
                        drawUnfurlingLeaf(center, leaf, eased, foliage)
                    }
                }
                species.animation?.accent?.let { accent ->
                    val bloomStart = if (leafForm == LeafForm.BLOOM || leafForm == LeafForm.HEART) leaf.order - 0.18f else leaf.order
                    val bloomProgress = ((progress - bloomStart) / 0.17f).coerceIn(0f, 1f)
                    if (bloomProgress > 0f) drawFlowerAccent(center, leaf, bloomProgress, accent)
                }
            }
            drawSignatureMotion(species, leaves, progress, breezePhase)
        }
    }
}

private fun DrawScope.drawRoots(progress: Float, ground: Offset, color: Color) {
    val local = (progress / 0.16f).coerceIn(0f, 1f)
    if (local <= 0f) return
    listOf(-0.12f, -0.065f, 0.065f, 0.12f).forEach { offset ->
        drawLine(
            color = color.copy(alpha = 0.45f * local),
            start = ground,
            end = ground + Offset(size.width * offset * local, size.height * 0.025f * local),
            strokeWidth = size.minDimension * 0.006f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawSeed(progress: Float, ground: Offset) {
    val alpha = (1f - progress / 0.24f).coerceIn(0f, 1f)
    val scale = 0.8f + progress * 1.2f
    val width = size.minDimension * 0.025f * scale
    val height = size.minDimension * 0.018f * scale
    drawOval(
        color = Color(0xFF8A6544).copy(alpha = alpha),
        topLeft = Offset(ground.x - width / 2, ground.y - height * 1.2f),
        size = Size(width, height),
    )
    if (progress > 0.07f) {
        drawLine(
            color = Color(0xFFE0C89F).copy(alpha = alpha),
            start = Offset(ground.x, ground.y - height * 1.15f),
            end = Offset(ground.x, ground.y - height * 0.3f),
            strokeWidth = size.minDimension * 0.003f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawUnfurlingLeaf(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    val width = size.minDimension * leaf.width * growth
    val height = size.minDimension * leaf.height * growth
    val leafColor = color.tone(leaf.tone)
    withTransform({ rotate(degrees = leaf.angle, pivot = center) }) {
        val path = Path().apply {
            moveTo(center.x - width / 2, center.y)
            cubicTo(center.x - width * 0.28f, center.y - height, center.x + width * 0.28f, center.y - height * 0.72f, center.x + width / 2, center.y)
            cubicTo(center.x + width * 0.28f, center.y + height * 0.72f, center.x - width * 0.28f, center.y + height, center.x - width / 2, center.y)
            close()
        }
        drawPath(path, leafColor)
        if (growth > 0.55f) {
            drawLine(
                color = Color.White.copy(alpha = 0.2f * growth),
                start = Offset(center.x - width * 0.32f, center.y),
                end = Offset(center.x + width * 0.32f, center.y),
                strokeWidth = size.minDimension * 0.0018f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawPalmateLeaf(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    val width = size.minDimension * leaf.width * growth
    val height = size.minDimension * leaf.height * growth
    repeat(5) { index ->
        withTransform({ rotate(degrees = leaf.angle + index * 72f, pivot = center) }) {
            drawOval(
                color = color.tone((leaf.tone + index) % 3),
                topLeft = Offset(center.x - width * 0.13f, center.y - height * 0.95f),
                size = Size(width * 0.26f, height),
            )
        }
    }
}

private fun DrawScope.drawHeartLeaf(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    val width = size.minDimension * leaf.width * growth
    val height = size.minDimension * leaf.height * growth
    withTransform({ rotate(degrees = leaf.angle, pivot = center) }) {
        val path = Path().apply {
            moveTo(center.x, center.y + height * 0.55f)
            cubicTo(center.x - width, center.y, center.x - width * 0.5f, center.y - height * 0.65f, center.x, center.y - height * 0.2f)
            cubicTo(center.x + width * 0.5f, center.y - height * 0.65f, center.x + width, center.y, center.x, center.y + height * 0.55f)
            close()
        }
        drawPath(path, color.tone(leaf.tone))
        drawLine(
            color = Color.White.copy(alpha = 0.18f),
            start = Offset(center.x, center.y - height * 0.15f),
            end = Offset(center.x, center.y + height * 0.42f),
            strokeWidth = size.minDimension * 0.0018f,
        )
    }
}

private fun DrawScope.drawFeatherLeaf(center: Offset, leaf: TreeLeaf, growth: Float, color: Color, openness: Float = 1f) {
    val width = size.minDimension * leaf.width * growth * openness
    val height = size.minDimension * leaf.height * growth
    drawLine(
        color = color.tone(2),
        start = Offset(center.x, center.y - height * 0.6f),
        end = Offset(center.x, center.y + height * 0.6f),
        strokeWidth = size.minDimension * 0.0025f,
        cap = StrokeCap.Round,
    )
    repeat(4) { index ->
        val y = center.y - height * 0.45f + index * height * 0.3f
        val leafletWidth = width * (0.42f - index * 0.045f)
        val leafletHeight = height * 0.2f
        drawOval(color.tone((leaf.tone + index) % 3), topLeft = Offset(center.x - leafletWidth, y), size = Size(leafletWidth * 0.9f, leafletHeight))
        drawOval(color.tone((leaf.tone + index + 1) % 3), topLeft = Offset(center.x + leafletWidth * 0.1f, y), size = Size(leafletWidth * 0.9f, leafletHeight))
    }
}

private fun DrawScope.drawScaleSpray(center: Offset, leaf: TreeLeaf, growth: Float, color: Color, wavePhase: Float = 0f) {
    val width = size.minDimension * leaf.width * growth
    val height = size.minDimension * leaf.height * growth
    repeat(4) { index ->
        val y = center.y + index * height * 0.2f + sin(wavePhase + index * 0.6f) * height * 0.2f
        val spread = width * (1f - index * 0.13f)
        drawLine(color.tone((leaf.tone + index) % 3), center, Offset(center.x - spread, y), size.minDimension * 0.004f, StrokeCap.Round)
        drawLine(color.tone((leaf.tone + index + 1) % 3), center, Offset(center.x + spread, y), size.minDimension * 0.004f, StrokeCap.Round)
        drawCircle(color.tone(index % 3), size.minDimension * 0.006f, Offset(center.x - spread, y))
        drawCircle(color.tone((index + 1) % 3), size.minDimension * 0.006f, Offset(center.x + spread, y))
    }
}

private fun DrawScope.drawFlowerAccent(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    val radius = size.minDimension * 0.011f * growth
    val orbit = size.minDimension * 0.018f * growth
    repeat(5) { index ->
        val angle = index * (2 * PI / 5) + leaf.phase
        drawCircle(
            color = color.copy(alpha = 0.9f * growth),
            radius = radius,
            center = center + Offset(cos(angle).toFloat() * orbit, sin(angle).toFloat() * orbit),
        )
    }
    drawCircle(Color(0xFFD6B45C).copy(alpha = growth), radius * 0.6f, center)
}

private fun DrawScope.drawNeedleFan(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    repeat(7) { index ->
        val angle = (-155f + index * 22f) * PI / 180f
        val length = size.minDimension * leaf.width * growth * (0.75f + (index % 3) * 0.12f)
        drawLine(
            color = color.tone((leaf.tone + index) % 3),
            start = center,
            end = center + Offset(cos(angle).toFloat() * length, sin(angle).toFloat() * length),
            strokeWidth = size.minDimension * 0.006f * growth,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawWillowTendril(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    val length = size.minDimension * 0.13f * growth
    val path = Path().apply {
        moveTo(center.x, center.y)
        cubicTo(center.x - length * 0.2f, center.y + length * 0.25f, center.x + length * 0.22f, center.y + length * 0.65f, center.x, center.y + length)
    }
    drawPath(path, color.tone(leaf.tone), style = Stroke(width = size.minDimension * 0.009f * growth, cap = StrokeCap.Round))
    repeat(3) { index ->
        val y = center.y + length * (index + 1) / 4
        drawOval(
            color = color.tone((leaf.tone + index) % 3),
            topLeft = Offset(center.x - size.minDimension * 0.008f, y),
            size = Size(size.minDimension * 0.016f, size.minDimension * 0.009f),
        )
    }
}

private fun DrawScope.point(value: Offset): Offset =
    Offset(value.x * size.width, value.y * size.height)

private fun Offset.lerp(other: Offset, fraction: Float): Offset =
    this + (other - this) * fraction

private fun Color.tone(tone: Int): Color = when (tone) {
    1 -> copy(
        red = (red + (1f - red) * 0.13f).coerceIn(0f, 1f),
        green = (green + (1f - green) * 0.13f).coerceIn(0f, 1f),
        blue = (blue + (1f - blue) * 0.13f).coerceIn(0f, 1f),
    )
    2 -> copy(red = red * 0.88f, green = green * 0.88f, blue = blue * 0.88f)
    else -> this
}
