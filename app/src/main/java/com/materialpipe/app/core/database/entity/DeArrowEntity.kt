package com.materialpipe.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dearrow")
data class DeArrowEntity(
    @PrimaryKey
    val videoId: String,
    val title: String?,
    val thumbnailUrl: String?,
    val timestamp: Long = System.currentTimeMillis()
)
