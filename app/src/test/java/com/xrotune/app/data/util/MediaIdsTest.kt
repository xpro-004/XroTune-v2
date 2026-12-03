package com.xrotune.app.data.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaIdsTest {

    @Test
    fun bareVideoId() {
        val parsed = MediaIds.parse("dQw4w9WgXcQ")
        assertEquals("dQw4w9WgXcQ", parsed.videoId)
        assertEquals(MediaIds.Kind.VIDEO, parsed.kind)
    }

    @Test
    fun watchLink() {
        val parsed = MediaIds.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=42s")
        assertEquals("dQw4w9WgXcQ", parsed.videoId)
    }

    @Test
    fun shortAndEmbedLinks() {
        assertEquals("dQw4w9WgXcQ", MediaIds.parse("https://youtu.be/dQw4w9WgXcQ?si=abc").videoId)
        assertEquals("dQw4w9WgXcQ", MediaIds.parse("https://www.youtube.com/shorts/dQw4w9WgXcQ").videoId)
        assertEquals("dQw4w9WgXcQ", MediaIds.parse("https://www.youtube.com/embed/dQw4w9WgXcQ").videoId)
    }

    /** The link that started this: a radio mix, no v= parameter, only list=. */
    @Test
    fun playlistLink() {
        val parsed = MediaIds.parse(
            "https://youtube.com/playlist?list=RDq48cOrueUsE&playnext=1&si=e78deKJDJSWZvHTs"
        )
        assertEquals("RDq48cOrueUsE", parsed.playlistId)
        assertNull(parsed.videoId)
        assertEquals(MediaIds.Kind.PLAYLIST, parsed.kind)
    }

    @Test
    fun watchLinkInsidePlaylistStaysAVideo() {
        val parsed = MediaIds.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ&list=PL123456789")
        assertEquals("dQw4w9WgXcQ", parsed.videoId)
        assertEquals("PL123456789", parsed.playlistId)
        assertEquals(MediaIds.Kind.VIDEO, parsed.kind)
    }

    @Test
    fun barePlaylistId() {
        assertEquals("PLHD44KRu8Ods", MediaIds.parse("PLHD44KRu8Ods").playlistId)
        assertEquals(MediaIds.Kind.PLAYLIST, MediaIds.parse("PLHD44KRu8Ods").kind)
    }

    @Test
    fun plainTextStaysASearch() {
        val parsed = MediaIds.parse("arijit singh")
        assertNull(parsed.videoId)
        assertNull(parsed.playlistId)
        assertEquals(MediaIds.Kind.SEARCH, parsed.kind)
    }
}
