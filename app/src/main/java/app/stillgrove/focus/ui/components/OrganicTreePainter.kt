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
    val uprightBroadleaf = species.shape in setOf(TreeShape.TALL, TreeShape.COLUMNAR) &&
        species.animation?.leafForm !in setOf(LeafForm.NEEDLE, LeafForm.SCALE) && species.id != "redwood"
    if (uprightBroadleaf) return buildUprightBranches(species)
    if (species.shape == TreeShape.VASE) return buildVaseBranches(species)
    val branches = mutableListOf<TreeBranch>()
    val identity = species.id.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7fffffff }
    val naturalVariation = (identity % 21 - 10) * .008f
    var index = 0
    fun grow(start: Offset, angle: Float, length: Float, depth: Int) {
        val crownWidth = species.animation?.crownWidth ?: 1f
        val crownHeight = species.animation?.crownHeight ?: 1f
        val end = start + Offset(cos(angle) * length * 0.82f * crownWidth, sin(angle) * length * crownHeight)
        val order = when (depth) { 0 -> 0.025f; 1 -> 0.2f; 2 -> 0.42f; else -> 0.6f } + index * 0.008f
        val width = when (depth) {
            0 -> when (species.id) {
                "baobab", "botanical_bottle_tree" -> .14f
                "oak", "olive", "botanical_banyan" -> .085f
                "cherry", "maple", "jacaranda" -> .07f
                else -> .055f
            }
            1 -> 0.029f
            2 -> 0.016f
            else -> 0.008f
        }
        val bend = (if (index % 2 == 0) 0.028f else -0.028f) + naturalVariation * .35f
        val control = (start + end) / 2f + Offset(bend, -0.012f)
        branches += TreeBranch(start, control, end, order.coerceAtMost(0.78f), width, depth)
        index++
        if (depth >= 3) return
        val spread = (species.animation?.branchSpread ?: if (species.shape == TreeShape.TALL) 0.36f else 0.5f) + naturalVariation
        val asymmetry = ((identity / 23 + depth * 7 + index * 13) % 17 - 8) * .012f
        val branchBasis = if (depth == 0 && species.shape in setOf(TreeShape.ROUND, TreeShape.BLOSSOM, TreeShape.FLAT_TOP)) .36f else length
        val nextLength = branchBasis * (1f + asymmetry) * when (species.shape) {
            TreeShape.TALL, TreeShape.COLUMNAR -> 0.5f
            TreeShape.FLAT_TOP -> 0.52f
            else -> 0.58f
        }
        if (depth == 0) {
            grow(end, angle - spread * (1f + asymmetry), nextLength, 1)
            if (species.shape != TreeShape.PINE) grow(end, angle + asymmetry, nextLength * (0.84f + asymmetry), 1)
            grow(end, angle + spread * (1f - asymmetry), nextLength * (1f - asymmetry), 1)
        } else {
            grow(end, angle - spread * (0.85f + asymmetry), nextLength, depth + 1)
            grow(end, angle + spread * (0.85f - asymmetry), nextLength * (1f - asymmetry), depth + 1)
        }
    }
    val trunkLength = when {
        species.id in setOf("oak", "maple", "cherry", "olive", "jacaranda", "baobab", "botanical_banyan") -> .27f
        species.shape == TreeShape.TALL -> 0.4f
        species.shape == TreeShape.PINE -> 0.38f
        species.shape == TreeShape.COLUMNAR -> 0.44f
        species.shape == TreeShape.FLAT_TOP -> 0.32f
        else -> 0.30f
    }
    val trunkVariation = .88f + (identity % 25) * .01f
    grow(Offset(0.5f, 0.855f), (-PI / 2).toFloat() + naturalVariation * .5f, trunkLength * trunkVariation, 0)
    return branches
}

private fun buildUprightBranches(species: TreeSpecies): List<TreeBranch> {
    val identity = species.id.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7fffffff }
    val lean = (identity % 17 - 8) * .003f
    val branches = mutableListOf<TreeBranch>()
    val base = Offset(.5f, .855f)
    val tip = Offset(.5f + lean, .22f)
    branches += TreeBranch(base, Offset(.5f - lean, .54f), tip, .025f, .045f, 0)
    repeat(7) { level ->
        val y = .69f - level * .064f
        val width = (.16f - level * .012f) * (species.animation?.crownWidth ?: 1f)
        listOf(-1f, 1f).forEachIndexed { sideIndex, side ->
            val start = Offset(.5f + lean * (1f - y), y)
            val end = start + Offset(side * width, -.075f - (level % 2) * .012f)
            val order = .2f + level * .045f + sideIndex * .01f
            branches += TreeBranch(start, start + Offset(side * width * .45f, -.012f), end, order, .018f, 1)
            val twigEnd = end + Offset(side * .035f, -.055f)
            branches += TreeBranch(end, (end + twigEnd) / 2f, twigEnd, order + .06f, .008f, 2)
        }
    }
    repeat(4) { level ->
        val start = Offset(.5f + lean * .5f, .59f - level * .09f)
        val end = start + Offset(lean * .2f, -.055f)
        branches += TreeBranch(start, (start + end) / 2f, end, .3f + level * .045f, .008f, 2)
    }
    return branches
}

private fun buildVaseBranches(species: TreeSpecies): List<TreeBranch> {
    val branches = mutableListOf<TreeBranch>()
    val base = Offset(.5f, .855f)
    val junction = Offset(.5f, .64f)
    branches += TreeBranch(base, Offset(.49f, .74f), junction, .025f, .055f, 0)
    val crownWidth = species.animation?.crownWidth ?: 1f
    repeat(5) { stem ->
        val side = (stem - 2) / 2f
        val tip = Offset(.5f + side * .25f * crownWidth, .27f + kotlin.math.abs(side) * .1f)
        val order = .2f + stem * .035f
        branches += TreeBranch(junction, Offset(.5f + side * .08f, .45f), tip, order, .022f, 1)
        repeat(2) { twig ->
            val direction = if (twig == 0) -1f else 1f
            val end = tip + Offset(direction * .05f, -.06f + twig * .02f)
            branches += TreeBranch(tip, (tip + end) / 2f, end, order + .10f + twig * .015f, .008f, 2)
        }
    }
    return branches
}

