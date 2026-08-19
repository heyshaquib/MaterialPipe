package dev.heyshaquib.materialpipe.feature.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.heyshaquib.materialpipe.core.repository.PlaylistRepository
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import dev.heyshaquib.materialpipe.feature.home.VideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.firstOrNull
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.stream.StreamType
import dev.heyshaquib.materialpipe.core.database.entity.StreamEntity
import javax.inject.Inject

import org.schabi.newpipe.extractor.Page

enum class SortOption {
    DateAddedNewest,
    DateAddedOldest,
    UploadDateNewest,
    UploadDateOldest,
    TitleAZ,
    TitleZA
}

sealed class PlaylistUiState {
    data object Loading : PlaylistUiState()
    data class Success(
        val url: String, 
        val name: String, 
        val videos: List<VideoItem>, 
        val isLocal: Boolean, 
        val isBookmarked: Boolean,
        val nextPage: Page? = null,
        val totalVideos: Int = videos.size,
        val isLoadingMore: Boolean = false,
        val isCloning: Boolean = false,
        val cloneProgress: Pair<Int, Int>? = null,
        val searchQuery: String = "",
        val sortOption: SortOption = SortOption.UploadDateNewest,
    ) : PlaylistUiState() {
        val displayedVideos: List<VideoItem> get() {
            var list = videos
            if (searchQuery.isNotEmpty()) {
                list = list.filter { it.title.contains(searchQuery, ignoreCase = true) || it.channelName.contains(searchQuery, ignoreCase = true) }
            }
            return when (sortOption) {
                SortOption.DateAddedNewest -> list.reversed()
                SortOption.DateAddedOldest -> list
                SortOption.UploadDateNewest -> list.sortedByDescending { it.uploadDateMillis ?: 0L }
                SortOption.UploadDateOldest -> list.sortedBy { it.uploadDateMillis ?: Long.MAX_VALUE }
                SortOption.TitleAZ -> list.sortedBy { it.title.lowercase() }
                SortOption.TitleZA -> list.sortedByDescending { it.title.lowercase() }
            }
        }
    }
    data class Error(val message: String) : PlaylistUiState()
}

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PlaylistUiState>(PlaylistUiState.Loading)
    val uiState: StateFlow<PlaylistUiState> = _uiState.asStateFlow()

    private var currentLoadedUrl: String? = null

    fun loadPlaylist(url: String, forceReload: Boolean = false) {
        if (!forceReload && currentLoadedUrl == url && _uiState.value is PlaylistUiState.Success) {
            return
        }
        currentLoadedUrl = url
        _uiState.value = PlaylistUiState.Loading
        viewModelScope.launch {
            val localId = url.toLongOrNull()
            if (localId != null) {
                // Load local playlist
                val playlist = playlistRepository.getPlaylist(localId)
                if (playlist == null) {
                    _uiState.value = PlaylistUiState.Error("Playlist not found")
                    return@launch
                }
                playlistRepository.getPlaylistStreams(localId).collect { streams ->
                    if (streams.isEmpty() && playlist.remoteUrl != null) {
                        fetchRemotePlaylist(playlist.remoteUrl)
                    } else {
                        val videos = streams.map {
                            VideoItem(
                                url = it.url, title = it.title,
                                channelName = it.uploader, channelUrl = it.uploaderUrl,
                                channelAvatarUrl = "", thumbnailUrl = it.thumbnailUrl,
                                duration = it.duration, viewCount = it.viewCount,
                                uploadDate = it.textualUploadDate, isShort = false,
                                uploadDateMillis = it.uploadDate?.times(1000L)
                            )
                        }
                        _uiState.value = PlaylistUiState.Success(
                            url = url, 
                            name = playlist.name, 
                            videos = videos, 
                            isLocal = true, 
                            isBookmarked = false
                        )
                    }
                }
            } else {
                fetchRemotePlaylist(url)
            }
        }
    }

    private suspend fun fetchRemotePlaylist(url: String) {
        playlistRepository.getRemotePlaylist(url).fold(
            onSuccess = { info ->
                val videos = info.relatedItems
                    .filterIsInstance<StreamInfoItem>()
                    .map {
                        VideoItem(
                            url = it.url, title = it.name ?: "",
                            channelName = it.uploaderName ?: "", channelUrl = it.uploaderUrl,
                            channelAvatarUrl = FormatUtils.getBestThumbnailUrl(it.uploaderAvatars),
                            thumbnailUrl = FormatUtils.getBestThumbnailUrl(it.thumbnails),
                            duration = it.duration, viewCount = it.viewCount,
                            uploadDate = it.textualUploadDate, isShort = it.isShortFormContent,
                            uploadDateMillis = try { it.uploadDate?.offsetDateTime()?.toEpochSecond()?.times(1000L) } catch(e: Exception) { null }
                        )
                    }
                val existingPlaylists = playlistRepository.localPlaylists.firstOrNull() ?: emptyList()
                val isBookmarked = existingPlaylists.any { it.remoteUrl == url }
                val streamCount = info.streamCount?.toInt() ?: videos.size
                _uiState.value = PlaylistUiState.Success(
                    url = url, 
                    name = info.name ?: "Playlist", 
                    videos = videos, 
                    isLocal = false, 
                    isBookmarked = isBookmarked,
                    nextPage = info.nextPage,
                    totalVideos = streamCount
                )
            },
            onFailure = { _uiState.value = PlaylistUiState.Error(it.message ?: "Failed") }
        )
    }

    fun loadMore() {
        val currentState = _uiState.value as? PlaylistUiState.Success ?: return
        if (currentState.isLocal || currentState.nextPage == null || currentState.isLoadingMore) return

        _uiState.value = currentState.copy(isLoadingMore = true)
        
        viewModelScope.launch {
            playlistRepository.getMorePlaylistItems(currentState.url, currentState.nextPage).fold(
                onSuccess = { page ->
                    val newVideos = page.items
                        .filterIsInstance<StreamInfoItem>()
                        .map {
                            VideoItem(
                                url = it.url, title = it.name ?: "",
                                channelName = it.uploaderName ?: "", channelUrl = it.uploaderUrl,
                                channelAvatarUrl = FormatUtils.getBestThumbnailUrl(it.uploaderAvatars),
                                thumbnailUrl = FormatUtils.getBestThumbnailUrl(it.thumbnails),
                                duration = it.duration, viewCount = it.viewCount,
                                uploadDate = it.textualUploadDate, isShort = it.isShortFormContent,
                                uploadDateMillis = try { it.uploadDate?.offsetDateTime()?.toEpochSecond()?.times(1000L) } catch(e: Exception) { null }
                            )
                        }
                    
                    _uiState.value = currentState.copy(
                        videos = currentState.videos + newVideos,
                        nextPage = page.nextPage,
                        isLoadingMore = false
                    )
                },
                onFailure = {
                    _uiState.value = currentState.copy(isLoadingMore = false)
                }
            )
        }
    }

    fun removeVideoFromPlaylist(playlistUrl: String, videoUrl: String) {
        val localId = playlistUrl.toLongOrNull() ?: return
        viewModelScope.launch {
            // Find the stream ID for the videoUrl
            val streams = playlistRepository.getPlaylistStreams(localId).firstOrNull() ?: emptyList()
            val stream = streams.find { it.url == videoUrl }
            if (stream != null) {
                playlistRepository.removeStreamFromPlaylist(localId, stream.uid)
                loadPlaylist(playlistUrl) // Refresh
            }
        }
    }

    fun deletePlaylist(playlistUrl: String, onDeleted: () -> Unit) {
        val localId = playlistUrl.toLongOrNull() ?: return
        viewModelScope.launch {
            playlistRepository.deletePlaylist(localId)
            onDeleted()
        }
    }

    fun clonePlaylist(onResult: (Boolean, Long?) -> Unit) {
        val currentState = _uiState.value as? PlaylistUiState.Success ?: return
        if (currentState.isLocal) return
        
        viewModelScope.launch {
            _uiState.value = currentState.copy(isCloning = true, cloneProgress = null)
            val thumbnail = currentState.videos.firstOrNull()?.thumbnailUrl
            
            playlistRepository.cloneRemotePlaylist(currentState.name, currentState.url, thumbnail) { loaded, total ->
                val stateNow = _uiState.value as? PlaylistUiState.Success
                if (stateNow != null && stateNow.url == currentState.url) {
                    _uiState.value = stateNow.copy(cloneProgress = loaded to total)
                }
            }.fold(
                onSuccess = { playlistId ->
                    val finalState = _uiState.value as? PlaylistUiState.Success
                    if (finalState != null && finalState.url == currentState.url) {
                        _uiState.value = finalState.copy(isCloning = false, cloneProgress = null, isBookmarked = true)
                    }
                    onResult(true, playlistId)
                },
                onFailure = { e ->
                    android.util.Log.e("PlaylistViewModel", "Failed to clone playlist", e)
                    val finalState = _uiState.value as? PlaylistUiState.Success
                    if (finalState != null && finalState.url == currentState.url) {
                        _uiState.value = finalState.copy(isCloning = false, cloneProgress = null)
                    }
                    onResult(false, null)
                }
            )
        }
    }

    fun unbookmarkRemotePlaylist(onResult: (Boolean) -> Unit) {
        val currentState = _uiState.value as? PlaylistUiState.Success ?: return
        if (currentState.isLocal) return
        
        viewModelScope.launch {
            playlistRepository.unbookmarkRemotePlaylist(currentState.url)
            _uiState.value = currentState.copy(isBookmarked = false)
            onResult(true)
        }
    }

    fun setSearchQuery(query: String) {
        val currentState = _uiState.value as? PlaylistUiState.Success ?: return
        _uiState.value = currentState.copy(searchQuery = query)
    }

    fun setSortOption(option: SortOption) {
        val currentState = _uiState.value as? PlaylistUiState.Success ?: return
        _uiState.value = currentState.copy(sortOption = option)
    }

    fun renamePlaylist(newName: String) {
        val currentState = _uiState.value as? PlaylistUiState.Success ?: return
        if (!currentState.isLocal) return
        val localId = currentState.url.toLongOrNull() ?: return
        viewModelScope.launch {
            playlistRepository.renamePlaylist(localId, newName)
            _uiState.value = currentState.copy(name = newName)
        }
    }

}
