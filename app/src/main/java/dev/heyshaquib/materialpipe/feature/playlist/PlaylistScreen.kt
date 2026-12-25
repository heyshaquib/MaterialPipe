package dev.heyshaquib.materialpipe.feature.playlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Close
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.heyshaquib.materialpipe.ui.components.VideoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistScreen(
    playlistUrl: String,
    onVideoClick: (String, dev.heyshaquib.materialpipe.feature.player.PlaylistContext?) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: PlaylistViewModel = hiltViewModel(),
) {
    LaunchedEffect(playlistUrl) { viewModel.loadPlaylist(playlistUrl) }
    val state by viewModel.uiState.collectAsState()

    var isSearching by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                if (isSearching) {
                    val s = state as? PlaylistUiState.Success
                    TextField(
                        value = s?.searchQuery ?: "",
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Search playlist...") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        (state as? PlaylistUiState.Success)?.name ?: "Playlist",
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = {
                    if (isSearching) {
                        isSearching = false
                        viewModel.setSearchQuery("")
                    } else {
                        onNavigateBack()
                    }
                }) {
                    Icon(if (isSearching) Icons.Default.Close else Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            },
            actions = {
                if (!isSearching && state is PlaylistUiState.Success) {
                    val s = state as PlaylistUiState.Success
                    
                    IconButton(onClick = { isSearching = true }) {
                        Icon(Icons.Default.Search, "Search")
                    }
                    
                    IconButton(onClick = { showSortDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Sort, "Sort")
                    }

                    if (s.isLocal) {
                        IconButton(onClick = { showRenameDialog = true }) {
                            Icon(Icons.Default.Edit, "Rename")
                        }
                    } else {
                        val context = LocalContext.current
                        if (s.isCloning) {
                            Text(
                                text = s.cloneProgress?.let { "${it.first} / ${it.second}" } ?: "Cloning...",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(end = 16.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            IconButton(onClick = {
                                if (s.isBookmarked) {
                                    viewModel.unbookmarkRemotePlaylist {
                                        Toast.makeText(context, "Playlist Removed from Library", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    viewModel.clonePlaylist { success, id ->
                                        if (success) {
                                            Toast.makeText(context, "Playlist Cloned to Library!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Failed to clone playlist", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }) {
                                Icon(
                                    if (s.isBookmarked) Icons.Default.DownloadDone else Icons.Default.Download, 
                                    contentDescription = "Clone Playlist"
                                )
                            }
                        }
                    }
                }
            }
        )

        when (val s = state) {
            is PlaylistUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            is PlaylistUiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.loadPlaylist(playlistUrl) }) { Text("Retry") }
                }
            }
            is PlaylistUiState.Success -> {
                val displayedVideos = s.displayedVideos
                
                LazyColumn(contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (displayedVideos.isNotEmpty()) {
                                        val context = dev.heyshaquib.materialpipe.feature.player.PlaylistContext(
                                            title = s.name,
                                            url = playlistUrl,
                                            videos = displayedVideos,
                                            currentIndex = 0,
                                            totalVideos = s.totalVideos
                                        )
                                        onVideoClick(displayedVideos[0].url, context)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Play All")
                            }
                            
                            FilledTonalButton(
                                onClick = {
                                    if (displayedVideos.isNotEmpty()) {
                                        val shuffled = displayedVideos.shuffled()
                                        val context = dev.heyshaquib.materialpipe.feature.player.PlaylistContext(
                                            title = s.name,
                                            url = playlistUrl,
                                            videos = shuffled,
                                            currentIndex = 0,
                                            totalVideos = s.totalVideos
                                        )
                                        onVideoClick(shuffled[0].url, context)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shuffle, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Shuffle")
                            }
                        }
                    }

                    itemsIndexed(displayedVideos, key = { _, v -> v.url }) { i, video ->
                        if (i >= displayedVideos.size - 5 && !s.isLoadingMore && s.nextPage != null && s.searchQuery.isEmpty()) {
                            LaunchedEffect(i) {
                                viewModel.loadMore()
                            }
                        }
                        VideoCard(
                            title = video.title, channelName = video.channelName,
                            thumbnailUrl = video.thumbnailUrl, duration = video.duration,
                            viewCount = video.viewCount, uploadDate = video.uploadDate,
                            videoId = dev.heyshaquib.materialpipe.core.util.FormatUtils.extractVideoId(video.url),
                            onClick = { 
                                val context = dev.heyshaquib.materialpipe.feature.player.PlaylistContext(
                                    title = s.name,
                                    url = playlistUrl,
                                    videos = displayedVideos,
                                    currentIndex = i,
                                    totalVideos = s.totalVideos
                                )
                                onVideoClick(video.url, context) 
                            },
                            onDeleteClick = if (s.isLocal) { { viewModel.removeVideoFromPlaylist(playlistUrl, video.url) } } else null
                        )
                    }
                    if (s.isLoadingMore) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSortDialog && state is PlaylistUiState.Success) {
        val s = state as PlaylistUiState.Success
        Dialog(onDismissRequest = { showSortDialog = false }) {
            androidx.compose.material3.Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 24.dp)) {
                    Text(
                        text = "Sort Playlist",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                    )
                    val options = listOf(
                        SortOption.TitleAZ to "Title (A-Z)",
                        SortOption.TitleZA to "Title (Z-A)",
                        SortOption.UploadDateNewest to "Upload Date (↓)",
                        SortOption.UploadDateOldest to "Upload Date (↑)",
                        SortOption.DateAddedNewest to "Date Added (↓)",
                        SortOption.DateAddedOldest to "Date Added (↑)"
                    )
                    options.forEach { (option, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { 
                                    viewModel.setSortOption(option)
                                    showSortDialog = false 
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = s.sortOption == option,
                                onClick = null
                            )
                            Spacer(Modifier.width(16.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog && state is PlaylistUiState.Success) {
        val s = state as PlaylistUiState.Success
        var newName by remember { mutableStateOf(s.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Playlist") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Playlist Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) {
                        viewModel.renamePlaylist(newName)
                        showRenameDialog = false
                    }
                }) { Text("Rename") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }
}
