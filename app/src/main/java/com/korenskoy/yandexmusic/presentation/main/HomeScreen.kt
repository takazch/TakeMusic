package com.korenskoy.yandexmusic.presentation.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.korenskoy.yandexmusic.R
import com.korenskoy.yandexmusic.data.dto.TrackDetailsDto
import com.korenskoy.yandexmusic.domain.model.WaveTuning
import com.korenskoy.yandexmusic.presentation.hifi.GlassCircleButton
import com.korenskoy.yandexmusic.presentation.hifi.HiFi
import com.korenskoy.yandexmusic.presentation.hifi.HiFiLargeTitle
import com.korenskoy.yandexmusic.presentation.hifi.HiFiLinkBadge
import com.korenskoy.yandexmusic.presentation.hifi.HiFiMotion
import com.korenskoy.yandexmusic.presentation.hifi.HiFiSectionHeader
import com.korenskoy.yandexmusic.presentation.hifi.HiFiTextAction
import com.korenskoy.yandexmusic.presentation.hifi.HiFiType
import com.korenskoy.yandexmusic.presentation.hifi.LiquidGlassButton
import com.korenskoy.yandexmusic.presentation.hifi.LocalHiFiLite
import com.korenskoy.yandexmusic.presentation.hifi.RingMode
import com.korenskoy.yandexmusic.presentation.hifi.SpectrumRing
import com.korenskoy.yandexmusic.presentation.hifi.TrackHeadline
import com.korenskoy.yandexmusic.presentation.hifi.TrackTitleLine
import com.korenskoy.yandexmusic.presentation.hifi.animatedTrackAura
import com.korenskoy.yandexmusic.presentation.hifi.hifiPress
import com.korenskoy.yandexmusic.presentation.hifi.hifiSoftShadow
import com.korenskoy.yandexmusic.presentation.hifi.showsExplicit
import com.korenskoy.yandexmusic.presentation.hifi.toAlbum
import com.korenskoy.yandexmusic.presentation.hifi.toArtist
import com.korenskoy.yandexmusic.presentation.main.components.AccentColorMode
import com.korenskoy.yandexmusic.presentation.main.components.WaveTuneChips
import com.korenskoy.yandexmusic.utils.CoverSize
import com.korenskoy.yandexmusic.utils.cover
import com.korenskoy.yandexmusic.utils.currentWindowSizeDp

data class WaveShelfState(
    val startsWith: TrackDetailsDto?,
    val shelf: List<TrackDetailsDto>,
    val loading: Boolean
)

fun waveShelfOf(waveActive: Boolean, upcoming: List<TrackDetailsDto>, preview: List<TrackDetailsDto>): WaveShelfState =
    if (waveActive) {
        WaveShelfState(startsWith = null, shelf = upcoming, loading = upcoming.isEmpty())
    } else {
        val shelf = preview.drop(1)
        WaveShelfState(startsWith = preview.firstOrNull(), shelf = shelf, loading = shelf.isEmpty())
    }

