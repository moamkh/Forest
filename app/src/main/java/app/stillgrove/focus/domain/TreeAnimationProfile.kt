package app.stillgrove.focus.domain

import androidx.compose.ui.graphics.Color

enum class LeafForm { BROAD, PALMATE, NEEDLE, SCALE, FEATHER, HEART, BLOOM, FAN, LOBED }
enum class MotionStyle {
    SPIRAL_LEAVES,
    PETAL_BURST,
    BUD_HEARTBEAT,
    NEEDLE_CANDLES,
    CASCADING_BLOOM,
    FOLDING_LEAFLETS,
    SPRAY_RIPPLE,
    DOVE_FLUTTER,
    CONE_BOUNCE,
}

data class TreeAnimationProfile(
    val leafForm: LeafForm,
    val motionStyle: MotionStyle = MotionStyle.SPIRAL_LEAVES,
    val bark: Color = Color(0xFF76573E),
    val accent: Color? = null,
    val branchSpread: Float = 0.5f,
    val leafScale: Float = 1f,
    val crownWidth: Float = 1f,
    val crownHeight: Float = 1f,
    val swayDuration: Int = 5200,
)
