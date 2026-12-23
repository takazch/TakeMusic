package com.korenskoy.yandexmusic.presentation.main.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.korenskoy.yandexmusic.R
import com.korenskoy.yandexmusic.data.dto.TrackDetailsDto
import com.korenskoy.yandexmusic.presentation.hifi.HiFi
import com.korenskoy.yandexmusic.presentation.hifi.HiFiMotion
import com.korenskoy.yandexmusic.presentation.hifi.LiquidGlassButton
import com.korenskoy.yandexmusic.presentation.hifi.PlayPauseGlyph
import com.korenskoy.yandexmusic.presentation.hifi.TrackTitleLine
import com.korenskoy.yandexmusic.presentation.hifi.hifiSoftShadow
import com.korenskoy.yandexmusic.presentation.hifi.showsExplicit
import com.korenskoy.yandexmusic.utils.CoverSize
import com.korenskoy.yandexmusic.utils.browserUserAgent
import com.korenskoy.yandexmusic.utils.cover
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val MiniShape = RoundedCornerShape(28.dp)

object MiniGesture {
    enum class Axis { NONE, HORIZONTAL, VERTICAL, LOCKED }
    enum class Outcome { NONE, DISMISS, OPEN }

    const val DISMISS_DP = 100f
    const val OPEN_DP = 48f
    const val OPEN_VELOCITY_Y = -450f

    fun axisOf(dx: Float, dy: Float): Axis = when {
        dx == 0f && dy == 0f -> Axis.NONE
        abs(dx) >= abs(dy) -> Axis.HORIZONTAL
        else -> Axis.VERTICAL
    }

    fun outcome(axis: Axis, offsetX: Float, offsetY: Float, density: Float, velocityY: Float = 0f): Outcome = when {
        axis == Axis.HORIZONTAL && abs(offsetX) > DISMISS_DP * density -> Outcome.DISMISS
        axis == Axis.VERTICAL && (-offsetY > OPEN_DP * density * 0.6f || velocityY < OPEN_VELOCITY_Y) -> Outcome.OPEN
        else -> Outcome.NONE
    }
}

