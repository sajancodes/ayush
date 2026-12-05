package com.ayush.birthdaysurprise.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class MusicBoxAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var melodyJob: Job? = null
    @Volatile
    private var enabled: Boolean = true

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        if (!isEnabled) {
            stopAmbientMelody()
        }
    }

    fun startAmbientMelody() {
        if (!enabled || melodyJob?.isActive == true) return
        val notesHz = doubleArrayOf(
            523.25, 587.33, 659.25, 783.99,
            659.25, 587.33, 523.25, 440.00,
            493.88, 587.33, 659.25, 783.99,
            880.00, 783.99, 659.25, 523.25
        )
        melodyJob = scope.launch {
            var index = 0
            while (isActive && enabled) {
                playTone(notesHz[index % notesHz.size], durationMs = 460, volume = 0.08f)
                index++
                delay(620)
            }
        }
    }

    fun stopAmbientMelody() {
        melodyJob?.cancel()
        melodyJob = null
    }

    fun playKeyTap(digit: Int) {
        if (!enabled) return
        val scale = doubleArrayOf(523.25, 554.37, 587.33, 659.25, 698.46, 783.99, 880.0, 987.77, 1046.5, 659.25)
        scope.launch {
            playTone(scale[digit.coerceIn(0, 9)], durationMs = 110, volume = 0.16f)
        }
    }

    fun playErrorShake() {
        if (!enabled) return
        scope.launch {
            playTone(220.0, durationMs = 110, volume = 0.18f)
            delay(90)
            playTone(196.0, durationMs = 140, volume = 0.16f)
        }
    }

    fun playUnlockChime() {
        if (!enabled) return
        scope.launch {
            listOf(523.25, 659.25, 783.99, 1046.5).forEach { freq ->
                playTone(freq, durationMs = 240, volume = 0.18f)
                delay(95)
            }
        }
    }

    fun playBalloonPop() {
        if (!enabled) return
        scope.launch {
            playTone(680.0, durationMs = 70, volume = 0.22f)
            delay(40)
            playTone(987.77, durationMs = 150, volume = 0.15f)
        }
    }

    fun playWishShimmer() {
        if (!enabled) return
        scope.launch {
            listOf(587.33, 739.99, 880.0, 1174.66).forEach { freq ->
                playTone(freq, durationMs = 320, volume = 0.16f)
                delay(120)
            }
        }
    }

    fun playGiftCelebration() {
        if (!enabled) return
        scope.launch {
            listOf(523.25, 659.25, 783.99, 1046.5, 1318.51).forEach { freq ->
                playTone(freq, durationMs = 260, volume = 0.20f)
                delay(85)
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val envelope = (1.0 - exp(-t * 45.0)) * exp(-t * 6.5)
            val fundamental = sin(2.0 * PI * freqHz * t)
            val harmonic = 0.25 * sin(2.0 * PI * freqHz * 2.0 * t)
            val sample = ((fundamental + harmonic) * envelope * volume * Short.MAX_VALUE).toInt()
            buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(buffer.size * 2)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        runCatching {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.stop()
        }
        runCatching { track.release() }
    }

    fun release() {
        stopAmbientMelody()
    }
}
