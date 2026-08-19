package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stream_history",
    indices = [Index(value = ["streamId"])],
    foreignKeys = [
        ForeignKey(
            entity = StreamEntity::class,
            parentColumns = ["uid"],
            childColumns = ["streamId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class StreamHistoryEntity(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    val streamId: Long,
    val accessDate: Long = System.currentTimeMillis(),
    val repeatCount: Int = 1,
    val progressMillis: Long = 0,
    val selectedAudioLanguage: String? = null
)
