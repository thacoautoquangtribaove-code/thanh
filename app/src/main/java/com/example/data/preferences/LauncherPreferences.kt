package com.example.data.preferences

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentOption
import com.example.data.model.CardStyle
import com.example.data.model.DockSize
import com.example.data.model.ExtraRemapKey
import com.example.data.model.LauncherSettings
import com.example.data.model.VoiceTarget
import com.example.data.model.WallpaperOption
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.launcherDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "lumia_tv_prefs")

class LauncherPreferences(private val context: Context) {

  private object Keys {
    val WALLPAPER = stringPreferencesKey("wallpaper")
    val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
    val DIMMER_ALPHA = floatPreferencesKey("dimmer_alpha")
    val ACCENT = stringPreferencesKey("accent")
    val CARD_STYLE = stringPreferencesKey("card_style")
    val SHOW_LABELS = booleanPreferencesKey("show_labels")
    val CLOCK_24H = booleanPreferencesKey("clock_24h")
    val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
    val REMOTE_SEARCH_VOICE = booleanPreferencesKey("remote_search_voice")
    val VOICE_TARGET = stringPreferencesKey("voice_target")
    val EXTRA_REMAP_KEY = intPreferencesKey("extra_remap_key")
    val SHOW_CHANNELS_DOCK = booleanPreferencesKey("show_channels_dock")
    val DOCK_SIZE = stringPreferencesKey("dock_size")
  }

  val settingsFlow: Flow<LauncherSettings> =
    context.launcherDataStore.data
      .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
      .map { prefs ->
        val customPath = prefs[Keys.CUSTOM_WALLPAPER_PATH]?.takeIf { File(it).exists() }
        val wallpaper = WallpaperOption.fromId(prefs[Keys.WALLPAPER])
        val effectiveWallpaper =
          if (wallpaper == WallpaperOption.CUSTOM && customPath == null) {
            WallpaperOption.AURORA
          } else {
            wallpaper
          }
        LauncherSettings(
          wallpaper = effectiveWallpaper,
          customWallpaperPath = customPath,
          dimmerAlpha = (prefs[Keys.DIMMER_ALPHA] ?: 0.42f).coerceIn(0.15f, 0.78f),
          accent = AccentOption.fromId(prefs[Keys.ACCENT]),
          cardStyle = CardStyle.fromId(prefs[Keys.CARD_STYLE]),
          showLabels = prefs[Keys.SHOW_LABELS] ?: true,
          use24HourClock = prefs[Keys.CLOCK_24H] ?: true,
          showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
          remoteSearchToVoice = prefs[Keys.REMOTE_SEARCH_VOICE] ?: true,
          voiceTarget = VoiceTarget.fromId(prefs[Keys.VOICE_TARGET]),
          extraRemapKey = ExtraRemapKey.fromKeyCode(prefs[Keys.EXTRA_REMAP_KEY] ?: 0),
          showChannelsOnDock = prefs[Keys.SHOW_CHANNELS_DOCK] ?: true,
          dockSize = DockSize.fromId(prefs[Keys.DOCK_SIZE]),
        )
      }

  suspend fun setWallpaper(option: WallpaperOption) {
    context.launcherDataStore.edit { it[Keys.WALLPAPER] = option.id }
  }

  suspend fun setDimmerAlpha(alpha: Float) {
    context.launcherDataStore.edit { it[Keys.DIMMER_ALPHA] = alpha.coerceIn(0.15f, 0.78f) }
  }

  suspend fun setAccent(accent: AccentOption) {
    context.launcherDataStore.edit { it[Keys.ACCENT] = accent.id }
  }

  suspend fun setCardStyle(style: CardStyle) {
    context.launcherDataStore.edit { it[Keys.CARD_STYLE] = style.id }
  }

  suspend fun setShowLabels(show: Boolean) {
    context.launcherDataStore.edit { it[Keys.SHOW_LABELS] = show }
  }

  suspend fun setUse24HourClock(use24h: Boolean) {
    context.launcherDataStore.edit { it[Keys.CLOCK_24H] = use24h }
  }

  suspend fun setShowSeconds(show: Boolean) {
    context.launcherDataStore.edit { it[Keys.SHOW_SECONDS] = show }
  }

  suspend fun setRemoteSearchToVoice(enabled: Boolean) {
    context.launcherDataStore.edit { it[Keys.REMOTE_SEARCH_VOICE] = enabled }
  }

  suspend fun setVoiceTarget(target: VoiceTarget) {
    context.launcherDataStore.edit { it[Keys.VOICE_TARGET] = target.id }
  }

  suspend fun setExtraRemapKey(key: ExtraRemapKey) {
    context.launcherDataStore.edit { it[Keys.EXTRA_REMAP_KEY] = key.keyCode }
  }

  suspend fun setShowChannelsOnDock(show: Boolean) {
    context.launcherDataStore.edit { it[Keys.SHOW_CHANNELS_DOCK] = show }
  }

  suspend fun setDockSize(size: DockSize) {
    context.launcherDataStore.edit { it[Keys.DOCK_SIZE] = size.id }
  }

  suspend fun saveCustomWallpaperFromUri(uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val targetFile = File(context.filesDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
        // Clean up previous custom wallpapers so app storage stays lean
        context.filesDir
          .listFiles { file -> file.name.startsWith("custom_wallpaper_") }
          ?.forEach { it.delete() }
        val inputStream =
          context.contentResolver.openInputStream(uri)
            ?: error("Unable to open selected image")
        inputStream.use { input ->
          targetFile.outputStream().use { output -> input.copyTo(output) }
        }
        val path = targetFile.absolutePath
        context.launcherDataStore.edit { prefs ->
          prefs[Keys.CUSTOM_WALLPAPER_PATH] = path
          prefs[Keys.WALLPAPER] = WallpaperOption.CUSTOM.id
        }
        path
      }
    }
}
