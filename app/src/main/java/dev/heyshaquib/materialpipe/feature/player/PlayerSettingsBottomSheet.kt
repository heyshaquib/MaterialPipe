package dev.heyshaquib.materialpipe.feature.player

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.compose.material.icons.outlined.RecordVoiceOver

enum class SettingsMenuState {
    Main, Quality, AudioTrack, Captions, Speed
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSettingsBottomSheet(
    videoStreams: List<StreamQualityOption>,
    selectedVideoStreamUrl: String?,
    availableAudioTracks: List<AudioTrackOption>,
    selectedAudioTrack: AudioTrackOption?,
    availableSubtitles: List<SubtitleOption>,
    selectedSubtitle: SubtitleOption?,
    isSubtitlesEnabled: Boolean,
    playbackSpeed: Float,
    onSelectVideoStream: (String) -> Unit,
    onSelectAudioTrack: (AudioTrackOption) -> Unit,
    onSelectSubtitle: (SubtitleOption?) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onDismiss: () -> Unit,
    initialMenu: SettingsMenuState = SettingsMenuState.Main
) {
    var currentMenu by remember { mutableStateOf(initialMenu) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable( // Catch clicks so they don't dismiss
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp), // add bottom padding to avoid nav bar completely overlapping
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 22.dp)
                        .width(32.dp)
                        .height(4.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), androidx.compose.foundation.shape.CircleShape)
                )

                AnimatedContent(
                    targetState = currentMenu,
                    transitionSpec = {
                        if (targetState != SettingsMenuState.Main && initialState == SettingsMenuState.Main) {
                            slideInHorizontally(animationSpec = tween(200)) { width -> width } + fadeIn() togetherWith
                                    slideOutHorizontally(animationSpec = tween(200)) { width -> -width } + fadeOut()
                        } else if (targetState == SettingsMenuState.Main && initialState != SettingsMenuState.Main) {
                            slideInHorizontally(animationSpec = tween(200)) { width -> -width } + fadeIn() togetherWith
                                    slideOutHorizontally(animationSpec = tween(200)) { width -> width } + fadeOut()
                        } else {
                            fadeIn() togetherWith fadeOut()
                        }
                    },
                    label = "SettingsMenuTransition"
                ) { targetMenu ->
                    // Wrapping in a Box with height constraints to ensure it renders correctly
                    Box(modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 400.dp)) {
                        when (targetMenu) {
                            SettingsMenuState.Main -> MainMenu(
                                videoStreams = videoStreams,
                                selectedVideoStreamUrl = selectedVideoStreamUrl,
                                availableAudioTracks = availableAudioTracks,
                                selectedAudioTrack = selectedAudioTrack,
                                selectedSubtitle = selectedSubtitle,
                                isSubtitlesEnabled = isSubtitlesEnabled,
                                playbackSpeed = playbackSpeed,
                                onNavigateTo = { currentMenu = it }
                            )
                            SettingsMenuState.Quality -> QualityMenu(
                                streams = videoStreams,
                                selectedStreamUrl = selectedVideoStreamUrl,
                                onSelect = {
                                    onSelectVideoStream(it)
                                    onDismiss()
                                },
                                onBack = { currentMenu = SettingsMenuState.Main }
                            )
                            SettingsMenuState.AudioTrack -> AudioTrackMenu(
                                tracks = availableAudioTracks,
                                selectedTrack = selectedAudioTrack,
                                onSelect = {
                                    onSelectAudioTrack(it)
                                    onDismiss()
                                },
                                onBack = { currentMenu = SettingsMenuState.Main }
                            )
                            SettingsMenuState.Captions -> CaptionsMenu(
                                subtitles = availableSubtitles,
                                selectedSubtitle = selectedSubtitle,
                                isSubtitlesEnabled = isSubtitlesEnabled,
                                onSelect = {
                                    onSelectSubtitle(it)
                                    onDismiss()
                                },
                                onBack = { currentMenu = SettingsMenuState.Main }
                            )
                            SettingsMenuState.Speed -> SpeedMenu(
                                currentSpeed = playbackSpeed,
                                onSelect = {
                                    onSelectSpeed(it)
                                    onDismiss()
                                },
                                onBack = { currentMenu = SettingsMenuState.Main }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainMenu(
    videoStreams: List<StreamQualityOption>,
    selectedVideoStreamUrl: String?,
    availableAudioTracks: List<AudioTrackOption>,
    selectedAudioTrack: AudioTrackOption?,
    selectedSubtitle: SubtitleOption?,
    isSubtitlesEnabled: Boolean,
    playbackSpeed: Float,
    onNavigateTo: (SettingsMenuState) -> Unit
) {
    val currentQuality = videoStreams.find { it.url == selectedVideoStreamUrl }?.resolution ?: "Auto"
    val currentCaption = if (isSubtitlesEnabled) selectedSubtitle?.name ?: "Off" else "Off"
    val currentSpeedStr = if (playbackSpeed == 1f) "Normal" else "${playbackSpeed}x"

    Column(modifier = Modifier.fillMaxWidth()) {
        SettingItem(
            icon = Icons.Outlined.HighQuality,
            title = "Quality",
            subtitle = currentQuality,
            onClick = { onNavigateTo(SettingsMenuState.Quality) }
        )
        if (availableAudioTracks.size > 1) {
            SettingItem(
                icon = Icons.Outlined.RecordVoiceOver,
                title = "Audio track",
                subtitle = selectedAudioTrack?.name ?: "Original (Default)",
                onClick = { onNavigateTo(SettingsMenuState.AudioTrack) }
            )
        }
        SettingItem(
            icon = Icons.Outlined.ClosedCaption,
            title = "Captions",
            subtitle = currentCaption,
            onClick = { onNavigateTo(SettingsMenuState.Captions) }
        )
        SettingItem(
            icon = Icons.Outlined.Speed,
            title = "Playback speed",
            subtitle = currentSpeedStr,
            onClick = { onNavigateTo(SettingsMenuState.Speed) }
        )
    }
}

@Composable
private fun AudioTrackMenu(
    tracks: List<AudioTrackOption>,
    selectedTrack: AudioTrackOption?,
    onSelect: (AudioTrackOption) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        MenuHeader(title = "Audio track", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(tracks) { track ->
                MenuItem(
                    text = track.name,
                    isSelected = (selectedTrack == track) || (selectedTrack == null && track.languageCode == "default"),
                    onClick = { onSelect(track) }
                )
            }
        }
    }
}

@Composable
private fun QualityMenu(
    streams: List<StreamQualityOption>,
    selectedStreamUrl: String?,
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        MenuHeader("Quality for current video", onBack)
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(streams) { stream ->
                val isSelected = stream.url == selectedStreamUrl
                MenuItem(
                    text = stream.resolution,
                    isSelected = isSelected,
                    onClick = { onSelect(stream.url) }
                )
            }
        }
    }
}

