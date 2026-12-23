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

/**
 * Pure PCM Web-Audio-style synthesizer using Android AudioTrack.
 * Zero external sound files; error-free warm wooden tap & marimba chimes only.
 */
class SoundSynthesizer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playFlip(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val samples = synthesizeWoodenTap()
            playPcm(samples)
        }
    }

    fun playMatch(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(
                Triple(523.25, 0.0, 0.34),  // C5
                Triple(659.25, 0.09, 0.40), // E5
                Triple(783.99, 0.18, 0.52)  // G5
            )
            playPcm(synthesizeMarimbaSequence(notes, 0.80, 0.34))
        }
    }

    fun playCelebration(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(
                Triple(523.25, 0.00, 0.36), // C5
                Triple(659.25, 0.10, 0.36), // E5
                Triple(783.99, 0.20, 0.38), // G5
                Triple(1046.50, 0.31, 0.42), // C6
                Triple(987.77, 0.48, 0.32), // B5
                Triple(1046.50, 0.60, 0.72) // C6
            )
            playPcm(synthesizeMarimbaSequence(notes, 1.38, 0.30))
        }
    }

    fun playUnlock(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(
                Triple(440.0, 0.0, 0.22),
                Triple(659.25, 0.08, 0.30)
            )
            playPcm(synthesizeMarimbaSequence(notes, 0.44, 0.25))
        }
    }

    private fun synthesizeWoodenTap(): ShortArray {
        val durationSec = 0.085
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            // Pitch drops quickly like a soft wooden block tap
            val freq = 290.0 * exp(-t * 11.0) + 120.0
            phase += 2.0 * PI * freq / sampleRate
            val env = if (t < 0.004) t / 0.004 else exp(-(t - 0.004) * 38.0)
            val sample = (sin(phase) * 0.75 + sin(phase * 2.0) * 0.25) * env * 0.36
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeMarimbaSequence(
        notes: List<Triple<Double, Double, Double>>,
        totalDurationSec: Double,
        volume: Double
    ): ShortArray {
        val totalSamples = (sampleRate * totalDurationSec).toInt()
        val mix = DoubleArray(totalSamples)

        for ((freq, startSec, durSec) in notes) {
            val startIdx = (startSec * sampleRate).toInt()
            val len = (durSec * sampleRate).toInt()
            for (i in 0 until len) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val attack = if (t < 0.01) t / 0.01 else 1.0
                val decay = exp(-t * (5.2 / durSec.coerceAtLeast(0.2)))
                val harmDecay = exp(-t * (12.0 / durSec.coerceAtLeast(0.2)))
                val fundamental = sin(2.0 * PI * freq * t) * attack * decay
                val overtone = sin(2.0 * PI * freq * 2.0 * t) * 0.22 * attack * harmDecay
                mix[idx] += (fundamental + overtone) * volume
            }
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val clamped = mix[i].coerceIn(-0.95, 0.95)
            out[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        runCatching {
            val bufferBytes = samples.size * 2
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferBytes)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 80L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }
    }
}
