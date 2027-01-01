package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CardStyle
import com.example.data.model.DockSize
import com.example.data.model.LauncherSettings
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSolid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun QuickSettingsPanel(
  visible: Boolean,
  settings: LauncherSettings,
  isAccessibilityRunning: Boolean,
  channelCount: Int,
  hiddenCount: Int,
  onDismiss: () -> Unit,
  onVoiceSearch: () -> Unit,
  onSearchApps: () -> Unit,
  onRefreshApps: () -> Unit,
  onCardStyleChange: (CardStyle) -> Unit,
  onDockSizeChange: (DockSize) -> Unit,
  onShowChannelsChange: (Boolean) -> Unit,
  onShowLabelsChange: (Boolean) -> Unit,
  onRemoteSearchChange: (Boolean) -> Unit,
  onOpenAccessibility: () -> Unit,
  onOpenChannels: () -> Unit,
  onOpenHiddenApps: () -> Unit,
  onOpenFullSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  val accent = MaterialTheme.colorScheme.primary

  Box(modifier = modifier.fillMaxSize()) {
    // Scrim backdrop to dismiss QS panel on outside tap
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = onDismiss,
            )
            .testTag("qs_panel_scrim")
      )
    }

    // Compact frosted-glass Quick Settings Panel anchored top-right
    AnimatedVisibility(
      visible = visible,
      enter =
        fadeIn() +
          scaleIn(
            initialScale = 0.9f,
            transformOrigin = TransformOrigin(1f, 0f),
          ),
      exit =
        fadeOut() +
          scaleOut(
            targetScale = 0.92f,
            transformOrigin = TransformOrigin(1f, 0f),
          ),
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(top = 78.dp, end = 24.dp, start = 16.dp, bottom = 16.dp),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier =
          Modifier.widthIn(min = 290.dp, max = 356.dp)
            .shadow(24.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceSolid.copy(alpha = 0.94f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("qs_panel"),
      ) {
        // Header + close button
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(R.string.qs_title),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          AmbientIconPill(
            icon = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close),
            onClick = onDismiss,
            testTag = "qs_close_button",
          )
        }

        // Quick Action Row (Voice, Search, Refresh)
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          QsQuickActionButton(
            icon = Icons.Rounded.Mic,
            label = stringResource(R.string.qs_voice),
            onClick = {
              onDismiss()
              onVoiceSearch()
            },
            modifier = Modifier.weight(1f),
            testTag = "qs_voice_button",
          )
          QsQuickActionButton(
            icon = Icons.Rounded.Search,
            label = stringResource(R.string.qs_search),
            onClick = {
              onDismiss()
              onSearchApps()
            },
            modifier = Modifier.weight(1f),
            testTag = "qs_search_button",
          )
          QsQuickActionButton(
            icon = Icons.Rounded.Refresh,
            label = stringResource(R.string.qs_refresh),
            onClick = {
              onRefreshApps()
              onDismiss()
            },
            modifier = Modifier.weight(1f),
            testTag = "qs_refresh_button",
          )
        }

        HorizontalDivider(color = BorderSubtle)

        // Icon Shape quick selector (Vuông / Tròn / Chữ nhật)
        Text(
          text = stringResource(R.string.setting_card_style),
          style = MaterialTheme.typography.labelLarge,
          color = TextSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          CardStyle.entries.forEach { style ->
            val selected = settings.cardStyle == style
            QsSegmentChip(
              label = stringResource(style.labelRes),
              selected = selected,
              onClick = { onCardStyleChange(style) },
              modifier = Modifier.weight(1f),
              testTag = "qs_shape_${style.id}",
            )
          }
        }

        // Dock Size quick selector (Gọn / Vừa / Lớn)
        Text(
          text = stringResource(R.string.setting_dock_size),
          style = MaterialTheme.typography.labelLarge,
          color = TextSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          DockSize.entries.forEach { size ->
            val selected = settings.dockSize == size
            QsSegmentChip(
              label = stringResource(size.labelRes),
              selected = selected,
              onClick = { onDockSizeChange(size) },
              modifier = Modifier.weight(1f),
              testTag = "qs_dock_${size.id}",
            )
          }
        }

        // Compact switches
        QsToggleRow(
          label = stringResource(R.string.setting_show_channels_dock),
          checked = settings.showChannelsOnDock,
          onCheckedChange = onShowChannelsChange,
          testTag = "qs_toggle_channels",
        )
        QsToggleRow(
          label = stringResource(R.string.setting_show_labels),
          checked = settings.showLabels,
          onCheckedChange = onShowLabelsChange,
          testTag = "qs_toggle_labels",
        )
        QsToggleRow(
          label = stringResource(R.string.qs_remote_voice_toggle),
          checked = settings.remoteSearchToVoice,
          onCheckedChange = onRemoteSearchChange,
          testTag = "qs_toggle_remote_voice",
        )

        HorizontalDivider(color = BorderSubtle)

        // Live Accessibility status shortcut
        val statusColor = if (isAccessibilityRunning) StatusGreen else StatusAmber
        QsNavRow(
          icon = Icons.Rounded.AccessibilityNew,
          label = stringResource(R.string.qs_accessibility),
          badge =
            stringResource(
              if (isAccessibilityRunning) R.string.accessibility_status_active
              else R.string.accessibility_status_inactive
            ),
          badgeColor = statusColor,
          onClick = {
            onDismiss()
            onOpenAccessibility()
          },
          testTag = "qs_accessibility_row",
        )
        QsNavRow(
          icon = Icons.Rounded.LiveTv,
          label = stringResource(R.string.channels_title),
          badge = channelCount.toString(),
          badgeColor = accent,
          onClick = {
            onDismiss()
            onOpenChannels()
          },
          testTag = "qs_channels_row",
        )
        QsNavRow(
          icon = Icons.Rounded.VisibilityOff,
          label = stringResource(R.string.setting_hidden_apps),
          badge = hiddenCount.toString(),
          badgeColor = TextSecondary,
          onClick = {
            onDismiss()
            onOpenHiddenApps()
          },
          testTag = "qs_hidden_row",
        )
        QsNavRow(
          icon = Icons.Rounded.Tune,
          label = stringResource(R.string.qs_all_settings),
          badge = null,
          badgeColor = accent,
          onClick = {
            onDismiss()
            onOpenFullSettings()
          },
          testTag = "qs_full_settings_row",
        )
      }
    }
  }
}

