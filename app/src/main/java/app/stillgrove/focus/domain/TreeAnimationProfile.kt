package app.stillgrove.focus.domain

import androidx.compose.ui.graphics.Color

enum class LeafForm { BROAD, PALMATE, NEEDLE, SCALE, FEATHER, HEART, BLOOM }

data class TreeAnimationProfile(
    val leafForm: LeafForm,
    val bark: Color = Color(0xFF76573E),
    val accent: Color? = null,
    val branchSpread: Float = 0.5f,
    val leafScale: Float = 1f,
    val crownWidth: Float = 1f,
    val crownHeight: Float = 1f,
    val swayDuration: Int = 5200,
)