@Composable
fun MiniPlayer(
    track: TrackDetailsDto,
    isPlaying: Boolean,
    progress: () -> Long,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onPrevClick: (() -> Unit)? = null,
    swipeToDismiss: Boolean = true,
    coverModifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val density = LocalDensity.current
    val dismissing = remember(track.idString) { mutableStateOf(false) }
    LaunchedEffect(track.idString) {
        offsetX.snapTo(0f)
        offsetY.snapTo(0f)
        dismissing.value = false
    }
    val open by rememberUpdatedState(onClick)
    val dismiss by rememberUpdatedState(onDismiss)
    val swipeToDismissNow by rememberUpdatedState(swipeToDismiss)
    val durationMs = (track.durationMs ?: 0L).coerceAtLeast(0L)

    val palette = HiFi.palette
    val miniBorder = if (palette.isDark) Color.White.copy(alpha = 0.16f) else palette.glassBorder
    val progressTrack = if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF11141C).copy(alpha = 0.14f)
    val progressFill = palette.textPrimary.copy(alpha = 0.90f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .graphicsLayer {
                alpha = 1f - (abs(offsetX.value) / (300f * density.density)).coerceIn(0f, 0.8f)
                val lift = (-offsetY.value / (80f * density.density)).coerceIn(0f, 1f)
                scaleX = 1f + 0.04f * lift
                scaleY = 1f + 0.04f * lift
            }
            .hifiSoftShadow(
                MiniShape,
                18.dp,
                color = if (palette.isDark) Color.Black.copy(alpha = 0.42f) else Color(0xFF11141C).copy(alpha = 0.14f)
            )
            .clip(MiniShape)
            .background(palette.barFill)
            .border(1.dp, miniBorder, MiniShape)
            .clickable(
                enabled = !dismissing.value,
                role = Role.Button,
                onClickLabel = stringResource(R.string.cd_razvernut_pleer),
                onClick = onClick
            )
            .pointerInput(density) {
                var axis = MiniGesture.Axis.NONE
                val velocityTracker = VelocityTracker()
                detectDragGestures(
                    onDragStart = {
                        axis = MiniGesture.Axis.NONE
                        velocityTracker.resetTracking()
                    },
                    onDragEnd = {
                        val vy = velocityTracker.calculateVelocity().y
                        when (MiniGesture.outcome(axis, offsetX.value, offsetY.value, density.density, vy)) {
                            MiniGesture.Outcome.DISMISS -> {
                                dismissing.value = true
                                val target = size.width.toFloat().coerceAtLeast(360f * density.density) * 1.2f
                                scope.launch {
                                    offsetX.animateTo(if (offsetX.value > 0) target else -target)
                                    dismiss()
                                }
                            }
                            MiniGesture.Outcome.OPEN -> {
                                open()
                                scope.launch { offsetY.animateTo(0f, HiFiMotion.spring()) }
                            }
                            MiniGesture.Outcome.NONE -> scope.launch {
                                launch { offsetX.animateTo(0f, HiFiMotion.spring()) }
                                offsetY.animateTo(0f, HiFiMotion.spring())
                            }
                        }
                    },
                    onDragCancel = {
                        velocityTracker.resetTracking()
                        scope.launch {
                            launch { offsetX.animateTo(0f) }
                            offsetY.animateTo(0f)
                        }
                    }
                ) { change, drag ->
                    change.consume()
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    if (axis == MiniGesture.Axis.NONE) {
                        axis = MiniGesture.axisOf(drag.x, drag.y)
                        if (axis == MiniGesture.Axis.HORIZONTAL && !swipeToDismissNow) axis = MiniGesture.Axis.LOCKED
                    }
                    scope.launch {
                        when (axis) {
                            MiniGesture.Axis.HORIZONTAL -> offsetX.snapTo(offsetX.value + drag.x)
                            MiniGesture.Axis.VERTICAL -> offsetY.snapTo(
                                (offsetY.value + drag.y * if (offsetY.value + drag.y < 0) 0.6f else 0.15f)
                                    .coerceIn(-120f * density.density, 12f * density.density)
                            )
                            MiniGesture.Axis.NONE, MiniGesture.Axis.LOCKED -> Unit
                        }
                    }
                }
            }
            .drawBehind {
                if (durationMs > 0 && !track.isRadio) {
                    val fraction = (progress().toFloat() / durationMs).coerceIn(0f, 1f)
                    val inset = 24.dp.toPx()
                    val y = size.height - 1.dp.toPx()
                    val w = size.width - inset * 2
                    drawLine(progressTrack, Offset(inset, y), Offset(inset + w, y), 2.dp.toPx())
                    if (fraction > 0f) drawLine(progressFill, Offset(inset, y), Offset(inset + w * fraction, y), 2.dp.toPx())
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val context = LocalContext.current
            Box(
                modifier = coverModifier
                    .size(46.dp)
                    .hifiSoftShadow(RoundedCornerShape(13.dp), 8.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (track.isRadio) Color.White else palette.placeholder),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .cover(track.coverUri, CoverSize.Small)
                        .crossfade(true)
                        .apply { if (track.isRadio) browserUserAgent() }
                        .build(),
                    contentDescription = stringResource(R.string.cd_oblozhka),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                TrackTitleLine(
                    title = track.title ?: stringResource(R.string.bez_nazvaniya),
                    explicit = track.showsExplicit,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (track.isRadio) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(palette.live))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.mini_player_live), color = palette.textSecondary, fontSize = 13.sp, maxLines = 1)
                    }
                } else {
                    Text(
                        text = track.artists.joinToString { it.name ?: "" }.ifEmpty { stringResource(R.string.player_unknown_artist) },
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onPrevClick != null) {
                    LiquidGlassButton(
                        onClick = onPrevClick,
                        size = 40.dp,
                        shape = CircleShape
                    ) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(if (track.isRadio) R.string.cd_prev_station else R.string.cd_predyduschiy_trek),
                            tint = palette.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                }
                LiquidGlassButton(
                    onClick = onPlayPauseClick,
                    size = 44.dp,
                    shape = CircleShape,
                    active = isPlaying
                ) {
                    Crossfade(
                        targetState = isPlaying,
                        animationSpec = tween(220),
                        label = "mini_play_icon"
                    ) { playing ->
                        PlayPauseGlyph(isPlaying = playing, size = 20.dp)
                    }
                }
                Spacer(Modifier.width(6.dp))
                LiquidGlassButton(
                    onClick = onNextClick,
                    size = 40.dp,
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = stringResource(if (track.isRadio) R.string.cd_next_station else R.string.cd_sleduyuschiy_trek),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
