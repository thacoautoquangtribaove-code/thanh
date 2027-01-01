package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.data.model.AccentOption

val LumiaShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun LumiaTvTheme(
  accent: AccentOption = AccentOption.AMBER,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    darkColorScheme(
      primary = accent.primaryColor(),
      onPrimary = accent.onPrimaryColor(),
      primaryContainer = accent.containerColor(),
      onPrimaryContainer = TextPrimary,
      secondary = TextSecondary,
      onSecondary = ObsidianBg,
      secondaryContainer = SurfaceElevated,
      onSecondaryContainer = TextPrimary,
      tertiary = AccentCyan,
      background = ObsidianBg,
      onBackground = TextPrimary,
      surface = SurfaceSolid,
      onSurface = TextPrimary,
      surfaceVariant = SurfaceElevated,
      onSurfaceVariant = TextSecondary,
      outline = BorderSubtle,
      error = StatusRed,
      onError = ObsidianBg,
    )

  MaterialTheme(
    colorScheme = colorScheme,
    typography = LumiaTypography,
    shapes = LumiaShapes,
    content = content,
  )
}
