package com.example.data.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class AppCategory(
  val storageKey: String,
  @StringRes val labelRes: Int,
  val icon: ImageVector,
) {
  MEDIA("media", R.string.category_media, Icons.Rounded.LiveTv),
  GAMES("games", R.string.category_games, Icons.Rounded.SportsEsports),
  MUSIC("music", R.string.category_music, Icons.Rounded.MusicNote),
  TOOLS("tools", R.string.category_tools, Icons.Rounded.Build),
  SYSTEM("system", R.string.category_system, Icons.Rounded.Settings);

  companion object {
    fun fromKey(key: String?): AppCategory? = entries.firstOrNull { it.storageKey == key }
  }
}

enum class WallpaperOption(
  val id: String,
  @StringRes val labelRes: Int,
) {
  AURORA("aurora", R.string.wallpaper_aurora),
  CINEMA("cinema", R.string.wallpaper_cinema),
  DUSK("dusk", R.string.wallpaper_dusk),
  CUSTOM("custom", R.string.wallpaper_custom);

  companion object {
    fun fromId(id: String?): WallpaperOption =
      entries.firstOrNull { it.id == id } ?: AURORA
  }
}

enum class AccentOption(
  val id: String,
  @StringRes val labelRes: Int,
) {
  AMBER("amber", R.string.accent_amber),
  CYAN("cyan", R.string.accent_cyan),
  EMERALD("emerald", R.string.accent_emerald),
  CORAL("coral", R.string.accent_coral);

  companion object {
    fun fromId(id: String?): AccentOption =
      entries.firstOrNull { it.id == id } ?: AMBER
  }
}

enum class CardStyle(
  val id: String,
  @StringRes val labelRes: Int,
) {
  SQUARE("square", R.string.card_style_square),
  CIRCLE("circle", R.string.card_style_circle),
  RECTANGLE("rectangle", R.string.card_style_rectangle);

  companion object {
    fun fromId(id: String?): CardStyle =
      when (id) {
        "wide", "rectangle" -> RECTANGLE
        "circle" -> CIRCLE
        "square" -> SQUARE
        else -> RECTANGLE
      }
  }
}

enum class VoiceTarget(
  val id: String,
  @StringRes val labelRes: Int,
) {
  GOOGLE_VOICE("google_voice", R.string.voice_target_google_voice),
  GOOGLE_ASSISTANT("google_assistant", R.string.voice_target_google_assistant),
  IN_APP_VOICE("in_app_voice", R.string.voice_target_in_app);

  companion object {
    fun fromId(id: String?): VoiceTarget =
      entries.firstOrNull { it.id == id } ?: GOOGLE_VOICE
  }
}

enum class DockSize(
  val id: String,
  @StringRes val labelRes: Int,
) {
  COMPACT("compact", R.string.dock_size_compact),
  MEDIUM("medium", R.string.dock_size_medium),
  LARGE("large", R.string.dock_size_large);

  companion object {
    fun fromId(id: String?): DockSize =
      entries.firstOrNull { it.id == id } ?: MEDIUM
  }
}

enum class ExtraRemapKey(
  val keyCode: Int,
  @StringRes val labelRes: Int,
) {
  NONE(0, R.string.extra_key_none),
  BLUE(android.view.KeyEvent.KEYCODE_PROG_BLUE, R.string.extra_key_blue),
  F1(android.view.KeyEvent.KEYCODE_F1, R.string.extra_key_f1),
  F2(android.view.KeyEvent.KEYCODE_F2, R.string.extra_key_f2),
  BUTTON_X(android.view.KeyEvent.KEYCODE_BUTTON_X, R.string.extra_key_button_x);

  companion object {
    fun fromKeyCode(code: Int): ExtraRemapKey =
      entries.firstOrNull { it.keyCode == code } ?: NONE
  }
}

enum class NetworkState {
  WIFI,
  ETHERNET,
  OFFLINE,
}

data class LauncherSettings(
  val wallpaper: WallpaperOption = WallpaperOption.AURORA,
  val customWallpaperPath: String? = null,
  val dimmerAlpha: Float = 0.42f,
  val accent: AccentOption = AccentOption.AMBER,
  val cardStyle: CardStyle = CardStyle.RECTANGLE,
  val showLabels: Boolean = true,
  val use24HourClock: Boolean = true,
  val showSeconds: Boolean = false,
  val remoteSearchToVoice: Boolean = true,
  val voiceTarget: VoiceTarget = VoiceTarget.GOOGLE_VOICE,
  val extraRemapKey: ExtraRemapKey = ExtraRemapKey.NONE,
  val showChannelsOnDock: Boolean = true,
  val dockSize: DockSize = DockSize.MEDIUM,
)

data class TvChannel(
  val id: Long = 0L,
  val name: String,
  val channelNumber: String = "",
  val streamUrl: String = "",
  val targetPackage: String = "",
  val colorIndex: Int = 0,
  val sortOrder: Int = 0,
)

data class LauncherApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val versionName: String,
  val isTvNative: Boolean,
  val hasBanner: Boolean,
  val isSystemApp: Boolean,
  val category: AppCategory,
  val isPinned: Boolean,
  val pinnedOrder: Int,
  val isHidden: Boolean,
  val launchCount: Int,
  val lastLaunchedAt: Long,
  val tintSeed: Int,
)
