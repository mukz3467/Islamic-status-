package com.example.video

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.AmbientSound
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates royalty-free natural ambient audio PCM offline with configurable
 * fade-in, fade-out, mute, and volume envelopes.
 */
object AmbientAudioGenerator {

    const val SAMPLE_RATE = 44_100
    const val CHANNELS = 1

    fun generatePcm(
        sound: AmbientSound,
        durationSec: Float,
        volume: Float = 0.55f,
        fadeInMs: Long = 800L,
        fadeOutMs: Long = 1200L,
        muted: Boolean = false
    ): ShortArray {
        val totalSamples = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(SAMPLE_RATE)
        val out = ShortArray(totalSamples)
        if (muted || sound == AmbientSound.NONE || sound == AmbientSound.CUSTOM || volume <= 0.001f) {
            return out
        }

        val gain = volume.coerceIn(0f, 1f)
        val rng = Random(42_108L + sound.ordinal * 997L)

        var lp1 = 0.0
        var lp2 = 0.0
        var lp3 = 0.0
        var pinkB0 = 0.0
        var pinkB1 = 0.0
        var pinkB2 = 0.0

        val fadeInSamples = ((fadeInMs / 1000.0) * SAMPLE_RATE).toInt().coerceIn(0, totalSamples / 2)
        val fadeOutSamples = ((fadeOutMs / 1000.0) * SAMPLE_RATE).toInt().coerceIn(0, totalSamples / 2)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            val sample = when (sound) {
                AmbientSound.RAIN -> {
                    pinkB0 = 0.997 * pinkB0 + white * 0.055
                    pinkB1 = 0.985 * pinkB1 + white * 0.075
                    pinkB2 = 0.950 * pinkB2 + white * 0.095
                    val rainBed = (pinkB0 + pinkB1 + pinkB2 + white * 0.03) * 0.35
                    lp1 += 0.16 * (rainBed - lp1)
                    lp1 * (0.85 + 0.15 * sin(t * 0.35))
                }
                AmbientSound.OCEAN -> {
                    val waveEnv = 0.28 + 0.72 * ((0.5 + 0.5 * sin(t * 0.72 - PI * 0.5)).let { it * it })
                    lp1 += 0.06 * (white - lp1)
                    lp2 += 0.035 * (lp1 - lp2)
                    lp2 * waveEnv * 1.45
                }
                AmbientSound.WIND -> {
                    val gust = 0.45 + 0.55 * (0.5 + 0.5 * sin(t * 0.42))
                    lp1 += 0.025 * (white - lp1)
                    lp2 += 0.018 * (lp1 - lp2)
                    lp3 += 0.09 * (lp2 - lp3)
                    lp3 * gust * 1.8 + sin(t * 2.0 * PI * 98.0) * 0.015 * gust
                }
                AmbientSound.BIRDS -> {
                    lp1 += 0.03 * (white - lp1)
                    var birdVal = lp1 * 0.22
                    val cyclePos = t % 2.4
                    if (cyclePos in 0.25..0.55) {
                        val local = (cyclePos - 0.25) / 0.30
                        val env = sin(local * PI)
                        val freq = 2250.0 + 420.0 * sin(local * PI * 2.5)
                        birdVal += sin(2.0 * PI * freq * t) * 0.045 * env
                    } else if (cyclePos in 1.15..1.38) {
                        val local = (cyclePos - 1.15) / 0.23
                        val env = sin(local * PI)
                        val freq = 2680.0 - 380.0 * local
                        birdVal += sin(2.0 * PI * freq * t) * 0.038 * env
                    }
                    birdVal
                }
                else -> 0.0
            }

            val fadeIn = if (fadeInSamples > 0 && i < fadeInSamples) i.toDouble() / fadeInSamples else 1.0
            val fadeOut = if (fadeOutSamples > 0 && i > totalSamples - fadeOutSamples) {
                (totalSamples - i).toDouble() / fadeOutSamples
            } else 1.0

            val scaled = (sample * gain * minOf(fadeIn, fadeOut) * 32767.0).coerceIn(-30000.0, 30000.0)
            out[i] = scaled.toInt().toShort()
        }
        return out
    }

    fun createLoopingPreviewTrack(sound: AmbientSound, volume: Float): AudioTrack? {
        if (sound == AmbientSound.NONE || sound == AmbientSound.CUSTOM || volume <= 0.001f) return null
        return runCatching {
            val pcm = generatePcm(sound, durationSec = 5.0f, volume = volume, fadeInMs = 300L, fadeOutMs = 300L)
            val byteLen = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteLen)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.setLoopPoints(0, pcm.size, -1)
            track.play()
            track
        }.getOrNull()
    }
}
