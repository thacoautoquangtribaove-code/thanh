package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.LauncherApp
import com.example.data.model.TvChannel
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.StatusRed
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSolid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileTints

@Composable
fun ChannelEditorDialog(
  initialChannel: TvChannel?,
  installedApps: List<LauncherApp>,
  onSave: (TvChannel) -> Unit,
  onDelete: (TvChannel) -> Unit,
  onDismiss: () -> Unit,
) {
  val isEditing = initialChannel != null
  var name by remember(initialChannel) { mutableStateOf(initialChannel?.name.orEmpty()) }
  var number by remember(initialChannel) { mutableStateOf(initialChannel?.channelNumber.orEmpty()) }
  var streamUrl by remember(initialChannel) { mutableStateOf(initialChannel?.streamUrl.orEmpty()) }
  var targetPackage by remember(initialChannel) { mutableStateOf(initialChannel?.targetPackage.orEmpty()) }
  var colorIndex by remember(initialChannel) { mutableIntStateOf(initialChannel?.colorIndex ?: 0) }
  var errorRes by remember { mutableStateOf<Int?>(null) }

  val accent = MaterialTheme.colorScheme.primary
  val textFieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = SurfaceElevated,
      unfocusedContainerColor = SurfaceElevated,
      focusedBorderColor = accent,
      unfocusedBorderColor = BorderSubtle,
      focusedTextColor = TextPrimary,
      unfocusedTextColor = TextPrimary,
      cursorColor = accent,
    )

  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(SurfaceSolid)
          .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text =
            stringResource(
              if (isEditing) R.string.action_edit_channel else R.string.action_add_channel
            ),
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
        )
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("channel_editor_close")) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = TextSecondary,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            errorRes = null
          },
          label = { Text(stringResource(R.string.channel_name_label)) },
          placeholder = { Text(stringResource(R.string.channel_name_hint), color = TextMuted) },
          singleLine = true,
          colors = textFieldColors,
          modifier = Modifier.weight(1.7f).testTag("channel_name_input"),
        )
        OutlinedTextField(
          value = number,
          onValueChange = { number = it },
          label = { Text(stringResource(R.string.channel_number_label)) },
          placeholder = { Text(stringResource(R.string.channel_number_hint), color = TextMuted) },
          singleLine = true,
          colors = textFieldColors,
          modifier = Modifier.weight(1f).testTag("channel_number_input"),
        )
      }

      OutlinedTextField(
        value = streamUrl,
        onValueChange = {
          streamUrl = it
          errorRes = null
        },
        label = { Text(stringResource(R.string.channel_url_label)) },
        placeholder = { Text(stringResource(R.string.channel_url_hint), color = TextMuted) },
        singleLine = true,
        colors = textFieldColors,
        modifier = Modifier.fillMaxWidth().testTag("channel_url_input"),
      )

      Text(
        text = stringResource(R.string.channel_app_label),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "app_none") {
          FilterChip(
            selected = targetPackage.isEmpty(),
            onClick = { targetPackage = "" },
            label = { Text(stringResource(R.string.channel_app_none)) },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = SurfaceElevated,
                labelColor = TextSecondary,
                selectedContainerColor = accent,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.height(48.dp),
          )
        }
        items(items = installedApps, key = { it.packageName }) { app ->
          FilterChip(
            selected = targetPackage == app.packageName,
            onClick = {
              targetPackage = app.packageName
              errorRes = null
            },
            label = { Text(app.label) },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = SurfaceElevated,
                labelColor = TextSecondary,
                selectedContainerColor = accent,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.height(48.dp),
          )
        }
      }

      Text(
        text = stringResource(R.string.channel_color_label),
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TileTints.forEachIndexed { idx, tint ->
          val selected = idx == colorIndex.mod(TileTints.size)
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(tint)
                .border(
                  width = if (selected) 2.5.dp else 1.dp,
                  color = if (selected) accent else BorderSubtle,
                  shape = CircleShape,
                )
                .clickable { colorIndex = idx }
                .testTag("channel_color_$idx"),
          ) {
            if (selected) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      errorRes?.let { resId ->
        Text(
          text = stringResource(resId),
          style = MaterialTheme.typography.bodyMedium,
          color = StatusRed,
        )
      }

      Spacer(Modifier.height(4.dp))
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        if (initialChannel != null) {
          OutlinedButton(
            onClick = { onDelete(initialChannel) },
            modifier = Modifier.height(48.dp).testTag("channel_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Delete,
              contentDescription = null,
              tint = StatusRed,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.action_delete_channel), color = StatusRed)
          }
        } else {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.height(48.dp).testTag("channel_cancel_button"),
          ) {
            Text(stringResource(R.string.action_cancel), color = TextSecondary)
          }
        }

        Button(
          onClick = {
            when {
              name.isBlank() -> errorRes = R.string.error_channel_name_required
              streamUrl.isBlank() && targetPackage.isBlank() ->
                errorRes = R.string.error_channel_target_required
              else ->
                onSave(
                  TvChannel(
                    id = initialChannel?.id ?: 0L,
                    name = name.trim(),
                    channelNumber = number.trim(),
                    streamUrl = streamUrl.trim(),
                    targetPackage = targetPackage.trim(),
                    colorIndex = colorIndex,
                    sortOrder = initialChannel?.sortOrder ?: 0,
                  )
                )
            }
          },
          modifier = Modifier.height(48.dp).testTag("channel_save_button"),
        ) {
          Text(stringResource(R.string.action_save))
        }
      }
    }
  }
}
