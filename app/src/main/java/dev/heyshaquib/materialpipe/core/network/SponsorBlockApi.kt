package dev.heyshaquib.materialpipe.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for the SponsorBlock API.
 * Uses the privacy-preserving hash-prefix endpoint by default.
 *
 * API docs: https://wiki.sponsor.ajay.app/w/API_Docs
 */
@Singleton
class SponsorBlockApi @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        private const val BASE_URL = "https://sponsor.ajay.app/api"
        private val ALL_CATEGORIES = listOf(
            "sponsor", "intro", "outro", "interaction",
            "selfpromo", "music_offtopic", "preview", "filler"
        )
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Fetches skip segments for a video using the privacy-preserving hash-prefix endpoint.
     * SHA-256 hashes the videoId and sends the first 4 characters as a prefix.
     * Filters the response to only the matching videoId locally.
     */
    suspend fun getSkipSegments(
        videoId: String,
        categories: List<String> = ALL_CATEGORIES
    ): Result<List<SponsorSegment>> = withContext(Dispatchers.IO) {
        try {
            val hashPrefix = sha256(videoId).take(4)
            val jsonCategories = categories.joinToString(separator = "\",\"", prefix = "[\"", postfix = "\"]")
            val categoriesParam = java.net.URLEncoder.encode(jsonCategories, "UTF-8")
            val url = "$BASE_URL/skipSegments/$hashPrefix?categories=$categoriesParam"

            val request = Request.Builder().url(url).get().build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    if (response.code == 404) {
                        return@withContext Result.success(emptyList())
                    }
                    return@withContext Result.failure(
                        Exception("SponsorBlock API error: ${response.code}")
                    )
                }

                val body = response.body?.string() ?: return@withContext Result.success(emptyList())
                val hashResponses = json.decodeFromString<List<SponsorBlockHashResponse>>(body)

                val segments = hashResponses
                    .filter { it.videoID == videoId }
                    .flatMap { hashResponse ->
                        hashResponse.segments.map { seg ->
                            SponsorSegment(
                                startTime = seg.segment.getOrElse(0) { 0f },
                                endTime = seg.segment.getOrElse(1) { 0f },
                                category = seg.category,
                                uuid = seg.UUID,
                                actionType = seg.actionType,
                                videoDuration = seg.videoDuration,
                                votes = seg.votes,
                                locked = seg.locked == 1
                            )
                        }
                    }

                Result.success(segments)
            }
        } catch (e: Exception) {
            android.util.Log.e("SponsorBlockApi", "Failed to fetch skip segments: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Submits a skip vote for a segment.
     */
    suspend fun voteOnSegment(
        uuid: String,
        userId: String,
        voteType: Int // 0 = downvote, 1 = upvote, 20 = undo
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = "$BASE_URL/voteOnSponsorTime?UUID=$uuid&userID=$userId&type=$voteType"
            val request = Request.Builder().url(url).post("".toRequestBody(null)).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Vote failed: ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