@Composable
fun HomeScreen(
    waveTrack: TrackDetailsDto?,
    isPlaying: Boolean,
    isLoading: Boolean,
    isLiked: Boolean,
    progress: () -> Long,
    shelf: WaveShelfState,
    shimmer: Boolean,
    onPlayPause: () -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onOpenPlayer: (() -> Unit)?,
    onShelfClick: (TrackDetailsDto) -> Unit,
    contentBottom: Dp = 100.dp,
    tuning: WaveTuning = WaveTuning(),
    trackWaveSeed: TrackDetailsDto? = null,
    onTune: () -> Unit = {},
    onBackToMyWave: () -> Unit = {},
    onResetTuning: (() -> Unit)? = null,
    backdropBlurPercent: Int = 75,
    backdropDriftPercent: Int = 65,
    accentMode: AccentColorMode = AccentColorMode.AUTO,
    accentColorHex: Long = 0xFF7C4DFFL
) {
    val title = trackWaveSeed?.let { stringResource(R.string.wave_by_track_title, it.title.orEmpty()) }
        ?: stringResource(R.string.wave_title)
    val isLandscape = com.korenskoy.yandexmusic.utils.isLandscapeWindow()
    val windowSize = com.korenskoy.yandexmusic.utils.currentWindowSizeDp()
    val minDim = minOf(windowSize.widthDp, windowSize.heightDp).toFloat()
    val preferredKnob = com.korenskoy.yandexmusic.presentation.hifi.Adaptive.waveKnob(minDim, isLandscape)

    val duration = (waveTrack?.durationMs ?: 0L).coerceAtLeast(0L)
    val progressFraction = { if (duration > 0) progress().toFloat() / duration else 0f }
    val mode = when {
        isLoading -> RingMode.Loading
        waveTrack != null && isPlaying -> RingMode.Playing
        else -> RingMode.Paused
    }
    val playing = waveTrack != null && isPlaying

    val baseAccent = if (accentMode == AccentColorMode.PRESET) {
        Color(accentColorHex)
    } else if (isLiked) {
        HiFi.palette.love
    } else {
        Color(0xFFD94862)
    }
    val blurFactor = (backdropBlurPercent.coerceIn(0, 100) / 100f)
    val driftFactor = (backdropDriftPercent.coerceIn(0, 100) / 100f)
    val auraColor = baseAccent.copy(alpha = (0.35f + 0.65f * blurFactor).coerceIn(0f, 1f))
    val secondaryAura = Color(0xFF3A6EA5).copy(alpha = (0.4f + 0.6f * driftFactor).coerceIn(0f, 1f))
    val tertiaryAura = Color(0xFF7B42F6).copy(alpha = (0.4f + 0.6f * driftFactor).coerceIn(0f, 1f))

    val topInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Top)
    val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom)

    if (isLandscape) {
        val chipsOverKnob = windowSize.heightDp < 480
        Row(
            modifier = Modifier
                .fillMaxSize()
                .animatedTrackAura(auraColor, secondaryAura, tertiaryAura, enabled = backdropBlurPercent > 0 || backdropDriftPercent > 0)
                .windowInsetsPadding(topInsets)
                .windowInsetsPadding(bottomInsets)
                .padding(start = 20.dp, end = 24.dp, top = 12.dp, bottom = contentBottom),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (chipsOverKnob) {
                    WaveTuneChips(
                        tuning = tuning,
                        trackWave = trackWaveSeed != null,
                        onTune = onTune,
                        onBackToMyWave = onBackToMyWave,
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                        onReset = onResetTuning
                    )
                }
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val knob = waveKnobSize(preferredKnob, minOf(maxWidth, maxHeight))
                    WaveInstrument(knob, mode, playing, progressFraction, onPlayPause)
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Top) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HiFiLargeTitle(title, modifier = Modifier.weight(1f))
                    HiFiLinkBadge()
                }
                if (!chipsOverKnob) {
                    WaveTuneChips(
                        tuning = tuning,
                        trackWave = trackWaveSeed != null,
                        onTune = onTune,
                        onBackToMyWave = onBackToMyWave,
                        modifier = Modifier.padding(top = 10.dp),
                        onReset = onResetTuning
                    )
                }
                Spacer(Modifier.height(10.dp))
                WaveTrackInfo(waveTrack, shelf.startsWith, isLiked, onLike, onDislike)
                Spacer(Modifier.height(10.dp))
                WaveShelf(
                    state = shelf,
                    shimmer = shimmer,
                    onOpenPlayer = onOpenPlayer,
                    onClick = onShelfClick,
                    horizontalPadding = 0.dp,
                    cardSize = com.korenskoy.yandexmusic.presentation.hifi.Adaptive.lyingShelfCard(windowSize.heightDp)
                )
            }
        }
    } else {
        val scroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .animatedTrackAura(auraColor, secondaryAura, tertiaryAura, enabled = backdropBlurPercent > 0 || backdropDriftPercent > 0)
                .windowInsetsPadding(topInsets)
                .windowInsetsPadding(bottomInsets)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .padding(bottom = contentBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HiFiLargeTitle(text = title, modifier = Modifier.weight(1f))
                HiFiLinkBadge()
            }

            CenterWaveStage(
                track = waveTrack,
                startsWith = shelf.startsWith,
                isLiked = isLiked,
                knobSize = preferredKnob.coerceIn(100.dp, 136.dp),
                mode = mode,
                isPlaying = playing,
                progressFraction = progressFraction,
                onPlayPause = onPlayPause,
                onLike = onLike,
                onDislike = onDislike,
                onOpenPlayer = onOpenPlayer,
                topContent = {
                    WaveTuneChips(
                        tuning = tuning,
                        trackWave = trackWaveSeed != null,
                        onTune = onTune,
                        onBackToMyWave = onBackToMyWave,
                        modifier = Modifier.fillMaxWidth(),
                        onReset = onResetTuning
                    )
                }
            )

            val quickTracks = remember(shelf.shelf, waveTrack) {
                (listOfNotNull(waveTrack) + shelf.shelf).distinctBy { it.idString }.take(8)
            }
            if (quickTracks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.library_liked),
                        color = HiFi.palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(quickTracks, key = { "quick_" + it.idString }) { item ->
                            QuickTrackCard(
                                track = item,
                                isLiked = item.idString == waveTrack?.idString && isLiked,
                                onClick = { onShelfClick(item) },
                                onLikeClick = { if (item.idString == waveTrack?.idString) onLike() else onShelfClick(item) }
                            )
                        }
                    }
                }
            }

            WaveShelf(
                state = shelf,
                shimmer = shimmer,
                onOpenPlayer = onOpenPlayer,
                onClick = onShelfClick,
                horizontalPadding = 4.dp,
                cardSize = portraitShelfCard(windowSize.widthDp.dp)
            )

            WaveSettingsFooterRow(onTune = onTune, onReset = onResetTuning)
        }
    }
}

