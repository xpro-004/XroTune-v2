package com.xrotune.app.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.xrotune.app.MainActivity
import com.xrotune.app.R
import com.xrotune.app.util.AppLogger

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null

    override fun onCreate() {
        super.onCreate()

        // A startForegroundService() call must reach startForeground() within ~5s or the
        // process is killed. Media3 only posts its media notification once a media item
        // exists, and stream URLs are resolved after the service starts, so promote the
        // service here with a placeholder that Media3 later replaces (same id).
        //
        // This has to run before opening the database / DataStore: on a cold start those
        // can take seconds, and blowing the 5s deadline throws
        // ForegroundServiceDidNotStartInTimeException and kills the process.
        val foregroundStarted = runCatching { startForegroundNow() }
            .onFailure { AppLogger.error("PlaybackService", "startForeground failed", it.message) }
            .isSuccess
        if (!foregroundStarted) {
            // Background FGS start blocked (Android 12+): better to stop than to crash.
            stopSelf()
            return
        }

        val sessionReady = runCatching { buildSession() }
            .onFailure { AppLogger.error("PlaybackService", "session init failed", it.stackTraceToString()) }
            .isSuccess
        if (!sessionReady) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun buildSession() {
        MusicPlaybackCoordinator.init(applicationContext)

        val renderersFactory = DefaultRenderersFactory(this)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                MIN_BUFFER_MS,
                MAX_BUFFER_MS,
                BUFFER_FOR_PLAYBACK_MS,
                BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS
            )
            .setBackBuffer(BACK_BUFFER_MS, true)
            .setPrioritizeTimeOverSizeThresholds(false)
            .build()

        // XroTune is audio-only: never instantiate video or subtitle decoders.
        val trackSelector = DefaultTrackSelector(this).apply {
            setParameters(
                buildUponParameters()
                    .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            )
        }

        val player = ExoPlayer.Builder(this, renderersFactory)
            .setTrackSelector(trackSelector)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setLoadControl(loadControl)
            .setPriority(C.PRIORITY_PLAYBACK)
            .build()
        exoPlayer = player

        val forwardingPlayer = object : ForwardingPlayer(player) {
            override fun getAvailableCommands(): Player.Commands {
                return super.getAvailableCommands().buildUpon()
                    .add(COMMAND_SEEK_TO_NEXT)
                    .add(COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                    .add(COMMAND_SEEK_TO_PREVIOUS)
                    .add(COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                    .build()
            }

            override fun isCommandAvailable(command: Int): Boolean {
                return when (command) {
                    COMMAND_SEEK_TO_NEXT, COMMAND_SEEK_TO_NEXT_MEDIA_ITEM ->
                        MusicPlaybackCoordinator.canSkipNext()
                    COMMAND_SEEK_TO_PREVIOUS, COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM ->
                        MusicPlaybackCoordinator.canSkipPrevious()
                    else -> super.isCommandAvailable(command)
                }
            }

            override fun hasNextMediaItem(): Boolean = MusicPlaybackCoordinator.canSkipNext()

            override fun hasPreviousMediaItem(): Boolean = MusicPlaybackCoordinator.canSkipPrevious()

            override fun play() {
                if (mediaItemCount == 0 && MusicPlaybackCoordinator.queue.isNotEmpty()) {
                    MusicPlaybackCoordinator.resumeQueue()
                    return
                }
                super.play()
            }

            override fun seekToNext() {
                MusicPlaybackCoordinator.playNext()
            }

            override fun seekToNextMediaItem() {
                MusicPlaybackCoordinator.playNext()
            }

            override fun seekToPrevious() {
                MusicPlaybackCoordinator.playPrevious()
            }

            override fun seekToPreviousMediaItem() {
                MusicPlaybackCoordinator.playPrevious()
            }
        }

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_NOW_PLAYING, true)
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaSession = MediaSession.Builder(this, forwardingPlayer)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.playback_channel_name)
            .build()
            .apply {
                setSmallIcon(R.drawable.ic_stat_music_note)
            }
        setMediaNotificationProvider(notificationProvider)

        MusicPlaybackCoordinator.attachService(this, player)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return START_STICKY
    }

    /**
     * Swiping the task away must not kill playback: that is the single biggest
     * difference between this and Spotify on OEM ROMs.
     */
    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player ?: return
        PlaybackDiagnostics.record(this, "task removed (queue=${player.mediaItemCount})")
        if (player.mediaItemCount == 0) stopSelf()
    }

    fun dismissAndStop() {
        PlaybackDiagnostics.record(this, "stopped by user")
        PlaybackKeeperService.stop(this)
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        PlaybackDiagnostics.record(this, "service destroyed")
        MusicPlaybackCoordinator.detachService(this)
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        exoPlayer = null
        super.onDestroy()
    }

    private fun startForegroundNow() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.playback_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setShowBadge(false)
                    description = null
                }
            )
        }
        val placeholder: Notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
            .setSmallIcon(R.drawable.ic_stat_music_note)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.playback_preparing))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                MEDIA_NOTIFICATION_ID,
                placeholder,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(MEDIA_NOTIFICATION_ID, placeholder)
        }
    }

    companion object {
        const val CHANNEL_ID = "xrotune_media_playback"

        /** Must match DefaultMediaNotificationProvider so the placeholder is replaced. */
        private const val MEDIA_NOTIFICATION_ID = 1001

        // Audio-only streams need far less buffer than the ExoPlayer default (50s),
        // and a small buffer keeps low-RAM devices from thrashing.
        private const val MIN_BUFFER_MS = 15_000
        private const val MAX_BUFFER_MS = 30_000
        private const val BUFFER_FOR_PLAYBACK_MS = 1_500
        private const val BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 3_000
        private const val BACK_BUFFER_MS = 5_000
    }
}
