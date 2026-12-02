package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var isEnabled: Boolean = true

    fun playApplauseAndCheer() {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationSec = 0.85
                val numSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(numSamples)
                val rng = Random(42)

                // Joyful ascending major chord arpeggio + gentle rhythmic clap bursts
                val notes = listOf(523.25, 659.25, 783.99, 1046.50) // C5 E5 G5 C6
                val clapTimes = listOf(0.08, 0.19, 0.30, 0.42, 0.54, 0.66, 0.76)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    var sample = 0.0

                    // Musical chime notes
                    notes.forEachIndexed { idx, freq ->
                        val start = idx * 0.09
                        if (t >= start) {
                            val localT = t - start
                            val env = exp(-localT * 6.0)
                            sample += sin(2.0 * PI * freq * localT) * env * 0.25
                        }
                    }

                    // Filtered applause clap bursts
                    clapTimes.forEach { clapStart ->
                        if (t >= clapStart && t < clapStart + 0.065) {
                            val localT = t - clapStart
                            val clapEnv = exp(-localT * 55.0)
                            val noise = (rng.nextDouble() * 2.0 - 1.0)
                            sample += noise * clapEnv * 0.22
                        }
                    }

                    val clamped = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[i] = clamped.toShort()
                }
                playPcmBuffer(pcm, sampleRate)
            }
        }
    }

    fun playHardChallengeFanfare() {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationSec = 1.15
                val numSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(numSamples)
                val rng = Random(99)
                val notes = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    var sample = 0.0
                    notes.forEachIndexed { idx, freq ->
                        val start = idx * 0.11
                        if (t >= start) {
                            val localT = t - start
                            val env = exp(-localT * 4.5)
                            sample += (sin(2.0 * PI * freq * localT) + 0.3 * sin(4.0 * PI * freq * localT)) * env * 0.22
                        }
                    }
                    // Celebratory applause shimmer
                    if (t > 0.25) {
                        val clapEnv = exp(-(t - 0.25) * 2.5) * (0.5 + 0.5 * sin(2.0 * PI * 9.0 * t))
                        sample += (rng.nextDouble() * 2.0 - 1.0) * clapEnv * 0.14
                    }
                    val clamped = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[i] = clamped.toShort()
                }
                playPcmBuffer(pcm, sampleRate)
            }
        }
    }

    fun playGentleWrong() {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationSec = 0.42
                val numSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(numSamples)
                val notes = listOf(392.0, 329.63) // Soft G4 -> E4

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    var sample = 0.0
                    notes.forEachIndexed { idx, freq ->
                        val start = idx * 0.14
                        if (t >= start) {
                            val localT = t - start
                            val env = exp(-localT * 9.0)
                            sample += sin(2.0 * PI * freq * localT) * env * 0.3
                        }
                    }
                    val clamped = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[i] = clamped.toShort()
                }
                playPcmBuffer(pcm, sampleRate)
            }
        }
    }

    fun playStarPop() {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationSec = 0.22
                val numSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 880.0 + 440.0 * (t / durationSec)
                    val env = exp(-t * 14.0)
                    val sample = sin(2.0 * PI * freq * t) * env * 0.28
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playPcmBuffer(pcm, sampleRate)
            }
        }
    }

    private fun playPcmBuffer(pcm: ShortArray, sampleRate: Int) {
        val byteSize = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(byteSize, minBuf)
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(pcm, 0, pcm.size)
        audioTrack.play()
        Thread.sleep((pcm.size * 1000L / sampleRate) + 80L)
        audioTrack.stop()
        audioTrack.release()
    }
}
