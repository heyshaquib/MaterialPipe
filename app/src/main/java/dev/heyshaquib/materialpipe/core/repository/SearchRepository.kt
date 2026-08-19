package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.SearchHistoryDao
import dev.heyshaquib.materialpipe.core.database.entity.SearchHistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.ListExtractor
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.search.SearchInfo
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for YouTube search operations and search history.
 */
@Singleton
class SearchRepository @Inject constructor(
    private val searchHistoryDao: SearchHistoryDao,
) {
    val recentSearches: Flow<List<SearchHistoryEntity>> = searchHistoryDao.getRecent()

    /**
     * Performs a YouTube search via NewPipe Extractor.
     */
    suspend fun search(
        query: String,
        contentFilter: List<String> = emptyList(),
        sortFilter: String = ""
    ): Result<SearchInfo> = withContext(Dispatchers.IO) {
        try {
            val service = ServiceList.YouTube
            val queryHandler = service.searchQHFactory
                .fromQuery(query, contentFilter, sortFilter)
            val info = SearchInfo.getInfo(service, queryHandler)
            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Loads the next page of search results.
     */
    suspend fun getMoreResults(
        query: String,
        contentFilter: List<String>,
        sortFilter: String,
        page: Page
    ): Result<ListExtractor.InfoItemsPage<InfoItem>> = withContext(Dispatchers.IO) {
        try {
            val service = ServiceList.YouTube
            val queryHandler = service.searchQHFactory
                .fromQuery(query, contentFilter, sortFilter)
            val morePage = SearchInfo.getMoreItems(service, queryHandler, page)
            Result.success(morePage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetches search suggestions from YouTube.
     */
    suspend fun getSuggestions(query: String): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val extractor = ServiceList.YouTube.suggestionExtractor
            val suggestions = extractor.suggestionList(query)
            Result.success(suggestions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Saves a search query to history.
     */
    suspend fun saveSearchQuery(query: String) = withContext(Dispatchers.IO) {
        searchHistoryDao.insert(SearchHistoryEntity(query = query))
    }

    /**
     * Deletes a specific search history entry.
     */
    suspend fun deleteSearchEntry(entry: SearchHistoryEntity) = withContext(Dispatchers.IO) {
        searchHistoryDao.delete(entry)
    }

    /**
     * Clears all search history.
     */
    suspend fun clearSearchHistory() = withContext(Dispatchers.IO) {
        searchHistoryDao.deleteAll()
    }

    /**
     * Searches within saved search history.
     */
    fun searchHistory(query: String): Flow<List<SearchHistoryEntity>> {
        return searchHistoryDao.search(query)
    }
}
