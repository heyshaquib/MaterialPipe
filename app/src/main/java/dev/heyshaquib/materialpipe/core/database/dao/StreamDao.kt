package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.StreamEntity
import dev.heyshaquib.materialpipe.core.database.entity.StreamHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Lightweight POJO returned by the join query [StreamDao.getStreamWithHistory].
 * Room maps the column aliases directly into this class.
 */
data class StreamWithHistory(
    val uid: Long,
    val serviceId: Int,
    val url: String,
    val title: String,
    val streamType: String,
    val duration: Long,
    val uploader: String,
    val uploaderUrl: String?,
    val thumbnailUrl: String?,
    val viewCount: Long,
    val textualUploadDate: String?,
    val uploadDate: Long?,
    val isShortFormContent: Boolean,
    val accessDate: Long?,
    val progressMillis: Long?
)

@Dao
interface StreamDao {

    @Query("SELECT * FROM streams ORDER BY title ASC")
    fun getAll(): Flow<List<StreamEntity>>

    @Query("SELECT * FROM streams WHERE uid = :uid")
    suspend fun getById(uid: Long): StreamEntity?

    @Query("SELECT * FROM streams WHERE url = :url")
    suspend fun getByUrl(url: String): StreamEntity?

    /**
     * Insert or update a stream. Avoids OnConflictStrategy.REPLACE which causes cascade deletes
     * on foreign keys.
     *
     * @return the rowId of the inserted (or updated) stream.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(stream: StreamEntity): Long

    @Transaction
    suspend fun insertOrUpdate(stream: StreamEntity): Long {
        val id = insert(stream)
        if (id == -1L) { // Conflict
            val existing = getByUrl(stream.url)
            if (existing != null) {
                update(stream.copy(uid = existing.uid))
                return existing.uid
            }
        }
        return id
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(streams: List<StreamEntity>): List<Long>

    @Update
    suspend fun update(stream: StreamEntity)

    @Delete
    suspend fun delete(stream: StreamEntity)

    @Query("DELETE FROM streams WHERE uid = :uid")
    suspend fun deleteById(uid: Long)

    @Query("DELETE FROM streams")
    suspend fun deleteAll()

    /**
     * Returns a stream joined with its most-recent history entry (if any).
     * Streams with no history will still appear with null [StreamWithHistory.accessDate].
     */
    @Query(
        """
        SELECT s.*, h.accessDate, h.progressMillis
        FROM streams s
        LEFT JOIN (
            SELECT streamId, MAX(accessDate) AS accessDate, progressMillis
            FROM stream_history
            GROUP BY streamId
        ) h ON s.uid = h.streamId
        WHERE s.uid = :streamId
        """
    )
    suspend fun getStreamWithHistory(streamId: Long): StreamWithHistory?

    @Query("SELECT COUNT(*) FROM streams")
    fun getCount(): Flow<Int>
}
