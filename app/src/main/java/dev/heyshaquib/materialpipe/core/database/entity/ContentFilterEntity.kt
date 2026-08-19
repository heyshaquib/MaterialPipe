package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_filters")
data class ContentFilterEntity(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    val pattern: String,
    val isRegex: Boolean = false,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
