package com.khaterak.app.core.designsystem

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * پس‌زمینه مدرن مات و محو با حباب‌های نورانی نرم و افکت Blur
 */
@Composable
fun ModernBlurredWallpaper(
    style: AppBackgroundStyle,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = when (style) {
        AppBackgroundStyle.AURORA_MIST -> if (isDark) {
            listOf(Color(0xFF141824), Color(0xFF281E36), Color(0xFF132A2E), Color(0xFF1E1916))
        } else {
            listOf(Color(0xFFF6EBDD), Color(0xFFE7D8F2), Color(0xFFD5ECEA), Color(0xFFF2DFCE))
        }
        AppBackgroundStyle.KRAFT_BOKEH -> if (isDark) {
            listOf(Color(0xFF1A1410), Color(0xFF3A2516), Color(0xFF291D18), Color(0xFF14100E))
        } else {
            listOf(Color(0xFFF4E7D3), Color(0xFFE5C69B), Color(0xFFF0D5B8), Color(0xFFE8D8C0))
        }
        AppBackgroundStyle.MIDNIGHT_OCEAN -> if (isDark) {
            listOf(Color(0xFF0A111E), Color(0xFF142A4A), Color(0xFF1B3B5A), Color(0xFF0C1626))
        } else {
            listOf(Color(0xFFE3EEF9), Color(0xFFC2DCF5), Color(0xFFD5E6F7), Color(0xFFEDF4FC))
        }
        AppBackgroundStyle.FOREST_MORNING -> if (isDark) {
            listOf(Color(0xFF0D1712), Color(0xFF1A3326), Color(0xFF233D2E), Color(0xFF0E1A14))
        } else {
            listOf(Color(0xFFE4F0E8), Color(0xFFC4E0CE), Color(0xFFD8EBE0), Color(0xFFEEF6F1))
        }
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        modifier.blur(radius = 65.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
    } else {
        modifier
    }

    Canvas(modifier = blurModifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(colors[0], colors[3]),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[1].copy(alpha = 0.85f), Color.Transparent),
                center = Offset(size.width * 0.2f, size.height * 0.22f),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.2f, size.height * 0.22f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[2].copy(alpha = 0.8f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.55f),
                radius = size.width * 0.7f
            ),
            radius = size.width * 0.7f,
            center = Offset(size.width * 0.85f, size.height * 0.55f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[1].copy(alpha = 0.6f), Color.Transparent),
                center = Offset(size.width * 0.3f, size.height * 0.88f),
                radius = size.width * 0.6f
            ),
            radius = size.width * 0.6f,
            center = Offset(size.width * 0.3f, size.height * 0.88f)
        )
    }
}

/**
 * کارت شیشه‌ای مات سه‌بعدی شناور با حاشیه نورانی و سایه عمق‌دار
 */
@Composable
fun FloatingGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    elevation: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val glassSurface = MaterialTheme.colorScheme.surface
    val highlightBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.55f),
            Color.White.copy(alpha = 0.14f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        ),
        start = Offset(0f, 0f),
        end = Offset(600f, 600f)
    )

    Surface(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.28f)
            ),
        shape = shape,
        color = glassSurface,
        border = BorderStroke(1.2.dp, highlightBorder)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    )
                )
                .padding(contentPadding)
        ) {
            Column(content = content)
        }
    }
}
