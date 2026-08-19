package dev.heyshaquib.materialpipe.feature.channel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.heyshaquib.materialpipe.core.repository.SubscriptionRepository
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import dev.heyshaquib.materialpipe.feature.home.VideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.ListExtractor
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.channel.ChannelInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import javax.inject.Inject

data class ChannelUiData(
    val url: String = "",
    val name: String = "",
    val avatarUrl: String? = null,
    val bannerUrl: String? = null,
    val description: String? = null,
    val subscriberCount: Long = -1,
    val isVerified: Boolean = false,
    val isSubscribed: Boolean = false,
    val videos: List<VideoItem> = emptyList(),
    val nextPage: Page? = null,
    val isLoadingMore: Boolean = false,
)

sealed class ChannelUiState {
    data object Loading : ChannelUiState()
    data class Success(val data: ChannelUiData) : ChannelUiState()
    data class Error(val message: String) : ChannelUiState()
}

@HiltViewModel
class ChannelViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChannelUiState>(ChannelUiState.Loading)
    val uiState: StateFlow<ChannelUiState> = _uiState.asStateFlow()

    fun loadChannel(channelUrl: String) {
        _uiState.value = ChannelUiState.Loading
        viewModelScope.launch {
            try {
                val info = withContext(Dispatchers.IO) {
                    ChannelInfo.getInfo(ServiceList.YouTube, channelUrl)
                }

                // Load first tab (usually Videos)
                val videos = withContext(Dispatchers.IO) {
                    val tabs = info.tabs
                    if (tabs.isNotEmpty()) {
                        val tabExtractor = ServiceList.YouTube.getChannelTabExtractor(tabs[0])
                        tabExtractor.fetchPage()
                        val page = tabExtractor.initialPage
                        page.items.filterIsInstance<StreamInfoItem>().map { it.toVideoItem() } to page.nextPage
                    } else {
                        emptyList<VideoItem>() to null
                    }
                }

                val data = ChannelUiData(
                    url = info.url,
                    name = info.name ?: "",
                    avatarUrl = FormatUtils.getBestThumbnailUrl(info.avatars),
                    bannerUrl = FormatUtils.getHighResThumbnailUrl(info.banners),
                    description = info.description,
                    subscriberCount = info.subscriberCount,
                    isVerified = info.isVerified,
                    videos = videos.first,
                    nextPage = videos.second,
                )

                _uiState.value = ChannelUiState.Success(data)

                // Check subscription status
                viewModelScope.launch {
                    subscriptionRepository.isSubscribed(channelUrl).collect { subscribed ->
                        val current = _uiState.value
                        if (current is ChannelUiState.Success) {
                            _uiState.value = current.copy(
                                data = current.data.copy(isSubscribed = subscribed)
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ChannelUiState.Error(e.message ?: "Failed to load channel")
            }
        }
    }

    fun toggleSubscription() {
        val current = _uiState.value
        if (current !is ChannelUiState.Success) return
        viewModelScope.launch {
            if (current.data.isSubscribed) {
                subscriptionRepository.unsubscribe(current.data.url)
            } else {
                subscriptionRepository.subscribe(current.data.url)
            }
        }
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
)
