package com.example

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.LauncherScreen
import com.example.ui.LauncherViewModel
import com.example.ui.UiMessage
import com.example.ui.components.AppContextMenuDialog
import com.example.ui.components.ChannelEditorDialog
import com.example.ui.components.QuickSettingsPanel
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.HiddenAppsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LumiaTvTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

  private val viewModel: LauncherViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      LumiaTvApp(viewModel = viewModel)
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    viewModel.handleHomeIntent(intent)
  }

  override fun onResume() {
    super.onResume()
    viewModel.tickClock()
  }

  override fun dispatchKeyEvent(event: KeyEvent): Boolean {
    val settings = viewModel.uiState.value.settings
    if (settings.remoteSearchToVoice) {
      val extraCode = settings.extraRemapKey.keyCode
      val isRemoteSearchKey =
        event.keyCode == KeyEvent.KEYCODE_SEARCH ||
          event.keyCode == KeyEvent.KEYCODE_VOICE_ASSIST ||
          event.keyCode == KeyEvent.KEYCODE_ASSIST ||
          (extraCode != 0 && event.keyCode == extraCode)
      if (isRemoteSearchKey) {
        if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) {
          viewModel.triggerVoiceSearch()
        }
        return true
      }
    }
    return super.dispatchKeyEvent(event)
  }
}

