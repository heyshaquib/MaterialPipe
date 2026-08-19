package dev.heyshaquib.materialpipe.feature.home

import dev.heyshaquib.materialpipe.core.datastore.PreferencesRepository
import dev.heyshaquib.materialpipe.core.datastore.UserPreferences
import dev.heyshaquib.materialpipe.core.repository.SubscriptionRepository
import dev.heyshaquib.materialpipe.core.repository.FeedRepository
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.kiosk.KioskInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import javax.inject.Inject

data class VideoItem(
    val url: String,
    val title: String,
    val channelName: String,
    val channelUrl: String?,
    val channelAvatarUrl: String?,
    val thumbnailUrl: String?,
    val duration: Long,
    val viewCount: Long,
    val uploadDate: String?,
    val isShort: Boolean,
    val uploadDateMillis: Long? = null,
)

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(
        val trendingVideos: List<VideoItem> = emptyList(),
        val feedVideos: List<VideoItem> = emptyList(),
        val isRefreshing: Boolean = false,
        val selectedTab: Int = 0,
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val feedRepository: FeedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadTrending()
        observeFeed()
        // Trigger a background sync on initialization
        syncFeed()
    }

    private fun observeFeed() {
        viewModelScope.launch {
            feedRepository.feedVideos.collectLatest { feedEntities ->
                val videos = feedEntities.map { entity ->
                    VideoItem(
                        url = entity.url,
                        title = entity.title,
                        channelName = entity.channelName,
                        channelUrl = entity.channelUrl,
                        channelAvatarUrl = entity.channelAvatarUrl,
                        thumbnailUrl = entity.thumbnailUrl,
                        duration = entity.duration,
                        viewCount = entity.viewCount,
                        uploadDate = entity.uploadDate,
                        isShort = entity.isShort,
                    )
                }
                
                val current = _uiState.value
                if (current is HomeUiState.Success) {
                    _uiState.value = current.copy(feedVideos = videos)
                } else {
                    _uiState.value = HomeUiState.Success(
                        feedVideos = videos,
                        selectedTab = 0
                    )
                }
            }
        }
    }

    private fun syncFeed() {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is HomeUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            }
            
            try {
                feedRepository.syncFeed()
            } catch (e: Exception) {
                // Ignore sync errors, just show whatever is in DB
            } finally {
                val newCurrent = _uiState.value
                if (newCurrent is HomeUiState.Success) {
                    _uiState.value = newCurrent.copy(isRefreshing = false)
                }
            }
        }
    }

    fun selectTab(index: Int) {
        val current = _uiState.value
        if (current is HomeUiState.Success) {
            _uiState.value = current.copy(selectedTab = index)
            if (index == 0 && current.feedVideos.isEmpty()) {
                syncFeed()
            }
        }
    }

    fun refresh() {
        val current = _uiState.value
        if (current is HomeUiState.Success) {
            if (current.selectedTab == 0) syncFeed()
            else loadTrending()
        }
    }

    private fun loadTrending() {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is HomeUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            }
            try {
                val videos = withContext(Dispatchers.IO) {
                    val kioskList = ServiceList.YouTube.kioskList
                    val extractor = kioskList.defaultKioskExtractor
                    extractor.fetchPage()
                    val page = extractor.initialPage
                    page.items.filterIsInstance<StreamInfoItem>().map { it.toVideoItem() }
                }
                val newCurrent = _uiState.value
                if (newCurrent is HomeUiState.Success) {
                    _uiState.value = newCurrent.copy(
                        trendingVideos = videos,
                        isRefreshing = false
                    )
                } else {
                    _uiState.value = HomeUiState.Success(
                        trendingVideos = videos,
                        selectedTab = 1
                    )
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Failed to load trending")
            }
        }
    }

    fun retry() {
        _uiState.value = HomeUiState.Loading
        loadTrending()
        syncFeed()
    }
}

private fun StreamInfoItem.toVideoItem() = VideoItem(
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
    uploadDateMillis = try { uploadDate?.offsetDateTime()?.toEpochSecond()?.times(1000L) } catch(e: Exception) { null },
)
