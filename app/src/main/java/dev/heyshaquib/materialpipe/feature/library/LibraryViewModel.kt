package dev.heyshaquib.materialpipe.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.heyshaquib.materialpipe.core.database.dao.StreamDao
import dev.heyshaquib.materialpipe.core.database.dao.StreamHistoryDao
import dev.heyshaquib.materialpipe.core.database.entity.PlaylistEntity
import dev.heyshaquib.materialpipe.core.database.entity.SubscriptionEntity
import dev.heyshaquib.materialpipe.core.repository.PlaylistRepository
import dev.heyshaquib.materialpipe.core.repository.SubscriptionRepository
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import dev.heyshaquib.materialpipe.feature.home.VideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class HistoryVideoItem(
    val video: VideoItem,
    val accessDate: Long,
    val progressMillis: Long,
)

data class LibraryUiState(
    val selectedTab: Int = 0,
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val playlists: List<PlaylistEntity> = emptyList(),
    val history: List<HistoryVideoItem> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val playlistRepository: PlaylistRepository,
    private val streamHistoryDao: StreamHistoryDao,
    private val streamDao: StreamDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                subscriptionRepository.subscriptions,
                playlistRepository.localPlaylists,
                streamHistoryDao.getAllWithDetails(),
            ) { subs, playlists, history ->
                val historyItems = history.map { h ->
                    HistoryVideoItem(
                        video = VideoItem(
                            url = h.url,
                            title = h.title,
                            channelName = h.uploader,
                            channelUrl = null,
                            channelAvatarUrl = null,
                            thumbnailUrl = h.thumbnailUrl,
                            duration = h.duration,
                            viewCount = -1,
                            uploadDate = null,
                            isShort = false,
                        ),
                        accessDate = h.accessDate,
                        progressMillis = h.progressMillis,
                    )
                }

                LibraryUiState(
                    selectedTab = _uiState.value.selectedTab,
                    subscriptions = subs,
                    playlists = playlists,
                    history = historyItems,
                    isLoading = false,
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
        }
    }

    fun unsubscribe(channelUrl: String) {
        viewModelScope.launch {
            subscriptionRepository.unsubscribe(channelUrl)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                streamHistoryDao.deleteAll()
            }
        }
    }

    fun deleteHistoryItem(url: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val stream = streamDao.getByUrl(url)
                if (stream != null) {
                    streamHistoryDao.deleteByStreamId(stream.uid)
                }
            }
        }
    }
}
