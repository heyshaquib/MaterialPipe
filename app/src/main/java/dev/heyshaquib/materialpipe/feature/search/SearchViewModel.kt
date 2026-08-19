package dev.heyshaquib.materialpipe.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.heyshaquib.materialpipe.core.database.entity.SearchHistoryEntity
import dev.heyshaquib.materialpipe.core.repository.SearchRepository
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import dev.heyshaquib.materialpipe.feature.home.VideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.channel.ChannelInfoItem
import org.schabi.newpipe.extractor.playlist.PlaylistInfoItem
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import dev.heyshaquib.materialpipe.core.datastore.PreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import javax.inject.Inject

data class SearchChannelItem(
    val url: String,
    val name: String,
    val avatarUrl: String?,
    val subscriberCount: Long,
    val description: String?,
    val isVerified: Boolean,
)

data class SearchPlaylistItem(
    val url: String,
    val title: String,
    val uploaderName: String,
    val thumbnailUrl: String?,
    val streamCount: Long,
)

sealed class SearchResultItem {
    data class Video(val item: VideoItem) : SearchResultItem()
    data class Channel(val item: SearchChannelItem) : SearchResultItem()
    data class Playlist(val item: SearchPlaylistItem) : SearchResultItem()
}

sealed class SearchUiState {
    data object Idle : SearchUiState()
    data object Loading : SearchUiState()
    data class Results(
        val query: String,
        val items: List<SearchResultItem>,
        val suggestions: List<String> = emptyList(),
        val selectedFilter: String = "",
        val nextPage: Page? = null,
        val isLoadingMore: Boolean = false,
        val showSuggestions: Boolean = false,
    ) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _queryText = MutableStateFlow("")
    val queryText: StateFlow<String> = _queryText.asStateFlow()

    private val _selectedFilter = MutableStateFlow("")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private var suggestionJob: Job? = null

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = combine(
        searchRepository.recentSearches,
        preferencesRepository.userPreferences
    ) { history, _ ->
        history
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateQuery(query: String) {
        _queryText.value = query
        suggestionJob?.cancel()
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }
        suggestionJob = viewModelScope.launch {
            delay(300) // Debounce
            searchRepository.getSuggestions(query).onSuccess { suggestions ->
                val current = _uiState.value
                if (current is SearchUiState.Results) {
                    _uiState.value = current.copy(suggestions = suggestions, showSuggestions = true)
                } else {
                    _uiState.value = SearchUiState.Results(
                        query = query,
                        items = emptyList(),
                        suggestions = suggestions,
                        showSuggestions = true,
                    )
                }
            }
        }
    }

    fun search(query: String = _queryText.value, filter: String = _selectedFilter.value) {
        if (query.isBlank()) return
        _queryText.value = query
        _selectedFilter.value = filter
        _uiState.value = SearchUiState.Loading

        viewModelScope.launch {
            val prefs = preferencesRepository.userPreferences.first()
            if (prefs.searchHistoryEnabled) {
                searchRepository.saveSearchQuery(query)
            }
            val contentFilter = if (filter.isNotBlank()) listOf(filter) else emptyList()
            searchRepository.search(query, contentFilter).fold(
                onSuccess = { info ->
                    val items = info.relatedItems.mapNotNull { it.toSearchResultItem() }
                    _uiState.value = SearchUiState.Results(
                        query = query,
                        items = items,
                        nextPage = info.nextPage,
                        selectedFilter = filter,
                        showSuggestions = false,
                    )
                },
                onFailure = { error ->
                    _uiState.value = SearchUiState.Error(error.message ?: "Search failed")
                }
            )
        }
    }

    fun loadMore() {
        val current = _uiState.value
        if (current !is SearchUiState.Results || current.isLoadingMore || current.nextPage == null) return

        _uiState.value = current.copy(isLoadingMore = true)
        viewModelScope.launch {
            val contentFilter = if (current.selectedFilter.isNotBlank()) listOf(current.selectedFilter) else emptyList()
            searchRepository.getMoreResults(current.query, contentFilter, "", current.nextPage).fold(
                onSuccess = { page ->
                    val newItems = page.items.mapNotNull { it.toSearchResultItem() }
                    _uiState.value = current.copy(
                        items = current.items + newItems,
                        nextPage = page.nextPage,
                        isLoadingMore = false,
                    )
                },
                onFailure = {
                    _uiState.value = current.copy(isLoadingMore = false)
                }
            )
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
        if (_queryText.value.isNotBlank()) {
            search(filter = filter)
        }
    }

    fun deleteSearchEntry(entry: SearchHistoryEntity) {
        viewModelScope.launch { searchRepository.deleteSearchEntry(entry) }
    }

    fun clearHistory() {
        viewModelScope.launch { searchRepository.clearSearchHistory() }
    }
}

private fun InfoItem.toSearchResultItem(): SearchResultItem? {
    return when (this) {
        is StreamInfoItem -> SearchResultItem.Video(
            VideoItem(
                url = url,
                title = name ?: "",
                channelName = uploaderName ?: "",
                channelUrl = uploaderUrl,
                channelAvatarUrl = FormatUtils.getBestThumbnailUrl(uploaderAvatars),
                thumbnailUrl = FormatUtils.getBestThumbnailUrl(thumbnails),
                duration = duration,
                viewCount = viewCount,
                uploadDate = textualUploadDate,
                isShort = isShortFormContent,
            )
        )
        is ChannelInfoItem -> SearchResultItem.Channel(
            SearchChannelItem(
                url = url,
                name = name ?: "",
                avatarUrl = FormatUtils.getBestThumbnailUrl(thumbnails),
                subscriberCount = subscriberCount,
                description = description,
                isVerified = isVerified,
            )
        )
        is PlaylistInfoItem -> SearchResultItem.Playlist(
            SearchPlaylistItem(
                url = url,
                title = name ?: "",
                uploaderName = uploaderName ?: "",
                thumbnailUrl = FormatUtils.getBestThumbnailUrl(thumbnails),
                streamCount = streamCount,
            )
        )
        else -> null
    }
}
