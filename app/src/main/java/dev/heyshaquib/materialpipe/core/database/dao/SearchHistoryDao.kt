package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {

    /**
     * Returns the most recent search history entries, capped at [limit].
     * Defaults to 20 entries, matching the typical suggestion-dropdown count.
     */
    @Query("SELECT * FROM search_history ORDER BY createdAt DESC LIMIT :limit")
    fun getRecent(limit: Int = 20): Flow<List<SearchHistoryEntity>>

    /**
     * Full-text search within the user's search history using a
     * case-insensitive LIKE pattern.
     */
    @Query(
        """
        SELECT * FROM search_history
        WHERE query LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
        """
    )
    fun search(query: String): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SearchHistoryEntity): Long

    @Delete
    suspend fun delete(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE uid = :uid")
    suspend fun deleteById(uid: Long)

    @Query("DELETE FROM search_history")
    suspend fun deleteAll()

    /**
     * Removes duplicate queries, keeping only the most recent entry for each
     * distinct query string. Useful for housekeeping.
     */
    @Query(
        """
        DELETE FROM search_history
        WHERE uid NOT IN (
            SELECT MAX(uid) FROM search_history GROUP BY query
        )
        """
    )
    suspend fun deduplicateQueries()
}
