package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.PlaylistEntity
import kotlinx.coroutines.flow.Flow

/**
 * Lightweight POJO for playlists enriched with a stream count.
 */
data class PlaylistWithStreamCount(
    val uid: Long,
    val name: String,
    val thumbnailUrl: String?,
    val displayIndex: Int,
    val createdAt: Long,
    val streamCount: Int
)

@Dao
interface PlaylistDao {

    @Query("SELECT * FROM playlists ORDER BY displayIndex ASC, createdAt DESC")
    fun getAll(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE uid = :uid")
    suspend fun getById(uid: Long): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(playlist: PlaylistEntity): Long

    @Update
    suspend fun update(playlist: PlaylistEntity)

    @Delete
    suspend fun delete(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE uid = :uid")
    suspend fun deleteById(uid: Long)

    @Query("DELETE FROM playlists")
    suspend fun deleteAll()

    /**
     * Returns every playlist together with the number of streams it contains.
     * Playlists with no streams will have [PlaylistWithStreamCount.streamCount] == 0.
     */
    @Query(
        """
        SELECT
            p.uid,
            p.name,
            p.thumbnailUrl,
            p.displayIndex,
            p.createdAt,
            COUNT(j.streamId) AS streamCount
        FROM playlists p
        LEFT JOIN playlist_stream_join j ON p.uid = j.playlistId
        GROUP BY p.uid
        ORDER BY p.displayIndex ASC, p.createdAt DESC
        """
    )
    fun getPlaylistsWithStreamCount(): Flow<List<PlaylistWithStreamCount>>

    @Query("SELECT COUNT(*) FROM playlists")
    fun getCount(): Flow<Int>
}
