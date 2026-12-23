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
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Заметный переливающийся liquid-aura фон: 3 дрейфующих пятна + медленный поворот градиента.
 */
@Composable
fun Modifier.animatedTrackAura(
    accentColor: Color,
    secondaryColor: Color = Color(0xFF4B6CB7),
    tertiaryColor: Color = Color(0xFF8E2DE2),
    enabled: Boolean = true
): Modifier {
    val palette = HiFi.palette
    val baseBg = if (palette.isDark) Color(0xFF090B10) else Color(0xFFF2F4F8)

    val primary by animateColorAsState(
        targetValue = accentColor.copy(alpha = if (palette.isDark) 0.58f else 0.34f),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "aura_primary"
    )
    val secondary by animateColorAsState(
        targetValue = secondaryColor.copy(alpha = if (palette.isDark) 0.44f else 0.24f),
        animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
        label = "aura_secondary"
    )
    val tertiary by animateColorAsState(
        targetValue = tertiaryColor.copy(alpha = if (palette.isDark) 0.38f else 0.20f),
        animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
        label = "aura_tertiary"
    )

    val transition = rememberInfiniteTransition(label = "liquid_aura")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_phase"
    )
    val sweep by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_sweep"
    )

    return this
        .background(baseBg)
        .drawBehind {
            if (!enabled) return@drawBehind
            val w = size.width
            val h = size.height
            val maxDim = maxOf(w, h)

            val c1 = Offset(
                x = w * (0.5f + 0.42f * cos(phase)),
                y = h * (0.26f + 0.26f * sin(phase))
            )
            val c2 = Offset(
                x = w * (0.5f - 0.44f * cos(phase * 0.9f + 1.4f)),
                y = h * (0.64f + 0.28f * sin(phase * 0.75f + 0.5f))
            )
            val c3 = Offset(
                x = w * (0.2f + 0.6f * ((sin(phase * 0.6f) + 1f) * 0.5f)),
                y = h * (0.85f - 0.35f * cos(phase * 0.5f))
            )

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primary, Color.Transparent),
                    center = c1,
                    radius = maxDim * 0.78f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(secondary, Color.Transparent),
                    center = c2,
                    radius = maxDim * 0.70f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(tertiary, Color.Transparent),
                    center = c3,
                    radius = maxDim * 0.62f
                )
            )
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.14f),
                        Color.Transparent
                    ),
                    start = Offset(w * (sweep - 0.6f), 0f),
                    end = Offset(w * (sweep + 0.6f), h)
                )
            )
        }
}

/**
 * Прозрачная liquid-glass кнопка с пружинным нажатием, бегущим бликом и анимацией активного состояния.
 */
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

    val transition = rememberInfiniteTransition(label = "lg_shine")
    val shineShift by transition.animateFloat(
        initialValue = -1.4f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lg_shine_shift"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.86f
            active -> 1.05f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 620f),
        label = "lg_scale"
    )
    val fillAlpha by animateFloatAsState(
        targetValue = when {
            pressed -> if (palette.isDark) 0.30f else 0.55f
            active -> if (palette.isDark) 0.20f else 0.38f
            else -> if (palette.isDark) 0.11f else 0.24f
        },
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "lg_fill_alpha"
    )
    val borderAlpha by animateFloatAsState(
        targetValue = when {
            pressed -> 0.85f
            active -> 0.58f
            else -> if (palette.isDark) 0.34f else 0.65f
        },
        animationSpec = tween(200),
        label = "lg_border_alpha"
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
                        Color.White.copy(alpha = fillAlpha * 1.35f),
                        Color.White.copy(alpha = fillAlpha * 0.35f)
                    )
                )
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (active || pressed) 0.26f else 0.14f),
                            Color.Transparent
                        ),
                        start = Offset(w * (shineShift - 0.35f), 0f),
                        end = Offset(w * (shineShift + 0.35f), h)
                    )
                )
            }
            .border(1.2.dp, Color.White.copy(alpha = borderAlpha), shape)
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
