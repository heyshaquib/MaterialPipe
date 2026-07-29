package com.materialpipe.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    val query: String,
    val createdAt: Long = System.currentTimeMillis()
)
