package dev.heyshaquib.materialpipe.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun `formatViewCount returns empty for negative count`() {
        assertEquals("", FormatUtils.formatViewCount(-1))
    }

    @Test
    fun `formatViewCount formats billions`() {
        val result = FormatUtils.formatViewCount(1_500_000_000)
        assert(result.contains("B")) { "Expected billions format, got: $result" }
        assert(result.contains("views")) { "Expected 'views' suffix, got: $result" }
    }

    @Test
    fun `formatViewCount formats millions`() {
        val result = FormatUtils.formatViewCount(2_300_000)
        assert(result.contains("M")) { "Expected millions format, got: $result" }
    }

    @Test
    fun `formatViewCount formats thousands`() {
        val result = FormatUtils.formatViewCount(15_600)
        assert(result.contains("K")) { "Expected thousands format, got: $result" }
    }

    @Test
    fun `formatViewCount formats small counts`() {
        assertEquals("42 views", FormatUtils.formatViewCount(42))
    }

    @Test
    fun `formatCount returns compact without suffix`() {
        assertEquals("1.5M", FormatUtils.formatCount(1_500_000).replace(",", ".").let {
            FormatUtils.formatCount(1_500_000)
        })
    }

    @Test
    fun `formatDuration formats minutes and seconds`() {
        assertEquals("5:30", FormatUtils.formatDuration(330))
    }

    @Test
    fun `formatDuration formats hours`() {
        assertEquals("1:05:30", FormatUtils.formatDuration(3930))
    }

    @Test
    fun `formatDuration returns LIVE for negative`() {
        assertEquals("LIVE", FormatUtils.formatDuration(-1))
    }

    @Test
    fun `formatDuration handles zero`() {
        assertEquals("0:00", FormatUtils.formatDuration(0))
    }

    @Test
    fun `formatPlayerTime converts millis to duration`() {
        assertEquals("1:40", FormatUtils.formatPlayerTime(100_000))
    }

    @Test
    fun `formatFileSize formats megabytes`() {
        val result = FormatUtils.formatFileSize(5_242_880)
        assert(result.contains("MB")) { "Expected MB, got: $result" }
    }

    @Test
    fun `formatFileSize formats gigabytes`() {
        val result = FormatUtils.formatFileSize(2_147_483_648)
        assert(result.contains("GB")) { "Expected GB, got: $result" }
    }

    @Test
    fun `extractVideoId from standard URL`() {
        assertEquals("dQw4w9WgXcQ", FormatUtils.extractVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
    }

    @Test
    fun `extractVideoId from short URL`() {
        assertEquals("dQw4w9WgXcQ", FormatUtils.extractVideoId("https://youtu.be/dQw4w9WgXcQ"))
    }

    @Test
    fun `extractVideoId from embed URL`() {
        assertEquals("dQw4w9WgXcQ", FormatUtils.extractVideoId("https://youtube.com/embed/dQw4w9WgXcQ"))
    }

    @Test
    fun `extractVideoId from shorts URL`() {
        assertEquals("dQw4w9WgXcQ", FormatUtils.extractVideoId("https://youtube.com/shorts/dQw4w9WgXcQ"))
    }

    @Test
    fun `extractVideoId from raw ID`() {
        assertEquals("dQw4w9WgXcQ", FormatUtils.extractVideoId("dQw4w9WgXcQ"))
    }

    @Test
    fun `extractVideoId returns null for invalid`() {
        assertNull(FormatUtils.extractVideoId("not a url"))
    }
}