@Composable
private fun CenterWaveStage(
    track: TrackDetailsDto?,
    startsWith: TrackDetailsDto?,
    isLiked: Boolean,
    knobSize: Dp,
    mode: RingMode,
    isPlaying: Boolean,
    progressFraction: () -> Float,
    onPlayPause: () -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onOpenPlayer: (() -> Unit)?,
    topContent: (@Composable () -> Unit)? = null
) {
    val palette = HiFi.palette
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = if (palette.isDark) 0.05f else 0.22f))
            .border(1.dp, Color.White.copy(alpha = if (palette.isDark) 0.18f else 0.5f), shape)
            .clickable(enabled = onOpenPlayer != null) { onOpenPlayer?.invoke() }
            .padding(vertical = 22.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (topContent != null) {
            topContent()
        }
        WaveInstrument(
            knobSize = knobSize,
            mode = mode,
            isPlaying = isPlaying,
            progress = progressFraction,
            onPlayPause = onPlayPause
        )
        WaveTrackInfo(track, startsWith, isLiked, onLike, onDislike)
    }
}

@Composable
private fun WaveSettingsFooterRow(
    onTune: () -> Unit,
    onReset: (() -> Unit)?
) {
    val palette = HiFi.palette
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.28f))
            .border(1.dp, Color.White.copy(alpha = if (palette.isDark) 0.20f else 0.55f), shape)
            .clickable(onClick = onTune)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Rounded.Tune, contentDescription = null, tint = palette.textPrimary)
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.wave_title),
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.wave_player),
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onReset != null) {
            HiFiTextAction(text = stringResource(R.string.wave_play), onClick = onReset)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.textSecondary
        )
    }
}

@Composable
private fun QuickTrackCard(
    track: TrackDetailsDto,
    isLiked: Boolean,
    onClick: () -> Unit,
    onLikeClick: () -> Unit
) {
    val context = LocalContext.current
    val palette = HiFi.palette
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .width(184.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.28f))
            .border(1.dp, palette.glassBorder, shape)
            .hifiPress(onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context).cover(track.coverUri, CoverSize.Small).crossfade(true).build(),
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(palette.placeholder)
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = track.title ?: stringResource(R.string.bez_nazvaniya),
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artists.joinToString { it.name ?: "" },
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = null,
            tint = if (isLiked) palette.love else palette.textSecondary,
            modifier = Modifier.size(18.dp).clickable(onClick = onLikeClick)
        )
    }
}

