package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity

@Entity(
    tableName = "sponsorblock_segments",
    primaryKeys = ["videoId", "uuid"]
)
data class SponsorBlockSegmentEntity(
    val videoId: String,
    val startTime: Float,
    val endTime: Float,
    val category: String,
    val uuid: String,
    val actionType: String = "skip",
    val skippedCount: Int = 0,
    val isCustom: Boolean = false
)
