package com.luxe.music.data.model

import androidx.media3.common.Player
import kotlinx.serialization.Serializable

@Serializable
sealed interface PlaybackState {
    data object Idle : PlaybackState
    data object Buffering : PlaybackState
    data class Ready(val positionMs: Long, val durationMs: Long) : PlaybackState
    data class Playing(val positionMs: Long, val durationMs: Long) : PlaybackState
    data class Paused(val positionMs: Long, val durationMs: Long) : PlaybackState
    data object Ended : PlaybackState
    data class Error(val message: String) : PlaybackState

    companion object {
        val IDLE = Idle
        val BUFFERING = Buffering
    }

    fun toJson(): String {
        return kotlinx.serialization.json.Json { ignoreUnknownKeys = true }.encodeToString(this)
    }

    fun isPlaying(): Boolean = this is Playing

    fun isBuffering(): Boolean = this is Buffering

    fun isError(): Boolean = this is Error

    fun getPositionMs(): Long = when (this) {
        is Ready -> positionMs
        is Playing -> positionMs
        is Paused -> positionMs
        else -> 0L
    }

    fun getDurationMs(): Long = when (this) {
        is Ready -> durationMs
        is Playing -> durationMs
        is Paused -> durationMs
        else -> 0L
    }

    fun toPlayerState(): Int = when (this) {
        is Idle -> Player.STATE_IDLE
        is Buffering -> Player.STATE_BUFFERING
        is Ready, is Playing -> Player.STATE_READY
        is Ended -> Player.STATE_ENDED
        is Error -> Player.STATE_ENDED
        else -> Player.STATE_IDLE
    }
}
