package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.ContentFilterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentFilterDao {

    @Query("SELECT * FROM content_filters ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ContentFilterEntity>>

    /**
     * Returns only the filters that are currently active.
     * This is the query the player / feed should use to apply filtering.
     */
    @Query("SELECT * FROM content_filters WHERE isEnabled = 1 ORDER BY createdAt DESC")
    fun getEnabled(): Flow<List<ContentFilterEntity>>

    @Query("SELECT * FROM content_filters WHERE uid = :uid")
    suspend fun getById(uid: Long): ContentFilterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(filter: ContentFilterEntity): Long

    @Update
    suspend fun update(filter: ContentFilterEntity)

    @Delete
    suspend fun delete(filter: ContentFilterEntity)

    @Query("DELETE FROM content_filters WHERE uid = :uid")
    suspend fun deleteById(uid: Long)

    @Query("DELETE FROM content_filters")
    suspend fun deleteAll()

    /**
     * Atomically toggles a filter's enabled state without a full entity update.
     */
    @Query("UPDATE content_filters SET isEnabled = :enabled WHERE uid = :uid")
    suspend fun toggleEnabled(uid: Long, enabled: Boolean)
}
