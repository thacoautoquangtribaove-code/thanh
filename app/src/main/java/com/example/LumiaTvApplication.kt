package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

/**
 * Custom Application tuned for low-RAM 32-bit ARMv7 Android TV devices:
 * - Caps image memory cache at 15% of heap to prevent OOM / launcher kills
 * - Caps disk cache at 32 MB
 * - Enables RGB_565 for opaque backgrounds (50% lower bitmap RAM)
 * - Disables crossfade overhead for snappy 60fps dock scrolling
 */
class LumiaTvApplication : Application(), ImageLoaderFactory {

  override fun newImageLoader(): ImageLoader =
    ImageLoader.Builder(this)
      .allowRgb565(true)
      .crossfade(false)
      .memoryCache {
        MemoryCache.Builder(this)
          .maxSizePercent(0.15)
          .build()
      }
      .diskCache {
        DiskCache.Builder()
          .directory(cacheDir.resolve("coil_cache"))
          .maxSizeBytes(32L * 1024L * 1024L)
          .build()
      }
      .respectCacheHeaders(false)
      .build()
}
