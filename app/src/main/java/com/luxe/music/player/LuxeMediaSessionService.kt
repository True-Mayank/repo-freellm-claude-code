package com.luxe.music.player

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionCommandGroup
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.ListenableFuture
import com.luxe.music.data.model.PlaybackState
import com.luxe.music.util.Logger
import javax.inject.Inject
import javax.inject.Singleton

@UnstableApi
@Singleton
class LuxeMediaSessionService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private var playbackStateListener: PlaybackStateListener? = null
    private var mediaController: MediaController? = null

    @Inject
    constructor() {}

    override fun onCreate() {
        super.onCreate()
        initializePlayer()
        initializeMediaSession()
    }

    private fun initializePlayer() {
        exoPlayer = ExoPlayer.Builder(this)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .also { player ->
                player.addListener(playerListener)
            }
    }

    private fun initializeMediaSession() {
        val session = MediaSession.Builder(this, exoPlayer!!)
            .setSessionCommandGroup(SessionCommandGroup.DEFAULT)
            .setId("luxe_music_session")
            .setCallback(MediaSession.Callback()
                .setOnAddMediaItems { controller, mediaItems ->
                    mediaItems.forEach { exoPlayer?.addMediaItem(it) }
                    SessionResult(SessionResult.RESULT_SUCCESS)
                }
                .setOnSetPlaybackSpeed { controller, speed ->
                    exoPlayer?.playbackParameters = PlaybackParameters(speed)
                    SessionResult(SessionResult.RESULT_SUCCESS)
                }
                .setOnSeekTo { controller, position ->
                    exoPlayer?.seekTo(position)
                    SessionResult(SessionResult.RESULT_SUCCESS)
                }
                .setOnSetRepeatMode { controller, repeatMode ->
                    exoPlayer?.repeatMode = repeatMode
                    SessionResult(SessionResult.RESULT_SUCCESS)
                }
                .setOnSetShuffleMode { controller, shuffleMode ->
                    exoPlayer?.shuffleMode = shuffleMode
                    SessionResult(SessionResult.RESULT_SUCCESS)
                }
            )
            .build()

        mediaSession = session
        mediaController = MediaController.Builder(this, session.sessionToken).build()
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            playbackStateListener?.onPlaybackStateChanged(state)
            updateNotification()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            playbackStateListener?.onIsPlayingChanged(isPlaying)
            updateNotification()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            playbackStateListener?.onMediaItemTransition(mediaItem, reason)
        }

        override fun onPositionDiscontinuity(reason: Int) {
            playbackStateListener?.onPositionDiscontinuity(reason)
        }

        override fun onPlayerError(error: com.google.android.exoplayer2.PlaybackException) {
            Logger.e("ExoPlayer error", error)
            playbackStateListener?.onError(error)
        }
    }

    fun setPlaybackStateListener(listener: PlaybackStateListener) {
        playbackStateListener = listener
    }

    fun getExoPlayer(): ExoPlayer? = exoPlayer

    fun getMediaController(): MediaController? = mediaController

    fun playMediaItem(uri: String, metadata: MediaMetadata? = null) {
        val mediaItem = MediaItem.fromUri(uri)
        metadata?.let { mediaItem = mediaItem.buildUpon().setMediaMetadata(it).build() }
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        exoPlayer?.playWhenReady = true
    }

    fun playQueue(queue: List<MediaItem>, startIndex: Int) {
        exoPlayer?.setMediaItems(queue, startIndex)
        exoPlayer?.prepare()
        exoPlayer?.playWhenReady = true
    }

    fun togglePlayPause() {
        exoPlayer?.playWhenReady = exoPlayer?.playWhenReady == true
    }

    fun seekTo(position: Long) {
        exoPlayer?.seekTo(position)
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer?.playbackParameters = PlaybackParameters(speed)
    }

    fun setRepeatMode(mode: Int) {
        exoPlayer?.repeatMode = mode
    }

    fun setShuffleMode(mode: Int) {
        exoPlayer?.shuffleMode = mode
    }

    fun playNext() {
        exoPlayer?.seekToNext()
    }

    fun playPrevious() {
        exoPlayer?.seekToPrevious()
    }

    fun stop() {
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
    }

    private fun updateNotification() {
        // Handled by PlaybackNotificationManager
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession {
        return mediaSession!!
    }

    override fun onDestroy() {
        exoPlayer?.removeListener(playerListener)
        exoPlayer?.release()
        exoPlayer = null
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }

    interface PlaybackStateListener {
        fun onPlaybackStateChanged(state: Int)
        fun onIsPlayingChanged(isPlaying: Boolean)
        fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int)
        fun onPositionDiscontinuity(reason: Int)
        fun onError(error: com.google.android.exoplayer2.PlaybackException)
    }
}