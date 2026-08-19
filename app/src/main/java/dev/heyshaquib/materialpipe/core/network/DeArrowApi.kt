package dev.heyshaquib.materialpipe.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for the DeArrow API — crowdsourced clickbait replacement.
 * Replaces clickbait titles and thumbnails with community-submitted alternatives.
 *
 * API docs: https://wiki.sponsor.ajay.app/w/API_Docs/DeArrow
 */
@Singleton
class DeArrowApi @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        private const val BASE_URL = "https://sponsor.ajay.app/api"
        private const val THUMB_URL = "https://dearrow-thumb.ajay.app/api/v1/getThumbnail"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Fetches crowdsourced title and thumbnail for a video.
     */
    suspend fun getBranding(videoId: String): Result<DeArrowBranding> = withContext(Dispatchers.IO) {
        try {
            val url = "$BASE_URL/branding?videoID=$videoId"
            Log.d("DeArrow", "Fetching from URL: $url")
            val request = Request.Builder().url(url).get().build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    if (response.code == 404) {
                        return@withContext Result.success(DeArrowBranding())
                    }
                    Log.e("DeArrow", "Error response: ${response.code}")
                    return@withContext Result.failure(
                        Exception("DeArrow API error: ${response.code}")
                    )
                }

                val body = response.body?.string()
                Log.d("DeArrow", "Response body: $body")
                if (body == null) return@withContext Result.success(DeArrowBranding())

                val branding = json.decodeFromString<DeArrowBranding>(body)
                Log.d("DeArrow", "Parsed branding: $branding")
                Result.success(branding)
            }
        } catch (e: Exception) {
            Log.e("DeArrow", "Exception in getBranding", e)
            Result.failure(e)
        }
    }

    /**
     * Gets the replacement title from DeArrow branding, if one exists and is trusted.
     * Returns null if no trusted replacement exists.
     */
    fun getReplacementTitle(branding: DeArrowBranding): String? {
        val title = branding.titles.firstOrNull { !it.original } ?: return null
        // Trust if locked by VIP or has positive votes
        return if (title.locked || title.votes >= 0) {
            // Remove leading '>' formatting markers
            title.title.replace(Regex(">\\s*"), "")
        } else null
    }

    /**
     * Gets the replacement thumbnail URL from DeArrow branding.
     * Uses the DeArrow thumbnail server to generate a frame at the specified timestamp.
     */
    fun getReplacementThumbnailUrl(videoId: String, branding: DeArrowBranding): String? {
        val thumb = branding.thumbnails.firstOrNull { !it.original } ?: return null
        if (!(thumb.locked || thumb.votes >= 0)) return null
        val timestamp = thumb.timestamp ?: branding.randomTime ?: 0f
        return "$THUMB_URL?videoID=$videoId&time=$timestamp"
    }
}