internal fun buildTreeLeaves(species: TreeSpecies, branches: List<TreeBranch>): List<TreeLeaf> {
    val leaves = mutableListOf<TreeLeaf>()
    val identity = species.id.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7fffffff }
    val leafVariation = .88f + (identity % 25) * .01f
    branches.filter { it.depth >= 2 }.forEachIndexed { index, branch ->
        val positions = when (species.shape) {
            TreeShape.TALL, TreeShape.COLUMNAR -> listOf(Offset(-0.025f, 0.015f), Offset(0.022f, -0.005f), Offset(0f, -0.03f), Offset(0.014f, 0.026f))
            TreeShape.PINE, TreeShape.FLAT_TOP -> listOf(Offset.Zero)
            else -> listOf(Offset(-0.038f, 0.018f), Offset(0.035f, 0.012f), Offset(0f, -0.035f), Offset(-0.01f, 0.035f), Offset(0.04f, -0.03f))
        }
        positions.forEachIndexed { leafIndex, offset ->
            val elongated = species.shape == TreeShape.TALL || species.shape == TreeShape.COLUMNAR
            val conifer = species.shape == TreeShape.PINE || species.shape == TreeShape.FLAT_TOP
            val leafScale = (species.animation?.leafScale ?: 1f) * leafVariation
            leaves += TreeLeaf(
                center = branch.end + offset,
                order = (branch.order + 0.15f + leafIndex * 0.012f).coerceAtMost(0.83f),
                width = (if (conifer) 0.065f else if (elongated) 0.025f else 0.062f) * leafScale,
                height = (if (conifer) 0.05f else if (elongated) 0.068f else 0.048f) * leafScale,
                angle = branch.end.x.let { if (it < 0.5f) -32f else 32f } + leafIndex * 18f + (identity % 23 - 11),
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
    showGround: Boolean = true,
) {
    val ground = Offset(size.width / 2, size.height * 0.855f)
    val conifer = species.shape == TreeShape.PINE || species.id == "redwood" ||
        (species.shape == TreeShape.COLUMNAR && species.animation?.leafForm in setOf(LeafForm.NEEDLE, LeafForm.SCALE))
    val foliage = if (withered) Color(0xFF8B806B) else species.foliage
    val trunk = if (withered) Color(0xFF756658) else species.animation?.bark ?: when {
        species.id.contains("birch") -> Color(0xFFD8CBB0)
        species.id == "redwood" -> Color(0xFF8C4B31)
        species.id == "cherry" -> Color(0xFF673C3C)
        else -> Color(0xFF765039)
    }
    drawOval(
        color = Color(0xFF294A38).copy(alpha = 0.1f),
        topLeft = Offset(size.width * 0.2f, size.height * 0.82f),
        size = Size(size.width * 0.6f, size.height * 0.085f),
    )
    if (showGround) drawOval(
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
    if (!withered && species.id in setOf("botanical_banyan", "botanical_mangrove", "baobab", "botanical_bottle_tree")) {
        drawButtressRoots(species, progress, ground, trunk)
    }
    if (!withered && progress < 0.24f) drawSeed(progress, ground)
    val sway = if (withered) 0f else sin(breezePhase) * 0.7f
    if (!withered && species.id == "botanical_papaya") {
        drawPapayaTree(progress, foliage, trunk, breezePhase)
        return
    }
    if (!withered && species.id == "olive") {
        drawOliveTree(progress, foliage, trunk, breezePhase)
        return
    }
    if (!withered && species.id in setOf("cherry", "botanical_wild_cherry")) {
        drawCherryTree(species, progress, foliage, trunk, breezePhase)
        return
    }
    if (!withered && species.id == "botanical_dragon_tree") {
        drawDragonTree(progress, foliage, trunk, breezePhase)
        return
    }
    if (!withered && species.id == "sprout") {
        drawMeadowSprout(progress, foliage, breezePhase)
        return
    }
    if (!withered && species.id in setOf("botanical_coconut_palm", "botanical_date_palm", "botanical_bamboo")) {
        drawTropicalTree(species, progress, foliage, trunk, breezePhase)
        return
    }
    withTransform({
        rotate(degrees = sway, pivot = ground)
    }) {
        branches.forEach { branch ->
            if (!withered && ((branch.depth > 0 && conifer) || (species.id == "willow" && branch.depth > 1))) return@forEach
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
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    listOf(trunk.tone(2), trunk, trunk.tone(1)),
                    start = start - Offset(strokeWidth, 0f),
                    end = start + Offset(strokeWidth, 0f),
                ),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            if (branch.depth == 0 && local > 0.2f) {
                val highlight = Path().apply {
                    moveTo(start.x - strokeWidth * 0.18f, start.y)
                    cubicTo(control.x - strokeWidth * 0.18f, control.y, control.x - strokeWidth * 0.18f, control.y, end.x - strokeWidth * 0.18f, end.y)
                }
                drawPath(highlight, Color(0xFFE0BE8B).copy(alpha = 0.35f), style = Stroke(width = strokeWidth * 0.22f, cap = StrokeCap.Round))
                repeat(5) { mark ->
                    val fraction = (mark + 1) / 7f
                    val center = start + (end - start) * fraction
                    val birch = species.name.contains("Birch")
                    val markColor = if (birch) Color(0xFF705E52) else Color(0xFF473526)
                    val markLength = strokeWidth * (if (birch) .55f else .24f)
                    drawLine(markColor.copy(alpha = .45f), center + Offset(-markLength, 0f), center + Offset(markLength, -strokeWidth * .1f), strokeWidth * .09f, StrokeCap.Round)
                }
            }
        }
        if (!withered) {
            drawCanopyMass(species, branches, progress, foliage)
            if (species.id == "willow") drawWeepingCrown(progress, foliage, breezePhase)
            leaves.forEach { leaf ->
                if (conifer || species.id == "willow") return@forEach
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
                    LeafForm.NEEDLE -> if (!conifer) drawNeedleFan(center, leaf, eased, foliage)
                    LeafForm.SCALE -> if (!conifer) drawScaleSpray(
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
                    LeafForm.FAN -> drawFanLeaf(center, leaf, eased, foliage)
                    LeafForm.LOBED -> drawLobedLeaf(center, leaf, eased, foliage)
                    else -> if (species.shape == TreeShape.WILLOW) {
                        drawWillowTendril(center, leaf, eased, foliage)
                    } else {
                        drawUnfurlingLeaf(center, leaf, eased, foliage)
                    }
                }
                if (!conifer) (species.animation?.accent ?: when (species.id) {
                    "cherry" -> Color(0xFFFFC5D5)
                    "jacaranda" -> Color(0xFFD5A9F2)
                    else -> null
                })?.let { accent ->
                    val bloomStart = if (leafForm == LeafForm.BLOOM || leafForm == LeafForm.HEART) leaf.order - 0.18f else leaf.order
                    val bloomProgress = ((progress - bloomStart) / 0.17f).coerceIn(0f, 1f)
                    if (bloomProgress > 0f) drawFlowerAccent(species, center, leaf, bloomProgress, accent)
                }
            }
            if (species.id == "botanical_cacao" && progress > .65f) {
                val podGrowth = ((progress - .65f) / .2f).coerceIn(0f, 1f)
                repeat(4) { pod ->
                    val x = ground.x + (if (pod % 2 == 0) -1 else 1) * size.minDimension * .025f
                    val y = ground.y - size.minDimension * (.08f + pod * .06f)
                    val width = size.minDimension * .028f * podGrowth
                    val height = size.minDimension * .06f * podGrowth
                    drawOval(if (pod % 2 == 0) Color(0xFFD58D3C) else Color(0xFFC76838), Offset(x - width / 2, y), Size(width, height))
                    drawLine(Color(0xFF8F5730).copy(alpha = .65f), Offset(x, y), Offset(x, y + height), size.minDimension * .002f)
                }
            }
            val fruitColor = when (species.id) {
                "botanical_apple", "botanical_pomegranate", "botanical_arbutus", "botanical_jujube", "botanical_holly", "botanical_rowan", "botanical_yew", "winter_holly" -> Color(0xFFD8503B)
                "botanical_persimmon", "botanical_apricot", "botanical_quince" -> Color(0xFFF49A35)
                "botanical_fig", "botanical_mulberry" -> Color(0xFF874D79)
                "botanical_juniper" -> Color(0xFF607C9B)
                "botanical_guava" -> Color(0xFFD3D866)
                else -> null
            }
            if (fruitColor != null && progress > .72f) {
                val fruitGrowth = ((progress - .72f) / .2f).coerceIn(0f, 1f)
                leaves.filterIndexed { index, _ -> index % 8 == 0 }.forEach { leaf ->
                    val center = point(leaf.center) + Offset(0f, size.minDimension * .035f)
                    val radius = size.minDimension * .018f * fruitGrowth
                    drawCircle(fruitColor, radius, center)
                    drawCircle(Color.White.copy(alpha = .55f), radius * .28f, center + Offset(-radius * .3f, -radius * .3f))
                }
            }
            if (species.id == "oak" && progress > .72f) {
                val acornGrowth = ((progress - .72f) / .2f).coerceIn(0f, 1f)
                leaves.filterIndexed { index, _ -> index % 12 == 0 }.forEach { leaf ->
                    val center = point(leaf.center) + Offset(0f, size.minDimension * .025f)
                    val radius = size.minDimension * .015f * acornGrowth
                    drawOval(Color(0xFFB78343), center - Offset(radius * .7f, 0f), Size(radius * 1.4f, radius * 2f))
                    drawOval(Color(0xFF6D482C), center - Offset(radius * .8f, radius * .4f), Size(radius * 1.6f, radius * .8f))
                }
            }
            if (!conifer && species.id != "willow") {
                drawSignatureMotion(species, leaves, progress, breezePhase)
            }
        }
    }
}








private fun DrawScope.drawPapayaTree(progress: Float, color: Color, bark: Color, breeze: Float) {
    val unit = size.minDimension
    val growth = ((progress - .08f) / .55f).coerceIn(0f, 1f)
    val leafGrowth = ((progress - .38f) / .45f).coerceIn(0f, 1f)
    if (growth <= 0f) return
    val base = Offset(size.width * .5f, size.height * .855f)
    val top = base + Offset(0f, -unit * .5f * growth)
    drawLine(bark, base, top, unit * .043f, StrokeCap.Round)
    repeat(8) { branch ->
        val angle = (-170f + branch * 23f + sin(breeze + branch) * 2f) * PI.toFloat() / 180f
        val tip = top + Offset(cos(angle) * unit * .21f * leafGrowth, sin(angle) * unit * .21f * leafGrowth)
        drawLine(color.tone(2), top, tip, unit * .006f, StrokeCap.Round)
        repeat(5) { lobe ->
            val leafAngle = angle + (lobe - 2) * .22f
            val end = tip + Offset(cos(leafAngle) * unit * .085f * leafGrowth, sin(leafAngle) * unit * .085f * leafGrowth)
            drawLine(color.tone((branch + lobe) % 3), tip, end, unit * .024f * leafGrowth, StrokeCap.Round)
        }
    }
    if (leafGrowth > .45f) repeat(5) { fruit ->
        val x = top.x + (fruit % 2 - .5f) * unit * .055f
        val y = top.y + unit * (.045f + fruit * .025f)
        drawOval(if (fruit % 2 == 0) Color(0xFFE9AC3C) else Color(0xFFB7BC46), Offset(x - unit * .014f, y), Size(unit * .028f * leafGrowth, unit * .055f * leafGrowth))
    }
}

private fun DrawScope.drawOliveTree(progress: Float, color: Color, bark: Color, breeze: Float) {
    val unit = size.minDimension
    val growth = ((progress - .08f) / .42f).coerceIn(0f, 1f)
    val crownGrowth = ((progress - .38f) / .48f).coerceIn(0f, 1f)
    if (growth <= 0f) return
    val base = Offset(size.width * .5f, size.height * .855f)
    val junction = base + Offset(-unit * .03f * growth, -unit * .26f * growth)
    val trunk = Path().apply {
        moveTo(base.x - unit * .025f, base.y)
        cubicTo(base.x - unit * .11f, base.y - unit * .11f * growth, base.x + unit * .07f, base.y - unit * .17f * growth, junction.x, junction.y)
    }
    drawPath(trunk, bark, style = Stroke(width = unit * .09f * growth, cap = StrokeCap.Round))
    drawPath(trunk, Color(0xFFD4C4A0).copy(alpha = .38f), style = Stroke(width = unit * .014f * growth, cap = StrokeCap.Round))
    repeat(7) { branch ->
        val side = if (branch % 2 == 0) -1f else 1f
        val level = branch / 2
        val start = junction + Offset(0f, -unit * level * .018f)
        val end = start + Offset(side * unit * (.12f + level * .035f) * growth, -unit * (.1f + level * .035f) * growth)
        val twig = Path().apply { moveTo(start.x, start.y); quadraticTo(start.x + side * unit * .03f, end.y, end.x, end.y) }
        drawPath(twig, bark.tone(2), style = Stroke(width = unit * .024f * growth, cap = StrokeCap.Round))
        repeat(16) { leaf ->
            val shift = sin(breeze + leaf + branch) * unit * .004f
            val x = end.x + side * unit * ((leaf * 13 + branch * 3) % 9 - 4) * .013f + shift
            val y = end.y + unit * ((leaf * 7 + branch * 5) % 9 - 4) * .012f
            val width = unit * .042f * crownGrowth
            val height = unit * .016f * crownGrowth
            withTransform({ rotate(degrees = (leaf * 37 + branch * 19).toFloat(), pivot = Offset(x, y)) }) {
                drawOval(if (leaf % 3 == 0) Color(0xFFB4C3A4) else color.tone(leaf % 3), Offset(x - width / 2, y - height / 2), Size(width, height))
            }
            if (leaf % 4 == 0 && crownGrowth > .5f) drawCircle(Color(0xFF4D5140), unit * .008f * crownGrowth, Offset(x, y + height))
        }
    }
}

private fun DrawScope.drawCherryTree(species: TreeSpecies, progress: Float, color: Color, bark: Color, breeze: Float) {
    val unit = size.minDimension
    val ground = Offset(size.width * .5f, size.height * .855f)
    val trunkGrowth = ((progress - .08f) / .32f).coerceIn(0f, 1f)
    if (trunkGrowth <= 0f) return
    val junction = ground + Offset(-unit * .035f * trunkGrowth, -unit * .30f * trunkGrowth)
    val trunkPath = Path().apply {
        moveTo(ground.x, ground.y)
        cubicTo(ground.x - unit * .09f, ground.y - unit * .12f * trunkGrowth,
            ground.x + unit * .06f, ground.y - unit * .2f * trunkGrowth, junction.x, junction.y)
    }
    drawPath(trunkPath, bark, style = Stroke(width = unit * .065f * trunkGrowth, cap = StrokeCap.Round))
    val wild = species.id == "botanical_wild_cherry"
    repeat(if (wild) 10 else 8) { branch ->
        val side = if (branch % 2 == 0) -1f else 1f
        val level = branch / 2
        val branchGrowth = ((progress - .24f - level * .055f) / .3f).coerceIn(0f, 1f)
        if (branchGrowth <= 0f) return@repeat
        val start = junction + Offset(unit * .015f * side, -unit * .025f * level * trunkGrowth)
        val end = start + Offset(side * unit * (.10f + (level % 2) * .08f + level * .022f) * branchGrowth, -unit * (.14f + level * .05f) * branchGrowth)
        val branchPath = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(start.x + side * unit * .05f, start.y - unit * .12f * branchGrowth,
                end.x - side * unit * .035f, end.y + unit * .025f, end.x, end.y)
        }
        drawPath(branchPath, bark.tone(if (branch % 3 == 0) 1 else 0), style = Stroke(width = unit * (.022f - level * .003f) * branchGrowth, cap = StrokeCap.Round))
        val bloom = ((progress - .48f - level * .035f) / .27f).coerceIn(0f, 1f)
        if (bloom <= 0f) return@repeat
        repeat(9) { cluster ->
            val sway = sin(breeze + branch * .8f + cluster) * unit * .004f
            val flowerCenter = end + Offset(side * unit * (cluster - 4) * .016f + sway, unit * ((cluster * 7 + branch * 3) % 5 - 2) * .018f)
            val petalRadius = unit * .012f * bloom
            if (wild) {
                drawOval(Color(0xFF6D9A5D).copy(alpha = .8f), flowerCenter - Offset(petalRadius * 2f, petalRadius), Size(petalRadius * 4f, petalRadius * 2f))
            }
            repeat(5) { petal ->
                val angle = petal * (2 * PI / 5)
                drawCircle(if (wild) Color(0xFFFFF3E9) else if ((branch + cluster) % 3 == 0) Color(0xFFFFDAE4) else color, petalRadius,
                    flowerCenter + Offset(cos(angle).toFloat() * petalRadius, sin(angle).toFloat() * petalRadius))
            }
            drawCircle(Color(0xFFFFCE68), petalRadius * .45f, flowerCenter)
        }
    }
}

private fun DrawScope.drawDragonTree(progress: Float, color: Color, bark: Color, breeze: Float) {
    val unit = size.minDimension
    val growth = ((progress - .08f) / .62f).coerceIn(0f, 1f)
    val leafGrowth = ((progress - .42f) / .45f).coerceIn(0f, 1f)
    val ground = Offset(size.width * .5f, size.height * .855f)
    val junction = ground + Offset(0f, -unit * .3f * growth)
    drawLine(bark, ground, junction, unit * .075f, StrokeCap.Round)
    repeat(5) { branch ->
        val side = branch - 2
        val tip = junction + Offset(side * unit * .10f * growth, -unit * (.13f + (2 - kotlin.math.abs(side)) * .055f) * growth)
        val path = Path().apply { moveTo(junction.x, junction.y); quadraticTo(junction.x + side * unit * .06f, junction.y - unit * .05f, tip.x, tip.y) }
        drawPath(path, bark, style = Stroke(width = unit * .035f, cap = StrokeCap.Round))
        repeat(9) { leaf ->
            val angle = (-170f + leaf * 20f + sin(breeze + branch) * 2f) * PI.toFloat() / 180f
            val length = unit * .13f * leafGrowth
            val end = tip + Offset(cos(angle) * length, sin(angle) * length)
            drawLine(color.tone((leaf + branch) % 3), tip, end, unit * .013f * leafGrowth, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawMeadowSprout(progress: Float, color: Color, breeze: Float) {
    val unit = size.minDimension
    val growth = ((progress - .1f) / .7f).coerceIn(0f, 1f)
    val ground = Offset(size.width * .5f, size.height * .855f)
    repeat(3) { index ->
        val side = index - 1
        val tip = ground + Offset(side * unit * .11f * growth + sin(breeze + index) * unit * .006f, -unit * (.30f + (1 - kotlin.math.abs(side)) * .10f) * growth)
        val stem = Path().apply { moveTo(ground.x, ground.y); quadraticTo(ground.x + side * unit * .02f, ground.y - unit * .24f * growth, tip.x, tip.y) }
        drawPath(stem, color.tone(2), style = Stroke(width = unit * .014f, cap = StrokeCap.Round))
        repeat(2) { leaf ->
            val center = ground + (tip - ground) * (.55f + leaf * .35f)
            val direction = if ((index + leaf) % 2 == 0) 1f else -1f
            val blade = Path().apply {
                moveTo(center.x, center.y)
                quadraticTo(center.x + direction * unit * .14f * growth, center.y - unit * .11f * growth, center.x + direction * unit * .16f * growth, center.y - unit * .01f * growth)
                quadraticTo(center.x + direction * unit * .09f * growth, center.y + unit * .055f * growth, center.x, center.y)
            }
            drawPath(blade, color.tone((index + leaf) % 3))
        }
    }
}

private fun DrawScope.drawWeepingCrown(progress: Float, color: Color, breeze: Float) {
    val growth = ((progress - .35f) / .45f).coerceIn(0f, 1f)
    val unit = size.minDimension
    val top = Offset(size.width * .5f, size.height * .29f)
    repeat(9) { cluster ->
        val u = (cluster - 4) / 4f
        val center = top + Offset(u * unit * .19f, u * u * unit * .035f)
        drawCircle(color.tone(cluster % 3), unit * (.045f + (cluster % 3) * .006f) * growth, center)
        drawCircle(color.tone(1).copy(alpha = .35f), unit * .025f * growth, center - Offset(unit * .01f, unit * .015f))
    }
    repeat(19) { index ->
        val u = (index - 9) / 9f
        val jitter = ((index * 17 % 7) - 3) * unit * .003f
        val x = top.x + u * unit * .24f + jitter
        val startY = top.y + u * u * unit * .09f
        val length = unit * (.20f + (1f - kotlin.math.abs(u)) * .18f + (index * 7 % 5) * .012f) * growth
        val endX = x + sin(breeze + index * .5f) * unit * .01f
        val strand = Path().apply { moveTo(x, startY); cubicTo(x + u * unit * .03f, startY + length * .35f, endX - u * unit * .02f, startY + length * .7f, endX, startY + length) }
        drawPath(strand, color.tone(index % 3), style = Stroke(width = unit * .008f, cap = StrokeCap.Round))
        repeat(4) { leaf ->
            val fraction = (leaf + 1) / 5f
            val y = startY + length * fraction
            val dx = if ((leaf + index) % 2 == 0) -1 else 1
            val leafX = x + (endX - x) * fraction + sin(index.toFloat() + fraction * 3f) * unit * .008f
            drawOval(color.tone((leaf + index) % 3), Offset(leafX + dx * unit * .005f - unit * .012f, y), Size(unit * .024f * growth, unit * .012f * growth))
        }
    }
}

private fun DrawScope.drawTropicalTree(species: TreeSpecies, progress: Float, color: Color, bark: Color, breeze: Float) {
    val unit = size.minDimension
    val growth = ((progress - .08f) / .56f).coerceIn(0f, 1f)
    val leafGrowth = ((progress - .42f) / .43f).coerceIn(0f, 1f)
    val bottom = Offset(size.width * .5f, size.height * .855f)
    if (species.id == "botanical_bamboo") {
        repeat(5) { stalk ->
            val x = bottom.x + (stalk - 2) * unit * .048f
            val top = bottom.y - unit * (.38f + (stalk % 3) * .09f) * growth
            drawLine(color.tone(2), Offset(x, bottom.y), Offset(x, top), unit * .025f, StrokeCap.Round)
            repeat(5) { node ->
                val y = bottom.y + (top - bottom.y) * (node + 1) / 6f
                drawLine(color.tone(1), Offset(x - unit * .015f, y), Offset(x + unit * .015f, y), unit * .006f)
                val side = if ((node + stalk) % 2 == 0) 1 else -1
                val leaf = Path().apply {
                    moveTo(x, y)
                    quadraticTo(x + side * unit * .11f * leafGrowth, y - unit * .065f * leafGrowth, x + side * unit * .16f * leafGrowth, y - unit * .015f * leafGrowth)
                    quadraticTo(x + side * unit * .08f * leafGrowth, y + unit * .01f * leafGrowth, x, y)
                }
                drawPath(leaf, color.tone(node % 3))
            }
        }
        return
    }
    val top = bottom + Offset(unit * .045f * growth, -unit * .5f * growth)
    val stem = Path().apply {
        moveTo(bottom.x, bottom.y)
        quadraticTo(bottom.x - unit * .045f, bottom.y - unit * .24f * growth, top.x, top.y)
    }
    drawPath(stem, bark, style = Stroke(width = unit * .052f, cap = StrokeCap.Round))
    repeat(8) { i ->
        val angle = (-170f + i * 22f + sin(breeze + i) * 2f) * PI.toFloat() / 180f
        val length = unit * (.23f + (i % 3) * .018f) * leafGrowth
        val end = top + Offset(cos(angle) * length, sin(angle) * length + unit * .09f * leafGrowth)
        val blade = Path().apply {
            moveTo(top.x, top.y)
            quadraticTo((top.x + end.x) / 2, (top.y + end.y) / 2 - unit * .09f * leafGrowth, end.x, end.y)
            quadraticTo((top.x + end.x) / 2, (top.y + end.y) / 2 + unit * .03f * leafGrowth, top.x, top.y)
            close()
        }
        drawPath(blade, color.tone(i % 3))
    }
    if (leafGrowth > .5f) {
        if (species.id == "botanical_coconut_palm") {
            repeat(3) { i -> drawCircle(Color(0xFF81532D), unit * .025f * leafGrowth, top + Offset((i - 1) * unit * .034f, unit * .025f)) }
        } else {
            repeat(3) { bunch ->
                repeat(5) { fruit ->
                    val center = top + Offset((bunch - 1) * unit * .04f + (fruit % 2) * unit * .012f, unit * (.025f + fruit * .012f))
                    drawOval(Color(0xFFCF8135), center, Size(unit * .013f * leafGrowth, unit * .02f * leafGrowth))
                }
            }
        }
    }
}

/** Layered crown shapes sit behind the finer leaves and follow the same growth stages. */
private fun DrawScope.drawCanopyMass(species: TreeSpecies, branches: List<TreeBranch>, progress: Float, color: Color) {
    val growth = ((progress - 0.38f) / 0.48f).coerceIn(0f, 1f)
    if (growth <= 0f) return
    val unit = size.minDimension
    val conifer = species.shape == TreeShape.PINE || species.id == "redwood" ||
        (species.shape == TreeShape.COLUMNAR && species.animation?.leafForm in setOf(LeafForm.NEEDLE, LeafForm.SCALE))
    if (conifer && species.animation?.leafForm == LeafForm.SCALE) {
        drawScaleConifer(species, progress, color)
        return
    }
    if (conifer && ((species.name.contains("Pine") && species.id !in setOf("pine", "moon_pine")) || species.name.contains("Larch") || species.name == "Tamarack")) {
        drawOpenConifer(species, progress, color)
        return
    }
    if (conifer) {
        val tiers = when {
            species.id == "redwood" || species.name.contains("Cypress") || species.name.contains("Spruce") -> 7
            species.name.contains("Fir") || species.name.contains("Hemlock") -> 6
            else -> 5
        }
        repeat(tiers) { tier ->
            val tierStart = .32f + (tiers - 1 - tier) * .055f
            val tierGrowth = ((progress - tierStart) / .37f).coerceIn(0f, 1f)
            if (tierGrowth <= 0f) return@repeat
            val fraction = tier.toFloat() / (tiers - 1)
            val y = size.height * (0.25f + fraction * 0.43f)
            val crownWidth = (species.animation?.crownWidth ?: when {
                species.id == "redwood" || species.name.contains("Cypress") -> .65f
                species.name.contains("Spruce") || species.name.contains("Fir") -> .82f
                species.name.contains("Hemlock") -> .9f
                else -> 1f
            }).coerceIn(.6f, 1.2f)
            val halfWidth = unit * (0.055f + fraction * 0.23f) * tierGrowth * crownWidth
            val height = unit * (0.14f + fraction * 0.045f) * tierGrowth
            val x = size.width * 0.5f
            val crown = Path().apply {
                moveTo(x, y - height)
                cubicTo(x - halfWidth * .25f, y - height * .38f, x - halfWidth * .6f, y - height * .12f, x - halfWidth, y + height * .28f)
                quadraticTo(x - halfWidth * .50f, y + height * .22f, x - halfWidth * .34f, y + height * .12f)
                quadraticTo(x, y + height * .43f, x + halfWidth * .34f, y + height * .12f)
                quadraticTo(x + halfWidth * .6f, y + height * .26f, x + halfWidth, y + height * .28f)
                cubicTo(x + halfWidth * .6f, y - height * .12f, x + halfWidth * .25f, y - height * .38f, x, y - height)
                close()
            }
            drawPath(crown, Brush.radialGradient(
                colors = listOf(color.tone(1), color, color.tone(2)),
                center = Offset(x - halfWidth * .28f, y - height * .38f),
                radius = maxOf(halfWidth, height) * 1.8f,
            ))
            drawLine(color.tone(1).copy(alpha = .42f), Offset(x - halfWidth * .65f, y + height * .13f), Offset(x - halfWidth * .15f, y - height * .16f), unit * .009f, StrokeCap.Round)
            if (species.id == "moon_pine" && tier > 0) {
                val star = Offset(x + halfWidth * (if (tier % 2 == 0) -.32f else .3f), y - height * .03f)
                drawCircle(Color(0xFFFFE7A8).copy(alpha = .85f), unit * .009f * tierGrowth, star)
                drawLine(Color(0xFFFFF1CA).copy(alpha = .8f), star - Offset(unit * .016f, 0f), star + Offset(unit * .016f, 0f), unit * .002f)
                drawLine(Color(0xFFFFF1CA).copy(alpha = .8f), star - Offset(0f, unit * .016f), star + Offset(0f, unit * .016f), unit * .002f)
            }
            if (species.animation?.accent != null && tier in 1..3) {
                val cone = species.animation.accent
                drawOval(cone.copy(alpha = growth), Offset(x + halfWidth * .28f, y - height * .35f), Size(unit * .018f, unit * .048f))
            }
            if (species.name == "Himalayan Blue Pine") {
                repeat(5) { spray ->
                    val xOffset = (spray - 2) * halfWidth * .32f
                    val from = Offset(x + xOffset, y + height * .08f)
                    val to = from + Offset(xOffset * .15f, unit * .045f * tierGrowth)
                    drawLine(color.tone(1).copy(alpha = .7f), from, to, unit * .005f, StrokeCap.Round)
                }
            }
            repeat(9) { twig ->
                val dx = (twig - 4) * halfWidth * .20f
                val base = Offset(x + dx, y + height * (.03f + (twig % 2) * .08f))
                val length = unit * .025f * tierGrowth
                drawLine(color.tone(if (twig % 2 == 0) 1 else 2).copy(alpha = .65f), base,
                    base + Offset(if (twig < 4) -length else length, -length * .55f), unit * .0035f, StrokeCap.Round)
                drawCircle(color.tone(if (twig % 2 == 0) 1 else 0).copy(alpha = .6f), unit * .006f * tierGrowth, base)
            }
        }
        return
    }
    if (species.shape == TreeShape.WILLOW) return
    val flowering = species.shape == TreeShape.BLOSSOM
    val identity = species.id.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7fffffff }
    val radius = unit * when {
        flowering -> .11f
        species.shape == TreeShape.TALL || species.shape == TreeShape.COLUMNAR -> .07f
        else -> .105f
    } * (species.animation?.leafScale ?: 1f).coerceIn(.75f, 1.25f)
    val individuality = .88f + (identity % 25) * .01f
    val crownWidth = (species.animation?.crownWidth ?: when (species.shape) {
        TreeShape.FLAT_TOP -> 1.2f
        TreeShape.TALL, TreeShape.COLUMNAR -> .78f
        TreeShape.VASE -> 1.1f
        else -> 1f
    }) * individuality
    val crownHeight = (species.animation?.crownHeight ?: when (species.shape) {
        TreeShape.TALL, TreeShape.COLUMNAR -> 1.32f
        TreeShape.FLAT_TOP -> .66f
        TreeShape.VASE -> 1.12f
        else -> .95f
    }) * (1.9f - individuality)
    branches.filter { it.depth == 2 || (it.depth == 1 && species.shape != TreeShape.FLAT_TOP) }.forEachIndexed { index, branch ->
        val clusterGrowth = ((progress - branch.order - .16f) / .20f).coerceIn(0f, 1f)
        if (clusterGrowth <= 0f) return@forEachIndexed
        val center = point(branch.end)
        val offsets = listOf(Offset(-.38f, .08f), Offset(.32f, .04f), Offset(0f, -.3f))
        offsets.forEachIndexed { part, offset ->
            val scale = .82f + ((identity + index * 13 + part * 7) % 15) * .025f
            val rx = radius * crownWidth * scale * clusterGrowth
            val ry = radius * crownHeight * scale * clusterGrowth
            val location = center + Offset(offset.x * radius * crownWidth, offset.y * radius * crownHeight)
            val shadow = color.tone(if ((index + part) % 3 == 0) 2 else 0).copy(alpha = .96f)
            val light = color.tone(1)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(light.copy(alpha = .98f), color.copy(alpha = .98f), shadow),
                    center = location - Offset(rx * .32f, ry * .42f),
                    radius = maxOf(rx, ry) * 1.8f,
                ),
                topLeft = location - Offset(rx, ry),
                size = Size(rx * 2f, ry * 2f),
            )
            repeat(3) { fleck ->
                val dx = (((identity + index * 17 + part * 7 + fleck * 13) % 17) / 16f - .5f) * rx
                val dy = (((identity + index * 11 + part * 23 + fleck * 19) % 17) / 16f - .5f) * ry
                drawOval(light.copy(alpha = .32f), location + Offset(dx, dy), Size(rx * .2f, ry * .13f))
            }
        }
    }
}

private fun DrawScope.drawOpenConifer(species: TreeSpecies, progress: Float, color: Color) {
    val unit = size.minDimension
    val growth = ((progress - .1f) / .55f).coerceIn(0f, 1f)
    if (growth <= 0f) return
    val base = Offset(size.width * .5f, size.height * .855f)
    val tip = base + Offset(0f, -unit * .64f * growth)
    val bark = species.animation?.bark ?: Color(0xFF79553A)
    drawLine(bark, base, tip, unit * .035f, StrokeCap.Round)
    val larch = species.name.contains("Larch") || species.name == "Tamarack"
    val drooping = species.name == "Himalayan Blue Pine"
    val identity = species.id.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7fffffff }
    val crownWidth = (species.animation?.crownWidth ?: 1f) * (.9f + (identity % 17) * .012f)
    repeat(if (larch) 6 else 5 + identity % 2) { tier ->
        val local = ((progress - .27f - tier * .06f) / .32f).coerceIn(0f, 1f)
        if (local <= 0f) return@repeat
        val fraction = tier / 6f
        val y = base.y - unit * (.16f + fraction * .48f) * growth
        val spread = unit * (.21f - fraction * .12f) * local * crownWidth
        listOf(-1f, 1f).forEach { side ->
            val start = Offset(base.x, y)
            val asymmetry = 1f + side * ((identity / 19 + tier * 7) % 9 - 4) * .025f
            val end = start + Offset(side * spread * asymmetry, -unit * .035f * local + if (drooping) unit * .035f else 0f)
            drawLine(bark.tone(2), start, end, unit * .009f, StrokeCap.Round)
            repeat(4) { tuft ->
                val position = start + (end - start) * ((tuft + 1) / 4f)
                val radius = unit * (if (larch) .025f else .04f) * local
                drawOval(color.tone((tier + tuft) % 3), position - Offset(radius, radius * .55f), Size(radius * 2f, radius * 1.1f))
                repeat(5) { needle ->
                    val angle = (-155f + needle * 34f) * PI.toFloat() / 180f
                    val length = radius * (if (drooping) 1.35f else 1f)
                    drawLine(color.tone((needle + tier) % 3), position, position + Offset(cos(angle) * length, sin(angle) * length + if (drooping) length * .35f else 0f), unit * .0035f, StrokeCap.Round)
                }
            }
        }
    }
}

private fun DrawScope.drawScaleConifer(species: TreeSpecies, progress: Float, color: Color) {
    val unit = size.minDimension
    val growth = ((progress - .1f) / .65f).coerceIn(0f, 1f)
    if (growth <= 0f) return
    val base = Offset(size.width * .5f, size.height * .855f)
    val tip = base + Offset(0f, -unit * .64f * growth)
    drawLine(species.animation?.bark ?: Color(0xFF765039), base, tip, unit * .035f, StrokeCap.Round)
    val hinoki = species.name.contains("Hinoki")
    repeat(8) { level ->
        val local = ((progress - .27f - level * .05f) / .32f).coerceIn(0f, 1f)
        if (local <= 0f) return@repeat
        val fraction = level / 8f
        val center = base + Offset(0f, -unit * (.17f + fraction * .47f) * growth)
        val width = unit * (.16f - fraction * .10f) * local * (species.animation?.crownWidth ?: 1f)
        repeat(5) { spray ->
            val side = (spray - 2) / 2f
            val x = center.x + side * width * .62f
            val y = center.y + (spray % 2) * unit * .012f
            val rx = width * (if (hinoki) .43f else .36f)
            val ry = unit * (if (hinoki) .026f else .04f) * local
            drawOval(color.tone((level + spray) % 3), Offset(x - rx, y - ry), Size(rx * 2f, ry * 2f))
            drawLine(color.tone(1).copy(alpha = .45f), Offset(x - rx * .6f, y), Offset(x + rx * .5f, y - ry * .2f), unit * .0025f, StrokeCap.Round)
        }
        if (hinoki && level % 2 == 0) drawCircle(Color(0xFFB98856), unit * .008f * local, center + Offset(width * .3f, 0f))
    }
}

private fun DrawScope.drawButtressRoots(species: TreeSpecies, progress: Float, ground: Offset, color: Color) {
    val growth = ((progress - .15f) / .42f).coerceIn(0f, 1f)
    val unit = size.minDimension
    val mangrove = species.id == "botanical_mangrove"
    val height = unit * (if (mangrove) .24f else .12f) * growth
    listOf(-1f, -.55f, .55f, 1f).forEachIndexed { index, side ->
        val root = Path().apply {
            moveTo(ground.x, ground.y - height)
            cubicTo(ground.x + side * unit * .025f, ground.y - height * .35f,
                ground.x + side * unit * .1f, ground.y - unit * .015f,
                ground.x + side * unit * (if (mangrove) .18f else .13f), ground.y + unit * .015f)
        }
        drawPath(root, color.tone(if (index % 2 == 0) 0 else 2), style = Stroke(width = unit * (if (mangrove) .012f else .025f) * growth, cap = StrokeCap.Round))
    }
    if (species.id == "botanical_banyan" && progress > .5f) {
        repeat(5) { index ->
            val x = ground.x + (index - 2) * unit * .085f
            val length = unit * (.16f + (index % 3) * .035f) * growth
            drawLine(color.copy(alpha = .7f), Offset(x, ground.y - unit * .38f), Offset(x + unit * .012f, ground.y - unit * .38f + length), unit * .008f, StrokeCap.Round)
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
    withTransform({ rotate(degrees = leaf.angle, pivot = center) }) {
        val shape = Path().apply {
            moveTo(center.x, center.y + height * .62f)
            lineTo(center.x - width * .18f, center.y + height * .28f)
            lineTo(center.x - width * .48f, center.y + height * .22f)
            lineTo(center.x - width * .31f, center.y - height * .02f)
            lineTo(center.x - width * .58f, center.y - height * .32f)
            lineTo(center.x - width * .22f, center.y - height * .23f)
            lineTo(center.x, center.y - height * .68f)
            lineTo(center.x + width * .22f, center.y - height * .23f)
            lineTo(center.x + width * .58f, center.y - height * .32f)
            lineTo(center.x + width * .31f, center.y - height * .02f)
            lineTo(center.x + width * .48f, center.y + height * .22f)
            lineTo(center.x + width * .18f, center.y + height * .28f)
            close()
        }
        drawPath(shape, color.tone(leaf.tone))
        drawLine(Color(0xFFFFE9B1).copy(alpha = .35f), Offset(center.x, center.y + height * .45f), Offset(center.x, center.y - height * .45f), size.minDimension * .0018f, StrokeCap.Round)
    }
}

private fun DrawScope.drawLobedLeaf(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    val width = size.minDimension * leaf.width * growth
    val height = size.minDimension * leaf.height * growth
    withTransform({ rotate(degrees = leaf.angle, pivot = center) }) {
        val shape = Path().apply {
            moveTo(center.x, center.y + height * .64f)
            cubicTo(center.x - width * .32f, center.y + height * .5f, center.x - width * .48f, center.y + height * .36f, center.x - width * .3f, center.y + height * .24f)
            cubicTo(center.x - width * .55f, center.y + height * .12f, center.x - width * .5f, center.y - height * .06f, center.x - width * .32f, center.y - height * .08f)
            cubicTo(center.x - width * .52f, center.y - height * .35f, center.x - width * .3f, center.y - height * .48f, center.x - width * .14f, center.y - height * .42f)
            quadraticTo(center.x, center.y - height * .78f, center.x + width * .14f, center.y - height * .42f)
            cubicTo(center.x + width * .3f, center.y - height * .48f, center.x + width * .52f, center.y - height * .35f, center.x + width * .32f, center.y - height * .08f)
            cubicTo(center.x + width * .5f, center.y - height * .06f, center.x + width * .55f, center.y + height * .12f, center.x + width * .3f, center.y + height * .24f)
            cubicTo(center.x + width * .48f, center.y + height * .36f, center.x + width * .32f, center.y + height * .5f, center.x, center.y + height * .64f)
            close()
        }
        drawPath(shape, color.tone(leaf.tone))
        drawLine(Color.White.copy(alpha = .24f), Offset(center.x, center.y + height * .5f), Offset(center.x, center.y - height * .48f), size.minDimension * .0018f, StrokeCap.Round)
    }
}

private fun DrawScope.drawFanLeaf(center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    val width = size.minDimension * leaf.width * growth
    val height = size.minDimension * leaf.height * growth
    withTransform({ rotate(degrees = leaf.angle, pivot = center) }) {
        val fan = Path().apply {
            moveTo(center.x, center.y + height * .55f)
            cubicTo(center.x - width * .16f, center.y + height * .1f, center.x - width * .7f, center.y - height * .18f, center.x - width * .54f, center.y - height * .55f)
            quadraticTo(center.x - width * .22f, center.y - height * .7f, center.x, center.y - height * .48f)
            quadraticTo(center.x + width * .22f, center.y - height * .7f, center.x + width * .54f, center.y - height * .55f)
            cubicTo(center.x + width * .7f, center.y - height * .18f, center.x + width * .16f, center.y + height * .1f, center.x, center.y + height * .55f)
            close()
        }
        drawPath(fan, color.tone(leaf.tone))
        drawLine(Color(0xFFFFE997).copy(alpha = .65f), Offset(center.x, center.y + height * .45f), Offset(center.x, center.y - height * .4f), size.minDimension * .002f)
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

private fun DrawScope.drawFlowerAccent(species: TreeSpecies, center: Offset, leaf: TreeLeaf, growth: Float, color: Color) {
    if (species.id in setOf("curated_southern_magnolia", "curated_sweetbay_magnolia") && leaf.tone != 0) return
    if (species.id == "curated_dove_tree") {
        val width = size.minDimension * .018f * growth
        val height = size.minDimension * .05f * growth
        repeat(2) { bract ->
            val side = if (bract == 0) -1 else 1
            val shape = Path().apply {
                moveTo(center.x, center.y)
                quadraticTo(center.x + side * width, center.y + height * .15f, center.x + side * width * .7f, center.y + height)
                quadraticTo(center.x - side * width * .3f, center.y + height * .5f, center.x, center.y)
            }
            drawPath(shape, color.copy(alpha = .92f))
        }
        return
    }
    if (species.id in setOf("curated_smoke_tree", "curated_golden_rain_tree")) {
        val length = size.minDimension * .045f * growth
        val isSmoke = species.id == "curated_smoke_tree"
        repeat(7) { flower ->
            val angle = (-155f + flower * 22f) * PI.toFloat() / 180f
            val tip = center + Offset(cos(angle) * length, sin(angle) * length)
            drawLine(color.copy(alpha = if (isSmoke) .45f else .7f), center, tip, size.minDimension * .002f, StrokeCap.Round)
            drawCircle(color.copy(alpha = .8f), size.minDimension * (if (isSmoke) .004f else .006f) * growth, tip)
        }
        return
    }
    if (species.id == "curated_fringe_tree") {
        val length = size.minDimension * .035f * growth
        repeat(5) { petal ->
            val side = (petal - 2) * size.minDimension * .006f
            drawLine(color.copy(alpha = .9f), center, center + Offset(side, length), size.minDimension * .003f, StrokeCap.Round)
        }
        return
    }
    if (species.id.contains("dogwood")) {
        val radius = size.minDimension * .018f * growth
        repeat(4) { petal ->
            withTransform({ rotate(degrees = petal * 90f, pivot = center) }) {
                val bract = Path().apply {
                    moveTo(center.x, center.y)
                    quadraticTo(center.x - radius * .55f, center.y - radius * .55f, center.x, center.y - radius * 1.5f)
                    quadraticTo(center.x + radius * .55f, center.y - radius * .55f, center.x, center.y)
                }
                drawPath(bract, color)
            }
        }
        drawCircle(Color(0xFFD8B757), radius * .25f, center)
        return
    }
    if (species.id.contains("magnolia") || species.id == "botanical_tulip_tree") {
        val radius = size.minDimension * .017f * growth
        repeat(3) { petal ->
            withTransform({ rotate(degrees = (petal - 1) * 28f, pivot = center) }) {
                drawOval(color.copy(alpha = .92f), center - Offset(radius * .48f, radius * 1.2f), Size(radius * .96f, radius * 1.65f))
            }
        }
        drawCircle(if (species.id == "botanical_tulip_tree") Color(0xFFD47631) else Color(0xFFE7B85A), radius * .35f, center)
        return
    }
    if (species.id in setOf("botanical_mimosa", "curated_persian_silk_tree", "botanical_acacia", "botanical_wattle")) {
        val length = size.minDimension * .036f * growth
        repeat(12) { index ->
            val angle = (PI + index * PI / 11).toFloat()
            val tip = center + Offset(cos(angle) * length, sin(angle) * length)
            drawLine(color.copy(alpha = .8f), center, tip, size.minDimension * .003f, StrokeCap.Round)
            drawCircle(if (species.id in setOf("botanical_acacia", "botanical_wattle")) Color(0xFFFFEAA4) else Color(0xFFFFD6DE), size.minDimension * .003f * growth, tip)
        }
        return
    }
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
        red = (red + (1f - red) * 0.21f).coerceIn(0f, 1f),
        green = (green + (1f - green) * 0.21f).coerceIn(0f, 1f),
        blue = (blue + (1f - blue) * 0.21f).coerceIn(0f, 1f),
    )
    2 -> copy(red = red * 0.76f, green = green * 0.76f, blue = blue * 0.76f)
    else -> this
}
