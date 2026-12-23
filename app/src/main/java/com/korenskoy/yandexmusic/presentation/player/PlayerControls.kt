package com.korenskoy.yandexmusic.presentation.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.HeartBroken
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.korenskoy.yandexmusic.R
import com.korenskoy.yandexmusic.presentation.hifi.HiFi
import com.korenskoy.yandexmusic.presentation.hifi.HiFiMotion
import com.korenskoy.yandexmusic.presentation.hifi.LiquidGlassButton
import com.korenskoy.yandexmusic.presentation.hifi.PlayPauseGlyph
import com.korenskoy.yandexmusic.presentation.hifi.hifiGlass
import kotlinx.coroutines.launch

@Composable
internal fun PlayerControls(
    isPlaying: Boolean,
    isLiked: Boolean,
    isRadio: Boolean,
    compact: Boolean,
    onDislike: () -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onLike: () -> Unit,
    canReact: Boolean = true
) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = 420.dp)
    ) {
        val fit = (maxWidth / 344.dp).coerceIn(0.45f, 1f)
        val k = if (compact) fit * 0.8f else fit
        val iconTint = HiFi.palette.textPrimary.copy(alpha = 0.95f)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (canReact) {
                DislikeButton(onDislikeClick = onDislike, size = 52.dp * k)
            } else {
                Spacer(Modifier.size(52.dp * k))
            }
            LiquidGlassButton(
                onClick = onPrev,
                size = 68.dp * k,
                shape = CircleShape,
                modifier = Modifier.semantics {
                    contentDescription = if (isRadio) R.string.cd_prev_station.let { "" } else ""
                }
            ) {
                Icon(
                    Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(if (isRadio) R.string.cd_prev_station else R.string.cd_predyduschiy_trek),
                    tint = iconTint,
                    modifier = Modifier.size(30.dp * k)
                )
            }
            LiquidGlassButton(
                onClick = onPlayPause,
                size = 96.dp * k,
                shape = CircleShape,
                active = isPlaying
            ) {
                Crossfade(targetState = isPlaying, animationSpec = tween(220), label = "player_play_pause") { playing ->
                    PlayPauseGlyph(isPlaying = playing, size = 40.dp * k, tint = iconTint)
                }
            }
            LiquidGlassButton(
                onClick = onNext,
                size = 68.dp * k,
                shape = CircleShape
            ) {
                Icon(
                    Icons.Rounded.SkipNext,
                    contentDescription = stringResource(if (isRadio) R.string.cd_next_station else R.string.cd_sleduyuschiy_trek),
                    tint = iconTint,
                    modifier = Modifier.size(30.dp * k)
                )
            }
            if (canReact) {
                LikeHeartButton(isLiked = isLiked, onToggleLike = onLike, size = 52.dp * k)
            } else {
                Spacer(Modifier.size(52.dp * k))
            }
        }
    }
}

@Composable
private fun GlassPressButton(
    onClick: () -> Unit,
    contentDescription: String,
    size: Dp,
    content: @Composable () -> Unit
) {
    val palette = HiFi.palette
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        if (pressed) 0.92f else 1f,
        HiFiMotion.spring(),
        label = "glass_press"
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .hifiGlass(
                CircleShape,
                fill = palette.pillFill,
                border = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassBorder
            )
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun LikeHeartButton(isLiked: Boolean, onToggleLike: () -> Unit, size: Dp = 52.dp) {
    val palette = HiFi.palette
    val pop = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    GlassPressButton(
        onClick = {
            if (!isLiked) scope.launch {
                pop.snapTo(1.3f)
                pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            }
            onToggleLike()
        },
        contentDescription = stringResource(R.string.cd_nravitsya),
        size = size
    ) {
        Icon(
            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = null,
            tint = if (isLiked) palette.love else palette.textPrimary.copy(alpha = 0.86f),
            modifier = Modifier
                .size(size * 0.43f)
                .graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                }
        )
    }
}

@Composable
fun DislikeButton(onDislikeClick: () -> Unit, size: Dp = 52.dp) {
    val palette = HiFi.palette
    val flash = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    GlassPressButton(
        onClick = {
            scope.launch {
                flash.snapTo(1f)
                flash.animateTo(0f, tween(450))
            }
            onDislikeClick()
        },
        contentDescription = stringResource(R.string.cd_ne_nravitsya),
        size = size
    ) {
        val base = palette.textPrimary.copy(alpha = 0.86f)
        Icon(
            imageVector = Icons.Outlined.HeartBroken,
            contentDescription = null,
            tint = lerp(base, palette.danger, flash.value),
            modifier = Modifier
                .size(size * 0.43f)
                .graphicsLayer {
                    val s = 1f + 0.25f * flash.value
                    scaleX = s
                    scaleY = s
                }
        )
    }
}
