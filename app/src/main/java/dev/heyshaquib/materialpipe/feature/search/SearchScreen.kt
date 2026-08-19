package dev.heyshaquib.materialpipe.feature.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.heyshaquib.materialpipe.ui.components.ChannelCard
import dev.heyshaquib.materialpipe.ui.components.PlaylistCard
import dev.heyshaquib.materialpipe.ui.components.VideoCard

private val searchFilters = listOf(
    "" to "All",
    "videos" to "Videos",
    "channels" to "Channels",
    "playlists" to "Playlists",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onVideoClick: (String) -> Unit,
    onChannelClick: (String) -> Unit,
    onPlaylistClick: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val queryText by viewModel.queryText.collectAsState()
    val currentFilter by viewModel.selectedFilter.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Search bar
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = queryText,
                    onQueryChange = { viewModel.updateQuery(it) },
                    onSearch = {
                        viewModel.search(it)
                        expanded = false
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    placeholder = { Text("Search YouTube") },
                    leadingIcon = {
                        if (expanded) {
                            IconButton(onClick = { 
                                expanded = false 
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                            }
                        } else {
                            Icon(Icons.Default.Search, "Search")
                        }
                    },
                    trailingIcon = {
                        if (queryText.isNotBlank()) {
                            IconButton(onClick = { 
                                viewModel.updateQuery("")
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }) {
                                Icon(Icons.Default.Clear, "Clear")
                            }
                        }
                    },
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (!expanded) 16.dp else 0.dp),
        ) {
            val state = uiState
            if (state is SearchUiState.Results && state.showSuggestions) {
                state.suggestions.forEach { suggestion ->
                    ListItem(
                        headlineContent = { Text(suggestion) },
                        leadingContent = { Icon(Icons.Default.Search, null) },
                        modifier = Modifier.clickable {
                            viewModel.updateQuery(suggestion)
                            viewModel.search(suggestion)
                            expanded = false
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                }
            }
        }

        // Filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(searchFilters) { (filter, label) ->
                FilterChip(
                    selected = currentFilter == filter,
                    onClick = { viewModel.setFilter(filter) },
                    label = { Text(label) },
                )
            }
        }

        // Results
        when (val state = uiState) {
            is SearchUiState.Idle -> {
                if (searchHistory.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Search for videos, channels, and playlists",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(searchHistory.distinctBy { it.query }) { entry ->
                            ListItem(
                                headlineContent = { Text(entry.query) },
                                leadingContent = { Icon(Icons.Default.History, null) },
                                modifier = Modifier.clickable {
                                    viewModel.updateQuery(entry.query)
                                    viewModel.search(entry.query)
                                    expanded = false
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                            )
                        }
                    }
                }
            }

            is SearchUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is SearchUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { viewModel.search() }) { Text("Retry") }
                    }
                }
            }

            is SearchUiState.Results -> {
                val listState = rememberLazyListState()
                val shouldLoadMore by remember {
                    derivedStateOf {
                        val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                            ?: return@derivedStateOf false
                        lastVisibleItem.index >= state.items.size - 3
                    }
                }

                LaunchedEffect(shouldLoadMore) {
                    if (shouldLoadMore) viewModel.loadMore()
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    itemsIndexed(state.items, key = { index, item ->
                        val url = when (item) {
                            is SearchResultItem.Video -> item.item.url
                            is SearchResultItem.Channel -> item.item.url
                            is SearchResultItem.Playlist -> item.item.url
                        }
                        "${url}_$index"
                    }) { index, result ->
                        when (result) {
                            is SearchResultItem.Video -> {
                                VideoCard(
                                    title = result.item.title,
                                    channelName = result.item.channelName,
                                    thumbnailUrl = result.item.thumbnailUrl,
                                    channelAvatarUrl = result.item.channelAvatarUrl,
                                    duration = result.item.duration,
                                    viewCount = result.item.viewCount,
                                    uploadDate = result.item.uploadDate,
                                    isShort = result.item.isShort,
                                    videoId = dev.heyshaquib.materialpipe.core.util.FormatUtils.extractVideoId(result.item.url),
                                    onClick = { onVideoClick(result.item.url) },
                                )
                            }
                            is SearchResultItem.Channel -> {
                                ChannelCard(
                                    name = result.item.name,
                                    avatarUrl = result.item.avatarUrl,
                                    subscriberCount = result.item.subscriberCount,
                                    description = result.item.description,
                                    isVerified = result.item.isVerified,
                                    onClick = { onChannelClick(result.item.url) },
                                )
                            }
                            is SearchResultItem.Playlist -> {
                                PlaylistCard(
                                    title = result.item.title,
                                    uploaderName = result.item.uploaderName,
                                    thumbnailUrl = result.item.thumbnailUrl,
                                    streamCount = result.item.streamCount,
                                    onClick = { onPlaylistClick(result.item.url) },
                                )
                            }
                        }
                    }

                    if (state.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}
