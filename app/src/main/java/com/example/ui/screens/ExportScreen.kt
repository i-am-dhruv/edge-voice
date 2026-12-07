package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.edgetts.SubtitleFormat
import com.example.R
import com.example.ui.EdgeVoiceUiState
import com.example.ui.StudioSynthesisSnapshot
import com.example.ui.components.StudioCard
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.EdgeVoiceThemeTokens
import com.example.ui.theme.MonoCodeStyle
import java.util.Locale

@Composable
fun ExportScreen(
    uiState: EdgeVoiceUiState,
    onGoToStudio: () -> Unit,
    onSaveMp3: () -> Unit,
    onShareMp3: () -> Unit,
    onSelectSubtitleFormat: (SubtitleFormat) -> Unit,
    onSelectWordsPerCue: (Int) -> Unit,
    onCopyCaptions: (String) -> Unit,
    onSaveCaptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = uiState.studioSnapshot

    if (snapshot == null) {
        EmptyExportState(
            onGoToStudio = onGoToStudio,
            modifier = modifier
        )
        return
    }

    val captionsText = remember(snapshot.result, uiState.subtitleFormat, uiState.wordsPerCue) {
        when (uiState.subtitleFormat) {
            SubtitleFormat.SRT -> snapshot.result.toSrt(wordsPerCue = uiState.wordsPerCue)
            SubtitleFormat.VTT -> snapshot.result.toVtt(wordsPerCue = uiState.wordsPerCue)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AudioOutputCard(
            snapshot = snapshot,
            onSaveMp3 = onSaveMp3,
            onShareMp3 = onShareMp3
        )

        CaptionsOutputCard(
            subtitleFormat = uiState.subtitleFormat,
            wordsPerCue = uiState.wordsPerCue,
            captionsText = captionsText,
            onSelectFormat = onSelectSubtitleFormat,
            onSelectWordsPerCue = onSelectWordsPerCue,
            onCopy = { onCopyCaptions(captionsText) },
            onSaveFile = onSaveCaptions
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun EmptyExportState(
    onGoToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = EdgeVoiceThemeTokens.extended

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AudioFile,
                    contentDescription = null,
                    tint = extended.accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = stringResource(R.string.export_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.export_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onGoToStudio,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("export_open_studio_button")
            ) {
                Text(
                    text = stringResource(R.string.export_go_to_studio),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun AudioOutputCard(
    snapshot: StudioSynthesisSnapshot,
    onSaveMp3: () -> Unit,
    onShareMp3: () -> Unit
) {
    val extended = EdgeVoiceThemeTokens.extended
    val sizeKb = snapshot.result.audioBytes.size / 1024.0
    val formattedSize = String.format(Locale.US, "%.1f KB", sizeKb)

    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.export_audio_section),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = extended.successContainer
            ) {
                Text(
                    text = stringResource(R.string.export_audio_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.success,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "${snapshot.voiceDisplayName} (${snapshot.voiceLocale})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AudioMetricTile(
                label = stringResource(R.string.export_metric_duration),
                value = formatTimeMs(snapshot.result.totalDurationMs),
                modifier = Modifier.weight(1f)
            )
            AudioMetricTile(
                label = stringResource(R.string.export_metric_size),
                value = formattedSize,
                modifier = Modifier.weight(1f)
            )
            AudioMetricTile(
                label = stringResource(R.string.export_metric_latency),
                value = "${snapshot.result.latencyMs}ms",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSaveMp3,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_mp3_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = stringResource(R.string.export_save_mp3))
            }

            OutlinedButton(
                onClick = onShareMp3,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, extended.hairlineStrong),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_mp3_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.IosShare,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = stringResource(R.string.export_share_mp3))
            }
        }
    }
}

@Composable
private fun AudioMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CaptionsOutputCard(
    subtitleFormat: SubtitleFormat,
    wordsPerCue: Int,
    captionsText: String,
    onSelectFormat: (SubtitleFormat) -> Unit,
    onSelectWordsPerCue: (Int) -> Unit,
    onCopy: () -> Unit,
    onSaveFile: () -> Unit
) {
    val extended = EdgeVoiceThemeTokens.extended

    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Subtitles,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.export_captions_section),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(
                    SubtitleFormat.SRT to "SRT",
                    SubtitleFormat.VTT to "VTT"
                ).forEach { (fmt, label) ->
                    val selected = subtitleFormat == fmt
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                        modifier = Modifier
                            .testTag("subtitle_format_${label.lowercase()}")
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onSelectFormat(fmt) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = extended.hairline)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.export_words_per_cue),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(4, 6, 8, 12).forEach { count ->
                    val active = wordsPerCue == count
                    Surface(
                        shape = CircleShape,
                        color = if (active) extended.accentContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .testTag("words_per_cue_$count")
                            .clip(CircleShape)
                            .clickable { onSelectWordsPerCue(count) }
                    ) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) extended.onAccentContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(min = 120.dp, max = 220.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, extended.hairline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = captionsText.ifBlank { stringResource(R.string.export_no_captions) },
                    style = MonoCodeStyle,
                    color = if (captionsText.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCopy,
                enabled = captionsText.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, extended.hairlineStrong),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("copy_captions_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = stringResource(R.string.export_copy_captions))
            }

            Button(
                onClick = onSaveFile,
                enabled = captionsText.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.accent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_captions_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = stringResource(R.string.export_save_captions))
            }
        }
    }
}
