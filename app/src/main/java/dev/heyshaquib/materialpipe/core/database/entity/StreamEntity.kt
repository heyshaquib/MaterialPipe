package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "streams",
    indices = [Index(value = ["url"], unique = true)]
)
data class StreamEntity(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    val serviceId: Int = 0,
    val url: String,
    val title: String,
    val streamType: String = "VIDEO_STREAM",
    val duration: Long = 0,
    val uploader: String = "",
    val uploaderUrl: String? = null,
    val thumbnailUrl: String? = null,
    val viewCount: Long = -1,
    val textualUploadDate: String? = null,
    val uploadDate: Long? = null,
    val isShortFormContent: Boolean = false
)