@Composable
private fun CaptionsMenu(
    subtitles: List<SubtitleOption>,
    selectedSubtitle: SubtitleOption?,
    isSubtitlesEnabled: Boolean,
    onSelect: (SubtitleOption?) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        MenuHeader("Captions", onBack)
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            item {
                MenuItem(
                    text = "Off",
                    isSelected = !isSubtitlesEnabled,
                    onClick = { onSelect(null) }
                )
            }
            items(subtitles) { subtitle ->
                val isSelected = isSubtitlesEnabled && subtitle.url == selectedSubtitle?.url
                MenuItem(
                    text = subtitle.name,
                    isSelected = isSelected,
                    onClick = { onSelect(subtitle) }
                )
            }
        }
    }
}

@Composable
private fun SpeedMenu(
    currentSpeed: Float,
    onSelect: (Float) -> Unit,
    onBack: () -> Unit
) {
    val speeds = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)
    Column(modifier = Modifier.fillMaxWidth()) {
        MenuHeader("Playback speed", onBack)
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(speeds) { speed ->
                val isSelected = speed == currentSpeed
                MenuItem(
                    text = if (speed == 1f) "Normal" else "${speed}x",
                    isSelected = isSelected,
                    onClick = { onSelect(speed) }
                )
            }
        }
    }
}

@Composable
private fun MenuHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBack)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
    HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun SettingItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MenuItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
