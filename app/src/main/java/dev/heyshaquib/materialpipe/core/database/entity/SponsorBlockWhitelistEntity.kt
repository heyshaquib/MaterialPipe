package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sponsorblock_whitelist")
data class SponsorBlockWhitelistEntity(
    @PrimaryKey val channelUrl: String,
    val channelName: String = "",
    val addedAt: Long = System.currentTimeMillis()
)
