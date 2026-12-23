package com.korenskoy.yandexmusic.ui.theme

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val GlassDarkColorScheme = darkColorScheme(
    primary = NeonPink,
    onPrimary = Color.White,
    primaryContainer = NeonPurple.copy(alpha = 0.35f),
    onPrimaryContainer = TextPrimaryGlass,
    secondary = NeonCyan,
    onSecondary = GlassBgBottom,
    secondaryContainer = NeonCyan.copy(alpha = 0.25f),
    onSecondaryContainer = TextPrimaryGlass,
    tertiary = NeonPurple,
    background = GlassBgBottom,
    onBackground = TextPrimaryGlass,
    surface = GlassBgTop,
    onSurface = TextPrimaryGlass,
    surfaceVariant = GlassBgMid,
    onSurfaceVariant = TextSecondaryGlass,
    outline = GlassBorder
)

@Composable
fun YandexMusicTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val statusColor = GlassBgTop.toArgb()
                val navColor = GlassBgBottom.toArgb()
                window.statusBarColor = statusColor
                window.navigationBarColor = navColor
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = GlassDarkColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun AmbientMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(GlassBgTop, GlassBgMid, GlassBgBottom)
            )
        )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.35f), Color.Transparent)
                    )
                )
        )
        content()
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    strong: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val fill = if (strong) GlassFillStrong else GlassFill
    Surface(
        modifier = modifier
            .clip(shape)
            .border(
                BorderStroke(
                    width = borderWidth,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GlassBorder,
                            NeonCyan.copy(alpha = 0.25f),
                            NeonPink.copy(alpha = 0.25f)
                        )
                    )
                ),
                shape = shape
            ),
        shape = shape,
        color = fill,
        contentColor = TextPrimaryGlass
    ) {
        Box(content = content)
    }
}
