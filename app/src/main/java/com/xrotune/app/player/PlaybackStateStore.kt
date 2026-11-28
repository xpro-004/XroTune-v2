package com.xrotune.app.player

import android.content.Context
import com.xrotune.app.data.model.SearchResultItem
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists the last listening session so a process kill no longer means "start over".
 * Only the fields the UI needs to rebuild a queue row are stored.
 */
object PlaybackStateStore {

    private const val PREFS = "xrotune_playback_state"
    private const val KEY_QUEUE = "queue"
    private const val KEY_INDEX = "index"
    private const val KEY_POSITION = "position_ms"
    private const val KEY_SAVED_AT = "saved_at"

    data class Snapshot(
        val queue: List<SearchResultItem>,
        val index: Int,
        val positionMs: Long
    )

    fun save(context: Context, queue: List<SearchResultItem>, index: Int, positionMs: Long) {
        if (queue.isEmpty() || index !in queue.indices) return
        val array = JSONArray()
        queue.forEach { item ->
            val id = item.videoId?.trim().orEmpty()
            if (id.isEmpty()) return@forEach
            array.put(
                JSONObject().apply {
                    put("videoId", id)
                    put("title", item.title.orEmpty())
                    put("channel", item.channel.orEmpty())
                    put("thumbnail", item.thumbnail.orEmpty())
                    put("lengthSeconds", item.lengthSeconds ?: 0)
                    put("kind", item.kind.orEmpty())
                }
            )
        }
        prefs(context).edit()
            .putString(KEY_QUEUE, array.toString())
            .putInt(KEY_INDEX, index)
            .putLong(KEY_POSITION, positionMs.coerceAtLeast(0L))
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    fun load(context: Context): Snapshot? {
        val raw = prefs(context).getString(KEY_QUEUE, null) ?: return null
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return null
        if (array.length() == 0) return null

        val queue = buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("videoId").takeIf { it.isNotBlank() } ?: continue
                add(
                    SearchResultItem(
                        kind = obj.optString("kind").takeIf { it.isNotBlank() },
                        videoId = id,
                        title = obj.optString("title").takeIf { it.isNotBlank() },
                        channel = obj.optString("channel").takeIf { it.isNotBlank() },
                        thumbnail = obj.optString("thumbnail").takeIf { it.isNotBlank() },
                        lengthSeconds = obj.optInt("lengthSeconds", 0)
                    )
                )
            }
        }
        if (queue.isEmpty()) return null

        val index = prefs(context).getInt(KEY_INDEX, 0).coerceIn(0, queue.lastIndex)
        return Snapshot(queue, index, prefs(context).getLong(KEY_POSITION, 0L))
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
