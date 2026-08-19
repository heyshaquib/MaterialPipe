package dev.heyshaquib.materialpipe.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "playlist_stream_join",
    primaryKeys = ["playlistId", "streamId", "joinIndex"],
    indices = [
        Index(value = ["streamId"]),
        Index(value = ["playlistId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["uid"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StreamEntity::class,
            parentColumns = ["uid"],
            childColumns = ["streamId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PlaylistStreamJoinEntity(
    val playlistId: Long,
    val streamId: Long,
    val joinIndex: Int
)