@Composable
private fun QsQuickActionButton(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(if (isFocused) accent else SurfaceElevated)
        .border(1.dp, if (isFocused) accent else BorderSubtle, RoundedCornerShape(14.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag)
        .padding(vertical = 10.dp, horizontal = 6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (isFocused) MaterialTheme.colorScheme.onPrimary else accent,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (isFocused) MaterialTheme.colorScheme.onPrimary else TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun QsSegmentChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  val bg by
    animateColorAsState(
      when {
        selected -> accent
        isFocused -> accent.copy(alpha = 0.24f)
        else -> SurfaceElevated
      },
      label = "qs_chip_bg",
    )
  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .height(42.dp)
        .clip(CircleShape)
        .background(bg)
        .border(
          if (isFocused && !selected) 1.5.dp else 1.dp,
          if (isFocused || selected) accent else BorderSubtle,
          CircleShape,
        )
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag)
        .padding(horizontal = 6.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) MaterialTheme.colorScheme.onPrimary else TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun QsToggleRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(SurfaceElevated.copy(alpha = 0.85f))
        .border(
          if (isFocused) 1.5.dp else 0.dp,
          if (isFocused) accent else Color.Transparent,
          RoundedCornerShape(12.dp),
        )
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Switch) { onCheckedChange(!checked) }
        .testTag(testTag)
        .padding(horizontal = 12.dp, vertical = 4.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f).padding(end = 8.dp),
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
          checkedTrackColor = accent,
        ),
    )
  }
}

@Composable
private fun QsNavRow(
  icon: ImageVector,
  label: String,
  badge: String?,
  badgeColor: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (isFocused) accent.copy(alpha = 0.2f) else SurfaceElevated.copy(alpha = 0.85f))
        .border(
          if (isFocused) 1.5.dp else 0.dp,
          if (isFocused) accent else Color.Transparent,
          RoundedCornerShape(12.dp),
        )
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag)
        .padding(horizontal = 12.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      if (!badge.isNullOrBlank()) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          color = badgeColor,
          maxLines = 1,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = TextSecondary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
