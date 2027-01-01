package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.data.NetworkMonitor
import com.example.data.local.AppDatabase
import com.example.data.model.AccentOption
import com.example.data.model.AppCategory
import com.example.data.model.CardStyle
import com.example.data.model.DockSize
import com.example.data.model.ExtraRemapKey
import com.example.data.model.LauncherApp
import com.example.data.model.LauncherSettings
import com.example.data.model.NetworkState
import com.example.data.model.TvChannel
import com.example.data.model.VoiceTarget
import com.example.data.model.WallpaperOption
import com.example.data.preferences.LauncherPreferences
import com.example.service.HyperOsKeyMapperService
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LauncherScreen {
  HOME,
  SEARCH,
  CHANNELS,
  SETTINGS,
  HIDDEN_APPS,
}

sealed interface DockSpotlight {
  data class App(val app: LauncherApp) : DockSpotlight
  data class Channel(val channel: TvChannel) : DockSpotlight
}

data class LauncherUiState(
  val isLoading: Boolean = true,
  val allApps: List<LauncherApp> = emptyList(),
  val visibleApps: List<LauncherApp> = emptyList(),
  val dockApps: List<LauncherApp> = emptyList(),
  val pinnedApps: List<LauncherApp> = emptyList(),
  val hiddenApps: List<LauncherApp> = emptyList(),
  val tvChannels: List<TvChannel> = emptyList(),
  val focusedItem: DockSpotlight? = null,
  val selectedForMenu: LauncherApp? = null,
  val editingChannel: TvChannel? = null,
  val showChannelEditor: Boolean = false,
  val currentScreen: LauncherScreen = LauncherScreen.HOME,
  val searchQuery: String = "",
  val searchCategoryFilter: AppCategory? = null,
  val settings: LauncherSettings = LauncherSettings(),
  val networkState: NetworkState = NetworkState.OFFLINE,
  val isAccessibilityRunning: Boolean = false,
) {
  val searchResults: List<LauncherApp>
    get() {
      val trimmed = searchQuery.trim().lowercase()
      return visibleApps.filter { app ->
        val matchesCategory = searchCategoryFilter == null || app.category == searchCategoryFilter
        val matchesQuery =
          trimmed.isEmpty() ||
            app.label.lowercase().contains(trimmed) ||
            app.packageName.lowercase().contains(trimmed)
        matchesCategory && matchesQuery
      }
    }
}

sealed interface UiMessage {
  data class Res(@StringRes val resId: Int, val arg: String? = null) : UiMessage
}

private data class NavState(
  val screen: LauncherScreen = LauncherScreen.HOME,
  val focusedKey: String? = null,
  val menuPackage: String? = null,
  val showChannelEditor: Boolean = false,
  val editingChannel: TvChannel? = null,
  val searchQuery: String = "",
  val searchCategory: AppCategory? = null,
  val isLoading: Boolean = true,
)

