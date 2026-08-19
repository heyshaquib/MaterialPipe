package dev.heyshaquib.materialpipe.feature.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionOff
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.remember
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.heyshaquib.materialpipe.core.network.SponsorSegment
import dev.heyshaquib.materialpipe.core.util.FormatUtils

/**
 * Custom player controls overlay composable.
 * Replaces the default ExoPlayer UI with M3-styled controls.
 */
@Composable
fun CustomPlayerControls(
    isPlaying: Boolean,
    isEnded: Boolean = false,
    currentPosition: Long,
    totalDuration: Long,
    playbackSpeed: Float,
    isFullscreen: Boolean,
    controlsVisible: Boolean,
    sponsorSegments: List<SponsorSegment>,
    showSegmentMarkers: Boolean,
    currentSegmentToSkip: SponsorSegment?,
    hasSubtitles: Boolean,
    isSubtitlesEnabled: Boolean,
    autoplayEnabled: Boolean,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSettingsClick: () -> Unit,
    onCcClick: () -> Unit,
    onCcLongClick: () -> Unit,
    onAutoplayToggle: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekBackward: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSkipSegment: (SponsorSegment) -> Unit,
    onDismissSkip: () -> Unit,
    onPipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    @OptIn(ExperimentalFoundationApi::class)
    AnimatedVisibility(
        visible = controlsVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.6f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                ),
        ) {
            // Top controls (Settings)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
                androidx.compose.material3.Switch(
                    checked = autoplayEnabled,
                    onCheckedChange = { onAutoplayToggle() },
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .scale(0.7f),
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .combinedClickable(
                            enabled = hasSubtitles,
                            onClick = {
                                onCcClick()
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                onCcLongClick()
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSubtitlesEnabled) Icons.Default.ClosedCaption else Icons.Default.ClosedCaptionOff,
                        contentDescription = "Toggle Captions",
                        tint = if (hasSubtitles) Color.White else Color.White.copy(alpha = 0.38f)
                    )
                }
                IconButton(onClick = {
                    onSettingsClick()
                }) {
                    Icon(
                        Icons.Default.Settings, "Settings",
                        tint = Color.White
                    )
                }
            }

            // Center play/pause and seek buttons
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onSeekBackward) {
                    Icon(
                        Icons.Default.FastRewind, "Rewind",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }

                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier.size(64.dp),
                ) {
                    Icon(
                        imageVector = if (isEnded) Icons.Default.Replay else if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isEnded) "Replay" else if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp),
                    )
                }

                IconButton(onClick = onSeekForward) {
                    Icon(
                        Icons.Default.FastForward, "Forward",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }

            // Bottom controls: seek bar + time + buttons
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${FormatUtils.formatPlayerTime(currentPosition)} / ${FormatUtils.formatPlayerTime(totalDuration)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    // SponsorBlock overlay on seek bar
                    if (showSegmentMarkers && sponsorSegments.isNotEmpty()) {
                        SponsorBlockBar(
                            segments = sponsorSegments,
                            videoDuration = totalDuration / 1000f,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }

                    // Seek slider
                    val progress = if (totalDuration > 0) {
                        currentPosition.toFloat() / totalDuration.toFloat()
                    } else 0f

                    Slider(
                        value = progress,
                        onValueChange = { fraction ->
                            onSeek((fraction * totalDuration).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                        ),
                    )
                }

                // Removed Speed and CC buttons

                // PiP
                IconButton(onClick = onPipClick) {
                    Icon(Icons.Default.PictureInPicture, "PiP", tint = Color.White)
                }

                // Fullscreen
                IconButton(onClick = onToggleFullscreen) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Default.FullscreenExit
                        else Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = Color.White,
                    )
                }
            }

            // Skip segment button (bottom right)
            if (currentSegmentToSkip != null) {
                FilledTonalButton(
                    onClick = { onSkipSegment(currentSegmentToSkip) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 80.dp),
                ) {
                    Icon(Icons.Default.SkipNext, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Skip ${currentSegmentToSkip.category}")
                }
            }
        }
    }
}