@Composable
private fun LumiaTvApp(viewModel: LauncherViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val clockMillis by viewModel.currentClockMillis.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  var showQsPanel by remember { mutableStateOf(false) }

  // Close QS panel if user navigates away from Home
  LaunchedEffect(uiState.currentScreen) {
    if (uiState.currentScreen != LauncherScreen.HOME) {
      showQsPanel = false
    }
  }

  val voiceLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
          viewModel.handleVoiceSearchResult(spoken)
        }
      }
    }

  LaunchedEffect(Unit) {
    viewModel.inAppVoiceRequests.collect {
      val prompt = context.getString(R.string.voice_prompt)
      val intent = viewModel.repository.buildVoiceSearchIntent(prompt)
      runCatching { voiceLauncher.launch(intent) }
        .onFailure { viewModel.notifyVoiceUnavailable() }
    }
  }

  LaunchedEffect(uiState.settings.showSeconds) {
    while (true) {
      val now = System.currentTimeMillis()
      viewModel.tickClock()
      val waitMs =
        if (uiState.settings.showSeconds) {
          1_000L - (now % 1_000L)
        } else {
          60_000L - (now % 60_000L)
        }
      delay(waitMs.coerceAtLeast(250L))
    }
  }

  DisposableEffect(context) {
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          viewModel.refreshApps(showToast = false)
        }
      }
    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_PACKAGE_ADDED)
        addAction(Intent.ACTION_PACKAGE_REMOVED)
        addAction(Intent.ACTION_PACKAGE_REPLACED)
        addDataScheme("package")
      }
    ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    onDispose { runCatching { context.unregisterReceiver(receiver) } }
  }

  LaunchedEffect(Unit) {
    viewModel.messages.collect { message ->
      when (message) {
        is UiMessage.Res -> {
          val text =
            if (message.arg != null) context.getString(message.resId, message.arg)
            else context.getString(message.resId)
          snackbarHostState.showSnackbar(text)
        }
      }
    }
  }

  BackHandler(
    enabled =
      uiState.currentScreen == LauncherScreen.HOME &&
        uiState.selectedForMenu == null &&
        !uiState.showChannelEditor &&
        !showQsPanel
  ) {}

  LumiaTvTheme(accent = uiState.settings.accent) {
    Box(modifier = Modifier.fillMaxSize()) {
      WallpaperBackdrop(settings = uiState.settings)

      Box(
        modifier =
          Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        AnimatedContent(
          targetState = uiState.currentScreen,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "screen_transition",
        ) { screen ->
          when (screen) {
            LauncherScreen.HOME -> {
              HomeScreen(
                uiState = uiState,
                clockMillis = clockMillis,
                repository = viewModel.repository,
                isQsPanelOpen = showQsPanel,
                onLaunchApp = viewModel::launchApp,
                onAppMenu = viewModel::openMenu,
                onAppFocused = viewModel::onAppFocused,
                onLaunchChannel = viewModel::launchChannel,
                onChannelEdit = { viewModel.openChannelEditor(it) },
                onChannelFocused = viewModel::onChannelFocused,
                onNetworkClick = viewModel::openWifiSettings,
                onSettingsClick = { showQsPanel = !showQsPanel },
              )
            }

            LauncherScreen.SEARCH -> {
              SearchScreen(
                uiState = uiState,
                repository = viewModel.repository,
                onQueryChange = viewModel::updateSearchQuery,
                onCategoryChange = viewModel::updateSearchCategory,
                onLaunchApp = viewModel::launchApp,
                onAppMenu = viewModel::openMenu,
                onAppFocused = viewModel::onAppFocused,
                onVoiceClick = { viewModel.triggerVoiceSearch(forceInApp = true) },
                onBack = { viewModel.navigateBack() },
              )
            }

            LauncherScreen.CHANNELS -> {
              ChannelsScreen(
                channels = uiState.tvChannels,
                onAddChannel = { viewModel.openChannelEditor(null) },
                onEditChannel = { viewModel.openChannelEditor(it) },
                onLaunchChannel = viewModel::launchChannel,
                onBack = { viewModel.navigateBack() },
              )
            }

            LauncherScreen.SETTINGS -> {
              SettingsScreen(
                settings = uiState.settings,
                hiddenCount = uiState.hiddenApps.size,
                channelCount = uiState.tvChannels.size,
                isAccessibilityRunning = uiState.isAccessibilityRunning,
                onSelectWallpaper = viewModel::setWallpaper,
                onPickCustomWallpaper = viewModel::saveCustomWallpaper,
                onDimmerChange = viewModel::setDimmerAlpha,
                onAccentChange = viewModel::setAccent,
                onCardStyleChange = viewModel::setCardStyle,
                onDockSizeChange = viewModel::setDockSize,
                onShowChannelsOnDockChange = viewModel::setShowChannelsOnDock,
                onShowLabelsChange = viewModel::setShowLabels,
                onClock24hChange = viewModel::setUse24HourClock,
                onShowSecondsChange = viewModel::setShowSeconds,
                onRemoteSearchToVoiceChange = viewModel::setRemoteSearchToVoice,
                onVoiceTargetChange = viewModel::setVoiceTarget,
                onExtraRemapKeyChange = viewModel::setExtraRemapKey,
                onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                onTestVoiceSearch = { viewModel.triggerVoiceSearch() },
                onOpenVoiceInputSettings = viewModel::openVoiceInputSettings,
                onOpenChannels = { viewModel.navigateTo(LauncherScreen.CHANNELS) },
                onOpenHiddenApps = { viewModel.navigateTo(LauncherScreen.HIDDEN_APPS) },
                onOpenHomeSettings = viewModel::openHomeSettings,
                onOpenSystemSetting = viewModel::openSystemSetting,
                onBack = { viewModel.navigateBack() },
              )
            }

            LauncherScreen.HIDDEN_APPS -> {
              HiddenAppsScreen(
                hiddenApps = uiState.hiddenApps,
                repository = viewModel.repository,
                onRestoreApp = viewModel::restoreApp,
                onRestoreAll = viewModel::restoreAllHidden,
                onBack = { viewModel.navigateBack() },
              )
            }
          }
        }

        // Quick Settings Panel anchored cleanly at the top-right corner
        if (uiState.currentScreen == LauncherScreen.HOME) {
          QuickSettingsPanel(
            visible = showQsPanel,
            settings = uiState.settings,
            isAccessibilityRunning = uiState.isAccessibilityRunning,
            channelCount = uiState.tvChannels.size,
            hiddenCount = uiState.hiddenApps.size,
            onDismiss = { showQsPanel = false },
            onVoiceSearch = { viewModel.triggerVoiceSearch() },
            onSearchApps = { viewModel.navigateTo(LauncherScreen.SEARCH) },
            onRefreshApps = { viewModel.refreshApps(showToast = true) },
            onCardStyleChange = viewModel::setCardStyle,
            onDockSizeChange = viewModel::setDockSize,
            onShowChannelsChange = viewModel::setShowChannelsOnDock,
            onShowLabelsChange = viewModel::setShowLabels,
            onRemoteSearchChange = viewModel::setRemoteSearchToVoice,
            onOpenAccessibility = viewModel::openAccessibilitySettings,
            onOpenChannels = { viewModel.navigateTo(LauncherScreen.CHANNELS) },
            onOpenHiddenApps = { viewModel.navigateTo(LauncherScreen.HIDDEN_APPS) },
            onOpenFullSettings = { viewModel.navigateTo(LauncherScreen.SETTINGS) },
          )
        }

        SnackbarHost(
          hostState = snackbarHostState,
          modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        )
      }

      // Context menu dialog for apps
      val menuApp = uiState.selectedForMenu
      if (menuApp != null) {
        val pinnedIndex = uiState.pinnedApps.indexOfFirst { it.packageName == menuApp.packageName }
        AppContextMenuDialog(
          app = menuApp,
          pinnedIndex = pinnedIndex,
          pinnedTotal = uiState.pinnedApps.size,
          repository = viewModel.repository,
          onLaunch = { viewModel.launchApp(menuApp) },
          onTogglePin = { viewModel.togglePin(menuApp) },
          onMoveLeft = { viewModel.movePinned(menuApp, -1) },
          onMoveRight = { viewModel.movePinned(menuApp, 1) },
          onCategorySelected = { viewModel.setAppCategory(menuApp, it) },
          onHide = { viewModel.hideApp(menuApp) },
          onAppInfo = { viewModel.openAppInfo(menuApp) },
          onUninstall = { viewModel.requestUninstall(menuApp) },
          onDismiss = viewModel::dismissMenu,
        )
      }

      // Add/Edit TV channel dialog
      if (uiState.showChannelEditor) {
        ChannelEditorDialog(
          initialChannel = uiState.editingChannel,
          installedApps = uiState.visibleApps,
          onSave = viewModel::saveChannel,
          onDelete = viewModel::deleteChannel,
          onDismiss = viewModel::dismissChannelEditor,
        )
      }
    }
  }
}
