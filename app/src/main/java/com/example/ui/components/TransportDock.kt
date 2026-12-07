package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.edgetts.PlaybackState
import com.example.R
import com.example.ui.theme.EdgeVoiceThemeTokens
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AcousticWaveformCanvas(
    playbackState: PlaybackState,
    modifier: Modifier = Modifier
) {
    val extended = EdgeVoiceThemeTokens.extended
    val activeColor = extended.accent
    val idleColor = MaterialTheme.colorScheme.outline

    val isActive = playbackState is PlaybackState.Playing || playbackState is PlaybackState.Synthesizing
    val transition = rememberInfiniteTransition(label = "waveform_transition")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (playbackState is PlaybackState.Synthesizing) 1100 else 850,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveform_phase"
    )

    val progressFraction = when (playbackState) {
        is PlaybackState.Playing -> (playbackState.positionMs.toFloat() / playbackState.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
        is PlaybackState.Paused -> (playbackState.positionMs.toFloat() / playbackState.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
        is PlaybackState.Completed -> 1f
        else -> 0f
    }

    Canvas(modifier = modifier) {
        val barCount = 34
        val totalWidth = size.width
        val totalHeight = size.height
        if (totalWidth <= 0f || totalHeight <= 0f) return@Canvas

        val slotWidth = totalWidth / barCount
        val barWidth = (slotWidth * 0.46f).coerceIn(2.dp.toPx(), 4.dp.toPx())
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)
        val centerY = totalHeight / 2f

        for (i in 0 until barCount) {
            val normalizedIndex = i.toFloat() / (barCount - 1)
            val envelope = sin(normalizedIndex * PI).toFloat().coerceIn(0.22f, 1f)

            val amplitude = when (playbackState) {
                is PlaybackState.Playing -> {
                    val waveA = sin(phase + i * 0.55f) * 0.45f + 0.55f
                    val waveB = sin(phase * 1.6f - i * 0.35f) * 0.25f + 0.75f
                    (0.18f + 0.82f * waveA * waveB * envelope).coerceIn(0.16f, 1f)
                }
                is PlaybackState.Synthesizing -> {
                    val shimmer = sin(phase * 1.4f - i * 0.35f) * 0.5f + 0.5f
                    (0.16f + 0.52f * shimmer * envelope).coerceIn(0.14f, 0.72f)
                }
                is PlaybackState.Paused,
                is PlaybackState.Completed -> {
                    val staticPattern = (sin(i * 1.15f) * 0.35f + 0.55f) * envelope
                    staticPattern.coerceIn(0.18f, 0.78f)
                }
                else -> 0.14f + 0.12f * envelope
            }

            val barHeight = (totalHeight * amplitude).coerceAtLeast(barWidth)
            val left = i * slotWidth + (slotWidth - barWidth) / 2f
            val top = centerY - barHeight / 2f

            val color = when {
                playbackState is PlaybackState.Synthesizing -> activeColor.copy(alpha = 0.72f)
                isActive && normalizedIndex <= progressFraction -> activeColor
                (playbackState is PlaybackState.Paused || playbackState is PlaybackState.Completed) &&
                    normalizedIndex <= progressFraction -> activeColor.copy(alpha = 0.85f)
                isActive -> activeColor.copy(alpha = 0.28f)
                else -> idleColor.copy(alpha = 0.45f)
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = corner
            )
        }
    }
}

@Composable
fun TransportDock(
    playbackState: PlaybackState,
    hasStudioExport: Boolean,
    onPrimaryAction: () -> Unit,
    onReplay: () -> Unit,
    onStop: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = EdgeVoiceThemeTokens.extended

    val durationMs = when (playbackState) {
        is PlaybackState.Playing -> playbackState.durationMs
        is PlaybackState.Paused -> playbackState.durationMs
        is PlaybackState.Completed -> playbackState.durationMs
        else -> 0L
    }
    val positionMs = when (playbackState) {
        is PlaybackState.Playing -> playbackState.positionMs
        is PlaybackState.Paused -> playbackState.positionMs
        is PlaybackState.Completed -> playbackState.durationMs
        else -> 0L
    }

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosition by remember { mutableFloatStateOf(0f) }

    val sliderValue = when {
        isScrubbing -> scrubPosition
        durationMs > 0L -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }

    val canSeek = playbackState is PlaybackState.Playing || playbackState is PlaybackState.Paused
    val isSynthesizing = playbackState is PlaybackState.Synthesizing
    val isPlaying = playbackState is PlaybackState.Playing
    val isPaused = playbackState is PlaybackState.Paused

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairline),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = formatTimeMs(if (isScrubbing) (scrubPosition * durationMs).toLong() else positionMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AcousticWaveformCanvas(
                        playbackState = playbackState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    )
                    if (canSeek && durationMs > 0L) {
                        Slider(
                            value = sliderValue,
                            onValueChange = {
                                isScrubbing = true
                                scrubPosition = it
                            },
                            onValueChangeFinished = {
                                isScrubbing = false
                                onSeekTo((scrubPosition * durationMs).toLong())
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playback_seek_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = extended.accent,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent
                            )
                        )
                    }
                }

                Text(
                    text = formatTimeMs(durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TransportIconChip(
                        icon = Icons.Rounded.Replay,
                        contentDescription = stringResource(R.string.studio_replay),
                        enabled = hasStudioExport && !isSynthesizing,
                        testTag = "replay_button",
                        onClick = onReplay
                    )
                    TransportIconChip(
                        icon = Icons.Rounded.Stop,
                        contentDescription = stringResource(R.string.studio_stop),
                        enabled = isPlaying || isPaused || isSynthesizing,
                        testTag = "stop_button",
                        onClick = onStop
                    )
                }

                val primaryLabel = when {
                    isSynthesizing -> stringResource(R.string.studio_stop)
                    isPlaying -> stringResource(R.string.studio_pause)
                    isPaused -> stringResource(R.string.studio_resume)
                    else -> stringResource(R.string.studio_speak)
                }
                val primaryContainer = if (isPlaying || isSynthesizing) {
                    extended.accent
                } else {
                    MaterialTheme.colorScheme.primary
                }
                val primaryContent = if (isPlaying || isSynthesizing) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.onPrimary
                }

                Surface(
                    shape = CircleShape,
                    color = primaryContainer,
                    contentColor = primaryContent,
                    modifier = Modifier
                        .testTag("primary_speak_button")
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPrimaryAction)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isSynthesizing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = primaryContent
                            )
                        } else {
                            Icon(
                                imageVector = when {
                                    isPlaying -> Icons.Rounded.Pause
                                    isPaused -> Icons.Rounded.PlayArrow
                                    else -> Icons.Rounded.GraphicEq
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = primaryLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                TransportIconChip(
                    icon = Icons.Rounded.IosShare,
                    contentDescription = stringResource(R.string.nav_export),
                    enabled = hasStudioExport,
                    testTag = "quick_export_button",
                    onClick = onOpenExport
                )
            }
        }
    }
}

@Composable
private fun TransportIconChip(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val extended = EdgeVoiceThemeTokens.extended
    val tint = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    }

    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .testTag(testTag)
            .size(44.dp)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabled) 0.7f else 0.35f))
            .border(1.dp, extended.hairline, CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
