package com.korenskoy.yandexmusic.presentation.main.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korenskoy.yandexmusic.R
import com.korenskoy.yandexmusic.presentation.hifi.HiFi
import com.korenskoy.yandexmusic.presentation.hifi.HiFiMotion
import com.korenskoy.yandexmusic.presentation.hifi.hifiSoftShadow

enum class MainTab(@param:StringRes val title: Int, val icon: ImageVector, val route: String) {
    HOME(R.string.tab_wave, Icons.Rounded.Waves, "home"),
    SEARCH(R.string.tab_search, Icons.Rounded.Search, "search"),
    LIBRARY(R.string.tab_music, Icons.Rounded.LibraryMusic, "library"),
    RADIO(R.string.tab_radio, Icons.Rounded.Radio, "radio"),
    CAR(R.string.tab_car, Icons.Rounded.DirectionsCar, "car")
}

private val BarShape = RoundedCornerShape(30.dp)
private val IndicatorShape = RoundedCornerShape(25.dp)

@Composable
private fun Modifier.glassBar(): Modifier {
    val palette = HiFi.palette
    val border = if (palette.isDark) Color.White.copy(alpha = 0.16f) else palette.glassBorder
    return this
        .hifiSoftShadow(
            BarShape,
            18.dp,
            color = if (palette.isDark) Color.Black.copy(alpha = 0.42f) else Color(0xFF11141C).copy(alpha = 0.14f)
        )
        .clip(BarShape)
        .background(palette.barFill)
        .border(1.dp, border, BarShape)
}

@Composable
fun FloatingGlassBottomBar(
    currentRoute: String,
    onNavigate: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    fixedTabHeight: Dp? = null
) {
    val palette = HiFi.palette
    val windowSize = com.korenskoy.yandexmusic.utils.currentWindowSizeDp()
    val scaleFactor = if (fixedTabHeight != null) 1f else (windowSize.widthDp / 400f).coerceIn(0.9f, 1.2f)
    val tabs = MainTab.entries
    val activeIndex = tabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val tabHeight = fixedTabHeight ?: (54.dp * scaleFactor).coerceIn(50.dp, 62.dp)
    val indicatorFill = if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF11141C).copy(alpha = 0.10f)
    val indicatorBorder = if (palette.isDark) Color.White.copy(alpha = 0.24f) else Color(0xFF11141C).copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassBar()
            .padding(5.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(tabHeight)) {
            val tabWidth = maxWidth / tabs.size
            val indicatorX by animateDpAsState(tabWidth * activeIndex, HiFiMotion.spring(), label = "tab_indicator")
            Box(
                modifier = Modifier
                    .offset { IntOffset(indicatorX.roundToPx(), 0) }
                    .width(tabWidth)
                    .height(tabHeight)
                    .clip(IndicatorShape)
                    .background(indicatorFill)
                    .border(1.dp, indicatorBorder, IndicatorShape)
            )
            Row(Modifier.fillMaxWidth().height(tabHeight)) {
                tabs.forEach { tab ->
                    TabItem(
                        tab = tab,
                        selected = tab.route == currentRoute,
                        scaleFactor = scaleFactor,
                        modifier = Modifier.weight(1f).height(tabHeight),
                        onClick = { onNavigate(tab) }
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingGlassDock(
    currentRoute: String,
    onNavigate: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    player: @Composable () -> Unit
) {
    val widthDp = com.korenskoy.yandexmusic.utils.currentWindowSizeDp().widthDp
    Row(
        modifier = modifier.fillMaxWidth().height(DockHeight),
        horizontalArrangement = Arrangement.spacedBy(DockGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FloatingGlassBottomBar(
            currentRoute = currentRoute,
            onNavigate = onNavigate,
            modifier = Modifier.width(dockTabsWidth(widthDp).dp),
            fixedTabHeight = DockHeight - 10.dp
        )
        Box(Modifier.weight(1f)) { player() }
    }
}

@Composable
fun DockScrim(modifier: Modifier = Modifier) {
    val scrim = HiFi.palette.ground.copy(alpha = 0.90f)
    val navigationBar = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
    Box(
        modifier
            .fillMaxWidth()
            .height(navigationBar + DockClearance + 36.dp)
            .background(Brush.verticalGradient(0f to Color.Transparent, 0.45f to scrim, 1f to scrim))
    )
}

internal fun dockTabsWidth(windowWidthDp: Int): Int = when {
    windowWidthDp >= 960 -> 430
    else -> minOf(330, (windowWidthDp * 0.52f).toInt())
}

val DockHeight = 62.dp
val DockBottomGap = 10.dp
private val DockGap = 12.dp
val DockClearance = DockHeight + DockBottomGap + 12.dp

@Composable
private fun TabItem(tab: MainTab, selected: Boolean, scaleFactor: Float, modifier: Modifier, onClick: () -> Unit) {
    val palette = HiFi.palette
    val iconColor by animateColorAsState(
        if (selected) palette.textPrimary else palette.textPrimary.copy(alpha = 0.56f),
        HiFiMotion.standard(),
        label = "tab_icon_${tab.route}"
    )
    val iconSize: Dp = 23.dp * scaleFactor
    Box(
        modifier = modifier
            .clip(IndicatorShape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = tab.icon, contentDescription = stringResource(tab.title), tint = iconColor, modifier = Modifier.size(iconSize))
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(tab.title),
                color = if (selected) palette.textPrimary else palette.textPrimary.copy(alpha = 0.62f),
                fontSize = (10.5f * scaleFactor).sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }
}
