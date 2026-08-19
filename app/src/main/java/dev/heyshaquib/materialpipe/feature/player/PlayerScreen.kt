package dev.heyshaquib.materialpipe.feature.player

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.shape.RoundedCornerShape
import coil3.compose.AsyncImage
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import dev.heyshaquib.materialpipe.ui.components.LikeDislikeBar
import dev.heyshaquib.materialpipe.ui.components.ThumbnailImage
import dev.heyshaquib.materialpipe.ui.components.VideoCardCompact
import dev.heyshaquib.materialpipe.ui.components.InlinePlaylistCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onNavigateBack: () -> Unit,
    onChannelClick: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val preferences by viewModel.preferences.collectAsState()
    val currentCues by viewModel.playerManager.currentCues.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    var isInPipMode by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val activity = context.findActivity() as? androidx.activity.ComponentActivity
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            isInPipMode = activity?.isInPictureInPictureMode == true
        }

        val listener = androidx.core.util.Consumer<androidx.core.app.PictureInPictureModeChangedInfo> { info ->
            isInPipMode = info.isInPictureInPictureMode
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            activity?.addOnPictureInPictureModeChangedListener(listener)
        }
        onDispose {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                activity?.removeOnPictureInPictureModeChangedListener(listener)
            }
        }
    }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    DisposableEffect(Unit) {
        onDispose { 
            viewModel.savePosition() 
            val activity = context.findActivity() as? androidx.activity.ComponentActivity
            activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.let {
                val window = it.window
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val attrs = window.attributes
                    attrs.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                    window.attributes = attrs
                }
                val controller = androidx.core.view.WindowInsetsControllerCompat(window, window.decorView)
                controller.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(isLandscape) {
        val activity = context.findActivity() as? androidx.activity.ComponentActivity
        activity?.let {
            val window = it.window
            val controller = androidx.core.view.WindowInsetsControllerCompat(window, window.decorView)
            if (isLandscape) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val attrs = window.attributes
                    attrs.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    window.attributes = attrs
                }
                controller.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val attrs = window.attributes
                    attrs.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                    window.attributes = attrs
                }
                controller.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Surface
        }

        if (state.error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error ?: "Error", color = MaterialTheme.colorScheme.error)
                }
            }
            return@Surface
        }

        var isDescriptionExpanded by remember { mutableStateOf(false) }

        val playerContent = remember {
            androidx.compose.runtime.movableContentOf<Boolean, Boolean> { pip, landscape ->
                androidx.compose.foundation.layout.BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(androidx.compose.ui.graphics.Color.Black)
                        .then(if (pip || landscape) Modifier.fillMaxSize() else Modifier.aspectRatio(16f / 9f))
                        .clickable(
                            enabled = !pip,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) { viewModel.toggleControls() },
                ) {
                    val playerHeight = maxHeight
                    // ExoPlayer Surface
                    AndroidView(
                        factory = { context ->
                            androidx.media3.ui.PlayerView(context).apply {
                                player = viewModel.playerManager.player
                                useController = false // We use CustomPlayerControls
                                layoutParams = android.view.ViewGroup.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                subtitleView?.visibility = android.view.View.GONE
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Custom Compose Subtitles with rounded corners
                    if (!pip && state.isSubtitlesEnabled && currentCues.isNotEmpty()) {
                        val dynamicFontSize = (playerHeight.value * 0.05f).coerceIn(12f, 22f).sp
                        
                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = if (state.controlsVisible) 80.dp else 24.dp)
                                .padding(horizontal = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                        ) {
                            currentCues.forEach { cue ->
                                Text(
                                    text = cue.toString().replace(Regex(">>\\s*"), "").trim(),
                                    color = Color.White,
                                    fontSize = dynamicFontSize,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier
                                        .background(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Video thumbnail until playback starts
                    if (!pip && !state.isPlaying && state.currentPosition == 0L) {
                        ThumbnailImage(
                            url = state.deArrowThumbnailUrl ?: state.thumbnailUrl,
                            contentDescription = state.title,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    // Custom controls overlay
                    if (!pip) {
                        CustomPlayerControls(
                            modifier = Modifier,
                            isPlaying = state.isPlaying,
                            isEnded = state.isEnded,
                            currentPosition = state.currentPosition,
                            totalDuration = state.totalDuration,
                            playbackSpeed = state.playbackSpeed,
                            isFullscreen = landscape,
                            controlsVisible = state.controlsVisible,
                            sponsorSegments = state.sponsorSegments,
                            showSegmentMarkers = preferences.sbShowSegmentMarkers,
                            currentSegmentToSkip = state.currentSegmentToSkip,
                            hasSubtitles = state.availableSubtitles.isNotEmpty(),
                        isSubtitlesEnabled = state.isSubtitlesEnabled,
                        autoplayEnabled = preferences.autoplayEnabled,
                        onPlayPause = { viewModel.togglePlayPause() },
                        onSeek = { viewModel.seekTo(it) },
                        onSettingsClick = { viewModel.setSettingsDialogVisible(true) },
                        onCcClick = { viewModel.toggleSubtitles() },
                        onCcLongClick = { viewModel.setSettingsDialogVisible(true, SettingsMenuState.Captions) },
                        onAutoplayToggle = { viewModel.toggleAutoplay() },
                        onSeekForward = { viewModel.seekTo(state.currentPosition + 10000) },
                        onSeekBackward = { viewModel.seekTo((state.currentPosition - 10000).coerceAtLeast(0)) },
                        onToggleFullscreen = { 
                            val activity = context.findActivity() as? androidx.activity.ComponentActivity
                            if (landscape) {
                                activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            } else {
                                activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                            }
                        },
                        onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                        onSkipSegment = { viewModel.skipSegment(it) },
                        onDismissSkip = { viewModel.dismissSegmentSkip() },
                        onPipClick = { 
                            val activity = context.findActivity()
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                val params = android.app.PictureInPictureParams.Builder()
                                    .setAspectRatio(android.util.Rational(16, 9))
                                    .build()
                                activity?.enterPictureInPictureMode(params)
                            } else {
                                android.widget.Toast.makeText(context, "PiP not supported", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        )
                    }
                }
            }
        }

        if (isInPipMode || isLandscape) {
            playerContent(isInPipMode, isLandscape)
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                )
                
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                ) {
                    item {
                        playerContent(isInPipMode, isLandscape)
                    }

                    // Video title
                    item {
                val displayTitle = state.deArrowTitle ?: state.title

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isDescriptionExpanded = !isDescriptionExpanded }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (isDescriptionExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // View count + upload date
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.viewCount >= 0) {
                        Text(
                            text = FormatUtils.formatViewCount(state.viewCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (state.uploadDate != null) {
                        Text(
                            text = FormatUtils.formatRelativeDateString(state.uploadDate),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // RYD Like/Dislike bar
            item {
                val votes = state.rydVotes
                if (votes != null && (votes.likes > 0 || votes.dislikes > 0)) {
                    LikeDislikeBar(
                        likes = votes.likes,
                        dislikes = votes.dislikes,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                } else if (state.likeCount >= 0) {
                    Text(
                        text = "👍 ${FormatUtils.formatCount(state.likeCount)}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }

            // Channel info + subscribe
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { state.channelUrl?.let { onChannelClick(it) } }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = state.channelAvatarUrl,
                        contentDescription = state.channelName,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = state.channelName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (state.isSubscribed) {
                        FilledTonalButton(onClick = { viewModel.toggleSubscription() }) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Subscribed")
                        }
                    } else {
                        Button(onClick = { viewModel.toggleSubscription() }) {
                            Text("Subscribe")
                        }
                    }
                }
            }

            // Action chips row
            item {
                val context = androidx.compose.ui.platform.LocalContext.current
                val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        AssistChip(
                            onClick = { 
                                val url = state.currentVideoUrl
                                if (url != null) {
                                    val pkg = viewModel.preferences.value.externalDownloaderPackage
                                    val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_TEXT, url)
                                    }
                                    
                                    try {
                                        if (pkg.isBlank()) {
                                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Download with..."))
                                        } else {
                                            sendIntent.setPackage(pkg)
                                            sendIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                            context.startActivity(sendIntent)
                                        }
                                    } catch (e: Exception) {
                                        // Fallback to Chooser if app not installed or no activity found
                                        val cleanIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(android.content.Intent.EXTRA_TEXT, url)
                                        }
                                        context.startActivity(android.content.Intent.createChooser(cleanIntent, "Download with..."))
                                    }
                                }
                            },
                            label = { Text("Download") },
                            leadingIcon = { Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                    item {
                        AssistChip(
                            onClick = {
                                val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, state.currentVideoUrl ?: "")
                                }
                                val shareIntent = android.content.Intent.createChooser(sendIntent, "Share video")
                                context.startActivity(shareIntent)
                            },
                            label = { Text("Share") },
                            leadingIcon = { Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { viewModel.setShowPlaylistDialog(true) },
                            label = { Text("Save") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { 
                                clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(state.currentVideoUrl ?: ""))
                                android.widget.Toast.makeText(context, "Link copied", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            label = { Text("Copy link") },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Chapters (if available)
            if (state.chapters.isNotEmpty()) {
                item {
                    Text(
                        text = "Chapters",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.chapters) { chapter ->
                            AssistChip(
                                onClick = {
                                    viewModel.seekTo(chapter.startTimeSeconds.toLong() * 1000)
                                },
                                label = {
                                    Text("${FormatUtils.formatDuration(chapter.startTimeSeconds.toLong())} ${chapter.title}")
                                },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Description
            item {
                if (state.description.isNotBlank() && isDescriptionExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .animateContentSize(),
                    ) {
                        Text(
                            text = state.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Divider removed
            // Inline Playlist component (if playing from a playlist)
            val currentPlaylistContext = state.playlistContext
            if (currentPlaylistContext != null) {
                item {
                    InlinePlaylistCard(
                        context = currentPlaylistContext,
                        onVideoClick = { url, _ ->
                            viewModel.loadVideo(url)
                        }
                    )
                }
            }

            // Related videos header
            item {
                Text(
                    text = "Related videos",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            // Related videos
            itemsIndexed(state.relatedVideos) { _, video ->
                VideoCardCompact(
                    title = video.title,
                    channelName = video.channelName,
                    thumbnailUrl = video.thumbnailUrl,
                    duration = video.duration,
                    viewCount = video.viewCount,
                    uploadDate = video.uploadDate,
                    videoId = dev.heyshaquib.materialpipe.core.util.FormatUtils.extractVideoId(video.url),
                    onClick = { viewModel.loadVideo(video.url) },
                )
            }
            }
        }
        }
    }

    if (state.showPlaylistDialog) {
        var showCreateDialog by remember { mutableStateOf(false) }

        if (showCreateDialog) {
            var playlistName by remember { mutableStateOf("") }
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                title = { Text("Create playlist") },
                text = {
                    androidx.compose.material3.OutlinedTextField(
                        value = playlistName,
                        onValueChange = { playlistName = it },
                        label = { Text("Playlist name") },
                        singleLine = true,
                    )
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            if (playlistName.isNotBlank()) {
                                viewModel.createPlaylist(playlistName)
                                showCreateDialog = false
                            }
                        },
                    ) { Text("Create") }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                },
            )
        } else {
            Dialog(onDismissRequest = { viewModel.setShowPlaylistDialog(false) }) {
                androidx.compose.material3.Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 24.dp)) {
                        Text(
                            text = "Save to Playlist",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                        )
                        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showCreateDialog = true }
                                        .padding(horizontal = 24.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text("New playlist", style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                            items(state.localPlaylists) { playlist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.addToPlaylist(playlist.uid) }
                                        .padding(horizontal = 24.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(playlist.name, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                            if (state.localPlaylists.isEmpty()) {
                                item { 
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("No playlists available", style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
        if (state.showSettingsDialog) {
            Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
                PlayerSettingsBottomSheet(
                    videoStreams = state.videoStreams,
                    selectedVideoStreamUrl = state.selectedVideoStreamUrl,
                    availableAudioTracks = state.availableAudioTracks,
                    selectedAudioTrack = state.selectedAudioTrack,
                    availableSubtitles = state.availableSubtitles,
                    selectedSubtitle = state.selectedSubtitle,
                    isSubtitlesEnabled = state.isSubtitlesEnabled,
                    playbackSpeed = state.playbackSpeed,
                    onSelectVideoStream = { viewModel.selectVideoStream(it) },
                    onSelectAudioTrack = { viewModel.changeAudioTrack(it) },
                    onSelectSubtitle = { viewModel.selectSubtitle(it) },
                    onSelectSpeed = { viewModel.setPlaybackSpeed(it) },
                    onDismiss = { viewModel.setSettingsDialogVisible(false) },
                    initialMenu = state.settingsDialogInitialMenu
                )
            }
        }
    }

private fun android.content.Context.findActivity(): android.app.Activity? {
    var context = this
    while (context is android.content.ContextWrapper) {
        if (context is android.app.Activity) return context
        context = context.baseContext
    }
    return null
}


