package com.xrotune.app.player

import android.content.Context
import com.xrotune.app.data.repository.ResolvedAudioStream
import org.json.JSONObject

/**
 * Stream URLs are scraped per session and expire slowly, so keeping them across process
 * deaths removes a network round trip from every replay, skip and notification restart.
 */
object StreamUrlCache {

    private const val PREFS = "xrotune_stream_cache"
    private const val MAX_ENTRIES = 60
    private const val TTL_MS = 90 * 60 * 1000L

    fun get(context: Context, videoId: String): ResolvedAudioStream? {
        val clean = videoId.trim().takeIf { it.isNotBlank() } ?: return null
        val raw = prefs(context).getString(clean, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            val savedAt = json.optLong("savedAt")
            if (System.currentTimeMillis() - savedAt > TTL_MS) {
                prefs(context).edit().remove(clean).apply()
                return null
            }
            val url = json.optString("url").takeIf { it.isNotBlank() } ?: return null
            ResolvedAudioStream(
                streamUrl = url,
                itag = json.optInt("itag", 0).takeIf { it > 0 },
                container = json.optString("container").takeIf { it.isNotBlank() },
                codec = json.optString("codec").takeIf { it.isNotBlank() },
                bitrate = json.optLong("bitrate", 0L).takeIf { it > 0L },
                contentLength = json.optLong("contentLength", 0L).takeIf { it > 0L },
                isOffline = false
            )
        }.getOrNull()
    }

    fun put(context: Context, videoId: String, stream: ResolvedAudioStream) {
        if (stream.isOffline) return
        val clean = videoId.trim().takeIf { it.isNotBlank() } ?: return
        val json = JSONObject().apply {
            put("url", stream.streamUrl)
            put("itag", stream.itag ?: 0)
            put("container", stream.container.orEmpty())
            put("codec", stream.codec.orEmpty())
            put("bitrate", stream.bitrate ?: 0L)
            put("contentLength", stream.contentLength ?: 0L)
            put("savedAt", System.currentTimeMillis())
        }
        runCatching {
            val editor = prefs(context).edit()
            val all = prefs(context).all
            if (all.size >= MAX_ENTRIES) {
                all.entries.minByOrNull { (it.value as? String)?.let { v -> JSONObject(v).optLong("savedAt") } ?: 0L }
                    ?.let { editor.remove(it.key) }
            }
            editor.putString(clean, json.toString()).apply()
        }
    }

    fun remove(context: Context, videoId: String) {
        val clean = videoId.trim().takeIf { it.isNotBlank() } ?: return
        runCatching { prefs(context).edit().remove(clean).apply() }
    }

    fun clear(context: Context) {
        runCatching { prefs(context).edit().clear().apply() }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
