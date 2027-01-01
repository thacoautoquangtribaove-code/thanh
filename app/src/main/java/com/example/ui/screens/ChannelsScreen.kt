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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TvChannel
import com.example.ui.components.AmbientIconPill
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileTints

@Composable
fun ChannelsScreen(
  channels: List<TvChannel>,
  onAddChannel: () -> Unit,
  onEditChannel: (TvChannel) -> Unit,
  onLaunchChannel: (TvChannel) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)
  val accent = MaterialTheme.colorScheme.primary

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompact = maxWidth < 600.dp
    val pad = if (isCompact) 18.dp else 36.dp

    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 880.dp)
          .align(Alignment.TopCenter)
          .padding(top = if (isCompact) 12.dp else 20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.weight(1f),
        ) {
          AmbientIconPill(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBack,
            testTag = "channels_back_button",
          )
          Column {
            Text(
              text = stringResource(R.string.channels_title),
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
            )
            Text(
              text = stringResource(R.string.channels_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Spacer(Modifier.size(10.dp))
        Button(
          onClick = onAddChannel,
          modifier = Modifier.height(48.dp).testTag("channels_add_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.size(6.dp))
          Text(stringResource(R.string.action_add_channel))
        }
      }

      if (channels.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxSize().padding(pad),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier =
              Modifier.widthIn(max = 520.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
                .padding(32.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.LiveTv,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = stringResource(R.string.empty_channels_title),
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
            )
            Text(
              text = stringResource(R.string.empty_channels_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
            Spacer(Modifier.height(4.dp))
            Button(
              onClick = onAddChannel,
              modifier = Modifier.height(48.dp).testTag("empty_add_channel_button"),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.size(6.dp))
              Text(stringResource(R.string.action_add_channel))
            }
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = pad, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(items = channels, key = { it.id }) { channel ->
            val tint = TileTints[channel.colorIndex.mod(TileTints.size)]
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(SurfaceCard)
                  .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                  .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(tint)
                      .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp)),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LiveTv,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                  )
                }
                Column {
                  val displayTitle =
                    if (channel.channelNumber.isNotBlank()) "${channel.channelNumber} · ${channel.name}"
                    else channel.name
                  Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  val subtitle =
                    channel.streamUrl.ifBlank { channel.targetPackage }
                  Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                  onClick = { onLaunchChannel(channel) },
                  modifier = Modifier.testTag("channel_play_${channel.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.action_launch),
                    tint = accent,
                  )
                }
                IconButton(
                  onClick = { onEditChannel(channel) },
                  modifier = Modifier.testTag("channel_edit_${channel.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.action_edit_channel),
                    tint = TextSecondary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
