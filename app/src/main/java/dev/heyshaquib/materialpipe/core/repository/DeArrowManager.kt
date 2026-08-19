package dev.heyshaquib.materialpipe.core.repository

import android.util.Log
import dev.heyshaquib.materialpipe.core.database.dao.DeArrowDao
import dev.heyshaquib.materialpipe.core.database.entity.DeArrowEntity
import dev.heyshaquib.materialpipe.core.network.DeArrowApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

import dev.heyshaquib.materialpipe.core.datastore.PreferencesRepository
import kotlinx.coroutines.flow.first

@Singleton
class DeArrowManager @Inject constructor(
    private val deArrowApi: DeArrowApi,
    private val deArrowDao: DeArrowDao,
    private val preferencesRepository: PreferencesRepository
) {
    /**
     * Gets the DeArrow title and thumbnail for a given video ID.
     * Uses the local database cache first, otherwise falls back to the network.
     */
    suspend fun getBranding(videoId: String): Pair<String?, String?> = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.userPreferences.first()
        val titlesEnabled = prefs.deArrowTitlesEnabled
        val thumbnailsEnabled = prefs.deArrowThumbnailsEnabled

        if (!titlesEnabled && !thumbnailsEnabled) return@withContext Pair(null, null)

        // 1. Check local database cache
        val cached = deArrowDao.getBranding(videoId)
        if (cached != null) {
            Log.d("DeArrowManager", "Loaded from local database cache for $videoId: title=${cached.title}, thumb=${cached.thumbnailUrl}")
            return@withContext Pair(
                if (titlesEnabled) cached.title else null,
                if (thumbnailsEnabled) cached.thumbnailUrl else null
            )
        }

        // 2. Fetch from API
        val result = deArrowApi.getBranding(videoId)
        if (result.isSuccess) {
            val branding = result.getOrNull()
            if (branding != null) {
                val replacementTitle = deArrowApi.getReplacementTitle(branding)
                val replacementThumb = deArrowApi.getReplacementThumbnailUrl(videoId, branding)
                
                // 3. Save to database cache ONLY if we have actual replacement data
                if (replacementTitle != null || replacementThumb != null) {
                    val entity = DeArrowEntity(
                        videoId = videoId,
                        title = replacementTitle,
                        thumbnailUrl = replacementThumb
                    )
                    deArrowDao.insertBranding(entity)
                    Log.d("DeArrowManager", "Fetched from API and saved to local database cache for $videoId: title=$replacementTitle, thumb=$replacementThumb")
                } else {
                    Log.d("DeArrowManager", "Fetched from API but no replacements found for $videoId, NOT caching to allow future checks.")
                }
                
                return@withContext Pair(
                    if (titlesEnabled) replacementTitle else null,
                    if (thumbnailsEnabled) replacementThumb else null
                )
            }
        } else {
            Log.e("DeArrowManager", "Failed to fetch DeArrow data for $videoId", result.exceptionOrNull())
        }

        Pair(null, null)
    }
}
