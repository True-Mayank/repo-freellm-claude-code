package com.luxe.music.player

import android.media.audiofx.Visualizer
import com.luxe.music.data.model.VisualizerData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VisualizerManager @Inject constructor(
    private val scope: CoroutineScope
) {

    private var visualizer: Visualizer? = null
    private var audioSessionId: Int = -1
    private var enabled = false

    private val _visualizerData = MutableStateFlow<VisualizerData?>(null)
    val visualizerData: StateFlow<VisualizerData?> = _visualizerData

    private val fftBuffer = ByteArray(1024)
    private val vizEdges = IntArray(33)
    private var vizEdgesInitialized = false

    fun attachToPlayer(audioSessionId: Int) {
        release()
        this.audioSessionId = audioSessionId
        if (enabled) setupVisualizer()
    }

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
        if (enabled && audioSessionId != -1) {
            setupVisualizer()
        } else {
            release()
        }
    }

    private fun setupVisualizer() {
        try {
            visualizer = Visualizer(audioSessionId)
            visualizer?.captureSize = Visualizer.getCaptureSizeRange()[1].coerceAtMost(1024)
            visualizer?.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        visualizer: Visualizer?,
                        waveform: ByteArray?,
                        samplingRate: Int
                    ) = Unit

                    override fun onFftDataCapture(
                        visualizer: Visualizer?,
                        fft: ByteArray?,
                        samplingRate: Int
                    ) {
                        fft?.let { processFFT(it) }
                    }
                },
                Visualizer.getMaxCaptureRate(),
                false,
                true
            )
            visualizer?.setEnabled(true)
        } catch (e: Exception) {
            // Visualizer not available
        }
    }

    private fun processFFT(fft: ByteArray) {
        val bins = fft.size / 2
        if (!vizEdgesInitialized || vizEdges[32] != bins) {
            for (b in 0..32) {
                vizEdges[b] = Math.max(1, Math.min(bins - 1, Math.pow(bins - 1, b / 32.0).toInt()))
            }
            vizEdges[32] = bins
            vizEdgesInitialized = true
        }

        val magnitudes = FloatArray(bins)
        for (k in 1 until bins) {
            val re = fft[2 * k].toFloat()
            val im = fft[2 * k + 1].toFloat()
            magnitudes[k] = kotlin.math.hypot(re, im)
        }

        val levels = IntArray(32)
        for (b in 0 until 32) {
            var from = vizEdges[b]
            val to = Math.max(from + 1, vizEdges[b + 1])
            var peak = 0f
            for (k in from until to) {
                peak = maxOf(peak, magnitudes[k])
            }
            val level = kotlin.math.sqrt(minOf(1f, peak / 110f))
            levels[b] = (level * 100).coerceIn(0, 100).toInt()
        }

        _visualizerData.value = VisualizerData(levels)
    }

    fun release() {
        visualizer?.setEnabled(false)
        visualizer?.release()
        visualizer = null
        audioSessionId = -1
        _visualizerData.value = null
    }
}