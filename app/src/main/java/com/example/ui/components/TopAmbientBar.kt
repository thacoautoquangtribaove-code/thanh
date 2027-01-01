package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LauncherSettings
import com.example.data.model.NetworkState
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.util.VietnameseLunarCalendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TopAmbientBar(
  clockMillis: Long,
  settings: LauncherSettings,
  networkState: NetworkState,
  isCompact: Boolean,
  isSettingsActive: Boolean,
  onNetworkClick: () -> Unit,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = MaterialTheme.colorScheme.primary
  val timePattern =
    when {
      settings.use24HourClock && settings.showSeconds -> "HH:mm:ss"
      settings.use24HourClock -> "HH:mm"
      settings.showSeconds -> "h:mm:ss a"
      else -> "h:mm a"
    }
  val dayKey = clockMillis / 60_000L
  val solarDateText =
    remember(dayKey) { VietnameseLunarCalendar.formatSolarDateVietnamese(clockMillis) }
  val lunarDateText =
    remember(dayKey) { VietnameseLunarCalendar.fromEpochMillis(clockMillis).formatVietnamese() }
  val timeText =
    remember(clockMillis / 1_000L, timePattern) {
      SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(clockMillis))
    }

  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Unified Clock + Solar Date + Vietnamese Lunar Date glass card
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 16.dp),
      modifier =
        Modifier.weight(1f, fill = false)
          .clip(RoundedCornerShape(20.dp))
          .background(SurfaceGlass.copy(alpha = 0.72f))
          .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
          .padding(horizontal = if (isCompact) 14.dp else 20.dp, vertical = if (isCompact) 9.dp else 12.dp),
    ) {
      Text(
        text = timeText,
        style =
          if (isCompact) MaterialTheme.typography.headlineMedium
          else MaterialTheme.typography.displayLarge,
        color = TextPrimary,
        maxLines = 1,
      )
      Box(
        modifier =
          Modifier.width(1.dp)
            .height(if (isCompact) 30.dp else 42.dp)
            .background(BorderSubtle)
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = solarDateText,
          style =
            if (isCompact) MaterialTheme.typography.titleSmall
            else MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${stringResource(R.string.date_lunar_prefix)}: $lunarDateText",
          style =
            if (isCompact) MaterialTheme.typography.labelMedium
            else MaterialTheme.typography.bodyMedium,
          color = accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    // Minimal top-right: ONLY Wi-Fi status pill + Settings (QS Panel toggle)
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp),
    ) {
      NetworkStatusPill(
        networkState = networkState,
        showLabel = !isCompact,
        onClick = onNetworkClick,
      )

      AmbientIconPill(
        icon = Icons.Rounded.Settings,
        contentDescription = stringResource(R.string.cd_open_settings),
        onClick = onSettingsClick,
        highlighted = isSettingsActive,
        testTag = "top_settings_button",
      )
    }
  }
}

@Composable
private fun NetworkStatusPill(
  networkState: NetworkState,
  showLabel: Boolean,
  onClick: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  val borderColor by
    animateColorAsState(if (isFocused) accent else BorderSubtle, label = "net_border")

  val (icon, labelRes, tint) =
    when (networkState) {
      NetworkState.ETHERNET ->
        Triple(Icons.Rounded.SettingsEthernet, R.string.status_ethernet, StatusGreen)
      NetworkState.WIFI -> Triple(Icons.Rounded.Wifi, R.string.status_wifi, StatusGreen)
      NetworkState.OFFLINE -> Triple(Icons.Rounded.WifiOff, R.string.status_offline, StatusRed)
    }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .height(48.dp)
        .clip(CircleShape)
        .background(SurfaceGlass.copy(alpha = 0.78f))
        .border(if (isFocused) 2.dp else 1.dp, borderColor, CircleShape)
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .testTag("top_network_button")
        .padding(horizontal = if (showLabel) 14.dp else 13.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = stringResource(R.string.cd_network_status),
      tint = tint,
      modifier = Modifier.size(18.dp),
    )
    if (showLabel) {
      Text(
        text = stringResource(labelRes),
        style = MaterialTheme.typography.labelLarge,
        color = TextPrimary,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun AmbientIconPill(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  val active = isFocused || highlighted
  val bg by
    animateColorAsState(if (active) accent else SurfaceGlass.copy(alpha = 0.78f), label = "pill_bg")
  val border by
    animateColorAsState(if (active) accent else BorderSubtle, label = "pill_border")
  val tint by
    animateColorAsState(
      if (active) MaterialTheme.colorScheme.onPrimary else TextPrimary,
      label = "pill_tint",
    )

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .clip(CircleShape)
        .background(bg)
        .border(1.dp, border, CircleShape)
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(22.dp),
    )
  }
}
