package com.xrotune.app.player

import android.content.Context
import com.xrotune.app.util.AppLogger
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records why the last playback session ended. On OEM ROMs "music just stopped" is
 * otherwise untraceable, because the process is killed without a crash log.
 */
object PlaybackDiagnostics {

    private const val PREFS = "xrotune_playback_diag"
    private const val KEY_REASON = "last_reason"
    private const val KEY_AT = "last_at"

    fun record(context: Context, reason: String) {
        AppLogger.playback("Session", reason)
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_REASON, reason)
            .putLong(KEY_AT, System.currentTimeMillis())
            .apply()
    }

    fun last(context: Context): String? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val reason = prefs.getString(KEY_REASON, null)?.takeIf { it.isNotBlank() } ?: return null
        val at = prefs.getLong(KEY_AT, 0L)
        if (at == 0L) return reason
        val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(at))
        return "$reason · $stamp"
    }
}
