package com.luxe.music.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.upstream.DataSource
import androidx.media3.exoplayer.upstream.DefaultDataSource
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExoPlayerWrapper @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) {

    private val exoPlayer = ExoPlayer.Builder(context)
        .setHandleAudioBecomingNoisy(true)
        .build()

    init {
        exoPlayer.addListener(playerListener)
    }

    val exoPlayerInstance: ExoPlayer = exoPlayer

    private val _playerState = MutableStateFlow(PlaybackState.IDLE)
    val playerState: StateFlow<PlaybackState> = _playerState

    private val _currentMediaItemIndex = MutableStateFlow(-1)
    val currentMediaItemIndex: StateFlow<Int> = _currentMediaItemIndex

    private val _currentMediaMetadata = MutableStateFlow<MediaMetadata?>(null)
    val currentMediaMetadata: StateFlow<MediaMetadata?> = _currentMediaMetadata

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            _playerState.value = when (state) {
                Player.STATE_IDLE -> PlaybackState.IDLE
                Player.STATE_BUFFERING -> PlaybackState.BUFFERING
                Player.STATE_READY -> PlaybackState.Ready(
                    exoPlayer.currentPosition,
                    exoPlayer.duration.coerceAtLeast(0L)
                )
                Player.STATE_ENDED -> PlaybackState.Ended
                else -> PlaybackState.IDLE
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                _playerState.value = PlaybackState.Playing(
                    exoPlayer.currentPosition,
                    exoPlayer.duration.coerceAtLeast(0L)
                )
            } else if (_playerState.value != PlaybackState.BUFFERING) {
                _playerState.value = PlaybackState.Paused(
                    exoPlayer.currentPosition,
                    exoPlayer.duration.coerceAtLeast(0L)
                )
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            _currentMediaItemIndex.value = exoPlayer.currentMediaItemIndex
            _currentMediaMetadata.value = exoPlayer.currentMediaItem?.mediaMetadata
        }

        override fun onPositionDiscontinuity(reason: Int) {
            // Handle seek
        }

        override fun onPlayerError(error: PlaybackException) {
            _playerState.value = PlaybackState.Error(error.message ?: "Playback error")
        }
    }

    fun playMediaItem(uri: String, metadata: MediaMetadata?) {
        var mediaItem = MediaItem.fromUri(uri)
        metadata?.let {
            mediaItem = mediaItem.buildUpon().setMediaMetadata(it).build()
        }
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun playQueue(queue: List<MediaItem>, startIndex: Int) {
        exoPlayer.setMediaItems(queue, startIndex)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun togglePlayPause() {
        exoPlayer.playWhenReady = !exoPlayer.playWhenReady
    }

    fun seekTo(position: Long) {
        exoPlayer.seekTo(position)
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer.playbackParameters = PlaybackParameters(speed)
    }

    fun setRepeatMode(mode: Int) {
        exoPlayer.repeatMode = mode
    }

    fun setShuffleMode(mode: Int) {
        exoPlayer.shuffleMode = mode
    }

    fun playNext() {
        exoPlayer.seekToNext()
    }

    fun playPrevious() {
        exoPlayer.seekToPrevious()
    }

    fun stop() {
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
    }

    fun setVolume(volume: Float) {
        exoPlayer.volume = volume
    }

    fun updateQueue(queue: List<MediaItem>, currentIndex: Int) {
        exoPlayer.setMediaItems(queue, currentIndex)
        exoPlayer.prepare()
    }

    fun addMediaItem(item: MediaItem, index: Int) {
        exoPlayer.addMediaItem(index, item)
    }

    fun removeMediaItem(index: Int) {
        exoPlayer.removeMediaItem(index)
    }

    fun moveMediaItem(fromIndex: Int, toIndex: Int) {
        exoPlayer.moveMediaItem(fromIndex, toIndex)
    }

    fun release() {
        exoPlayer.release()
    }
}