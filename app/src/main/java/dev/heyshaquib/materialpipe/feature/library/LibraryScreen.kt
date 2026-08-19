package dev.heyshaquib.materialpipe.feature.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import dev.heyshaquib.materialpipe.ui.components.ChannelCard

private data class LibraryTab(val label: String, val icon: @Composable () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onVideoClick: (String) -> Unit,
    onChannelClick: (String) -> Unit,
    onPlaylistClick: (String) -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    val tabs = listOf(
        LibraryTab("Subs") { Icon(Icons.Default.Subscriptions, null) },
        LibraryTab("Playlists") { Icon(Icons.AutoMirrored.Filled.PlaylistPlay, null) },
        LibraryTab("History") { Icon(Icons.Default.History, null) },
    )

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text("Library", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
        )

        PrimaryTabRow(selectedTabIndex = state.selectedTab) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = state.selectedTab == index,
                    onClick = { viewModel.selectTab(index) },
                    text = { Text(tab.label) },
                    icon = tab.icon,
                )
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (state.selectedTab) {
                0 -> SubscriptionsTab(state, onChannelClick, onUnsubscribeClick = { viewModel.unsubscribe(it) })
                1 -> PlaylistsTab(state, onPlaylistClick, onDeletePlaylist = { viewModel.deletePlaylist(it) })
                2 -> HistoryTab(state, onVideoClick, onDeleteHistoryClick = { viewModel.deleteHistoryItem(it) })
            }

            // FABs
            if (state.selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showCreatePlaylistDialog = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                ) {
                    Icon(Icons.Default.Add, "Create playlist")
                }
            } else if (state.selectedTab == 2 && state.history.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { viewModel.clearHistory() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                ) {
                    Icon(Icons.Default.DeleteOutline, "Clear history")
                }
            }
        }
    }

    // Create playlist dialog
    if (showCreatePlaylistDialog) {
        var playlistName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("Create playlist") },
            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Playlist name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (playlistName.isNotBlank()) {
                            viewModel.createPlaylist(playlistName)
                            showCreatePlaylistDialog = false
                        }
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SubscriptionsTab(
    state: LibraryUiState,
    onChannelClick: (String) -> Unit,
    onUnsubscribeClick: (String) -> Unit,
) {
    var selectedChannelToUnsubscribe by remember { mutableStateOf<String?>(null) }

    if (state.subscriptions.isEmpty()) {
        EmptyState(
            title = "No subscriptions",
            message = "Subscribe to channels to see them here",
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 4.dp),
    ) {
        items(state.subscriptions, key = { it.url }) { sub ->
            ChannelCard(
                name = sub.name,
                avatarUrl = sub.avatarUrl,
                subscriberCount = sub.subscriberCount,
                onClick = { onChannelClick(sub.url) },
                onLongClick = { selectedChannelToUnsubscribe = sub.url }
            )
        }
    }
    
    if (selectedChannelToUnsubscribe != null) {
        val sub = state.subscriptions.find { it.url == selectedChannelToUnsubscribe }
        if (sub != null) {
            AlertDialog(
                onDismissRequest = { selectedChannelToUnsubscribe = null },
                title = { Text("Unsubscribe") },
                text = { Text("Are you sure you want to unsubscribe from ${sub.name}?") },
                confirmButton = {
                    TextButton(onClick = {
                        onUnsubscribeClick(sub.url)
                        selectedChannelToUnsubscribe = null
                    }) {
                        Text("Unsubscribe")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedChannelToUnsubscribe = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun PlaylistsTab(
    state: LibraryUiState,
    onPlaylistClick: (String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
) {
    if (state.playlists.isEmpty()) {
        EmptyState(
            title = "No playlists",
            message = "Create a playlist to get started",
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 4.dp),
    ) {
        items(state.playlists, key = { it.uid }) { playlist ->
            ListItem(
                headlineContent = { Text(playlist.name) },
                leadingContent = { Icon(Icons.AutoMirrored.Filled.PlaylistPlay, null) },
                trailingContent = {
                    IconButton(onClick = { onDeletePlaylist(playlist.uid) }) {
                        Icon(Icons.Default.DeleteOutline, "Delete playlist")
                    }
                },
                modifier = Modifier.clickable { onPlaylistClick(playlist.uid.toString()) },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryTab(
    state: LibraryUiState,
    onVideoClick: (String) -> Unit,
    onDeleteHistoryClick: (String) -> Unit,
) {
    var selectedVideoToDelete by remember { mutableStateOf<String?>(null) }

    if (state.history.isEmpty()) {
        EmptyState(
            title = "No watch history",
            message = "Videos you watch will appear here",
        )
        return
    }

    Column {

        LazyColumn(
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            items(state.history, key = { it.accessDate }) { item ->
                ListItem(
                    headlineContent = { Text(item.video.title.ifBlank { "Untitled" }, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(item.video.channelName.ifBlank { "Unknown channel" }) },
                    leadingContent = { Icon(Icons.Default.History, null) },
                    modifier = Modifier.combinedClickable(
                        onClick = { onVideoClick(item.video.url) },
                        onLongClick = { selectedVideoToDelete = item.video.url }
                    ),
                )
            }
        }
    }
    
    if (selectedVideoToDelete != null) {
        val historyItem = state.history.find { it.video.url == selectedVideoToDelete }
        if (historyItem != null) {
            AlertDialog(
                onDismissRequest = { selectedVideoToDelete = null },
                title = { Text("Delete from history") },
                text = { Text("Are you sure you want to remove \"${historyItem.video.title}\" from your watch history?") },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteHistoryClick(historyItem.video.url)
                        selectedVideoToDelete = null
                    }) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedVideoToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}


@Composable
private fun EmptyState(
    title: String,
    message: String,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
