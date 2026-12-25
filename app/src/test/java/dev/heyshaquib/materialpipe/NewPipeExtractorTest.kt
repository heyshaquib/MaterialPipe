package dev.heyshaquib.materialpipe

import dev.heyshaquib.materialpipe.core.downloader.DownloaderImpl
import org.junit.Assert.assertEquals
import org.junit.Test
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.Description

class NewPipeExtractorTest {

    @Test
    fun `extractor initializes and parses YouTube stream URL offline`() {
        NewPipe.init(DownloaderImpl.getInstance())
        val linkHandler = ServiceList.YouTube
            .getStreamLHFactory()
            .fromUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ")

        assertEquals("YouTube", ServiceList.YouTube.serviceInfo.name)
        assertEquals("dQw4w9WgXcQ", linkHandler.id)
    }

    @Test
    fun `description record content is accessible from Kotlin`() {
        val description = Description.of("<p>Hello</p>", Description.Type.HTML)
        assertEquals("<p>Hello</p>", description.content)
        assertEquals(Description.Type.HTML, description.type)
    }
}
