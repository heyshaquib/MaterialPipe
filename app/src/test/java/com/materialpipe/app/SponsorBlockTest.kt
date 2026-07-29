package com.materialpipe.app
import org.junit.Test
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import com.materialpipe.app.core.network.SponsorBlockHashResponse

class SponsorBlockTest {
    @Test
    fun testParse() {
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val body = java.io.File("bc73.json").readText()
        try {
            val hashResponses = json.decodeFromString<List<SponsorBlockHashResponse>>(body)
            println("Success: ${hashResponses.size} videos")
            val match = hashResponses.find { it.videoID == "9Pt1uZPL4Ew" }
            println("Match: ${match?.segments?.size} segments")
        } catch(e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}