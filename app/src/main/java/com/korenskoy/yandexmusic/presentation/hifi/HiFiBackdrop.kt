package com.korenskoy.yandexmusic.presentation.hifi

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.korenskoy.yandexmusic.utils.CoverSize
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private object GrainTexture {
    private const val SIZE = 96
    val bitmap: ImageBitmap by lazy {
        val random = Random(7)
        val pixels = IntArray(SIZE * SIZE) {
            val alpha = random.nextInt(0x38)
            val v = if (random.nextBoolean()) 0xFF else 0x00
            (alpha shl 24) or (v shl 16) or (v shl 8) or v
        }
        Bitmap.createBitmap(pixels, SIZE, SIZE, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
    val brush: ShaderBrush by lazy {
        ShaderBrush(ImageShader(bitmap, TileMode.Repeated, TileMode.Repeated))
    }
}

fun Modifier.hifiGrain(enabled: Boolean, alpha: Float = 0.5f): Modifier = if (!enabled) this else drawWithCache {
    val brush = GrainTexture.brush
    onDrawWithContent {
        drawContent()
        drawRect(brush, alpha = alpha)
    }
}

@Composable
fun HiFiBackdrop(
    modifier: Modifier = Modifier,
    tint: ArtworkTint = LocalArtworkTint.current,
    coverUrl: String? = null,
    glowCenter: Offset = Offset(0.5f, 0.24f),
    intensity: Float = 1f,
    bottomFade: Boolean = true
) {
    val lite = LocalHiFiLite.current
    val palette = HiFi.palette
    val liveBlur = !lite && coverUrl != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val auraTransition = rememberInfiniteTransition(label = "hifi_backdrop_drift")
    val phase by auraTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hifi_backdrop_phase"
    )
    val radiusScale by auraTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hifi_backdrop_radius"
    )
    val sheen by auraTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hifi_backdrop_sheen"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.ground)
    ) {
        if (liveBlur) {
            val context = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(coverUrl)
                    .size(CoverSize.Small.px)
                    .memoryCacheKey(CoverSize.Small.memoryKey(coverUrl))
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = (if (palette.isDark) 0.55f else 0.20f) * intensity
                        val driftX = if (!lite) 0.04f * cos(phase * 0.5f) else 0f
                        val driftY = if (!lite) 0.03f * sin(phase * 0.5f) else 0f
                        translationX = size.width * driftX
                        translationY = size.height * driftY
                        scaleX = 1.12f
                        scaleY = 1.12f
                    }
                    .blur(48.dp, BlurredEdgeTreatment.Rectangle)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    if (size.width <= 0f || size.height <= 0f) return@drawBehind
                    val maxDim = max(size.width, size.height)
                    val animated = !lite
                    val t = if (animated) phase else 0f
                    val rScale = if (animated) radiusScale else 1f

                    val c1 = Offset(
                        x = size.width * (glowCenter.x + if (animated) 0.36f * cos(t) else 0f),
                        y = size.height * (glowCenter.y + if (animated) 0.24f * sin(t) else 0f)
                    )
                    val c2 = Offset(
                        x = size.width * (0.5f - if (animated) 0.40f * cos(t * 0.85f + 1.3f) else 0.2f),
                        y = size.height * (0.58f + if (animated) 0.26f * sin(t * 0.72f + 0.6f) else 0f)
                    )
                    val c3 = Offset(
                        x = size.width * (0.5f + if (animated) 0.32f * sin(t * 0.6f + 2.4f) else 0f),
                        y = size.height * (0.78f - if (animated) 0.22f * cos(t * 0.55f) else 0f)
                    )

                    val glowAlpha = if (palette.isDark) {
                        if (liveBlur) 0.36f else 0.62f
                    } else {
                        if (liveBlur) 0.18f else 0.28f
                    }
                    val secondAlpha = if (palette.isDark) 0.46f else 0.20f

                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(
                                tint.primary.copy(alpha = glowAlpha * intensity),
                                tint.primary.copy(alpha = glowAlpha * 0.25f * intensity),
                                Color.Transparent
                            ),
                            center = c1,
                            radius = maxDim * 0.72f * rScale
                        )
                    )
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(
                                tint.secondary.copy(alpha = secondAlpha * intensity),
                                Color.Transparent
                            ),
                            center = c2,
                            radius = maxDim * 0.62f / rScale.coerceAtLeast(0.6f)
                        )
                    )
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(
                                tint.primary.copy(alpha = secondAlpha * 0.65f * intensity),
                                Color.Transparent
                            ),
                            center = c3,
                            radius = maxDim * 0.50f * (0.85f + 0.25f * sin(t))
                        )
                    )
                    if (animated) {
                        drawRect(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (palette.isDark) 0.045f else 0.10f),
                                    Color.Transparent
                                ),
                                start = Offset(size.width * (sheen - 0.55f), 0f),
                                end = Offset(size.width * (sheen + 0.55f), size.height)
                            )
                        )
                    }
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                palette.ground.copy(alpha = if (palette.isDark) 0.72f else 0.58f)
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.42f),
                            radius = maxDim * 0.92f
                        )
                    )
                    if (bottomFade) {
                        drawRect(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.62f to Color.Transparent,
                                1f to palette.ground.copy(alpha = if (palette.isDark) 0.88f else 0.84f)
                            )
                        )
                    }
                }
                .hifiGrain(enabled = !lite, alpha = if (palette.isDark) 0.45f else 0.18f)
        )
    }
}
