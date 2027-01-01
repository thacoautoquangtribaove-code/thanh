package com.example.ui.screens

import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsVoice
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AccentOption
import com.example.data.model.CardStyle
import com.example.data.model.DockSize
import com.example.data.model.ExtraRemapKey
import com.example.data.model.LauncherSettings
import com.example.data.model.VoiceTarget
import com.example.data.model.WallpaperOption
import com.example.ui.components.AmbientIconPill
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.primaryColor
import java.io.File
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
  settings: LauncherSettings,
  hiddenCount: Int,
  channelCount: Int,
  isAccessibilityRunning: Boolean,
  onSelectWallpaper: (WallpaperOption) -> Unit,
  onPickCustomWallpaper: (Uri) -> Unit,
  onDimmerChange: (Float) -> Unit,
  onAccentChange: (AccentOption) -> Unit,
  onCardStyleChange: (CardStyle) -> Unit,
  onDockSizeChange: (DockSize) -> Unit,
  onShowChannelsOnDockChange: (Boolean) -> Unit,
  onShowLabelsChange: (Boolean) -> Unit,
  onClock24hChange: (Boolean) -> Unit,
  onShowSecondsChange: (Boolean) -> Unit,
  onRemoteSearchToVoiceChange: (Boolean) -> Unit,
  onVoiceTargetChange: (VoiceTarget) -> Unit,
  onExtraRemapKeyChange: (ExtraRemapKey) -> Unit,
  onOpenAccessibilitySettings: () -> Unit,
  onTestVoiceSearch: () -> Unit,
  onOpenVoiceInputSettings: () -> Unit,
  onOpenChannels: () -> Unit,
  onOpenHiddenApps: () -> Unit,
  onOpenHomeSettings: () -> Unit,
  onOpenSystemSetting: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  // Zero-permission Android Photo Picker
  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) onPickCustomWallpaper(uri)
    }

  val accent = MaterialTheme.colorScheme.primary

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompact = maxWidth < 600.dp
    val pad = if (isCompact) 18.dp else 36.dp

    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 920.dp).align(Alignment.TopCenter),
      contentPadding =
        PaddingValues(
          start = pad,
          end = pad,
          top = if (isCompact) 12.dp else 20.dp,
          bottom = 40.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Header
      item(key = "header") {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AmbientIconPill(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBack,
            testTag = "settings_back_button",
          )
          Column {
            Text(
              text = stringResource(R.string.settings_title),
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
            )
            Text(
              text = stringResource(R.string.settings_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      }

      // Wallpaper section
      item(key = "wallpaper_section") {
        SettingsCard(title = stringResource(R.string.settings_section_wallpaper)) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val bundled =
              listOf(WallpaperOption.AURORA, WallpaperOption.CINEMA, WallpaperOption.DUSK)
            items(bundled) { option ->
              WallpaperChoiceTile(
                option = option,
                selected = settings.wallpaper == option,
                customPath = null,
                onClick = { onSelectWallpaper(option) },
              )
            }
            if (settings.customWallpaperPath != null) {
              item(key = "custom_existing") {
                WallpaperChoiceTile(
                  option = WallpaperOption.CUSTOM,
                  selected = settings.wallpaper == WallpaperOption.CUSTOM,
                  customPath = settings.customWallpaperPath,
                  onClick = { onSelectWallpaper(WallpaperOption.CUSTOM) },
                )
              }
            }
            item(key = "pick_photo") {
              PickWallpaperTile(
                onClick = {
                  photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                }
              )
            }
          }

          Spacer(Modifier.height(14.dp))

          // Dimmer slider
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.setting_dimmer),
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
            Text(
              text = "${(settings.dimmerAlpha * 100).roundToInt()}%",
              style = MaterialTheme.typography.labelLarge,
              color = accent,
            )
          }
          Slider(
            value = settings.dimmerAlpha,
            onValueChange = onDimmerChange,
            valueRange = 0.15f..0.78f,
            colors =
              SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = BorderSubtle,
              ),
            modifier = Modifier.testTag("settings_dimmer_slider"),
          )
        }
      }

      // Appearance & Card style
      item(key = "appearance_section") {
        SettingsCard(title = stringResource(R.string.settings_section_appearance)) {
          Text(
            text = stringResource(R.string.setting_accent),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(AccentOption.entries) { opt ->
              val selected = settings.accent == opt
              FilterChip(
                selected = selected,
                onClick = { onAccentChange(opt) },
                leadingIcon = {
                  Box(
                    modifier =
                      Modifier.size(16.dp)
                        .clip(CircleShape)
                        .background(opt.primaryColor())
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (selected) {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(11.dp),
                      )
                    }
                  }
                },
                label = { Text(stringResource(opt.labelRes)) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceGlass,
                    labelColor = TextSecondary,
                    selectedContainerColor = opt.primaryColor().copy(alpha = 0.22f),
                    selectedLabelColor = TextPrimary,
                  ),
                modifier = Modifier.height(48.dp).testTag("accent_${opt.id}"),
              )
            }
          }

          Spacer(Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.setting_card_style),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CardStyle.entries.forEach { style ->
              FilterChip(
                selected = settings.cardStyle == style,
                onClick = { onCardStyleChange(style) },
                label = { Text(stringResource(style.labelRes)) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceGlass,
                    labelColor = TextSecondary,
                    selectedContainerColor = accent,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.height(48.dp).testTag("card_style_${style.id}"),
              )
            }
          }

          Spacer(Modifier.height(12.dp))
          Text(
            text = stringResource(R.string.setting_dock_size),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DockSize.entries.forEach { size ->
              FilterChip(
                selected = settings.dockSize == size,
                onClick = { onDockSizeChange(size) },
                label = { Text(stringResource(size.labelRes)) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceGlass,
                    labelColor = TextSecondary,
                    selectedContainerColor = accent,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.height(48.dp).testTag("dock_size_${size.id}"),
              )
            }
          }

          Spacer(Modifier.height(12.dp))
          SettingsSwitchRow(
            title = stringResource(R.string.setting_show_channels_dock),
            checked = settings.showChannelsOnDock,
            onCheckedChange = onShowChannelsOnDockChange,
            testTag = "switch_show_channels_dock",
          )

          Spacer(Modifier.height(8.dp))
          SettingsSwitchRow(
            title = stringResource(R.string.setting_show_labels),
            checked = settings.showLabels,
            onCheckedChange = onShowLabelsChange,
            testTag = "switch_show_labels",
          )
        }
      }

      // Clock settings
      item(key = "clock_section") {
        SettingsCard(title = stringResource(R.string.settings_section_clock)) {
          SettingsSwitchRow(
            title = stringResource(R.string.setting_clock_24h),
            checked = settings.use24HourClock,
            onCheckedChange = onClock24hChange,
            testTag = "switch_clock_24h",
          )
          Spacer(Modifier.height(8.dp))
          SettingsSwitchRow(
            title = stringResource(R.string.setting_show_seconds),
            checked = settings.showSeconds,
            onCheckedChange = onShowSecondsChange,
            testTag = "switch_show_seconds",
          )
        }
      }

      // HyperOS TV Remote & Google Voice section
      item(key = "remote_voice_section") {
        SettingsCard(title = stringResource(R.string.settings_section_remote)) {
          // Live AccessibilityService status badge
          val statusColor = if (isAccessibilityRunning) StatusGreen else StatusAmber
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(statusColor.copy(alpha = 0.12f))
                .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(statusColor))
              Text(
                text = stringResource(R.string.accessibility_service_label),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
            }
            Text(
              text =
                stringResource(
                  if (isAccessibilityRunning) R.string.accessibility_status_active
                  else R.string.accessibility_status_inactive
                ),
              style = MaterialTheme.typography.labelLarge,
              color = statusColor,
            )
          }

          Spacer(Modifier.height(10.dp))
          SettingsActionRow(
            icon = Icons.Rounded.AccessibilityNew,
            title = stringResource(R.string.action_open_accessibility),
            subtitle = null,
            onClick = onOpenAccessibilitySettings,
            testTag = "settings_open_accessibility",
          )

          Spacer(Modifier.height(12.dp))
          SettingsSwitchRow(
            title = stringResource(R.string.setting_remote_search_voice),
            checked = settings.remoteSearchToVoice,
            onCheckedChange = onRemoteSearchToVoiceChange,
            testTag = "switch_remote_search_voice",
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.setting_remote_search_voice_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )

          Spacer(Modifier.height(14.dp))
          Text(
            text = stringResource(R.string.setting_voice_target),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(VoiceTarget.entries) { target ->
              FilterChip(
                selected = settings.voiceTarget == target,
                onClick = { onVoiceTargetChange(target) },
                leadingIcon = {
                  Icon(
                    imageVector =
                      if (target == VoiceTarget.GOOGLE_ASSISTANT) Icons.Rounded.RecordVoiceOver
                      else Icons.Rounded.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text(stringResource(target.labelRes)) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceGlass,
                    labelColor = TextSecondary,
                    iconColor = TextSecondary,
                    selectedContainerColor = accent,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.height(48.dp).testTag("voice_target_${target.id}"),
              )
            }
          }

          Spacer(Modifier.height(14.dp))
          Text(
            text = stringResource(R.string.setting_extra_key),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ExtraRemapKey.entries) { keyOption ->
              FilterChip(
                selected = settings.extraRemapKey == keyOption,
                onClick = { onExtraRemapKeyChange(keyOption) },
                label = { Text(stringResource(keyOption.labelRes)) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceGlass,
                    labelColor = TextSecondary,
                    selectedContainerColor = accent,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.height(48.dp).testTag("extra_key_${keyOption.keyCode}"),
              )
            }
          }

          Spacer(Modifier.height(14.dp))
          SettingsActionRow(
            icon = Icons.Rounded.Mic,
            title = stringResource(R.string.action_test_voice),
            subtitle = null,
            onClick = onTestVoiceSearch,
            testTag = "settings_test_voice",
          )
          Spacer(Modifier.height(8.dp))
          SettingsActionRow(
            icon = Icons.Rounded.SettingsVoice,
            title = stringResource(R.string.action_voice_settings),
            subtitle = null,
            onClick = onOpenVoiceInputSettings,
            testTag = "settings_voice_input",
          )

          Spacer(Modifier.height(12.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.1f))
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.remote_compliant_note),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      }

      // Apps & Channels management
      item(key = "apps_section") {
        SettingsCard(title = stringResource(R.string.settings_section_apps)) {
          SettingsActionRow(
            icon = Icons.Rounded.LiveTv,
            title = stringResource(R.string.channels_title),
            subtitle = "$channelCount",
            onClick = onOpenChannels,
            testTag = "settings_manage_channels",
          )
          Spacer(Modifier.height(8.dp))
          SettingsActionRow(
            icon = Icons.Rounded.VisibilityOff,
            title = stringResource(R.string.setting_hidden_apps),
            subtitle = stringResource(R.string.setting_hidden_count, hiddenCount),
            onClick = onOpenHiddenApps,
            testTag = "settings_hidden_apps",
          )
          Spacer(Modifier.height(8.dp))
          SettingsActionRow(
            icon = Icons.Rounded.Home,
            title = stringResource(R.string.system_default_home),
            subtitle = stringResource(R.string.system_default_home_desc),
            onClick = onOpenHomeSettings,
            testTag = "settings_default_home",
          )
        }
      }

      // Real Android system shortcuts
      item(key = "system_section") {
        SettingsCard(title = stringResource(R.string.settings_section_system)) {
          val shortcuts =
            listOf(
              Triple(Icons.Rounded.Wifi, R.string.system_wifi, Settings.ACTION_WIFI_SETTINGS),
              Triple(
                Icons.Rounded.DisplaySettings,
                R.string.system_display,
                Settings.ACTION_DISPLAY_SETTINGS,
              ),
              Triple(Icons.Rounded.VolumeUp, R.string.system_sound, Settings.ACTION_SOUND_SETTINGS),
              Triple(
                Icons.Rounded.Bluetooth,
                R.string.system_bluetooth,
                Settings.ACTION_BLUETOOTH_SETTINGS,
              ),
              Triple(Icons.Rounded.Settings, R.string.system_device, Settings.ACTION_SETTINGS),
            )
          shortcuts.forEachIndexed { idx, (icon, labelRes, action) ->
            if (idx > 0) Spacer(Modifier.height(8.dp))
            SettingsActionRow(
              icon = icon,
              title = stringResource(labelRes),
              subtitle = null,
              onClick = { onOpenSystemSetting(action) },
              testTag = "system_shortcut_$idx",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(SurfaceCard)
        .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
        .padding(20.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = TextPrimary,
    )
    Spacer(Modifier.height(14.dp))
    content()
  }
}

@Composable
private fun WallpaperChoiceTile(
  option: WallpaperOption,
  selected: Boolean,
  customPath: String?,
  onClick: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  val borderColor by
    animateColorAsState(
      when {
        isFocused -> Color.White
        selected -> accent
        else -> BorderSubtle
      },
      label = "wp_border",
    )
  val model: Any =
    when (option) {
      WallpaperOption.AURORA -> R.drawable.img_wallpaper_aurora
      WallpaperOption.CINEMA -> R.drawable.img_wallpaper_cinema
      WallpaperOption.DUSK -> R.drawable.img_wallpaper_dusk
      WallpaperOption.CUSTOM -> customPath?.let { File(it) } ?: R.drawable.img_wallpaper_aurora
    }
  val previewRes =
    when (option) {
      WallpaperOption.CINEMA -> R.drawable.img_wallpaper_cinema
      WallpaperOption.DUSK -> R.drawable.img_wallpaper_dusk
      else -> R.drawable.img_wallpaper_aurora
    }
  val previewPainter = if (LocalInspectionMode.current) painterResource(previewRes) else null

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.width(142.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(14.dp))
          .border(if (selected || isFocused) 2.5.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
          .onFocusChanged { isFocused = it.isFocused }
          .clickable(role = Role.Button, onClick = onClick)
          .testTag("wallpaper_${option.id}"),
    ) {
      AsyncImage(
        model = model,
        contentDescription = stringResource(option.labelRes),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      if (selected) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(6.dp)
              .size(22.dp)
              .clip(CircleShape)
              .background(accent),
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }
    Text(
      text = stringResource(option.labelRes),
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) accent else TextSecondary,
    )
  }
}

@Composable
private fun PickWallpaperTile(onClick: () -> Unit) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.width(142.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(14.dp))
          .background(SurfaceGlass)
          .border(
            if (isFocused) 2.dp else 1.dp,
            if (isFocused) accent else BorderSubtle,
            RoundedCornerShape(14.dp),
          )
          .onFocusChanged { isFocused = it.isFocused }
          .clickable(role = Role.Button, onClick = onClick)
          .testTag("wallpaper_pick_custom"),
    ) {
      Icon(
        imageVector = Icons.Rounded.AddPhotoAlternate,
        contentDescription = stringResource(R.string.action_pick_photo),
        tint = accent,
        modifier = Modifier.size(28.dp),
      )
    }
    Text(
      text = stringResource(R.string.action_pick_photo),
      style = MaterialTheme.typography.labelMedium,
      color = TextSecondary,
      maxLines = 1,
    )
  }
}

@Composable
private fun SettingsSwitchRow(
  title: String,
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
        .clip(RoundedCornerShape(14.dp))
        .background(SurfaceGlass)
        .border(
          if (isFocused) 2.dp else 1.dp,
          if (isFocused) accent else Color.Transparent,
          RoundedCornerShape(14.dp),
        )
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Switch) { onCheckedChange(!checked) }
        .testTag(testTag)
        .padding(horizontal = 16.dp, vertical = 10.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = TextPrimary,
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
private fun SettingsActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String?,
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
        .clip(RoundedCornerShape(14.dp))
        .background(SurfaceGlass)
        .border(
          if (isFocused) 2.dp else 1.dp,
          if (isFocused) accent else Color.Transparent,
          RoundedCornerShape(14.dp),
        )
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag)
        .padding(horizontal = 16.dp, vertical = 14.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(22.dp),
      )
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = TextSecondary,
      modifier = Modifier.size(20.dp),
    )
  }
}
