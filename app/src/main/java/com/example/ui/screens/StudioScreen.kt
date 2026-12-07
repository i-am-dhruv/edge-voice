package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.edgetts.PlaybackState
import com.edgetts.WordTiming
import com.example.R
import com.example.data.EdgeVoiceRepository
import com.example.data.ProsodyPreset
import com.example.data.ScriptSample
import com.example.ui.EdgeVoiceUiState
import com.example.ui.components.StudioCard
import com.example.ui.theme.EdgeVoiceThemeTokens

@Composable
fun StudioScreen(
    uiState: EdgeVoiceUiState,
    playbackState: PlaybackState,
    onScriptChange: (String) -> Unit,
    onClearScript: () -> Unit,
    onApplySample: (ScriptSample) -> Unit,
    onSetSyncMode: (Boolean) -> Unit,
    onSeekToWord: (Long) -> Unit,
    onOpenVoices: () -> Unit,
    onToggleProsodyExpanded: () -> Unit,
    onRateChange: (Int) -> Unit,
    onPitchChange: (Int) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onApplyPreset: (ProsodyPreset) -> Unit,
    onResetProsody: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeWordIndex = when (playbackState) {
        is PlaybackState.Playing -> if (!uiState.isCurrentPlaybackPreview) playbackState.activeWordIndex else -1
        is PlaybackState.Paused -> if (!uiState.isCurrentPlaybackPreview) playbackState.activeWordIndex else -1
        else -> -1
    }
    val wordTimings = uiState.studioSnapshot?.result?.wordTimings.orEmpty()
    val canShowSync = wordTimings.isNotEmpty() && !uiState.isCurrentPlaybackPreview

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        VoiceSelectorCard(
            displayName = uiState.selectedVoiceDisplayName,
            locale = uiState.selectedVoiceLocale,
            gender = uiState.selectedVoiceGender,
            personalities = uiState.selectedVoice?.voiceTag?.voicePersonalities.orEmpty(),
            onClick = onOpenVoices
        )

        ScriptCanvasCard(
            scriptText = uiState.scriptText,
            wordCount = uiState.wordCount,
            isSyncVisible = uiState.isSyncReaderVisible && canShowSync,
            canShowSync = canShowSync,
            wordTimings = wordTimings,
            activeWordIndex = activeWordIndex,
            onScriptChange = onScriptChange,
            onClearScript = onClearScript,
            onApplySample = onApplySample,
            onSetSyncMode = onSetSyncMode,
            onSeekToWord = onSeekToWord
        )

        ProsodyInspectorCard(
            expanded = uiState.isProsodyExpanded,
            ratePercent = uiState.ratePercent,
            pitchHz = uiState.pitchHz,
            volumePercent = uiState.volumePercent,
            hasModifiedProsody = uiState.hasModifiedProsody,
            onToggleExpanded = onToggleProsodyExpanded,
            onRateChange = onRateChange,
            onPitchChange = onPitchChange,
            onVolumeChange = onVolumeChange,
            onApplyPreset = onApplyPreset,
            onResetProsody = onResetProsody
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun VoiceSelectorCard(
    displayName: String,
    locale: String,
    gender: String,
    personalities: List<String>,
    onClick: () -> Unit
) {
    val extended = EdgeVoiceThemeTokens.extended
    val initials = displayName.take(2).uppercase()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_selector_card")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extended.accentContainer)
                    .border(1.dp, extended.accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = extended.onAccentContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = locale.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                val subtitleParts = buildList {
                    if (gender.isNotBlank()) add(gender)
                    if (personalities.isNotEmpty()) add(personalities.take(2).joinToString(", "))
                }
                if (subtitleParts.isNotEmpty()) {
                    Text(
                        text = subtitleParts.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.studio_change_voice),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScriptCanvasCard(
    scriptText: String,
    wordCount: Int,
    isSyncVisible: Boolean,
    canShowSync: Boolean,
    wordTimings: List<WordTiming>,
    activeWordIndex: Int,
    onScriptChange: (String) -> Unit,
    onClearScript: () -> Unit,
    onApplySample: (ScriptSample) -> Unit,
    onSetSyncMode: (Boolean) -> Unit,
    onSeekToWord: (Long) -> Unit
) {
    val extended = EdgeVoiceThemeTokens.extended
    val clipboard = LocalClipboardManager.current

    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (canShowSync) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ModeSegmentChip(
                        label = stringResource(R.string.studio_edit_mode),
                        selected = !isSyncVisible,
                        testTag = "mode_edit_chip",
                        onClick = { onSetSyncMode(false) }
                    )
                    ModeSegmentChip(
                        label = stringResource(R.string.studio_sync_mode),
                        selected = isSyncVisible,
                        testTag = "mode_sync_chip",
                        onClick = { onSetSyncMode(true) }
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.studio_script_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.studio_word_char_count, wordCount, scriptText.length),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 4.dp)
                )

                IconButton(
                    onClick = {
                        val clipText = clipboard.getText()?.text
                        if (!clipText.isNullOrBlank()) {
                            onScriptChange(clipText)
                        }
                    },
                    modifier = Modifier
                        .testTag("paste_script_button")
                        .size(36.dp)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = stringResource(R.string.studio_paste),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (scriptText.isNotEmpty()) {
                    IconButton(
                        onClick = onClearScript,
                        modifier = Modifier
                            .testTag("clear_script_button")
                            .size(36.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.studio_clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = extended.hairline)

        AnimatedContent(
            targetState = isSyncVisible,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "script_mode_transition"
        ) { syncActive ->
            if (syncActive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 128.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        wordTimings.forEachIndexed { index, timing ->
                            val isCurrent = index == activeWordIndex
                            val isPast = activeWordIndex >= 0 && index < activeWordIndex
                            val bgColor by animateColorAsState(
                                targetValue = if (isCurrent) extended.accent else Color.Transparent,
                                animationSpec = tween(120),
                                label = "word_bg_$index"
                            )
                            val txtColor by animateColorAsState(
                                targetValue = when {
                                    isCurrent -> Color.White
                                    isPast -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                animationSpec = tween(120),
                                label = "word_fg_$index"
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bgColor)
                                    .clickable { onSeekToWord(timing.offsetMs) }
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = timing.text,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = txtColor
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.studio_tap_word_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 148.dp, max = 260.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        if (scriptText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.studio_script_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            )
                        }
                        BasicTextField(
                            value = scriptText,
                            onValueChange = onScriptChange,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(extended.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 128.dp)
                                .testTag("script_input_field")
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = extended.hairline)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EdgeVoiceRepository.sampleScripts.forEach { sample ->
                            val isSelected = scriptText == sample.text
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) extended.accentContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) extended.accent.copy(alpha = 0.45f) else Color.Transparent
                                ),
                                modifier = Modifier
                                    .testTag("sample_chip_${sample.id}")
                                    .clip(CircleShape)
                                    .clickable { onApplySample(sample) }
                            ) {
                                Text(
                                    text = sample.label,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = if (isSelected) extended.onAccentContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSegmentChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
