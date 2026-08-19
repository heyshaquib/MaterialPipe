package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.ContentFilterDao
import dev.heyshaquib.materialpipe.core.database.entity.ContentFilterEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing content filters (keyword/regex-based video hiding).
 */
@Singleton
class FilterRepository @Inject constructor(
    private val contentFilterDao: ContentFilterDao,
) {
    val allFilters: Flow<List<ContentFilterEntity>> = contentFilterDao.getAll()
    val enabledFilters: Flow<List<ContentFilterEntity>> = contentFilterDao.getEnabled()

    suspend fun addFilter(pattern: String, isRegex: Boolean = false) = withContext(Dispatchers.IO) {
        contentFilterDao.insert(
            ContentFilterEntity(pattern = pattern, isRegex = isRegex)
        )
    }

    suspend fun updateFilter(filter: ContentFilterEntity) = withContext(Dispatchers.IO) {
        contentFilterDao.update(filter)
    }

    suspend fun deleteFilter(filter: ContentFilterEntity) = withContext(Dispatchers.IO) {
        contentFilterDao.delete(filter)
    }

    suspend fun toggleFilter(uid: Long, enabled: Boolean) = withContext(Dispatchers.IO) {
        contentFilterDao.toggleEnabled(uid, enabled)
    }

    /**
     * Checks if a title or channel name matches any enabled filter.
     * Returns true if the content should be hidden.
     */
    fun shouldFilter(title: String, channelName: String, filters: List<ContentFilterEntity>): Boolean {
        return filters.any { filter ->
            if (!filter.isEnabled) return@any false
            val text = "$title $channelName"
            if (filter.isRegex) {
                try {
                    Regex(filter.pattern, RegexOption.IGNORE_CASE).containsMatchIn(text)
                } catch (e: Exception) {
                    false
                }
            } else {
                text.contains(filter.pattern, ignoreCase = true)
            }
        }
    }
}
