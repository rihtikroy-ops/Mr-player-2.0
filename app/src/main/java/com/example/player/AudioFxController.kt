package com.example.player

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Visualizer
import androidx.core.content.ContextCompat
import com.example.model.EqPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.sqrt

class AudioFxController {

    private var activeSessionId: Int = 0
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudness: LoudnessEnhancer? = null
    private var visualizer: Visualizer? = null
    private var failedVisualizerSessionId: Int = -1

    private val _energyLevel = MutableStateFlow(0f)
    val energyLevel: StateFlow<Float> = _energyLevel.asStateFlow()

    fun attachSession(
        context: Context?,
        sessionId: Int,
        preset: EqPreset,
        bassStrength: Int,
        loudnessMb: Int,
        enableVisualizer: Boolean
    ) {
        if (sessionId <= 0) return
        if (sessionId != activeSessionId) {
            release()
            activeSessionId = sessionId
            equalizer = runCatching {
                Equalizer(0, sessionId).apply { enabled = true }
            }.getOrNull()
            bassBoost = runCatching {
                BassBoost(0, sessionId).apply { enabled = true }
            }.getOrNull()
            loudness = runCatching {
                LoudnessEnhancer(sessionId).apply { enabled = true }
            }.getOrNull()
        }
        applyPreset(preset)
        applyBassBoost(bassStrength)
        applyLoudness(loudnessMb)
        if (enableVisualizer && context != null) {
            tryEnableVisualizer(context, sessionId)
        } else if (!enableVisualizer) {
            releaseVisualizer()
        }
    }

    fun applyPreset(preset: EqPreset) {
        val eq = equalizer ?: return
        runCatching {
            val bands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val min = range[0].toInt()
            val max = range[1].toInt()
            for (i in 0 until bands) {
                val target = preset.bandsDb.getOrElse(i) { 0 }.coerceIn(min, max).toShort()
                eq.setBandLevel(i.toShort(), target)
            }
        }
    }

    fun applyBassBoost(strength: Int) {
        runCatching {
            bassBoost?.setStrength(strength.coerceIn(0, 1000).toShort())
        }
    }

    fun applyLoudness(gainMb: Int) {
        runCatching {
            loudness?.setTargetGain(gainMb.coerceIn(0, 2000))
            loudness?.enabled = gainMb > 0
        }
    }

    fun tryEnableVisualizer(context: Context, sessionId: Int) {
        if (visualizer != null || sessionId <= 0 || failedVisualizerSessionId == sessionId) return
        val hasMicPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        // Never instantiate Visualizer without RECORD_AUDIO permission — avoids AudioFlinger error -3
        if (!hasMicPerm) {
            _energyLevel.value = 0f
            return
        }
        runCatching {
            val v = Visualizer(sessionId)
            val range = Visualizer.getCaptureSizeRange()
            v.captureSize = range[1].coerceAtMost(256).coerceAtLeast(range[0])
            v.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        visualizer: Visualizer?,
                        waveform: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (waveform == null || waveform.isEmpty()) return
                        var sum = 0.0
                        for (b in waveform) {
                            val centered = ((b.toInt() and 0xFF) - 128).toDouble() / 128.0
                            sum += centered * centered
                        }
                        val rms = sqrt(sum / waveform.size).toFloat()
                        _energyLevel.value = (rms * 3.2f).coerceIn(0f, 1f)
                    }

                    override fun onFftDataCapture(
                        visualizer: Visualizer?,
                        fft: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (fft == null || fft.size < 8) return
                        var lowSum = 0f
                        for (i in 2 until 14.coerceAtMost(fft.size)) {
                            lowSum += abs(fft[i].toInt())
                        }
                        val norm = (lowSum / (12f * 100f)).coerceIn(0f, 1f)
                        if (norm > _energyLevel.value) _energyLevel.value = norm
                    }
                },
                Visualizer.getMaxCaptureRate() / 2,
                true,
                true
            )
            v.enabled = true
            visualizer = v
        }.onFailure {
            // Avoid repeated AudioFlinger init failures on devices/emulators without Visualizer HAL
            failedVisualizerSessionId = sessionId
            releaseVisualizer()
        }
    }

    private fun releaseVisualizer() {
        runCatching {
            visualizer?.enabled = false
            visualizer?.release()
        }
        visualizer = null
        _energyLevel.value = 0f
    }

    fun release() {
        releaseVisualizer()
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { loudness?.release() }
        equalizer = null
        bassBoost = null
        loudness = null
        activeSessionId = 0
        failedVisualizerSessionId = -1
    }
}
