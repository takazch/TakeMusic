package com.korenskoy.yandexmusic.presentation.hifi

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Modifier.animatedTrackAura(
    accentColor: Color,
    secondaryColor: Color = Color(0xFF283548),
    enabled: Boolean = true
): Modifier {
    val palette = HiFi.palette
    val baseBg = if (palette.isDark) Color(0xFF0A0C10) else Color(0xFFF3F5F8)

    val primary by animateColorAsState(
        targetValue = accentColor.copy(alpha = if (palette.isDark) 0.42f else 0.24f),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "aura_primary"
    )
    val secondary by animateColorAsState(
        targetValue = secondaryColor.copy(alpha = if (palette.isDark) 0.28f else 0.16f),
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "aura_secondary"
    )

    val transition = rememberInfiniteTransition(label = "liquid_aura")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )

    return this
        .background(baseBg)
        .drawBehind {
            if (!enabled) return@drawBehind
            val w = size.width
            val h = size.height
            val c1 = Offset(
                x = w * (0.5f + 0.34f * cos(phase)),
                y = h * (0.28f + 0.22f * sin(phase))
            )
            val c2 = Offset(
                x = w * (0.5f - 0.36f * cos(phase * 0.8f + 1.2f)),
                y = h * (0.72f + 0.20f * sin(phase * 0.7f))
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primary, Color.Transparent),
                    center = c1,
                    radius = maxOf(w, h) * 0.72f * pulse
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(secondary, Color.Transparent),
                    center = c2,
                    radius = maxOf(w, h) * 0.65f / pulse
                )
            )
        }
}

@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp? = null,
    shape: Shape = CircleShape,
    active: Boolean = false,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val palette = HiFi.palette

    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.91f
            active -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 520f),
        label = "lg_scale"
    )
    val fillColor by animateColorAsState(
        targetValue = when {
            pressed -> Color.White.copy(alpha = if (palette.isDark) 0.24f else 0.72f)
            active -> Color.White.copy(alpha = if (palette.isDark) 0.19f else 0.62f)
            else -> Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.45f)
        },
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "lg_fill"
    )
    val borderColor by animateColorAsState(
        targetValue = if (pressed || active) {
            Color.White.copy(alpha = if (palette.isDark) 0.45f else 0.85f)
        } else {
            Color.White.copy(alpha = if (palette.isDark) 0.20f else 0.55f)
        },
        animationSpec = tween(220),
        label = "lg_border"
    )

    val sizeMod = if (size != null) Modifier.size(size) else Modifier

    Box(
        modifier = modifier
            .then(sizeMod)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        fillColor.copy(alpha = (fillColor.alpha * 1.25f).coerceAtMost(0.85f)),
                        fillColor.copy(alpha = (fillColor.alpha * 0.65f).coerceAtLeast(0.06f))
                    )
                )
            )
            .border(shape.let { androidx.compose.foundation.BorderStroke(androidx.compose.ui.unit.Dp.Hairline, borderColor) }, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = contentAlignment,
        content = content
    )
}
