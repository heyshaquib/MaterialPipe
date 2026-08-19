package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_videos")
data class FeedEntity(
    @PrimaryKey val url: String,
    val title: String,
    val channelName: String,
    val channelUrl: String?,
    val channelAvatarUrl: String?,
    val thumbnailUrl: String?,
    val duration: Long,
    val viewCount: Long,
    val uploadDate: String?,
    val isShort: Boolean,
    val uploadDateMillis: Long, // Used for sorting chronologically
    val fetchedAt: Long = System.currentTimeMillis()
)
