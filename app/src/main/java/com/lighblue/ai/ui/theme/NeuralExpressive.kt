package com.lighblue.ai.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Neural Expressive design tokens.
 *
 * This is the LighBlue interpretation of Google's expressive design language:
 * no hard right-angle corners, soft organic radii, electric neural accents and
 * physics-driven motion. It is intentionally shared by the whole app so new
 * components do not hand-roll their own palette or spring curves.
 */
object NeuralPalette {
    val ElectricBlue = Color(0xFF0A84FF)
    val NeuralBlue = Color(0xFF2F9BFF)
    val DeepBlue = Color(0xFF0057D9)
    val IceBlue = Color(0xFF8CCBFF)
    val Aurora = Color(0xFF7AC8FF)
    val Mint = Color(0xFF3DDC97)
    val Violet = Color(0xFF8B6CFF)
    val Ink = Color(0xFF0B1220)
    val Cloud = Color(0xFFF4F8FF)
    val Glass = Color(0xE6FFFFFF)
    val GlassDark = Color(0xE6101626)
    val Glow = Color(0x330A84FF)
}

val neuralLightColorScheme = lightColorScheme(
    primary = NeuralPalette.ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E9FF),
    onPrimaryContainer = Color(0xFF001B3D),
    secondary = NeuralPalette.Violet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9E2FF),
    onSecondaryContainer = Color(0xFF1B0B4A),
    tertiary = NeuralPalette.Mint,
    onTertiary = Color(0xFF00210F),
    background = NeuralPalette.Cloud,
    onBackground = NeuralPalette.Ink,
    surface = Color(0xFFFBFDFF),
    onSurface = NeuralPalette.Ink,
    surfaceVariant = Color(0xFFE4ECFB),
    onSurfaceVariant = Color(0xFF3A4658),
    outline = Color(0xFF7C8AA0),
    outlineVariant = Color(0xFFC9D6E8),
    error = Color(0xFFBA1A1A),
)

val neuralDarkColorScheme = darkColorScheme(
    primary = NeuralPalette.NeuralBlue,
    onPrimary = Color(0xFF00234C),
    primaryContainer = Color(0xFF003A75),
    onPrimaryContainer = Color(0xFFD8E9FF),
    secondary = Color(0xFFC9BBFF),
    onSecondary = Color(0xFF2A1A5E),
    secondaryContainer = Color(0xFF3F2F77),
    onSecondaryContainer = Color(0xFFE9E2FF),
    tertiary = NeuralPalette.Mint,
    onTertiary = Color(0xFF00331A),
    background = Color(0xFF070B14),
    onBackground = Color(0xFFE6ECF7),
    surface = Color(0xFF0C1220),
    onSurface = Color(0xFFE6ECF7),
    surfaceVariant = Color(0xFF182234),
    onSurfaceVariant = Color(0xFFB9C6DA),
    outline = Color(0xFF8593A8),
    outlineVariant = Color(0xFF2B394F),
    error = Color(0xFFFFB4AB),
)

val NeuralThemePreset = PresetTheme(
    id = "neural",
    name = { Text("Neural Expressive") },
    standardLight = neuralLightColorScheme,
    standardDark = neuralDarkColorScheme,
)

/**
 * Large organic radii: the opposite of the flat / hard-corner baseline.
 */
val neuralShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

/**
 * Shared physics specs. Use these instead of ad-hoc tween durations so every
 * transition in the app has the same weight and never visually "glitches".
 *
 * They are generic so the same curve can drive floats, offsets, sizes and
 * colours; a press is under-damped for tactile give, a settle is critically
 * damped so layouts never bounce twice.
 */
object NeuralMotion {
    fun <T> press(): androidx.compose.animation.core.SpringSpec<T> =
        spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium)

    fun <T> settle(): androidx.compose.animation.core.SpringSpec<T> =
        spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow)

    fun <T> snappy(): androidx.compose.animation.core.SpringSpec<T> =
        spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
}

/** Neural glow used behind selected controls and floating surfaces. */
fun neuralGlowBrush(alpha: Float = 1f): Brush = Brush.radialGradient(
    colors = listOf(
        NeuralPalette.ElectricBlue.copy(alpha = 0.28f * alpha),
        NeuralPalette.Aurora.copy(alpha = 0.10f * alpha),
        Color.Transparent,
    ),
)

@Composable
fun NeuralExpressiveTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) neuralDarkColorScheme else neuralLightColorScheme,
        shapes = neuralShapes,
        typography = Typography,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}