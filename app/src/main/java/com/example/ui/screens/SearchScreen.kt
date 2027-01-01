package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.data.model.AppCategory
import com.example.data.model.CardStyle
import com.example.data.model.LauncherApp
import com.example.ui.LauncherUiState
import com.example.ui.components.AmbientIconPill
import com.example.ui.components.AppTileCard
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SearchScreen(
  uiState: LauncherUiState,
  repository: AppCatalogRepository,
  onQueryChange: (String) -> Unit,
  onCategoryChange: (AppCategory?) -> Unit,
  onLaunchApp: (LauncherApp) -> Unit,
  onAppMenu: (LauncherApp) -> Unit,
  onAppFocused: (LauncherApp) -> Unit,
  onVoiceClick: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val results = uiState.searchResults
  val accent = MaterialTheme.colorScheme.primary

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompact = maxWidth < 600.dp
    val pad = if (isCompact) 18.dp else 36.dp
    val minTile =
      if (uiState.settings.cardStyle == CardStyle.RECTANGLE) {
        if (isCompact) 148.dp else 200.dp
      } else {
        if (isCompact) 104.dp else 132.dp
      }

    Column(
      modifier = Modifier.fillMaxSize().padding(top = if (isCompact) 12.dp else 20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header + Search input
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
      ) {
        AmbientIconPill(
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.cd_back),
          onClick = onBack,
          testTag = "search_back_button",
        )
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onQueryChange,
          singleLine = true,
          placeholder = {
            Text(
              text = stringResource(R.string.search_placeholder),
              color = TextMuted,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = accent,
            )
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("search_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = TextSecondary,
                )
              }
            }
          },
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = SurfaceGlass,
              unfocusedContainerColor = SurfaceCard,
              focusedBorderColor = accent,
              unfocusedBorderColor = BorderSubtle,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
              cursorColor = accent,
            ),
          modifier = Modifier.weight(1f).testTag("search_input"),
        )
        AmbientIconPill(
          icon = Icons.Rounded.Mic,
          contentDescription = stringResource(R.string.cd_voice_search),
          onClick = onVoiceClick,
          testTag = "search_voice_button",
        )
      }

      // Category Filter Chips
      LazyRow(
        contentPadding = PaddingValues(horizontal = pad),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item(key = "cat_all") {
          FilterChip(
            selected = uiState.searchCategoryFilter == null,
            onClick = { onCategoryChange(null) },
            label = { Text(stringResource(R.string.category_all_chip)) },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = SurfaceCard,
                labelColor = TextSecondary,
                selectedContainerColor = accent,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.height(48.dp).testTag("search_chip_all"),
          )
        }
        items(items = AppCategory.entries, key = { it.storageKey }) { cat ->
          FilterChip(
            selected = uiState.searchCategoryFilter == cat,
            onClick = { onCategoryChange(cat) },
            leadingIcon = {
              Icon(
                imageVector = cat.icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = { Text(stringResource(cat.labelRes)) },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = SurfaceCard,
                labelColor = TextSecondary,
                iconColor = TextSecondary,
                selectedContainerColor = accent,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.height(48.dp).testTag("search_chip_${cat.storageKey}"),
          )
        }
      }

      // Results Grid or Empty State
      if (results.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxSize().padding(pad),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(24.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
                .padding(32.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SearchOff,
              contentDescription = null,
              tint = TextSecondary,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = stringResource(R.string.search_empty_title),
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
            )
            Text(
              text = stringResource(R.string.search_empty_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
            Spacer(Modifier.height(4.dp))
            Button(
              onClick = {
                onQueryChange("")
                onCategoryChange(null)
              },
              modifier = Modifier.height(48.dp).testTag("search_reset_button"),
            ) {
              Text(stringResource(R.string.action_clear_filter))
            }
          }
        }
      } else {
        Text(
          text = stringResource(R.string.meta_app_count, results.size),
          style = MaterialTheme.typography.labelLarge,
          color = TextSecondary,
          modifier = Modifier.padding(horizontal = pad),
        )
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = minTile),
          contentPadding = PaddingValues(horizontal = pad, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(items = results, key = { it.packageName }) { app ->
            AppTileCard(
              app = app,
              repository = repository,
              cardStyle = uiState.settings.cardStyle,
              showLabel = true,
              width = minTile,
              onClick = { onLaunchApp(app) },
              onLongClick = { onAppMenu(app) },
              onFocused = { onAppFocused(app) },
            )
          }
        }
      }
    }
  }
}
