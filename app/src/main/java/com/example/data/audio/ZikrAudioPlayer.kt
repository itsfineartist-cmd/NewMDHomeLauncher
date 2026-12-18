package com.example.data.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

interface AudioPlaybackController {
    val spectrumBands: StateFlow<FloatArray>
    fun play(baseFrequencyHz: Float)
    fun pause()
    fun release()
}

class NoOpAudioPlaybackController : AudioPlaybackController {
    private val _bands = MutableStateFlow(FloatArray(16))
    override val spectrumBands: StateFlow<FloatArray> = _bands.asStateFlow()
    override fun play(baseFrequencyHz: Float) = Unit
    override fun pause() {
        _bands.value = FloatArray(16)
    }
    override fun release() = Unit
}

class AndroidZikrAudioPlayer : AudioPlaybackController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var currentFrequency = 174f

    private val _spectrumBands = MutableStateFlow(FloatArray(16))
    override val spectrumBands: StateFlow<FloatArray> = _spectrumBands.asStateFlow()

    override fun play(baseFrequencyHz: Float) {
        if (playbackJob?.isActive == true && currentFrequency == baseFrequencyHz) return
        pause()
        currentFrequency = baseFrequencyHz
        playbackJob = scope.launch {
            val sampleRate = 22050
            val bufferSamples = 512 // ~23ms per frame -> raw ~43Hz spectrum updates
            val minBufferBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(bufferSamples * 4)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBufferBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val pcm = ShortArray(bufferSamples)
            var sampleIndex = 0L
            val f1 = baseFrequencyHz.toDouble()
            val f2 = f1 * 1.5
            val f3 = f1 * 2.0
            val f4 = f1 * 3.0

            // 16 center frequencies covering low-end to upper harmonics for raw Goertzel energy
            val bandFreqs = doubleArrayOf(
                85.0, 120.0, 165.0, 210.0, 260.0, 320.0, 390.0, 460.0,
                540.0, 640.0, 760.0, 900.0, 1080.0, 1300.0, 1600.0, 2000.0,
            )

            runCatching {
                track.play()
                while (isActive) {
                    for (i in 0 until bufferSamples) {
                        val t = (sampleIndex + i).toDouble() / sampleRate
                        val fadeIn = (t / 0.35).coerceIn(0.0, 1.0)
                        val breath = 0.60 + 0.40 * sin(2.0 * PI * 0.35 * t)
                        val pulse = 0.22 * sin(2.0 * PI * 1.25 * t).coerceAtLeast(0.0)
                        val wave = (
                            0.50 * sin(2.0 * PI * f1 * t) +
                                0.28 * sin(2.0 * PI * f2 * t) +
                                (0.14 + pulse) * sin(2.0 * PI * f3 * t) +
                                0.10 * sin(2.0 * PI * f4 * t)
                            )
                        val sample = (wave * breath * fadeIn * 2800.0)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                        pcm[i] = sample
                    }
                    sampleIndex += bufferSamples
                    _spectrumBands.value = computeGoertzelBands(pcm, sampleRate, bandFreqs)
                    track.write(pcm, 0, bufferSamples)
                }
            }

            _spectrumBands.value = FloatArray(16)
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
    }

    override fun pause() {
        playbackJob?.cancel()
        playbackJob = null
        _spectrumBands.value = FloatArray(16)
    }

    override fun release() {
        pause()
    }

    private fun computeGoertzelBands(
        pcm: ShortArray,
        sampleRate: Int,
        bandFreqs: DoubleArray,
    ): FloatArray {
        val n = pcm.size
        val bands = FloatArray(bandFreqs.size)
        for (b in bandFreqs.indices) {
            val k = (0.5 + (n * bandFreqs[b]) / sampleRate).toInt().coerceAtLeast(1)
            val omega = (2.0 * PI * k) / n
            val coeff = 2.0 * cos(omega)
            var q0: Double
            var q1 = 0.0
            var q2 = 0.0
            for (i in 0 until n) {
                val norm = pcm[i] / 32768.0
                q0 = coeff * q1 - q2 + norm
                q2 = q1
                q1 = q0
            }
            val mag = sqrt((q1 * q1 + q2 * q2 - q1 * q2 * coeff).coerceAtLeast(0.0)) / (n * 0.045)
            bands[b] = mag.toFloat().coerceIn(0.02f, 1.0f)
        }
        return bands
    }
}
