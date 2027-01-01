package com.example.ui.components

import android.view.KeyEvent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.data.model.CardStyle
import com.example.data.model.LauncherApp
import com.example.data.model.TvChannel
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.StatusRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileTints

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DockChannelTile(
  channel: TvChannel,
  tileHeight: Dp,
  showLabel: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onFocused: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  val tint = TileTints[channel.colorIndex.mod(TileTints.size)]
  val tileWidth = tileHeight * 1.48f

  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.11f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "dock_ch_scale",
    )
  val borderWidth by
    animateDpAsState(
      targetValue = if (isFocused) 2.5.dp else 1.dp,
      animationSpec = spring(stiffness = Spring.StiffnessMedium),
      label = "dock_ch_border",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (isFocused) accent else BorderSubtle,
      label = "dock_ch_border_color",
    )
  val cornerShape = RoundedCornerShape(18.dp)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      modifier
        .width(tileWidth)
        .zIndex(if (isFocused) 2f else 0f)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .testTag("dock_channel_${channel.id}"),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(tileHeight)
          .clip(cornerShape)
          .background(
            Brush.linearGradient(
              colors = listOf(tint.copy(alpha = 0.96f), ObsidianDeep.copy(alpha = 0.92f))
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
          .combinedClickable(onClick = onClick, onLongClick = onLongClick)
          .padding(10.dp),
    ) {
      // Top-left LIVE pill
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier =
          Modifier.align(Alignment.TopStart)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
      ) {
        Box(
          modifier = Modifier.size(6.dp).clip(CircleShape).background(StatusRed)
        )
        Text(
          text = stringResource(R.string.badge_live),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
        )
      }

      // Top-right channel number badge
      if (channel.channelNumber.isNotBlank()) {
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .clip(RoundedCornerShape(6.dp))
              .background(accent.copy(alpha = 0.22f))
              .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
              .padding(horizontal = 6.dp, vertical = 1.dp),
        ) {
          Text(
            text = channel.channelNumber,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
          )
        }
      }

      // Center channel emblem & name
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
      ) {
        Icon(
          imageVector = Icons.Rounded.LiveTv,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = channel.name,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    if (showLabel) {
      Spacer(Modifier.height(6.dp))
      Text(
        text = channel.name,
        style = MaterialTheme.typography.labelMedium,
        color = if (isFocused) TextPrimary else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DockAppTile(
  app: LauncherApp,
  repository: AppCatalogRepository,
  cardStyle: CardStyle,
  tileHeight: Dp,
  showLabel: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onFocused: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  val tint = TileTints[app.tintSeed % TileTints.size]
  val isWide = cardStyle == CardStyle.RECTANGLE
  val isCircle = cardStyle == CardStyle.CIRCLE
  val tileWidth =
    when {
      isWide && app.hasBanner -> tileHeight * 1.72f
      isWide -> tileHeight * 1.48f
      else -> tileHeight
    }

  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.11f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "dock_app_scale",
    )
  val borderWidth by
    animateDpAsState(
      targetValue = if (isFocused) 2.5.dp else 1.dp,
      animationSpec = spring(stiffness = Spring.StiffnessMedium),
      label = "dock_app_border",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (isFocused) accent else BorderSubtle,
      label = "dock_app_border_color",
    )
  val cornerShape = if (isCircle) CircleShape else RoundedCornerShape(18.dp)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      modifier
        .width(tileWidth)
        .zIndex(if (isFocused) 2f else 0f)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .testTag("dock_app_${app.packageName}"),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(tileHeight)
          .clip(cornerShape)
          .background(
            Brush.linearGradient(
              colors = listOf(tint.copy(alpha = 0.94f), ObsidianDeep.copy(alpha = 0.92f))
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
          .combinedClickable(onClick = onClick, onLongClick = onLongClick),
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
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxSize().padding(if (isCircle) 10.dp else 12.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(tileHeight * (if (isCircle) 0.7f else 0.62f))
                .clip(if (isCircle) CircleShape else RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.08f)),
          ) {
            AppArtwork(
              app = app,
              repository = repository,
              preferBanner = false,
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize().padding(5.dp),
            )
          }
        }
      }

      if (app.isPinned) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(if (isCircle) 8.dp else 6.dp)
              .size(20.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.56f))
              .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
        ) {
          Icon(
            imageVector = Icons.Rounded.PushPin,
            contentDescription = stringResource(R.string.badge_pinned),
            tint = accent,
            modifier = Modifier.size(11.dp),
          )
        }
      }
    }

    if (showLabel) {
      Spacer(Modifier.height(6.dp))
      Text(
        text = app.label,
        style = MaterialTheme.typography.labelMedium,
        color = if (isFocused) TextPrimary else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun DockActionTile(
  icon: ImageVector,
  label: String,
  tileHeight: Dp,
  cardStyle: CardStyle,
  showLabel: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.09f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "dock_action_scale",
    )
  val isCircle = cardStyle == CardStyle.CIRCLE
  val cornerShape = if (isCircle) CircleShape else RoundedCornerShape(18.dp)
  val tileWidth =
    if (cardStyle == CardStyle.RECTANGLE) tileHeight * 1.12f else tileHeight

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      modifier
        .width(tileWidth)
        .zIndex(if (isFocused) 2f else 0f)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        },
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxWidth()
          .height(tileHeight)
          .clip(cornerShape)
          .background(if (isFocused) accent.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.07f))
          .border(
            if (isFocused) 2.dp else 1.dp,
            if (isFocused) accent else BorderSubtle,
            cornerShape,
          )
          .onFocusChanged { isFocused = it.isFocused }
          .clickable(role = Role.Button, onClick = onClick)
          .testTag(testTag),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (isFocused) accent else TextPrimary,
        modifier = Modifier.size(28.dp),
      )
    }

    if (showLabel) {
      Spacer(Modifier.height(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (isFocused) accent else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}
