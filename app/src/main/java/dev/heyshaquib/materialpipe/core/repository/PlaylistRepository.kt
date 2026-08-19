package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.PlaylistDao
import dev.heyshaquib.materialpipe.core.database.dao.PlaylistStreamJoinDao
import dev.heyshaquib.materialpipe.core.database.dao.StreamDao
import dev.heyshaquib.materialpipe.core.database.entity.PlaylistEntity
import dev.heyshaquib.materialpipe.core.database.entity.PlaylistStreamJoinEntity
import dev.heyshaquib.materialpipe.core.database.entity.StreamEntity
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.ListExtractor
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.playlist.PlaylistInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.stream.StreamType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing local playlists and fetching remote YouTube playlists.
 */
@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val playlistStreamJoinDao: PlaylistStreamJoinDao,
    private val streamDao: StreamDao,
) {
    val localPlaylists: Flow<List<PlaylistEntity>> = playlistDao.getAll()

    /**
     * Retrieves a local playlist by its ID.
     */
    suspend fun getPlaylist(playlistId: Long): PlaylistEntity? = withContext(Dispatchers.IO) {
        playlistDao.getById(playlistId)
    }

    /**
     * Creates a new local playlist.
     */
    suspend fun createPlaylist(name: String): Long = withContext(Dispatchers.IO) {
        playlistDao.insert(PlaylistEntity(name = name))
    }

    /**
     * Renames a local playlist.
     */
    suspend fun renamePlaylist(playlistId: Long, newName: String) = withContext(Dispatchers.IO) {
        val playlist = playlistDao.getById(playlistId) ?: return@withContext
        playlistDao.update(playlist.copy(name = newName))
    }

    /**
     * Deletes a local playlist and all its stream associations.
     */
    suspend fun deletePlaylist(playlistId: Long) = withContext(Dispatchers.IO) {
        val playlist = playlistDao.getById(playlistId) ?: return@withContext
        playlistDao.delete(playlist)
    }

    /**
     * Clones a remote YouTube playlist by fetching all its pages and saving it locally.
     */
    suspend fun cloneRemotePlaylist(
        name: String, 
        remoteUrl: String, 
        thumbnailUrl: String?, 
        onProgress: (Int, Int) -> Unit
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val info = PlaylistInfo.getInfo(ServiceList.YouTube, remoteUrl)
            
            // Check if already cloned
            val playlists = playlistDao.getAll().firstOrNull() ?: emptyList()
            val existing = playlists.find { it.remoteUrl == remoteUrl }
            
            val playlistId = existing?.uid ?: playlistDao.insert(PlaylistEntity(
                name = name, 
                remoteUrl = remoteUrl, 
                thumbnailUrl = thumbnailUrl
            ))

            if (existing != null) {
                // Clear existing streams to re-sync
                playlistStreamJoinDao.deleteAllForPlaylist(playlistId)
            }

            val extractor = ServiceList.YouTube.getPlaylistExtractor(remoteUrl)
            extractor.fetchPage()

            var currentItems = extractor.initialPage.items.filterIsInstance<StreamInfoItem>()
            var nextPage = extractor.initialPage.nextPage
            var loadedCount = 0
            val totalCount = try { extractor.streamCount.toInt() } catch(e: Exception) { currentItems.size }

            // Process first page
            currentItems.forEach { item ->
                addStreamToPlaylist(playlistId, streamInfoItemToEntity(item))
                loadedCount++
            }
            onProgress(loadedCount, totalCount)

            // Fetch subsequent pages
            while (nextPage != null) {
                kotlinx.coroutines.delay(500) // Avoid rate limiting
                val nextInfo = extractor.getPage(nextPage)
                val nextItems = nextInfo.items.filterIsInstance<StreamInfoItem>()
                nextItems.forEach { item ->
                    addStreamToPlaylist(playlistId, streamInfoItemToEntity(item))
                    loadedCount++
                }
                nextPage = nextInfo.nextPage
                onProgress(loadedCount, totalCount)
            }
            
            Result.success(playlistId)
        } catch (e: Exception) {
            android.util.Log.e("PlaylistRepository", "Error cloning playlist", e)
            Result.failure(e)
        }
    }

    /**
     * Unbookmarks (deletes) a remote YouTube playlist by its URL.
     */
    suspend fun unbookmarkRemotePlaylist(remoteUrl: String) = withContext(Dispatchers.IO) {
        val playlists = playlistDao.getAll().firstOrNull() ?: emptyList()
        val playlist = playlists.find { it.remoteUrl == remoteUrl } ?: return@withContext
        playlistDao.delete(playlist)
    }

    /**
     * Adds a stream to a local playlist.
     */
    suspend fun addStreamToPlaylist(playlistId: Long, stream: StreamEntity) = withContext(Dispatchers.IO) {
        val streamId = streamDao.insertOrUpdate(stream)
        
        // Prevent duplicate streams in the same playlist
        val existingPlaylists = playlistStreamJoinDao.getPlaylistIdsForStream(streamId)
        if (existingPlaylists.contains(playlistId)) {
            return@withContext
        }

        val maxIndex = playlistStreamJoinDao.getMaxJoinIndex(playlistId) ?: -1
        playlistStreamJoinDao.insert(
            PlaylistStreamJoinEntity(
                playlistId = playlistId,
                streamId = streamId,
                joinIndex = maxIndex + 1
            )
        )
        // Update playlist thumbnail to latest added stream
        val playlist = playlistDao.getById(playlistId) ?: return@withContext
        playlistDao.update(playlist.copy(thumbnailUrl = stream.thumbnailUrl))
    }

    /**
     * Gets all streams in a local playlist, ordered by join index.
     */
    fun getPlaylistStreams(playlistId: Long): Flow<List<StreamEntity>> {
        return playlistStreamJoinDao.getStreamsForPlaylist(playlistId)
    }

    /**
     * Removes a stream from a local playlist.
     */
    suspend fun removeStreamFromPlaylist(playlistId: Long, streamId: Long) = withContext(Dispatchers.IO) {
        playlistStreamJoinDao.deleteByPlaylistAndStream(playlistId, streamId)
    }

    /**
     * Fetches a remote YouTube playlist via NewPipe Extractor.
     */
    suspend fun getRemotePlaylist(url: String): Result<PlaylistInfo> = withContext(Dispatchers.IO) {
        try {
            val info = PlaylistInfo.getInfo(ServiceList.YouTube, url)
            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Loads more items from a remote playlist.
     */
    suspend fun getMorePlaylistItems(
        url: String,
        page: Page
    ): Result<ListExtractor.InfoItemsPage<StreamInfoItem>> = withContext(Dispatchers.IO) {
        try {
            val extractor = ServiceList.YouTube.getPlaylistExtractor(url)
            extractor.fetchPage()
            val result = extractor.getPage(page)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Converts a StreamInfoItem to a StreamEntity for local storage.
     */
    fun streamInfoItemToEntity(item: StreamInfoItem): StreamEntity {
        return StreamEntity(
            url = item.url,
            title = item.name ?: "",
            streamType = item.streamType?.name ?: StreamType.VIDEO_STREAM.name,
            duration = item.duration,
            uploader = item.uploaderName ?: "",
            uploaderUrl = item.uploaderUrl,
            thumbnailUrl = FormatUtils.getBestThumbnailUrl(item.thumbnails),
            viewCount = item.viewCount,
            textualUploadDate = item.textualUploadDate,
            uploadDate = item.uploadDate?.offsetDateTime()?.toEpochSecond()
        )
    }
}
