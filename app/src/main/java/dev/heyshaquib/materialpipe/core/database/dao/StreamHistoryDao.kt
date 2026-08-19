package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.StreamHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * POJO used for history searches that join back to the streams table.
 */
data class StreamHistoryWithDetails(
    val historyUid: Long,
    val streamId: Long,
    val accessDate: Long,
    val repeatCount: Int,
    val progressMillis: Long,
    val url: String,
    val title: String,
    val uploader: String,
    val thumbnailUrl: String?,
    val duration: Long
)

@Dao
interface StreamHistoryDao {

    @Query("SELECT * FROM stream_history ORDER BY accessDate DESC")
    fun getAll(): Flow<List<StreamHistoryEntity>>

    @Query("SELECT * FROM stream_history WHERE uid = :uid")
    suspend fun getById(uid: Long): StreamHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: StreamHistoryEntity): Long

    @Update
    suspend fun update(entry: StreamHistoryEntity)

    @Delete
    suspend fun delete(entry: StreamHistoryEntity)

    @Query("DELETE FROM stream_history WHERE streamId = :streamId")
    suspend fun deleteByStreamId(streamId: Long)

    @Query("DELETE FROM stream_history")
    suspend fun deleteAll()

    /**
     * Returns the most recent history entry for a given stream, or null if the
     * stream has never been watched.
     */
    @Query(
        """
        SELECT * FROM stream_history
        WHERE streamId = :streamId
        ORDER BY accessDate DESC
        LIMIT 1
        """
    )
    suspend fun getLatestForStream(streamId: Long): StreamHistoryEntity?

    /**
     * Search watch history by stream title.
     * Joins with the streams table and filters using a case-insensitive LIKE.
     */
    @Query(
        """
        SELECT
            h.uid AS historyUid,
            h.streamId,
            h.accessDate,
            h.repeatCount,
            h.progressMillis,
            s.url,
            s.title,
            s.uploader,
            s.thumbnailUrl,
            s.duration
        FROM stream_history h
        INNER JOIN streams s ON h.streamId = s.uid
        WHERE s.title LIKE '%' || :query || '%'
        ORDER BY h.accessDate DESC
        """
    )
    fun search(query: String): Flow<List<StreamHistoryWithDetails>>

    @Query("SELECT COUNT(*) FROM stream_history")
    fun getCount(): Flow<Int>

    /**
     * Reactive query that returns all history entries together with their
     * associated stream metadata, ordered by most recently watched first.
     */
    @Query(
        """
        SELECT
            h.uid AS historyUid,
            h.streamId,
            h.accessDate,
            h.repeatCount,
            h.progressMillis,
            s.url,
            s.title,
            s.uploader,
            s.thumbnailUrl,
            s.duration
        FROM stream_history h
        INNER JOIN streams s ON h.streamId = s.uid
        ORDER BY h.accessDate DESC
        """
    )
    fun getAllWithDetails(): Flow<List<StreamHistoryWithDetails>>
}