private val WaveMinKnob = 84.dp
private val WaveMinCompactKnob = 48.dp

internal fun portraitShelfCard(width: Dp): Dp = ((width - 40.dp - 36.dp) / 3.4f).coerceIn(124.dp, 200.dp)

private fun waveKnobSize(preferred: Dp, maxRing: Dp): Dp {
    val fit = maxRing / 1.72f
    val floor = if (maxRing < WaveMinKnob * 1.3f) minOf(WaveMinKnob, fit.coerceAtLeast(WaveMinCompactKnob)) else WaveMinKnob
    return minOf(preferred, fit).coerceAtLeast(floor)
}

@Composable
private fun WaveInstrument(knobSize: Dp, mode: RingMode, isPlaying: Boolean, progress: () -> Float, onPlayPause: () -> Unit) {
    val ringSize = knobSize * 1.72f
    val iconScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.08f else 0.94f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 480f),
        label = "wave_icon_scale"
    )
    Box(Modifier.size(ringSize), contentAlignment = Alignment.Center) {
        SpectrumRing(
            mode = mode,
            progress = progress,
            bars = 72,
            innerRadius = knobSize / 2 + knobSize * 0.08f,
            maxLength = knobSize * 0.24f,
            modifier = Modifier.size(ringSize)
        )
        LiquidGlassButton(
            onClick = onPlayPause,
            size = knobSize,
            shape = CircleShape,
            active = isPlaying
        ) {
            Crossfade(targetState = isPlaying, animationSpec = tween(260), label = "wave_play_icon") { playing ->
                Icon(
                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(if (playing) R.string.wave_pause else R.string.wave_play),
                    tint = Color.White.copy(alpha = 0.95f),
                    modifier = Modifier
                        .size(knobSize * 0.42f)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            }
        }
    }
}

private val TrackInfoHeight = 62.dp

