package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val url: String,
    val name: String,
    val avatarUrl: String? = null,
    val subscriberCount: Long = -1,
    val description: String? = null,
    val subscribedAt: Long = System.currentTimeMillis()
)
