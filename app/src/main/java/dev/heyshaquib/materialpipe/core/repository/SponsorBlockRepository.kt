package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.SponsorBlockDao
import dev.heyshaquib.materialpipe.core.database.entity.SponsorBlockSegmentEntity
import dev.heyshaquib.materialpipe.core.database.entity.SponsorBlockWhitelistEntity
import dev.heyshaquib.materialpipe.core.network.SponsorBlockApi
import dev.heyshaquib.materialpipe.core.network.SponsorSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for SponsorBlock data — segments, whitelist, and API interactions.
 */
@Singleton
class SponsorBlockRepository @Inject constructor(
    private val sponsorBlockApi: SponsorBlockApi,
    private val sponsorBlockDao: SponsorBlockDao,
) {
    val whitelist: Flow<List<SponsorBlockWhitelistEntity>> = sponsorBlockDao.getWhitelist()

    /**
     * Fetches SponsorBlock segments for a video.
     * First checks local cache (Room), then fetches from API.
     */
    suspend fun getSegments(
        videoId: String,
        categories: List<String>? = null
    ): Result<List<SponsorSegment>> = withContext(Dispatchers.IO) {
        // 1. Check local cache
        val cachedSegments = sponsorBlockDao.getSegmentsForVideoSync(videoId)
        if (cachedSegments.isNotEmpty()) {
            android.util.Log.d("SponsorBlockRepo", "Loaded from local database cache for $videoId: ${cachedSegments.size} segments")
            val mappedSegments = cachedSegments.map {
                SponsorSegment(
                    startTime = it.startTime,
                    endTime = it.endTime,
                    category = it.category,
                    uuid = it.uuid,
                    actionType = it.actionType,
                    videoDuration = 0f,
                    votes = 0,
                    locked = false
                )
            }
            return@withContext Result.success(mappedSegments)
        }

        // 2. Fetch from API
        val result = if (categories != null) {
            sponsorBlockApi.getSkipSegments(videoId, categories)
        } else {
            sponsorBlockApi.getSkipSegments(videoId)
        }

        // 3. Cache the segments locally
        result.onSuccess { segments ->
            try {
                val entities = segments.map {
                    SponsorBlockSegmentEntity(
                        videoId = videoId,
                        startTime = it.startTime,
                        endTime = it.endTime,
                        category = it.category,
                        uuid = it.uuid,
                        actionType = it.actionType
                    )
                }
                sponsorBlockDao.deleteSegmentsForVideo(videoId)
                sponsorBlockDao.insertSegments(entities)
                android.util.Log.d("SponsorBlockRepo", "Fetched from API and saved to local database cache for $videoId: ${entities.size} segments")
            } catch (e: Exception) {
                android.util.Log.e("SponsorBlockRepo", "Failed to cache segments for $videoId: ${e.message}", e)
            }
        }

        result
    }

    /**
     * Gets cached segments from Room database.
     */
    fun getCachedSegments(videoId: String): Flow<List<SponsorBlockSegmentEntity>> {
        return sponsorBlockDao.getSegmentsForVideo(videoId)
    }

    /**
     * Votes on a SponsorBlock segment.
     */
    suspend fun voteOnSegment(uuid: String, userId: String, voteType: Int): Result<Unit> {
        return sponsorBlockApi.voteOnSegment(uuid, userId, voteType)
    }

    /**
     * Adds a channel to the SponsorBlock whitelist.
     */
    suspend fun addToWhitelist(channelUrl: String, channelName: String = "") = withContext(Dispatchers.IO) {
        sponsorBlockDao.insertWhitelist(
            SponsorBlockWhitelistEntity(
                channelUrl = channelUrl,
                channelName = channelName
            )
        )
    }

    /**
     * Removes a channel from the SponsorBlock whitelist.
     */
    suspend fun removeFromWhitelist(channelUrl: String) = withContext(Dispatchers.IO) {
        sponsorBlockDao.deleteWhitelistByUrl(channelUrl)
    }

    /**
     * Checks if a channel is whitelisted.
     */
    fun isChannelWhitelisted(channelUrl: String): Flow<Boolean> {
        return sponsorBlockDao.isChannelWhitelisted(channelUrl)
    }
}
