package com.xrotune.app.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.content.ContextCompat
import com.xrotune.app.MainActivity
import com.xrotune.app.R
import com.xrotune.app.util.AppLogger

/**
 * Second foreground service, mirroring Spotify's ForegroundKeeperService: it holds the
 * process at foreground priority for the whole length of a listening session so OEM task
 * killers and the low-memory killer do not freeze playback between tracks.
 *
 * It runs only while [MusicPlaybackCoordinator.currentSong] is set and never plays audio
 * itself.
 */
class PlaybackKeeperService : Service() {

    override fun onCreate() {
        super.onCreate()
        createChannel()
        // mediaPlayback only: Android 15 caps dataSync foreground services at 6h/24h and
        // then throws ForegroundServiceDidNotStopInTimeException. mediaPlayback has no cap.
        val started = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    buildNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, buildNotification())
            }
        }.onFailure { AppLogger.error("Keeper", "keeper startForeground failed", it.message) }
            .isSuccess
        if (!started) {
            stopSelf()
            return
        }
        AppLogger.playback("Keeper", "foreground keeper started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): android.os.IBinder? = null

    override fun onDestroy() {
        AppLogger.playback("Keeper", "foreground keeper stopped")
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.playback_keeper_channel_name),
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }
        )
    }

    private fun buildNotification(): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(R.drawable.ic_stat_music_note)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.playback_keeper_text))
            .setContentIntent(openApp)
            .setOngoing(true)
            .setDefaults(0)
            .setOnlyAlertOnce(true)
            .setPriority(Notification.PRIORITY_MIN)
            .setGroup(GROUP_KEY)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "xrotune_playback_keeper"
        private const val NOTIFICATION_ID = 2001
        private const val GROUP_KEY = "xrotune_playback"

        fun start(context: Context) {
            val intent = Intent(context, PlaybackKeeperService::class.java)
            runCatching { ContextCompat.startForegroundService(context, intent) }
                .onFailure { AppLogger.error("Keeper", "keeper start failed", it.message) }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, PlaybackKeeperService::class.java)) }
        }
    }
}
