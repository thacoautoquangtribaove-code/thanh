package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.speech.RecognizerIntent
import com.example.data.local.AppMetaDao
import com.example.data.local.AppMetaEntity
import com.example.data.local.TvChannelDao
import com.example.data.local.TvChannelEntity
import com.example.data.model.AppCategory
import com.example.data.model.LauncherApp
import com.example.data.model.TvChannel
import com.example.data.model.VoiceTarget
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private data class RawAppInfo(
  val packageName: String,
  val activityName: String,
  val label: String,
  val versionName: String,
  val isTvNative: Boolean,
  val hasBanner: Boolean,
  val isSystemApp: Boolean,
  val defaultCategory: AppCategory,
  val tintSeed: Int,
)

class AppCatalogRepository(
  private val context: Context,
  private val appMetaDao: AppMetaDao,
  private val tvChannelDao: TvChannelDao,
) {
  private val pm: PackageManager = context.packageManager
  private val rawAppsFlow = MutableStateFlow<List<RawAppInfo>>(emptyList())
  // Bounded drawable caches prevent memory pressure on 1-2GB ARMv7 TV devices
  private val bannerCache = LruCache<String, Drawable>(24)
  private val iconCache = LruCache<String, Drawable>(64)

  val channelsFlow: Flow<List<TvChannel>> =
    tvChannelDao.observeAll().map { entities ->
      entities.map { entity ->
        TvChannel(
          id = entity.id,
          name = entity.name,
          channelNumber = entity.channelNumber,
          streamUrl = entity.streamUrl,
          targetPackage = entity.targetPackage,
          colorIndex = entity.colorIndex,
          sortOrder = entity.sortOrder,
        )
      }
    }

  val appsFlow: Flow<List<LauncherApp>> =
    combine(rawAppsFlow, appMetaDao.observeAll()) { rawApps, metaList ->
      val metaMap = metaList.associateBy { it.packageName }
      rawApps
        .map { raw ->
          val meta = metaMap[raw.packageName]
          val resolvedCategory = AppCategory.fromKey(meta?.customCategory) ?: raw.defaultCategory
          LauncherApp(
            packageName = raw.packageName,
            activityName = raw.activityName,
            label = raw.label,
            versionName = raw.versionName,
            isTvNative = raw.isTvNative,
            hasBanner = raw.hasBanner,
            isSystemApp = raw.isSystemApp,
            category = resolvedCategory,
            isPinned = meta?.isPinned ?: false,
            pinnedOrder = meta?.pinnedOrder ?: Int.MAX_VALUE,
            isHidden = meta?.isHidden ?: false,
            launchCount = meta?.launchCount ?: 0,
            lastLaunchedAt = meta?.lastLaunchedAt ?: 0L,
            tintSeed = raw.tintSeed,
          )
        }
        .sortedBy { it.label.lowercase() }
    }

  suspend fun refreshInstalledApps(): Int =
    withContext(Dispatchers.IO) {
      val selfPackage = context.packageName
      val discovered = LinkedHashMap<String, RawAppInfo>()

      // 1. Query Android TV native Leanback apps first (highest priority)
      val leanbackIntent =
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
      val leanbackResults = queryActivitiesCompat(leanbackIntent)
      for (resolveInfo in leanbackResults) {
        val pkg = resolveInfo.activityInfo?.packageName ?: continue
        if (pkg == selfPackage || pkg in EXCLUDED_PACKAGES) continue
        discovered[pkg] = buildRawInfo(resolveInfo, isTvNative = true)
      }

      // 2. Query standard Launcher apps (includes sideloaded/mobile apps)
      val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
      val launcherResults = queryActivitiesCompat(launcherIntent)
      for (resolveInfo in launcherResults) {
        val pkg = resolveInfo.activityInfo?.packageName ?: continue
        if (pkg == selfPackage || pkg in EXCLUDED_PACKAGES || discovered.containsKey(pkg)) continue
        discovered[pkg] = buildRawInfo(resolveInfo, isTvNative = false)
      }

      // Trim stale drawables if packages changed
      val validKeys = discovered.keys
      bannerCache.snapshot().keys.forEach { key ->
        if (key !in validKeys) bannerCache.remove(key)
      }
      iconCache.snapshot().keys.forEach { key ->
        if (key !in validKeys) iconCache.remove(key)
      }

      val list = discovered.values.sortedBy { it.label.lowercase() }
      rawAppsFlow.value = list
      list.size
    }

  private fun queryActivitiesCompat(intent: Intent): List<ResolveInfo> =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
      } else {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(intent, 0)
      }
    }
      .getOrDefault(emptyList())

  private fun buildRawInfo(info: ResolveInfo, isTvNative: Boolean): RawAppInfo {
    val activityInfo = info.activityInfo
    val pkg = activityInfo.packageName
    val appInfo = activityInfo.applicationInfo
    val label = info.loadLabel(pm).toString().trim().ifBlank { pkg }
    val versionName =
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L)).versionName
        } else {
          @Suppress("DEPRECATION")
          pm.getPackageInfo(pkg, 0).versionName
        }
      }
        .getOrNull()
        .orEmpty()
        .ifBlank { "1.0" }

    val hasBanner =
      runCatching {
        activityInfo.banner != 0 || appInfo.banner != 0
      }
        .getOrDefault(false)

    val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
    val category = classifyApp(pkg, label, appInfo, isSystemApp)

    return RawAppInfo(
      packageName = pkg,
      activityName = activityInfo.name,
      label = label,
      versionName = versionName,
      isTvNative = isTvNative,
      hasBanner = hasBanner,
      isSystemApp = isSystemApp,
      defaultCategory = category,
      tintSeed = (pkg.hashCode() and 0x7FFFFFFF),
    )
  }

  private fun classifyApp(
    packageName: String,
    label: String,
    appInfo: ApplicationInfo,
    isSystemApp: Boolean,
  ): AppCategory {
    val haystack = "${packageName.lowercase()} ${label.lowercase()}"
    return when {
      MEDIA_KEYWORDS.any { haystack.contains(it) } -> AppCategory.MEDIA
      MUSIC_KEYWORDS.any { haystack.contains(it) } -> AppCategory.MUSIC
      GAME_KEYWORDS.any { haystack.contains(it) } -> AppCategory.GAMES
      SYSTEM_KEYWORDS.any { haystack.contains(it) } -> AppCategory.SYSTEM
      else -> {
        when (appInfo.category) {
          ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
          ApplicationInfo.CATEGORY_VIDEO -> AppCategory.MEDIA
          ApplicationInfo.CATEGORY_AUDIO -> AppCategory.MUSIC
          ApplicationInfo.CATEGORY_PRODUCTIVITY,
          ApplicationInfo.CATEGORY_IMAGE,
          ApplicationInfo.CATEGORY_MAPS,
          ApplicationInfo.CATEGORY_NEWS -> AppCategory.TOOLS
          else -> if (isSystemApp) AppCategory.SYSTEM else AppCategory.TOOLS
        }
      }
    }
  }

  suspend fun loadBannerDrawable(packageName: String, activityName: String): Drawable? {
    bannerCache.get(packageName)?.let { return it }
    return withContext(Dispatchers.IO) {
      val drawable =
        runCatching {
          val component = ComponentName(packageName, activityName)
          pm.getActivityBanner(component) ?: pm.getApplicationBanner(packageName)
        }
          .getOrNull()
      if (drawable != null) {
        bannerCache.put(packageName, drawable)
      }
      drawable
    }
  }

  suspend fun loadIconDrawable(packageName: String, activityName: String): Drawable? {
    iconCache.get(packageName)?.let { return it }
    return withContext(Dispatchers.IO) {
      val drawable =
        runCatching {
          val component = ComponentName(packageName, activityName)
          pm.getActivityIcon(component)
        }
          .getOrElse { runCatching { pm.getApplicationIcon(packageName) }.getOrNull() }
      if (drawable != null) {
        iconCache.put(packageName, drawable)
      }
      drawable
    }
  }

  suspend fun launchApp(app: LauncherApp): Boolean {
    val launched =
      withContext(Dispatchers.Main) {
        val intent =
          pm.getLeanbackLaunchIntentForPackage(app.packageName)
            ?: pm.getLaunchIntentForPackage(app.packageName)
            ?: Intent(Intent.ACTION_MAIN).apply {
              component = ComponentName(app.packageName, app.activityName)
              addCategory(
                if (app.isTvNative) Intent.CATEGORY_LEANBACK_LAUNCHER else Intent.CATEGORY_LAUNCHER
              )
            }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching { context.startActivity(intent) }.isSuccess
      }
    if (launched) {
      val current = appMetaDao.getByPackage(app.packageName) ?: AppMetaEntity(app.packageName)
      appMetaDao.upsert(
        current.copy(
          launchCount = current.launchCount + 1,
          lastLaunchedAt = System.currentTimeMillis(),
        )
      )
    }
    return launched
  }

  suspend fun togglePin(packageName: String): Boolean {
    val current = appMetaDao.getByPackage(packageName) ?: AppMetaEntity(packageName)
    return if (current.isPinned) {
      appMetaDao.upsert(current.copy(isPinned = false, pinnedOrder = Int.MAX_VALUE))
      false
    } else {
      val nextOrder = (appMetaDao.maxPinnedOrder() ?: -1) + 1
      appMetaDao.upsert(current.copy(isPinned = true, pinnedOrder = nextOrder, isHidden = false))
      true
    }
  }

  suspend fun movePinned(packageName: String, direction: Int, currentPinned: List<LauncherApp>) {
    val index = currentPinned.indexOfFirst { it.packageName == packageName }
    val targetIndex = index + direction
    if (index == -1 || targetIndex !in currentPinned.indices) return
    val mutable = currentPinned.toMutableList()
    val moved = mutable.removeAt(index)
    mutable.add(targetIndex, moved)
    mutable.forEachIndexed { order, app ->
      val existing = appMetaDao.getByPackage(app.packageName) ?: AppMetaEntity(app.packageName)
      appMetaDao.upsert(existing.copy(isPinned = true, pinnedOrder = order))
    }
  }

  suspend fun setCategory(packageName: String, category: AppCategory) {
    val current = appMetaDao.getByPackage(packageName) ?: AppMetaEntity(packageName)
    appMetaDao.upsert(current.copy(customCategory = category.storageKey))
  }

  suspend fun setHidden(packageName: String, hidden: Boolean) {
    val current = appMetaDao.getByPackage(packageName) ?: AppMetaEntity(packageName)
    appMetaDao.upsert(
      current.copy(
        isHidden = hidden,
        isPinned = if (hidden) false else current.isPinned,
        pinnedOrder = if (hidden) Int.MAX_VALUE else current.pinnedOrder,
      )
    )
  }

  suspend fun unhideAll() {
    appMetaDao.unhideAll()
  }

  suspend fun saveChannel(channel: TvChannel) {
    val sortOrder =
      if (channel.id == 0L) (tvChannelDao.maxSortOrder() ?: -1) + 1 else channel.sortOrder
    tvChannelDao.upsert(
      TvChannelEntity(
        id = channel.id,
        name = channel.name.trim(),
        channelNumber = channel.channelNumber.trim(),
        streamUrl = channel.streamUrl.trim(),
        targetPackage = channel.targetPackage.trim(),
        colorIndex = channel.colorIndex,
        sortOrder = sortOrder,
      )
    )
  }

  suspend fun deleteChannel(channelId: Long) {
    tvChannelDao.deleteById(channelId)
  }

  fun launchChannel(channel: TvChannel): Boolean {
    val url = channel.streamUrl.trim()
    val pkg = channel.targetPackage.trim()
    // 1. If a stream/deep-link URL is specified, try opening it (prefer targetPackage if set)
    if (url.isNotEmpty()) {
      val parsed = runCatching { Uri.parse(url) }.getOrNull()
      if (parsed != null) {
        val viewIntent =
          Intent(Intent.ACTION_VIEW, parsed).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (pkg.isNotEmpty()) {
              setPackage(pkg)
            }
          }
        if (startSafe(viewIntent)) return true
        // Retry without package restriction if restricted package couldn't handle URL
        if (pkg.isNotEmpty()) {
          val genericView = Intent(Intent.ACTION_VIEW, parsed).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          if (startSafe(genericView)) return true
        }
      }
    }
    // 2. Fallback or direct launch of linked TV app
    if (pkg.isNotEmpty()) {
      val appIntent =
        pm.getLeanbackLaunchIntentForPackage(pkg)
          ?: pm.getLaunchIntentForPackage(pkg)
      if (appIntent != null) {
        appIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return startSafe(appIntent)
      }
    }
    return false
  }

  fun openAppInfo(packageName: String): Boolean =
    startSafe(
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    )

  fun requestUninstall(packageName: String): Boolean =
    startSafe(
      Intent(Intent.ACTION_DELETE).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    )

  fun openSystemSetting(action: String): Boolean {
    val primary = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (startSafe(primary)) return true
    return startSafe(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
  }

  fun openHomeSettings(): Boolean {
    val primary = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (startSafe(primary)) return true
    return openSystemSetting(Settings.ACTION_SETTINGS)
  }

  fun openVoiceInputSettings(): Boolean {
    val primary =
      Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (startSafe(primary)) return true
    return openSystemSetting(Settings.ACTION_ACCESSIBILITY_SETTINGS)
  }

  fun buildVoiceSearchIntent(prompt: String): Intent =
    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
      putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
    }

  fun launchExternalVoice(target: VoiceTarget, prompt: String): Boolean {
    val candidates =
      when (target) {
        VoiceTarget.GOOGLE_ASSISTANT ->
          listOf(
            Intent(Intent.ACTION_ASSIST),
            Intent(Intent.ACTION_VOICE_COMMAND),
            buildVoiceSearchIntent(prompt),
          )
        VoiceTarget.GOOGLE_VOICE,
        VoiceTarget.IN_APP_VOICE ->
          listOf(
            Intent(Intent.ACTION_VOICE_COMMAND),
            Intent(Intent.ACTION_ASSIST),
            buildVoiceSearchIntent(prompt),
          )
      }
    return candidates.any { candidate ->
      startSafe(candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
  }

  private fun startSafe(intent: Intent): Boolean =
    runCatching { context.startActivity(intent) }.isSuccess

  companion object {
    // Internal diagnostic / developer tools hidden from the TV dock
    private val EXCLUDED_PACKAGES =
      setOf(
        "com.android.traceur",
        "com.android.systemui",
      )

    private val MEDIA_KEYWORDS =
      listOf(
        "youtube",
        "netflix",
        "prime",
        "disney",
        "hbo",
        "plex",
        "kodi",
        "vlc",
        "fptplay",
        "fpt",
        "vtv",
        "vieon",
        "tv360",
        "mytv",
        "galaxy",
        "twitch",
        "jellyfin",
        "stremio",
        "smarttube",
        "video",
        "player",
        "iptv",
        "tv",
        "cinema",
        "movie",
        "stream",
      )
    private val MUSIC_KEYWORDS =
      listOf("spotify", "music", "soundcloud", "zing", "nhac", "tidal", "deezer", "audio", "radio", "podcast")
    private val GAME_KEYWORDS =
      listOf("game", "playgames", "retroarch", "ppsspp", "steam", "minecraft", "roblox", "arcade", "chess")
    private val SYSTEM_KEYWORDS =
      listOf("settings", "camera", "contacts", "dialer", "phone", "clock", "deskclock", "calendar", "android.vending", "store")
  }
}
