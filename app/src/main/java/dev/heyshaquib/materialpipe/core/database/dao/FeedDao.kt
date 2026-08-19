package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.heyshaquib.materialpipe.core.database.entity.FeedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {
    @Query("SELECT * FROM feed_videos ORDER BY uploadDateMillis DESC")
    fun getAllFeedVideos(): Flow<List<FeedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(videos: List<FeedEntity>)

    @Query("DELETE FROM feed_videos WHERE channelUrl = :channelUrl")
    suspend fun deleteByChannel(channelUrl: String)

    @Query("DELETE FROM feed_videos WHERE fetchedAt < :thresholdMillis")
    suspend fun deleteOldVideos(thresholdMillis: Long)
    
    @Query("DELETE FROM feed_videos")
    suspend fun clearAll()
}
