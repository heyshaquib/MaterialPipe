package dev.heyshaquib.materialpipe.core.network

import kotlinx.serialization.Serializable

/**
 * Data models for the SponsorBlock API responses.
 */
@Serializable
data class SponsorSegment(
    val startTime: Float,
    val endTime: Float,
    val category: String,
    val uuid: String,
    val actionType: String = "skip",
    val videoDuration: Float = 0f,
    val votes: Int = 0,
    val locked: Boolean = false,
)

@Serializable
data class SponsorBlockSegmentResponse(
    val segment: List<Float>,
    val category: String,
    val UUID: String,
    val actionType: String = "skip",
    val locked: Int = 0,
    val votes: Int = 0,
    val videoDuration: Float = 0f,
    val videoID: String = "",
)

@Serializable
data class SponsorBlockHashResponse(
    val videoID: String,
    val hash: String = "",
    val segments: List<SponsorBlockSegmentResponse>,
)

/**
 * Data models for Return YouTube Dislike API.
 */
@Serializable
data class RydVotes(
    val id: String = "",
    val likes: Long = 0,
    val dislikes: Long = 0,
    val rating: Float = 0f,
    val viewCount: Long = 0,
    val deleted: Boolean = false,
    val dateCreated: String = "",
)

/**
 * Data models for DeArrow API.
 */
@Serializable
data class DeArrowBranding(
    val titles: List<DeArrowTitle> = emptyList(),
    val thumbnails: List<DeArrowThumbnail> = emptyList(),
    val randomTime: Float? = null,
    val videoDuration: Float? = null,
)

@Serializable
data class DeArrowTitle(
    val title: String = "",
    val original: Boolean = false,
    val votes: Int = 0,
    val locked: Boolean = false,
    val UUID: String = "",
)

@Serializable
data class DeArrowThumbnail(
    val timestamp: Float? = null,
    val original: Boolean = false,
    val votes: Int = 0,
    val locked: Boolean = false,
    val UUID: String = "",
)
