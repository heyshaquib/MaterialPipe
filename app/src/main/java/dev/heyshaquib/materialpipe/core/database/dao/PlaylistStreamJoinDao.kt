package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.PlaylistStreamJoinEntity
import dev.heyshaquib.materialpipe.core.database.entity.StreamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistStreamJoinDao {

    /**
     * Returns all streams belonging to a playlist, ordered by their join index.
     * This performs an inner join against the streams table so full
     * [StreamEntity] objects are returned.
     */
    @Query(
        """
        SELECT s.*
        FROM streams s
        INNER JOIN playlist_stream_join j ON s.uid = j.streamId
        WHERE j.playlistId = :playlistId
        ORDER BY j.joinIndex ASC
        """
    )
    fun getStreamsForPlaylist(playlistId: Long): Flow<List<StreamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(join: PlaylistStreamJoinEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(joins: List<PlaylistStreamJoinEntity>)

    @Delete
    suspend fun delete(join: PlaylistStreamJoinEntity)

    @Query("DELETE FROM playlist_stream_join WHERE playlistId = :playlistId")
    suspend fun deleteAllForPlaylist(playlistId: Long)

    @Query(
        """
        DELETE FROM playlist_stream_join
        WHERE playlistId = :playlistId AND streamId = :streamId
        """
    )
    suspend fun deleteByPlaylistAndStream(playlistId: Long, streamId: Long)

    /**
     * Returns the highest join index currently used inside a playlist, or null
     * if the playlist is empty. Callers should default to -1 and add 1 when
     * inserting a new entry.
     */
    @Query("SELECT MAX(joinIndex) FROM playlist_stream_join WHERE playlistId = :playlistId")
    suspend fun getMaxJoinIndex(playlistId: Long): Int?

    @Query("SELECT COUNT(*) FROM playlist_stream_join WHERE playlistId = :playlistId")
    fun getStreamCountForPlaylist(playlistId: Long): Flow<Int>

    /**
     * Returns all playlist IDs that contain a given stream.
     */
    @Query("SELECT playlistId FROM playlist_stream_join WHERE streamId = :streamId")
    suspend fun getPlaylistIdsForStream(streamId: Long): List<Long>
}
