package com.luxe.music.player

import android.media.audiofx.Equalizer
import androidx.media3.exoplayer.ExoPlayer
import com.luxe.music.util.Logger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EqualizerManager @Inject constructor() {

    private var equalizer: Equalizer? = null
    private var audioSessionId: Int = -1

    fun attachToPlayer(audioSessionId: Int) {
        release()
        this.audioSessionId = audioSessionId
        setupEqualizer()
    }

    private fun setupEqualizer() {
        try {
            equalizer = Equalizer(0, audioSessionId)
            equalizer?.setEnabled(true)
        } catch (e: Exception) {
            Logger.w("Equalizer not available", e)
        }
    }

    fun setBands(bands: FloatArray) {
        equalizer?.let { eq ->
            bands.forEachIndexed { index, gain ->
                eq.setBandLevel((index + 1).toShort(), (gain * 100).toShort())
            }
        }
    }

    fun setPreset(preset: Int) {
        equalizer?.let { eq ->
            try {
                eq.setCurrentPreset(preset.toShort())
            } catch (e: Exception) {
                Logger.w("Failed to set equalizer preset", e)
            }
        }
    }

    fun getBandLevel(band: Int): Short {
        return equalizer?.getBandLevel(band.toShort()) ?: 0
    }

    fun getNumberOfBands(): Int {
        return equalizer?.numberOfBands ?: 0
    }

    fun getBandFreqRange(band: Int): IntArray {
        return equalizer?.getBandFreqRange(band.toShort()) ?: intArrayOf(0, 0)
    }

    fun getPresetNames(): Array<String> {
        return equalizer?.getPresetNames() ?: arrayOf()
    }

    fun release() {
        equalizer?.setEnabled(false)
        equalizer?.release()
        equalizer = null
        audioSessionId = -1
    }
}