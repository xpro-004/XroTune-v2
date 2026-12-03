package com.xrotune.app.data.util

import java.net.URLDecoder

/**
 * Turns whatever the user pastes into the search box - a bare id, a watch link, a
 * youtu.be link, a Short, a music.youtube.com link, or a playlist link - into the ids
 * the API needs.
 *
 * Kept free of Android types on purpose so it can be unit tested on the JVM.
 */
object MediaIds {

    enum class Kind { VIDEO, PLAYLIST, SEARCH }

    data class Parsed(
        val videoId: String? = null,
        val playlistId: String? = null,
        val kind: Kind = Kind.SEARCH
    )

    private val BARE_VIDEO = Regex("^[A-Za-z0-9_-]{11}$")
    private val BARE_PLAYLIST = Regex("^(PL|RD|UU|OL|VL|MP)[A-Za-z0-9_-]{8,}$")
    private val PATH_VIDEO = Regex("/(shorts|live|embed|v)/([A-Za-z0-9_-]{11})")
    private val SHORT_LINK = Regex("youtu\\.be/([A-Za-z0-9_-]{11})")

    fun parse(raw: String?): Parsed {
        val input = raw?.trim().orEmpty()
        if (input.isEmpty()) return Parsed()

        if (BARE_VIDEO.matches(input)) return Parsed(videoId = input, kind = Kind.VIDEO)
        if (BARE_PLAYLIST.matches(input)) return Parsed(playlistId = input, kind = Kind.PLAYLIST)

        val playlistId = queryParams(input)["list"]?.takeIf { it.isNotBlank() }
        val videoId = queryParams(input)["v"]?.takeIf { it.isNotBlank() }
            ?: SHORT_LINK.find(input)?.groupValues?.get(1)
            ?: PATH_VIDEO.find(input)?.groupValues?.get(2)

        return when {
            videoId != null -> Parsed(videoId = videoId, playlistId = playlistId, kind = Kind.VIDEO)
            playlistId != null -> Parsed(playlistId = playlistId, kind = Kind.PLAYLIST)
            else -> Parsed()
        }
    }

    /** "a=1&b=2" -> map. Percent-decoded, fragment dropped. */
    private fun queryParams(url: String): Map<String, String> {
        val query = url.substringAfter('?', "").substringBefore('#')
        if (query.isBlank()) return emptyMap()
        return query.split('&').mapNotNull { part ->
            val eq = part.indexOf('=')
            if (eq <= 0) null
            else part.take(eq) to URLDecoder.decode(part.drop(eq + 1), "UTF-8")
        }.toMap()
    }
}
