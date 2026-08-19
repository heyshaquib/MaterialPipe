package dev.heyshaquib.materialpipe.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.heyshaquib.materialpipe.ui.components.VideoCard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ListItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVideoClick: (String) -> Unit,
    onChannelClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var selectedVideoForOptions by remember { mutableStateOf<dev.heyshaquib.materialpipe.feature.home.VideoItem?>(null) }
    val sheetState = rememberModalBottomSheetState()
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = "MaterialPipe",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            actions = {
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        )

        when (val state = uiState) {
            is HomeUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is HomeUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Something went wrong",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp),
                            )
                            TextButton(onClick = { viewModel.retry() }) {
                                Text("Retry")
                            }
                        }
                    }
                }

                is HomeUiState.Success -> {
                    Column {
                        // Tab row
                        PrimaryTabRow(selectedTabIndex = state.selectedTab) {
                            Tab(
                                selected = state.selectedTab == 0,
                                onClick = { viewModel.selectTab(0) },
                                text = { Text("What's New") },
                            )
                            Tab(
                                selected = state.selectedTab == 1,
                                onClick = { viewModel.selectTab(1) },
                                text = { Text("Trending") },
                            )
                        }

                        // Content
                        PullToRefreshBox(
                            isRefreshing = state.isRefreshing,
                            onRefresh = { viewModel.refresh() },
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            val videos = if (state.selectedTab == 0) {
                                state.feedVideos
                            } else {
                                state.trendingVideos
                            }

                            if (videos.isEmpty() && !state.isRefreshing) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(32.dp),
                                    ) {
                                        Text(
                                            text = if (state.selectedTab == 0) "No feed yet"
                                            else "No trending videos",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = if (state.selectedTab == 0)
                                                "Subscribe to channels to see your feed here"
                                            else "Pull down to refresh",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    itemsIndexed(
                                        items = videos,
                                        key = { index, item -> "${item.url}_$index" }
                                    ) { index, video ->
                                        VideoCard(
                                            title = video.title,
                                            channelName = video.channelName,
                                            thumbnailUrl = video.thumbnailUrl,
                                            channelAvatarUrl = video.channelAvatarUrl,
                                            duration = video.duration,
                                            viewCount = video.viewCount,
                                            uploadDate = video.uploadDate,
                                            isShort = video.isShort,
                                            videoId = dev.heyshaquib.materialpipe.core.util.FormatUtils.extractVideoId(video.url),
                                            onClick = { onVideoClick(video.url) },
                                            onLongClick = { selectedVideoForOptions = video },
                                        )
                                    }
                                }
                            }
                        }
                    }
            }
        }
    }

    if (selectedVideoForOptions != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedVideoForOptions = null },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    text = selectedVideoForOptions?.title ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Share") },
                    leadingContent = { Icon(Icons.Default.Share, null) },
                    modifier = Modifier.clickable {
                        val videoUrl = selectedVideoForOptions?.url ?: return@clickable
                        val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, videoUrl)
                        }
                        val shareIntent = android.content.Intent.createChooser(sendIntent, "Share video")
                        context.startActivity(shareIntent)
                        selectedVideoForOptions = null
                    }
                )
                ListItem(
                    headlineContent = { Text("Save to Playlist") },
                    leadingContent = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null) },
                    modifier = Modifier.clickable {
                        android.widget.Toast.makeText(context, "Added to playlist", android.widget.Toast.LENGTH_SHORT).show()
                        selectedVideoForOptions = null
                    }
                )
            }
        }
    }
}
