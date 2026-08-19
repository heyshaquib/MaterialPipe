package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.SponsorBlockSegmentEntity
import dev.heyshaquib.materialpipe.core.database.entity.SponsorBlockWhitelistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SponsorBlockDao {

    // ── Segments ────────────────────────────────────────────────────────

    @Query("SELECT * FROM sponsorblock_segments WHERE videoId = :videoId ORDER BY startTime ASC")
    fun getSegmentsForVideo(videoId: String): Flow<List<SponsorBlockSegmentEntity>>

    @Query("SELECT * FROM sponsorblock_segments WHERE videoId = :videoId ORDER BY startTime ASC")
    suspend fun getSegmentsForVideoSync(videoId: String): List<SponsorBlockSegmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSegments(segments: List<SponsorBlockSegmentEntity>)

    @Query("DELETE FROM sponsorblock_segments WHERE videoId = :videoId")
    suspend fun deleteSegmentsForVideo(videoId: String)

    @Query("DELETE FROM sponsorblock_segments")
    suspend fun deleteAllSegments()

    // ── Whitelist ───────────────────────────────────────────────────────

    @Query("SELECT * FROM sponsorblock_whitelist ORDER BY channelName ASC")
    fun getWhitelist(): Flow<List<SponsorBlockWhitelistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWhitelist(entry: SponsorBlockWhitelistEntity)

    @Delete
    suspend fun deleteWhitelist(entry: SponsorBlockWhitelistEntity)

    @Query("DELETE FROM sponsorblock_whitelist WHERE channelUrl = :channelUrl")
    suspend fun deleteWhitelistByUrl(channelUrl: String)

    @Query("DELETE FROM sponsorblock_whitelist")
    suspend fun deleteAllWhitelist()

    @Query("SELECT EXISTS(SELECT 1 FROM sponsorblock_whitelist WHERE channelUrl = :channelUrl)")
    fun isChannelWhitelisted(channelUrl: String): Flow<Boolean>
}
