package com.example.audio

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

/**
 * Gentle synthesized music-box rendition of "Happy Birthday" using AudioTrack.
 * Plays soft bell-like harmonic tones with warm decay and loops smoothly without external audio files.
 */
class MusicBoxPlayer {

    private data class Note(val freqHz: Double, val beats: Double)

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    @Volatile
    private var activeTrack: AudioTrack? = null

    // Soft F-major music-box arrangement of Happy Birthday (celesta-like octave)
    private val melody: List<Note> = listOf(
        // Happy birthday to you
        Note(523.25, 0.75), Note(523.25, 0.25), Note(587.33, 1.0), Note(523.25, 1.0), Note(698.46, 1.0), Note(659.25, 2.0),
        // Happy birthday to you
        Note(523.25, 0.75), Note(523.25, 0.25), Note(587.33, 1.0), Note(523.25, 1.0), Note(783.99, 1.0), Note(698.46, 2.0),
        // Happy birthday dear ...
        Note(523.25, 0.75), Note(523.25, 0.25), Note(1046.50, 1.0), Note(880.00, 1.0), Note(698.46, 1.0), Note(659.25, 1.0), Note(587.33, 1.75),
        // Happy birthday to you
        Note(932.33, 0.75), Note(932.33, 0.25), Note(880.00, 1.0), Note(698.46, 1.0), Note(783.99, 1.0), Note(698.46, 2.5),
        // Gentle pause before repeating
        Note(0.0, 2.0),
    )

    private val bassHarmony: List<Double> = listOf(
        261.63, 261.63, 261.63, 261.63, 261.63, 329.63,
        261.63, 261.63, 261.63, 261.63, 349.23, 261.63,
        261.63, 261.63, 349.23, 349.23, 293.66, 261.63, 233.08,
        233.08, 233.08, 261.63, 293.66, 329.63, 349.23,
        0.0,
    )

    fun start() {
        if (playJob?.isActive == true) return
        playJob = scope.launch {
            val beatMs = 460.0
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(sampleRate / 2)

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
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            activeTrack = track
            runCatching { track.play() }

            try {
                while (isActive) {
                    melody.forEachIndexed { index, note ->
                        if (!isActive) return@forEachIndexed
                        val durationSec = (note.beats * beatMs) / 1000.0
                        val numSamples = (durationSec * sampleRate).toInt().coerceAtLeast(1)
                        val buffer = ShortArray(numSamples)
                        val bassFreq = bassHarmony.getOrElse(index) { 0.0 }

                        if (note.freqHz > 0.0) {
                            for (i in 0 until numSamples) {
                                val t = i.toDouble() / sampleRate
                                // Soft bell attack & exponential decay
                                val attack = (t / 0.018).coerceAtMost(1.0)
                                val decay = exp(-2.7 * t)
                                val main = sin(2.0 * PI * note.freqHz * t)
                                val shimmer = 0.24 * sin(2.0 * PI * note.freqHz * 2.0 * t) * exp(-4.8 * t)
                                val sparkle = 0.08 * sin(2.0 * PI * note.freqHz * 3.0 * t) * exp(-7.2 * t)
                                val bass = if (bassFreq > 0.0) {
                                    0.18 * sin(2.0 * PI * bassFreq * t) * exp(-1.6 * t)
                                } else 0.0
                                val sample = ((main + shimmer + sparkle + bass) * attack * decay * 0.26)
                                    .coerceIn(-0.95, 0.95)
                                buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                            }
                        }
                        runCatching { track.write(buffer, 0, buffer.size) }
                        delay(8)
                    }
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
                if (activeTrack === track) activeTrack = null
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        val track = activeTrack
        activeTrack = null
        if (track != null) {
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
    }
}
