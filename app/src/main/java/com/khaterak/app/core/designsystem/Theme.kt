package com.khaterak.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun getColorScheme(palette: AppColorPalette, isDark: Boolean): ColorScheme {
    return when (palette) {
        AppColorPalette.KRAFT_WARM -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFFE09F5A),
                onPrimary = Color(0xFF1F1812),
                secondary = Color(0xFFC87D55),
                background = Color(0xFF16120F),
                surface = Color(0xCC261F1A),
                surfaceVariant = Color(0x6646382E),
                onBackground = Color(0xFFF5ECE0),
                onSurface = Color(0xFFF5ECE0),
                onSurfaceVariant = Color(0xFFC2B2A3)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF8F4E1C),
                onPrimary = Color(0xFFFFF8F0),
                secondary = Color(0xFFB35C37),
                background = Color(0xFFEFE4D2),
                surface = Color(0xCCFDF7EE),
                surfaceVariant = Color(0x88E2CFAF),
                onBackground = Color(0xFF231C17),
                onSurface = Color(0xFF231C17),
                onSurfaceVariant = Color(0xFF635347)
            )
        }

        AppColorPalette.MOONLIGHT_BLUE -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFF7BB8F5),
                onPrimary = Color(0xFF0D1B2A),
                secondary = Color(0xFF93A8AC),
                background = Color(0xFF0D131F),
                surface = Color(0xCC182338),
                surfaceVariant = Color(0x662B3D5E),
                onBackground = Color(0xFFEBF2FA),
                onSurface = Color(0xFFEBF2FA),
                onSurfaceVariant = Color(0xFFA3B4CC)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF275DAD),
                onPrimary = Color.White,
                secondary = Color(0xFF5B85AA),
                background = Color(0xFFE6EEF8),
                surface = Color(0xCCF7FAFF),
                surfaceVariant = Color(0x88CEDDF2),
                onBackground = Color(0xFF131E2E),
                onSurface = Color(0xFF131E2E),
                onSurfaceVariant = Color(0xFF4B5D75)
            )
        }

        AppColorPalette.FOREST_SAGE -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFF84C69B),
                onPrimary = Color(0xFF0F2417),
                secondary = Color(0xFFA3B18A),
                background = Color(0xFF101914),
                surface = Color(0xCC1B2B22),
                surfaceVariant = Color(0x66314A3C),
                onBackground = Color(0xFFE8F3EC),
                onSurface = Color(0xFFE8F3EC),
                onSurfaceVariant = Color(0xFFA2B8AB)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF2D6A4F),
                onPrimary = Color.White,
                secondary = Color(0xFF52796F),
                background = Color(0xFFE6F0EA),
                surface = Color(0xCCF6FBF8),
                surfaceVariant = Color(0x88CBE0D4),
                onBackground = Color(0xFF16261D),
                onSurface = Color(0xFF16261D),
                onSurfaceVariant = Color(0xFF496154)
            )
        }

        AppColorPalette.ROSE_GOLD -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFFF2A694),
                onPrimary = Color(0xFF291410),
                secondary = Color(0xFFD99B82),
                background = Color(0xFF1B1214),
                surface = Color(0xCC2D1E22),
                surfaceVariant = Color(0x664D353C),
                onBackground = Color(0xFFFAEDF0),
                onSurface = Color(0xFFFAEDF0),
                onSurfaceVariant = Color(0xFFC9AFB6)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF9E4758),
                onPrimary = Color.White,
                secondary = Color(0xFFB56576),
                background = Color(0xFFF7E9EC),
                surface = Color(0xCCFFF8F9),
                surfaceVariant = Color(0x88EDD1D7),
                onBackground = Color(0xFF2B161B),
                onSurface = Color(0xFF2B161B),
                onSurfaceVariant = Color(0xFF6E4E56)
            )
        }
    }
}

fun buildScaledTypography(fontScale: Float): Typography {
    val scale = fontScale.coerceIn(0.85f, 1.45f)
    return Typography(
        headlineMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = (24 * scale).sp,
            lineHeight = (34 * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * scale).sp,
            lineHeight = (26 * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = (16 * scale).sp,
            lineHeight = (29 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * scale).sp,
            lineHeight = (23 * scale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = (12 * scale).sp,
            lineHeight = (18 * scale).sp
        )
    )
}

val KhaterakShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun KhaterakTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    palette: AppColorPalette = AppColorPalette.KRAFT_WARM,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = getColorScheme(palette, isDark)
    val typography = buildScaledTypography(fontScale)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = KhaterakShapes,
            typography = typography,
            content = content
        )
    }
}
