package com.materialpipe.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.materialpipe.app.core.database.dao.ContentFilterDao
import com.materialpipe.app.core.database.dao.PlaylistDao
import com.materialpipe.app.core.database.dao.PlaylistStreamJoinDao
import com.materialpipe.app.core.database.dao.SearchHistoryDao
import com.materialpipe.app.core.database.dao.SponsorBlockDao
import com.materialpipe.app.core.database.dao.StreamDao
import com.materialpipe.app.core.database.dao.StreamHistoryDao
import com.materialpipe.app.core.database.dao.SubscriptionDao
import com.materialpipe.app.core.database.entity.ContentFilterEntity
import com.materialpipe.app.core.database.entity.PlaylistEntity
import com.materialpipe.app.core.database.entity.PlaylistStreamJoinEntity
import com.materialpipe.app.core.database.entity.SearchHistoryEntity
import com.materialpipe.app.core.database.entity.SponsorBlockSegmentEntity
import com.materialpipe.app.core.database.entity.SponsorBlockWhitelistEntity
import com.materialpipe.app.core.database.entity.StreamEntity
import com.materialpipe.app.core.database.entity.StreamHistoryEntity
import com.materialpipe.app.core.database.entity.SubscriptionEntity
import com.materialpipe.app.core.database.dao.FeedDao
import com.materialpipe.app.core.database.entity.FeedEntity
import com.materialpipe.app.core.database.dao.DeArrowDao
import com.materialpipe.app.core.database.entity.DeArrowEntity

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
