package dev.heyshaquib.materialpipe.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.heyshaquib.materialpipe.core.database.dao.ContentFilterDao
import dev.heyshaquib.materialpipe.core.database.dao.PlaylistDao
import dev.heyshaquib.materialpipe.core.database.dao.PlaylistStreamJoinDao
import dev.heyshaquib.materialpipe.core.database.dao.SearchHistoryDao
import dev.heyshaquib.materialpipe.core.database.dao.SponsorBlockDao
import dev.heyshaquib.materialpipe.core.database.dao.StreamDao
import dev.heyshaquib.materialpipe.core.database.dao.StreamHistoryDao
import dev.heyshaquib.materialpipe.core.database.dao.SubscriptionDao
import dev.heyshaquib.materialpipe.core.database.entity.ContentFilterEntity
import dev.heyshaquib.materialpipe.core.database.entity.PlaylistEntity
import dev.heyshaquib.materialpipe.core.database.entity.PlaylistStreamJoinEntity
import dev.heyshaquib.materialpipe.core.database.entity.SearchHistoryEntity
import dev.heyshaquib.materialpipe.core.database.entity.SponsorBlockSegmentEntity
import dev.heyshaquib.materialpipe.core.database.entity.SponsorBlockWhitelistEntity
import dev.heyshaquib.materialpipe.core.database.entity.StreamEntity
import dev.heyshaquib.materialpipe.core.database.entity.StreamHistoryEntity
import dev.heyshaquib.materialpipe.core.database.entity.SubscriptionEntity
import dev.heyshaquib.materialpipe.core.database.dao.FeedDao
import dev.heyshaquib.materialpipe.core.database.entity.FeedEntity
import dev.heyshaquib.materialpipe.core.database.dao.DeArrowDao
import dev.heyshaquib.materialpipe.core.database.entity.DeArrowEntity

/**
 * Central Room database for MaterialPipe.
 *
 * All entity classes and their corresponding DAOs are registered here.
 * Increment [version] and provide a migration strategy when the schema changes.
 */
@Database(
    entities = [
        SubscriptionEntity::class,
        StreamEntity::class,
        StreamHistoryEntity::class,
        PlaylistEntity::class,
        PlaylistStreamJoinEntity::class,
        SearchHistoryEntity::class,
        SponsorBlockSegmentEntity::class,
        SponsorBlockWhitelistEntity::class,
        ContentFilterEntity::class,
        FeedEntity::class,
        DeArrowEntity::class,
    ],
    version = 6,
    autoMigrations = [
        androidx.room.AutoMigration(from = 3, to = 4),
        androidx.room.AutoMigration(from = 4, to = 5),
        androidx.room.AutoMigration(from = 5, to = 6)
    ],
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun streamDao(): StreamDao
    abstract fun streamHistoryDao(): StreamHistoryDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistStreamJoinDao(): PlaylistStreamJoinDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun sponsorBlockDao(): SponsorBlockDao
    abstract fun contentFilterDao(): ContentFilterDao
    abstract fun feedDao(): FeedDao
    abstract fun deArrowDao(): DeArrowDao
}
