package dev.heyshaquib.materialpipe.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for the Return YouTube Dislike API.
 * Fetches crowd-sourced dislike counts for YouTube videos.
 *
 * Rate limits: 100 requests/minute, 10,000 requests/day.
 * API docs: https://returnyoutubedislikeapi.com/swagger/index.html
 */
@Singleton
class ReturnYouTubeDislikeApi @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        private const val BASE_URL = "https://returnyoutubedislikeapi.com"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Fetches like/dislike vote data for a video.
     */
    suspend fun getVotes(videoId: String): Result<RydVotes> = withContext(Dispatchers.IO) {
        try {
            val url = "$BASE_URL/votes?videoId=$videoId"
            val request = Request.Builder().url(url).get().build()
            val response = okHttpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                return@withContext Result.failure(
                    Exception("RYD API error: ${response.code}")
                )
            }

            val body = response.body?.string()
                ?: return@withContext Result.failure(Exception("Empty response"))

            val votes = json.decodeFromString<RydVotes>(body)
            Result.success(votes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
