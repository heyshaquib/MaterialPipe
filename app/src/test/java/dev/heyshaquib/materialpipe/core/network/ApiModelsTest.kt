package dev.heyshaquib.materialpipe.core.network

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiModelsTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `SponsorSegment has correct defaults`() {
        val segment = SponsorSegment(
            startTime = 10.0f,
            endTime = 30.0f,
            category = "sponsor",
            uuid = "test-uuid"
        )
        assertEquals("skip", segment.actionType)
        assertEquals(0f, segment.videoDuration)
        assertEquals(0, segment.votes)
        assertFalse(segment.locked)
    }

    @Test
    fun `RydVotes has correct defaults`() {
        val votes = RydVotes()
        assertEquals("", votes.id)
        assertEquals(0L, votes.likes)
        assertEquals(0L, votes.dislikes)
        assertEquals(0f, votes.rating)
        assertEquals(0L, votes.viewCount)
        assertFalse(votes.deleted)
    }

    @Test
    fun `RydVotes deserializes from JSON`() {
        val jsonStr = """{"id":"test","likes":100,"dislikes":5,"rating":4.5,"viewCount":1000,"deleted":false}"""
        val votes = json.decodeFromString<RydVotes>(jsonStr)
        assertEquals("test", votes.id)
        assertEquals(100L, votes.likes)
        assertEquals(5L, votes.dislikes)
        assertEquals(1000L, votes.viewCount)
    }

    @Test
    fun `DeArrowBranding has correct defaults`() {
        val branding = DeArrowBranding()
        assertTrue(branding.titles.isEmpty())
        assertTrue(branding.thumbnails.isEmpty())
        assertNull(branding.randomTime)
    }

    @Test
    fun `DeArrowTitle has correct defaults`() {
        val title = DeArrowTitle()
        assertEquals("", title.title)
        assertFalse(title.original)
        assertEquals(0, title.votes)
        assertFalse(title.locked)
    }

    @Test
    fun `DeArrowThumbnail timestamp is nullable`() {
        val thumb = DeArrowThumbnail()
        assertNull(thumb.timestamp)
        assertFalse(thumb.original)
    }

    @Test
    fun `SponsorBlockSegmentResponse deserializes correctly`() {
        val jsonStr = """
            {
                "segment": [10.0, 30.0],
                "category": "sponsor",
                "UUID": "abc123",
                "actionType": "skip",
                "locked": 1,
                "votes": 5,
                "videoDuration": 600.0,
                "videoID": "testVid"
            }
        """.trimIndent()
        val response = json.decodeFromString<SponsorBlockSegmentResponse>(jsonStr)
        assertEquals("sponsor", response.category)
        assertEquals("abc123", response.UUID)
        assertEquals("skip", response.actionType)
        assertEquals(1, response.locked)
        assertEquals(5, response.votes)
        assertEquals("testVid", response.videoID)
        assertEquals(2, response.segment.size)
        assertEquals(10.0f, response.segment[0])
        assertEquals(30.0f, response.segment[1])
    }

    @Test
    fun `DeArrowBranding deserializes with titles and thumbnails`() {
        val jsonStr = """
            {
                "titles": [
                    {"title": "Better Title", "original": false, "votes": 3, "locked": true, "UUID": "t1"}
                ],
                "thumbnails": [
                    {"timestamp": 45.5, "original": false, "votes": 1, "locked": false, "UUID": "th1"}
                ],
                "randomTime": 30.0,
                "videoDuration": 600.0
            }
        """.trimIndent()
        val branding = json.decodeFromString<DeArrowBranding>(jsonStr)
        assertEquals(1, branding.titles.size)
        assertEquals("Better Title", branding.titles[0].title)
        assertTrue(branding.titles[0].locked)
        assertEquals(1, branding.thumbnails.size)
        assertEquals(45.5f, branding.thumbnails[0].timestamp)
        assertEquals(30.0f, branding.randomTime)
    }
}
