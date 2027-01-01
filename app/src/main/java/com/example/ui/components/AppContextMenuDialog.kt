package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.data.model.AppCategory
import com.example.data.model.LauncherApp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.StatusRed
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSolid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppContextMenuDialog(
  app: LauncherApp,
  pinnedIndex: Int,
  pinnedTotal: Int,
  repository: AppCatalogRepository,
  onLaunch: () -> Unit,
  onTogglePin: () -> Unit,
  onMoveLeft: () -> Unit,
  onMoveRight: () -> Unit,
  onCategorySelected: (AppCategory) -> Unit,
  onHide: () -> Unit,
  onAppInfo: () -> Unit,
  onUninstall: () -> Unit,
  onDismiss: () -> Unit,
) {
  val accent = MaterialTheme.colorScheme.primary

  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(SurfaceSolid)
          .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
          ) {
            AppArtwork(
              app = app,
              repository = repository,
              preferBanner = false,
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(38.dp),
            )
          }
          Column {
            Text(
              text = app.label,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = stringResource(R.string.meta_version, app.versionName),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("menu_close_button")) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = TextSecondary,
          )
        }
      }

      HorizontalDivider(color = BorderSubtle)

      MenuActionItem(
        icon = Icons.Rounded.PlayArrow,
        label = stringResource(R.string.action_launch),
        tint = accent,
        onClick = onLaunch,
        testTag = "menu_launch",
      )

      MenuActionItem(
        icon = Icons.Rounded.PushPin,
        label =
          stringResource(if (app.isPinned) R.string.action_unpin else R.string.action_pin),
        tint = if (app.isPinned) accent else TextPrimary,
        onClick = onTogglePin,
        testTag = "menu_toggle_pin",
      )

      if (app.isPinned && pinnedTotal > 1) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          if (pinnedIndex > 0) {
            Box(modifier = Modifier.weight(1f)) {
              MenuActionItem(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                label = stringResource(R.string.action_move_left),
                tint = TextPrimary,
                onClick = onMoveLeft,
                testTag = "menu_move_left",
              )
            }
          }
          if (pinnedIndex in 0 until pinnedTotal - 1) {
            Box(modifier = Modifier.weight(1f)) {
              MenuActionItem(
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                label = stringResource(R.string.action_move_right),
                tint = TextPrimary,
                onClick = onMoveRight,
                testTag = "menu_move_right",
              )
            }
          }
        }
      }

      Spacer(Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.action_change_category),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AppCategory.entries.forEach { category ->
          val selected = app.category == category
          FilterChip(
            selected = selected,
            onClick = { onCategorySelected(category) },
            label = { Text(stringResource(category.labelRes)) },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = SurfaceElevated,
                labelColor = TextSecondary,
                selectedContainerColor = accent,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.height(48.dp).testTag("menu_cat_${category.storageKey}"),
          )
        }
      }

      HorizontalDivider(color = BorderSubtle)

      MenuActionItem(
        icon = Icons.Rounded.VisibilityOff,
        label = stringResource(R.string.action_hide_app),
        tint = TextPrimary,
        onClick = onHide,
        testTag = "menu_hide",
      )

      MenuActionItem(
        icon = Icons.Rounded.Info,
        label = stringResource(R.string.action_app_info),
        tint = TextPrimary,
        onClick = onAppInfo,
        testTag = "menu_app_info",
      )

      if (!app.isSystemApp) {
        MenuActionItem(
          icon = Icons.Rounded.Delete,
          label = stringResource(R.string.action_uninstall),
          tint = StatusRed,
          onClick = onUninstall,
          testTag = "menu_uninstall",
        )
      }
    }
  }
}

@Composable
private fun MenuActionItem(
  icon: ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (isFocused) accent.copy(alpha = 0.2f) else SurfaceElevated)
        .border(
          if (isFocused) 1.5.dp else 0.dp,
          if (isFocused) accent else Color.Transparent,
          RoundedCornerShape(12.dp),
        )
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag)
        .padding(horizontal = 14.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.titleSmall,
      color = tint,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
