package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.R
import com.example.data.model.LauncherSettings
import com.example.data.model.WallpaperOption
import com.example.ui.theme.ObsidianBg
import java.io.File

@Composable
fun WallpaperBackdrop(
  settings: LauncherSettings,
  modifier: Modifier = Modifier,
) {
  val isPreview = LocalInspectionMode.current
  val context = LocalContext.current

  val data: Any =
    when (settings.wallpaper) {
      WallpaperOption.AURORA -> R.drawable.img_wallpaper_aurora
      WallpaperOption.CINEMA -> R.drawable.img_wallpaper_cinema
      WallpaperOption.DUSK -> R.drawable.img_wallpaper_dusk
      WallpaperOption.CUSTOM -> {
        val path = settings.customWallpaperPath
        if (path != null) File(path) else R.drawable.img_wallpaper_aurora
      }
    }

  // Cap decoded wallpaper to 720p RGB_565 to halve RAM & GPU fill-rate on 32-bit ARMv7 TVs
  val imageRequest =
    remember(data) {
      ImageRequest.Builder(context)
        .data(data)
        .size(1280, 720)
        .scale(Scale.FILL)
        .allowRgb565(true)
        .crossfade(false)
        .build()
    }

  val previewRes =
    when (settings.wallpaper) {
      WallpaperOption.CINEMA -> R.drawable.img_wallpaper_cinema
      WallpaperOption.DUSK -> R.drawable.img_wallpaper_dusk
      else -> R.drawable.img_wallpaper_aurora
    }
  val previewPainter = if (isPreview) painterResource(previewRes) else null

  val scrimBrush =
    remember(settings.dimmerAlpha) {
      Brush.verticalGradient(
        colors =
          listOf(
            ObsidianBg.copy(alpha = (settings.dimmerAlpha * 0.85f).coerceIn(0.1f, 0.85f)),
            ObsidianBg.copy(alpha = settings.dimmerAlpha),
            ObsidianBg.copy(alpha = (settings.dimmerAlpha + 0.34f).coerceIn(0.55f, 0.95f)),
          )
      )
    }

  Box(modifier = modifier.fillMaxSize().background(ObsidianBg)) {
    AsyncImage(
      model = imageRequest,
      contentDescription = null,
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Single scrim pass (no secondary radial alpha layer) to reduce overdraw on ARMv7 GPUs
    Box(modifier = Modifier.fillMaxSize().background(scrimBrush))
  }
}
