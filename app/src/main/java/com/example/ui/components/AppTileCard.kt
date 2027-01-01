package com.example.ui.components

import android.graphics.drawable.Drawable
import android.view.KeyEvent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.data.model.CardStyle
import com.example.data.model.LauncherApp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileTints

@Composable
fun AppArtwork(
  app: LauncherApp,
  repository: AppCatalogRepository,
  preferBanner: Boolean,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Fit,
) {
  val drawable by
    produceState<Drawable?>(
      initialValue = null,
      key1 = app.packageName,
      key2 = preferBanner,
    ) {
      value =
        if (preferBanner && app.hasBanner) {
          repository.loadBannerDrawable(app.packageName, app.activityName)
            ?: repository.loadIconDrawable(app.packageName, app.activityName)
        } else {
          repository.loadIconDrawable(app.packageName, app.activityName)
        }
    }

  if (drawable != null) {
    AsyncImage(
      model = drawable,
      contentDescription = app.label,
      contentScale = contentScale,
      modifier = modifier,
    )
  } else {
    Box(
      contentAlignment = Alignment.Center,
      modifier = modifier,
    ) {
      Icon(
        imageVector = Icons.Rounded.Apps,
        contentDescription = app.label,
        tint = TextSecondary.copy(alpha = 0.7f),
        modifier = Modifier.size(32.dp),
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTileCard(
  app: LauncherApp,
  repository: AppCatalogRepository,
  cardStyle: CardStyle,
  showLabel: Boolean,
  width: Dp,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onFocused: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.07f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "tile_scale",
    )
  val borderWidth by
    animateDpAsState(
      targetValue = if (isFocused) 2.5.dp else 1.dp,
      animationSpec = spring(stiffness = Spring.StiffnessMedium),
      label = "tile_border",
    )
  val accent = MaterialTheme.colorScheme.primary
  val borderColor by
    animateColorAsState(
      targetValue = if (isFocused) accent else BorderSubtle,
      label = "tile_border_color",
    )

  val tintColor = TileTints[app.tintSeed % TileTints.size]
  val isWide = cardStyle == CardStyle.RECTANGLE
  val isCircle = cardStyle == CardStyle.CIRCLE
  val aspect = if (isWide) 16f / 9f else 1f
  val cornerShape = if (isCircle) CircleShape else RoundedCornerShape(16.dp)

  Column(
    modifier =
      modifier
        .width(width)
        .zIndex(if (isFocused) 1f else 0f)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .testTag("app_tile_${app.packageName}"),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(aspect)
          .shadow(
            elevation = if (isFocused) 18.dp else 4.dp,
            shape = cornerShape,
            ambientColor = if (isFocused) accent.copy(alpha = 0.45f) else Color.Black,
            spotColor = if (isFocused) accent.copy(alpha = 0.55f) else Color.Black,
          )
          .clip(cornerShape)
          .background(
            Brush.linearGradient(
              colors = listOf(tintColor.copy(alpha = 0.96f), ObsidianDeep.copy(alpha = 0.94f))
            )
          )
          .border(borderWidth, borderColor, cornerShape)
          .onFocusChanged { focusState ->
            isFocused = focusState.isFocused
            if (focusState.isFocused) onFocused()
          }
          .onPreviewKeyEvent { keyEvent ->
            if (
              keyEvent.type == KeyEventType.KeyUp &&
                keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_MENU
            ) {
              onLongClick()
              true
            } else {
              false
            }
          }
          .combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick,
          ),
    ) {
      if (isWide && app.hasBanner) {
        AppArtwork(
          app = app,
          repository = repository,
          preferBanner = true,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        // Polished ambient showcase centered icon for apps without 16:9 TV banners
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxSize().padding(if (isCircle) 10.dp else 14.dp),
        ) {
          Box(
            modifier =
              Modifier.size(if (isWide) 62.dp else 66.dp)
                .clip(if (isCircle) CircleShape else RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center,
          ) {
            AppArtwork(
              app = app,
              repository = repository,
              preferBanner = false,
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize().padding(6.dp),
            )
          }
        }
      }

      // Subtle bottom gradient inside tile for contrast when showing badges
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.42f),
                  )
              )
            )
      )

      // Top-right badge for pinned apps
      if (app.isPinned) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(8.dp)
              .size(22.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.58f))
              .border(1.dp, accent.copy(alpha = 0.7f), CircleShape),
        ) {
          Icon(
            imageVector = Icons.Rounded.PushPin,
            contentDescription = stringResource(R.string.badge_pinned),
            tint = accent,
            modifier = Modifier.size(12.dp),
          )
        }
      }

      // Subtle bottom-left TV tag on TV-native wide tiles
      if (app.isTvNative && isWide) {
        Box(
          modifier =
            Modifier.align(Alignment.BottomStart)
              .padding(8.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Color.Black.copy(alpha = 0.6f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = stringResource(R.string.badge_tv),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
          )
        }
      }
    }

    if (showLabel) {
      Spacer(modifier = Modifier.height(7.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = 2.dp),
      ) {
        Text(
          text = app.label,
          style = MaterialTheme.typography.titleSmall,
          color = if (isFocused) TextPrimary else TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
