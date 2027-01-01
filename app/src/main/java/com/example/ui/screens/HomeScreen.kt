package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.data.AppCatalogRepository
import com.example.data.model.DockSize
import com.example.data.model.LauncherApp
import com.example.data.model.TvChannel
import com.example.ui.LauncherUiState
import com.example.ui.components.DockAppTile
import com.example.ui.components.DockChannelTile
import com.example.ui.components.TopAmbientBar
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.SurfaceGlass
import kotlin.math.abs

@Composable
fun HomeScreen(
  uiState: LauncherUiState,
  clockMillis: Long,
  repository: AppCatalogRepository,
  isQsPanelOpen: Boolean,
  onLaunchApp: (LauncherApp) -> Unit,
  onAppMenu: (LauncherApp) -> Unit,
  onAppFocused: (LauncherApp) -> Unit,
  onLaunchChannel: (TvChannel) -> Unit,
  onChannelEdit: (TvChannel) -> Unit,
  onChannelFocused: (TvChannel) -> Unit,
  onNetworkClick: () -> Unit,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val density = LocalDensity.current

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompact = maxWidth < 600.dp
    val pad = if (isCompact) 16.dp else 32.dp
    val dockTileHeight =
      when (uiState.settings.dockSize) {
        DockSize.COMPACT -> if (isCompact) 66.dp else 80.dp
        DockSize.MEDIUM -> if (isCompact) 78.dp else 98.dp
        DockSize.LARGE -> if (isCompact) 90.dp else 118.dp
      }
    val maxLiftPx = with(density) { (if (isCompact) 18.dp else 26.dp).toPx() }
    val hasChannels = uiState.settings.showChannelsOnDock && uiState.tvChannels.isNotEmpty()

    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(
            top = if (isCompact) 10.dp else 20.dp,
            bottom = if (isCompact) 14.dp else 26.dp,
          ),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Minimal top bar: Unified Clock + Solar/Lunar Date (left), ONLY Wi-Fi & Settings (right)
      TopAmbientBar(
        clockMillis = clockMillis,
        settings = uiState.settings,
        networkState = uiState.networkState,
        isCompact = isCompact,
        isSettingsActive = isQsPanelOpen,
        onNetworkClick = onNetworkClick,
        onSettingsClick = onSettingsClick,
        modifier = Modifier.padding(horizontal = pad),
      )

      // Pure wallpaper canvas above a single clean floating horizontal pop-up dock
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = if (isCompact) 12.dp else 24.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(SurfaceGlass.copy(alpha = 0.72f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(30.dp)),
      ) {
        if (uiState.isLoading && uiState.dockApps.isEmpty() && !hasChannels) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth().height(dockTileHeight + 68.dp),
          ) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(32.dp),
            )
          }
        } else {
          LazyRow(
            state = listState,
            contentPadding =
              PaddingValues(
                start = 28.dp,
                end = 28.dp,
                top = if (isCompact) 32.dp else 42.dp,
                bottom = 22.dp,
              ),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 18.dp else 24.dp),
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth(),
          ) {
            // 1. Installed Apps (Pinned first -> Recent -> TV-native -> Alphabetical)
            items(
              items = uiState.dockApps,
              key = { "app_${it.packageName}" },
            ) { app ->
              val itemKey = "app_${app.packageName}"
              DockAppTile(
                app = app,
                repository = repository,
                cardStyle = uiState.settings.cardStyle,
                tileHeight = dockTileHeight,
                showLabel = uiState.settings.showLabels,
                onClick = { onLaunchApp(app) },
                onLongClick = { onAppMenu(app) },
                onFocused = { onAppFocused(app) },
                modifier = Modifier.popUpDockItem(listState, itemKey, maxLiftPx),
              )
            }

            // 2. TV Channels (shown directly on dock only when user has added channels)
            if (hasChannels) {
              item(key = "dock_divider") {
                Box(
                  modifier =
                    Modifier.padding(horizontal = 4.dp, vertical = 14.dp)
                      .width(1.dp)
                      .height((dockTileHeight - 28.dp).coerceAtLeast(34.dp))
                      .background(BorderSubtle)
                )
              }

              items(
                items = uiState.tvChannels,
                key = { "ch_${it.id}" },
              ) { channel ->
                val itemKey = "ch_${channel.id}"
                DockChannelTile(
                  channel = channel,
                  tileHeight = dockTileHeight,
                  showLabel = uiState.settings.showLabels,
                  onClick = { onLaunchChannel(channel) },
                  onLongClick = { onChannelEdit(channel) },
                  onFocused = { onChannelFocused(channel) },
                  modifier = Modifier.popUpDockItem(listState, itemKey, maxLiftPx),
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Pure GPU matrix-only pop-up wave effect ("nổi lên") when scrolling horizontally across the dock:
 * center items lift boldly upward and scale forward while outer items settle softly back.
 * Zero offscreen alpha/shadow passes for smooth 60fps performance on 32-bit ARMv7 TV GPUs.
 */
private fun Modifier.popUpDockItem(
  listState: LazyListState,
  itemKey: Any,
  maxLiftPx: Float,
): Modifier =
  graphicsLayer {
    val layoutInfo = listState.layoutInfo
    val visibleItems = layoutInfo.visibleItemsInfo
    val viewportWidth = layoutInfo.viewportSize.width
    if (viewportWidth <= 0) return@graphicsLayer

    var itemOffset = 0
    var itemSize = 0
    var found = false
    for (i in visibleItems.indices) {
      val info = visibleItems[i]
      if (info.key == itemKey) {
        itemOffset = info.offset
        itemSize = info.size
        found = true
        break
      }
    }
    if (!found) return@graphicsLayer

    val viewportCenter = layoutInfo.viewportStartOffset + viewportWidth * 0.5f
    val itemCenter = itemOffset + itemSize * 0.5f
    val radius = (viewportWidth * 0.48f).coerceAtLeast(1f)
    val distance = (abs(itemCenter - viewportCenter) / radius).coerceIn(0f, 1f)

    // Smooth quadratic pop-up curve: 1.0 at center peak -> 0.0 toward edges
    val t = 1f - distance
    val lift = t * t * (3f - 2f * t) // smoothstep easing

    translationY = -lift * maxLiftPx
    val popScale = 0.88f + 0.26f * lift // scales cleanly from 0.88x up to 1.14x
    scaleX = popScale
    scaleY = popScale
  }
