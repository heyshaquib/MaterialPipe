package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    val name: String,
    val thumbnailUrl: String? = null,
    val displayIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "NULL") val remoteUrl: String? = null
)