private data class CoreData(
  val allApps: List<LauncherApp>,
  val tvChannels: List<TvChannel>,
  val settings: LauncherSettings,
  val networkState: NetworkState,
  val serviceRunning: Boolean,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

  private val database = AppDatabase.getInstance(application)
  val repository =
    AppCatalogRepository(application, database.appMetaDao(), database.tvChannelDao())
  private val preferences = LauncherPreferences(application)
  private val networkMonitor = NetworkMonitor(application)

  private val navState = MutableStateFlow(NavState())
  private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
  val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

  private val _inAppVoiceRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
  val inAppVoiceRequests: SharedFlow<Unit> = _inAppVoiceRequests.asSharedFlow()

  private val backStack = ArrayDeque<LauncherScreen>()

  private val coreDataFlow =
    combine(
      repository.appsFlow,
      repository.channelsFlow,
      preferences.settingsFlow,
      networkMonitor.networkState,
      HyperOsKeyMapperService.isRunning,
    ) { allApps, channels, settings, networkState, serviceRunning ->
      CoreData(allApps, channels, settings, networkState, serviceRunning)
    }

  val uiState: StateFlow<LauncherUiState> =
    combine(coreDataFlow, navState) { core, nav ->
      val visible = core.allApps.filterNot { it.isHidden }
      val hidden = core.allApps.filter { it.isHidden }
      val pinned =
        visible
          .filter { it.isPinned }
          .sortedWith(compareBy<LauncherApp> { it.pinnedOrder }.thenBy { it.label.lowercase() })

      // Single horizontal sliding dock: Pinned first -> Recent -> TV-native -> Rest
      val dockApps =
        visible.sortedWith(
          compareByDescending<LauncherApp> { it.isPinned }
            .thenBy { if (it.isPinned) it.pinnedOrder else Int.MAX_VALUE }
            .thenByDescending { it.lastLaunchedAt }
            .thenByDescending { it.isTvNative }
            .thenBy { it.label.lowercase() }
        )

      val focusedItem: DockSpotlight? =
        when {
          nav.focusedKey?.startsWith("ch:") == true -> {
            val id = nav.focusedKey.removePrefix("ch:").toLongOrNull()
            core.tvChannels.firstOrNull { it.id == id }?.let { DockSpotlight.Channel(it) }
          }
          nav.focusedKey?.startsWith("app:") == true -> {
            val pkg = nav.focusedKey.removePrefix("app:")
            visible.firstOrNull { it.packageName == pkg }?.let { DockSpotlight.App(it) }
          }
          else -> null
        }
          ?: dockApps.firstOrNull()?.let { DockSpotlight.App(it) }
          ?: core.tvChannels.firstOrNull()?.let { DockSpotlight.Channel(it) }

      val menuApp = core.allApps.firstOrNull { it.packageName == nav.menuPackage }

      LauncherUiState(
        isLoading = nav.isLoading,
        allApps = core.allApps,
        visibleApps = visible,
        dockApps = dockApps,
        pinnedApps = pinned,
        hiddenApps = hidden,
        tvChannels = core.tvChannels,
        focusedItem = focusedItem,
        selectedForMenu = menuApp,
        editingChannel = nav.editingChannel,
        showChannelEditor = nav.showChannelEditor,
        currentScreen = nav.screen,
        searchQuery = nav.searchQuery,
        searchCategoryFilter = nav.searchCategory,
        settings = core.settings,
        networkState = core.networkState,
        isAccessibilityRunning = core.serviceRunning,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LauncherUiState(),
      )

  private val _currentClockMillis = MutableStateFlow(System.currentTimeMillis())
  val currentClockMillis: StateFlow<Long> = _currentClockMillis.asStateFlow()

  init {
    refreshApps(showToast = false)
    // Keep HyperOsKeyMapperService SharedPreferences mirrored with DataStore
    viewModelScope.launch {
      preferences.settingsFlow.collect { s ->
        HyperOsKeyMapperService.syncConfig(
          context = getApplication(),
          enabled = s.remoteSearchToVoice,
          target = s.voiceTarget,
          extraKeyCode = s.extraRemapKey.keyCode,
        )
      }
    }
  }

  fun tickClock() {
    _currentClockMillis.value = System.currentTimeMillis()
  }

  fun refreshApps(showToast: Boolean = true) {
    viewModelScope.launch {
      navState.value = navState.value.copy(isLoading = uiState.value.allApps.isEmpty())
      val count = repository.refreshInstalledApps()
      navState.value = navState.value.copy(isLoading = false)
      if (showToast) {
        _messages.tryEmit(UiMessage.Res(R.string.msg_apps_refreshed, count.toString()))
      }
    }
  }

  fun onAppFocused(app: LauncherApp) {
    val key = "app:${app.packageName}"
    if (navState.value.focusedKey != key) {
      navState.value = navState.value.copy(focusedKey = key)
    }
  }

  fun onChannelFocused(channel: TvChannel) {
    val key = "ch:${channel.id}"
    if (navState.value.focusedKey != key) {
      navState.value = navState.value.copy(focusedKey = key)
    }
  }

  fun launchApp(app: LauncherApp) {
    viewModelScope.launch {
      dismissMenu()
      val ok = repository.launchApp(app)
      if (!ok) {
        _messages.tryEmit(UiMessage.Res(R.string.error_launch_failed))
      }
    }
  }

  fun launchChannel(channel: TvChannel) {
    val ok = repository.launchChannel(channel)
    if (!ok) {
      _messages.tryEmit(UiMessage.Res(R.string.error_channel_launch_failed))
    }
  }

  fun openChannelEditor(channel: TvChannel? = null) {
    navState.value = navState.value.copy(showChannelEditor = true, editingChannel = channel)
  }

  fun dismissChannelEditor() {
    navState.value = navState.value.copy(showChannelEditor = false, editingChannel = null)
  }

  fun saveChannel(channel: TvChannel) {
    viewModelScope.launch {
      repository.saveChannel(channel)
      dismissChannelEditor()
      _messages.tryEmit(UiMessage.Res(R.string.msg_channel_saved, channel.name))
    }
  }

  fun deleteChannel(channel: TvChannel) {
    viewModelScope.launch {
      repository.deleteChannel(channel.id)
      dismissChannelEditor()
      _messages.tryEmit(UiMessage.Res(R.string.msg_channel_deleted, channel.name))
    }
  }

  fun openMenu(app: LauncherApp) {
    navState.value = navState.value.copy(menuPackage = app.packageName)
  }

  fun dismissMenu() {
    if (navState.value.menuPackage != null) {
      navState.value = navState.value.copy(menuPackage = null)
    }
  }

  fun togglePin(app: LauncherApp) {
    viewModelScope.launch {
      val nowPinned = repository.togglePin(app.packageName)
      _messages.tryEmit(
        UiMessage.Res(
          if (nowPinned) R.string.msg_app_pinned else R.string.msg_app_unpinned,
          app.label,
        )
      )
    }
  }

  fun movePinned(app: LauncherApp, direction: Int) {
    viewModelScope.launch {
      repository.movePinned(app.packageName, direction, uiState.value.pinnedApps)
    }
  }

  fun setAppCategory(app: LauncherApp, category: AppCategory) {
    viewModelScope.launch { repository.setCategory(app.packageName, category) }
  }

  fun hideApp(app: LauncherApp) {
    viewModelScope.launch {
      repository.setHidden(app.packageName, true)
      dismissMenu()
      _messages.tryEmit(UiMessage.Res(R.string.msg_app_hidden, app.label))
    }
  }

  fun restoreApp(app: LauncherApp) {
    viewModelScope.launch { repository.setHidden(app.packageName, false) }
  }

  fun restoreAllHidden() {
    viewModelScope.launch { repository.unhideAll() }
  }

  fun openAppInfo(app: LauncherApp) {
    dismissMenu()
    if (!repository.openAppInfo(app.packageName)) {
      _messages.tryEmit(UiMessage.Res(R.string.error_settings_unavailable))
    }
  }

  fun requestUninstall(app: LauncherApp) {
    dismissMenu()
    if (!repository.requestUninstall(app.packageName)) {
      _messages.tryEmit(UiMessage.Res(R.string.error_settings_unavailable))
    }
  }

  fun openWifiSettings() {
    if (!repository.openSystemSetting(Settings.ACTION_WIFI_SETTINGS)) {
      _messages.tryEmit(UiMessage.Res(R.string.error_settings_unavailable))
    }
  }

  fun openAccessibilitySettings() {
    if (!repository.openSystemSetting(Settings.ACTION_ACCESSIBILITY_SETTINGS)) {
      _messages.tryEmit(UiMessage.Res(R.string.error_settings_unavailable))
    }
  }

  fun openSystemSetting(action: String) {
    if (!repository.openSystemSetting(action)) {
      _messages.tryEmit(UiMessage.Res(R.string.error_settings_unavailable))
    }
  }

  fun openHomeSettings() {
    if (!repository.openHomeSettings()) {
      _messages.tryEmit(UiMessage.Res(R.string.error_settings_unavailable))
    }
  }

  fun navigateTo(screen: LauncherScreen) {
    val current = navState.value.screen
    if (current == screen) return
    if (screen == LauncherScreen.HOME) {
      backStack.clear()
    } else {
      backStack.addLast(current)
    }
    navState.value = navState.value.copy(screen = screen, menuPackage = null)
  }

  fun navigateBack(): Boolean {
    if (navState.value.showChannelEditor) {
      dismissChannelEditor()
      return true
    }
    if (navState.value.menuPackage != null) {
      dismissMenu()
      return true
    }
    val previous = backStack.removeLastOrNull() ?: return false
    navState.value = navState.value.copy(screen = previous)
    return true
  }

  fun updateSearchQuery(query: String) {
    navState.value = navState.value.copy(searchQuery = query)
  }

  fun updateSearchCategory(category: AppCategory?) {
    navState.value = navState.value.copy(searchCategory = category)
  }

  fun setWallpaper(option: WallpaperOption) {
    viewModelScope.launch { preferences.setWallpaper(option) }
  }

  fun saveCustomWallpaper(uri: Uri) {
    viewModelScope.launch {
      val result = preferences.saveCustomWallpaperFromUri(uri)
      if (result.isSuccess) {
        _messages.tryEmit(UiMessage.Res(R.string.msg_wallpaper_saved))
      } else {
        _messages.tryEmit(UiMessage.Res(R.string.error_wallpaper_pick))
      }
    }
  }

  fun setDimmerAlpha(alpha: Float) {
    viewModelScope.launch { preferences.setDimmerAlpha(alpha) }
  }

  fun setAccent(accent: AccentOption) {
    viewModelScope.launch { preferences.setAccent(accent) }
  }

  fun setCardStyle(style: CardStyle) {
    viewModelScope.launch { preferences.setCardStyle(style) }
  }

  fun setShowLabels(show: Boolean) {
    viewModelScope.launch { preferences.setShowLabels(show) }
  }

  fun setUse24HourClock(use24h: Boolean) {
    viewModelScope.launch { preferences.setUse24HourClock(use24h) }
  }

  fun setShowSeconds(show: Boolean) {
    viewModelScope.launch { preferences.setShowSeconds(show) }
  }

  fun setRemoteSearchToVoice(enabled: Boolean) {
    viewModelScope.launch { preferences.setRemoteSearchToVoice(enabled) }
  }

  fun setVoiceTarget(target: VoiceTarget) {
    viewModelScope.launch { preferences.setVoiceTarget(target) }
  }

  fun setExtraRemapKey(key: ExtraRemapKey) {
    viewModelScope.launch { preferences.setExtraRemapKey(key) }
  }

  fun setShowChannelsOnDock(show: Boolean) {
    viewModelScope.launch { preferences.setShowChannelsOnDock(show) }
  }

  fun setDockSize(size: DockSize) {
    viewModelScope.launch { preferences.setDockSize(size) }
  }

  fun openVoiceInputSettings() {
    if (!repository.openVoiceInputSettings()) {
      _messages.tryEmit(UiMessage.Res(R.string.error_settings_unavailable))
    }
  }

  fun triggerVoiceSearch(forceInApp: Boolean = false) {
    val target = if (forceInApp) VoiceTarget.IN_APP_VOICE else uiState.value.settings.voiceTarget
    if (target == VoiceTarget.IN_APP_VOICE) {
      _inAppVoiceRequests.tryEmit(Unit)
    } else {
      val prompt = getApplication<Application>().getString(R.string.voice_prompt)
      val launched = repository.launchExternalVoice(target, prompt)
      if (!launched) {
        _messages.tryEmit(UiMessage.Res(R.string.error_voice_unavailable))
      }
    }
  }

  fun handleVoiceSearchResult(spokenText: String) {
    val trimmed = spokenText.trim()
    if (trimmed.isEmpty()) return
    navState.value =
      navState.value.copy(
        screen = LauncherScreen.SEARCH,
        searchQuery = trimmed,
        searchCategory = null,
        menuPackage = null,
      )
    _messages.tryEmit(UiMessage.Res(R.string.msg_voice_captured, trimmed))
  }

  fun notifyVoiceUnavailable() {
    _messages.tryEmit(UiMessage.Res(R.string.error_voice_unavailable))
  }

  fun handleHomeIntent(intent: Intent?) {
    if (intent?.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
      navigateTo(LauncherScreen.HOME)
    }
  }
}
