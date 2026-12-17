package com.example.data.local

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEffectsPlayer(private val context: Context) {
    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private fun canPlaySound(soundEnabled: Boolean): Boolean {
        if (!soundEnabled) return false
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        return ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    fun playPaperUnfold(soundEnabled: Boolean) {
        if (!canPlaySound(soundEnabled)) return
        CoroutineScope(Dispatchers.Default).launch {
            playFilteredNoise(durationMs = 220, peakAmplitude = 0.14f)
        }
    }

    fun playSoftWhoosh(soundEnabled: Boolean) {
        if (!canPlaySound(soundEnabled)) return
        CoroutineScope(Dispatchers.Default).launch {
            playSoftTone(startFreq = 320.0, endFreq = 540.0, durationMs = 180, peakAmplitude = 0.12f)
        }
    }

    private fun playFilteredNoise(durationMs: Int, peakAmplitude: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val samples = ShortArray(count)
        var last = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val envelope = sin(Math.PI * t).toFloat() * exp(-1.8f * t)
            val white = Random.nextFloat() * 2f - 1f
            last = last * 0.72f + white * 0.28f
            val valShort = (last * envelope * peakAmplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            samples[i] = valShort.toShort()
        }
        writeAudioSamples(sampleRate, samples)
    }

    private fun playSoftTone(startFreq: Double, endFreq: Double, durationMs: Int, peakAmplitude: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * Math.PI * freq / sampleRate
            val envelope = sin(Math.PI * t)
            val sample = (sin(phase) * envelope * peakAmplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            samples[i] = sample.toShort()
        }
        writeAudioSamples(sampleRate, samples)
    }

    private fun writeAudioSamples(sampleRate: Int, samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = maxOf(minBuf, samples.size * 2)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(260)
        } catch (_: Exception) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }
}