@Composable
private fun WaveTrackInfo(track: TrackDetailsDto?, startsWith: TrackDetailsDto?, isLiked: Boolean, onLike: () -> Unit, onDislike: () -> Unit) {
    AnimatedContent(
        targetState = track to startsWith,
        contentKey = { (playing, next) -> playing?.idString ?: ("idle:" + next?.idString) },
        transitionSpec = {
            (fadeIn(HiFiMotion.large()) + slideInVertically(HiFiMotion.large()) { it / 8 }) togetherWith fadeOut(HiFiMotion.quick())
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = TrackInfoHeight),
        label = "wave_track"
    ) { (shown, next) ->
        val palette = HiFi.palette
        if (shown == null) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                if (next == null) {
                    Text(stringResource(R.string.wave_loading).uppercase(), style = HiFiType.SectionCaps)
                    return@Column
                }
                Text(stringResource(R.string.wave_starts_with).uppercase(), style = HiFiType.SectionCaps)
                Text(
                    text = listOfNotNull(next.title, next.artists.firstOrNull()?.name).joinToString(" · "),
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.02).em,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlassCircleButton(onClick = onDislike, contentDescription = stringResource(R.string.cd_ne_nravitsya), size = 40.dp) {
                    Icon(Icons.Rounded.HeartBroken, contentDescription = null, tint = palette.textPrimary.copy(alpha = 0.86f), modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    TrackHeadline(
                        title = shown.title ?: stringResource(R.string.bez_nazvaniya),
                        fontSize = 19.sp,
                        explicit = shown.showsExplicit,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.toAlbum(shown)
                    )
                    Text(
                        text = shown.artists.joinToString { it.name ?: "" },
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.toArtist(shown)
                    )
                }
                GlassCircleButton(onClick = onLike, contentDescription = stringResource(R.string.cd_nravitsya), size = 40.dp) {
                    Icon(
                        if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isLiked) palette.love else palette.textPrimary.copy(alpha = 0.86f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WaveShelf(
    state: WaveShelfState,
    shimmer: Boolean,
    onOpenPlayer: (() -> Unit)?,
    onClick: (TrackDetailsDto) -> Unit,
    horizontalPadding: Dp,
    cardSize: Dp
) {
    Column {
        Spacer(Modifier.height(6.dp))
        HiFiSectionHeader(
            text = stringResource(R.string.wave_next_up),
            modifier = Modifier.padding(start = horizontalPadding, end = (horizontalPadding - 8.dp).coerceAtLeast(0.dp))
        ) {
            if (onOpenPlayer != null) {
                HiFiTextAction(text = stringResource(R.string.wave_player), onClick = onOpenPlayer)
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = HiFi.palette.textSecondary, modifier = Modifier.size(18.dp))
            } else {
                Spacer(Modifier.height(44.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        if (state.loading) {
            SkeletonRow(cardSize, horizontalPadding, animated = shimmer && !LocalHiFiLite.current)
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.shelf, key = { it.idString }, contentType = { "up_next" }) { track ->
                    UpNextCard(track, cardSize) { onClick(track) }
                }
            }
        }
    }
}

@Composable
private fun UpNextCard(track: TrackDetailsDto, size: Dp, onClick: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .width(size)
            .hifiPress(onClick)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context).cover(track.coverUri, CoverSize.Medium).crossfade(true).build(),
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .hifiSoftShadow(RoundedCornerShape(14.dp), 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(HiFi.palette.placeholder)
        )
        Spacer(Modifier.height(8.dp))
        TrackTitleLine(track.title ?: stringResource(R.string.bez_nazvaniya), track.showsExplicit, 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(track.artists.joinToString { it.name ?: "" }, color = HiFi.palette.textSecondary, fontSize = 13.sp, lineHeight = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SkeletonRow(cardSize: Dp, horizontalPadding: Dp, animated: Boolean) {
    val loadingText = stringResource(R.string.wave_loading)
    val isDark = HiFi.palette.isDark
    val phase: State<Float>? = if (animated) {
        rememberInfiniteTransition(label = "wave_skeleton").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
            label = "wave_skeleton_phase"
        )
    } else null
    val shimmerTone = if (isDark) Color.White else Color(0xFF11141C)
    val base = remember(isDark) { shimmerTone.copy(alpha = 0.06f) }
    val bright = remember(isDark) { shimmerTone.copy(alpha = if (isDark) 0.14f else 0.12f) }
    val count = (((currentWindowSizeDp().widthDp.dp - horizontalPadding) / (cardSize + 12.dp)).toInt() + 1).coerceIn(3, 8)
    Row(
        modifier = Modifier
            .padding(start = horizontalPadding)
            .semantics { contentDescription = loadingText },
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(count) {
            Column(Modifier.width(cardSize)) {
                SkeletonBlock(Modifier.size(cardSize), 14.dp, phase, base, bright)
                Spacer(Modifier.height(11.dp))
                SkeletonBlock(Modifier.width(cardSize * 0.72f).height(12.dp), 6.dp, phase, base, bright)
                Spacer(Modifier.height(7.dp))
                SkeletonBlock(Modifier.width(cardSize * 0.48f).height(10.dp), 5.dp, phase, base, bright)
                Spacer(Modifier.height(3.dp))
            }
        }
    }
}

@Composable
private fun SkeletonBlock(modifier: Modifier, radius: Dp, phase: State<Float>?, base: Color, bright: Color) {
    Box(
        modifier.drawWithCache {
            val r = CornerRadius(radius.toPx())
            val w = size.width
            onDrawBehind {
                val p = phase?.value
                if (p == null) {
                    drawRoundRect(base, cornerRadius = r)
                } else {
                    val x = -w + p * 3f * w
                    drawRoundRect(
                        Brush.linearGradient(listOf(base, bright, base), start = Offset(x, 0f), end = Offset(x + w, 0f)),
                        cornerRadius = r
                    )
                }
            }
        }
    )
}
