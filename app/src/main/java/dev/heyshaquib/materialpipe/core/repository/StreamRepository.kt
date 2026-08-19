package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.StreamDao
import dev.heyshaquib.materialpipe.core.database.dao.StreamHistoryDao
import dev.heyshaquib.materialpipe.core.database.entity.StreamEntity
import dev.heyshaquib.materialpipe.core.database.entity.StreamHistoryEntity
import dev.heyshaquib.materialpipe.core.network.DeArrowApi
import dev.heyshaquib.materialpipe.core.network.DeArrowBranding
import dev.heyshaquib.materialpipe.core.network.ReturnYouTubeDislikeApi
import dev.heyshaquib.materialpipe.core.network.RydVotes
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for fetching and caching stream (video) data.
 * Wraps NewPipe Extractor StreamInfo with local Room caching.
 */
@Singleton
class StreamRepository @Inject constructor(
    private val streamDao: StreamDao,
    private val streamHistoryDao: StreamHistoryDao,
    private val rydApi: ReturnYouTubeDislikeApi,
    private val deArrowApi: DeArrowApi,
) {
    /**
     * Fetches full stream info from YouTube via NewPipe Extractor.
     * This is a network call and must be done on IO dispatcher.
     */
    suspend fun getStreamInfo(url: String): Result<StreamInfo> = withContext(Dispatchers.IO) {
        try {
            val info = StreamInfo.getInfo(ServiceList.YouTube, url)
            // Cache the stream in the database
            val entity = streamInfoToEntity(info)
            streamDao.insertOrUpdate(entity)
            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetches RYD (Return YouTube Dislike) data for a video.
     */
    suspend fun getRydVotes(videoId: String): Result<RydVotes> {
        return rydApi.getVotes(videoId)
    }

    /**
     * Fetches DeArrow branding for a video.
     */
    suspend fun getDeArrowBranding(videoId: String): Result<DeArrowBranding> {
        return deArrowApi.getBranding(videoId)
    }

    /**
     * Records that a stream was watched at the given position.
     */
    suspend fun recordHistory(streamUrl: String, progressMillis: Long) = withContext(Dispatchers.IO) {
        val stream = streamDao.getByUrl(streamUrl) ?: return@withContext
        val existing = streamHistoryDao.getLatestForStream(stream.uid)
        if (existing != null) {
            streamHistoryDao.update(
                existing.copy(
                    accessDate = System.currentTimeMillis(),
                    progressMillis = progressMillis,
                    repeatCount = existing.repeatCount + 1
                )
            )
        } else {
            streamHistoryDao.insert(
                StreamHistoryEntity(
                    streamId = stream.uid,
                    progressMillis = progressMillis
                )
            )
        }
    }

    /**
     * Saves the selected audio language for a stream.
     */
    suspend fun saveAudioLanguage(streamUrl: String, language: String) = withContext(Dispatchers.IO) {
        val stream = streamDao.getByUrl(streamUrl) ?: return@withContext
        val existing = streamHistoryDao.getLatestForStream(stream.uid)
        if (existing != null) {
            streamHistoryDao.update(existing.copy(selectedAudioLanguage = language))
        } else {
            streamHistoryDao.insert(
                StreamHistoryEntity(
                    streamId = stream.uid,
                    selectedAudioLanguage = language
                )
            )
        }
    }

    /**
     * Gets the saved audio language for a stream.
     */
    suspend fun getSavedAudioLanguage(streamUrl: String): String? = withContext(Dispatchers.IO) {
        val stream = streamDao.getByUrl(streamUrl) ?: return@withContext null
        val history = streamHistoryDao.getLatestForStream(stream.uid)
        history?.selectedAudioLanguage
    }

    /**
     * Gets the saved playback position for a stream.
     */
    suspend fun getSavedPosition(streamUrl: String): Long = withContext(Dispatchers.IO) {
        val stream = streamDao.getByUrl(streamUrl) ?: return@withContext 0L
        val history = streamHistoryDao.getLatestForStream(stream.uid)
        history?.progressMillis ?: 0L
    }

    /**
     * Gets a cached stream entity by URL.
     */
    suspend fun getCachedStream(url: String): StreamEntity? = withContext(Dispatchers.IO) {
        streamDao.getByUrl(url)
    }

    private fun streamInfoToEntity(info: StreamInfo): StreamEntity {
        return StreamEntity(
            url = info.url,
            title = info.name ?: "",
            streamType = info.streamType?.name ?: StreamType.VIDEO_STREAM.name,
            duration = info.duration,
            uploader = info.uploaderName ?: "",
            uploaderUrl = info.uploaderUrl,
            thumbnailUrl = FormatUtils.getBestThumbnailUrl(info.thumbnails),
            viewCount = info.viewCount,
            textualUploadDate = info.textualUploadDate,
            uploadDate = info.uploadDate?.offsetDateTime()?.toEpochSecond()
        )
    }
}
