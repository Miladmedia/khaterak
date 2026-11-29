package com.khaterak.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightKraftScheme = lightColorScheme(
    primary = OchreAccent,
    onPrimary = KraftCardLight,
    secondary = TerracottaWarm,
    background = KraftCanvasLight,
    surface = KraftCardLight,
    surfaceVariant = KraftSurfaceVariant,
    onBackground = InkCharcoal,
    onSurface = InkCharcoal,
    onSurfaceVariant = SepiaMuted
)

private val DarkEspressoScheme = darkColorScheme(
    primary = AmberGoldAccent,
    onPrimary = EspressoCanvasDark,
    secondary = TerracottaWarm,
    background = EspressoCanvasDark,
    surface = EspressoCardDark,
    surfaceVariant = Color(0xFF332A24),
    onBackground = ParchmentTextDark,
    onSurface = ParchmentTextDark,
    onSurfaceVariant = MutedSandDark
)

val KhaterakShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun KhaterakTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkEspressoScheme else LightKraftScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = KhaterakShapes,
            typography = KhaterakTypography,
            content = content
        )
    }
}
