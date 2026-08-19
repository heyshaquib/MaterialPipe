package dev.heyshaquib.materialpipe
import org.junit.Test
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import dev.heyshaquib.materialpipe.core.network.SponsorBlockHashResponse

class SponsorBlockTest {
    @Test
    fun testParse() {
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val body = """[{"videoID": "9Pt1uZPL4Ew", "hash": "bc73", "segments": [{"segment": [10.0, 30.0], "category": "sponsor", "UUID": "abc12345"}]}]"""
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