package app.stillgrove.focus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Moss = Color(0xFF24483B)
val Leaf = Color(0xFF6E9E73)
val Cream = Color(0xFFF7F5EE)
val Terracotta = Color(0xFFC8754F)
val Ink = Color(0xFF17271F)
val Muted = Color(0xFF617066)

private val LightColors = lightColorScheme(
    primary = Moss,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE8D8),
    onPrimaryContainer = Color(0xFF173B2E),
    secondary = Color(0xFF6A7967),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E9DC),
    onSecondaryContainer = Ink,
    tertiary = Terracotta,
    onTertiary = Color.White,
    background = Cream,
    onBackground = Ink,
    surface = Color(0xFFFFFCF6),
    onSurface = Ink,
    surfaceVariant = Color(0xFFEAEDE3),
    onSurfaceVariant = Muted,
    outline = Color(0xFFB5BDB0),
    error = Color(0xFF9B3D32),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C7A2),
    onPrimary = Color(0xFF173323),
    primaryContainer = Color(0xFF315541),
    onPrimaryContainer = Color(0xFFE0EDDA),
    secondary = Color(0xFFB6C2AC),
    secondaryContainer = Color(0xFF39463A),
    tertiary = Color(0xFFE8A281),
    background = Color(0xFF111A15),
    onBackground = Color(0xFFE6E9DF),
    surface = Color(0xFF18231C),
    onSurface = Color(0xFFE6E9DF),
    surfaceVariant = Color(0xFF27342B),
    onSurfaceVariant = Color(0xFFBCC5B8),
    outline = Color(0xFF6F7C70),
)

private val GroveTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 48.sp,
        lineHeight = 52.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
)

@Composable
fun StillGroveTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = GroveTypography,
        content = content,
    )
}
