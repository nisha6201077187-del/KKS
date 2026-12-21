package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.HornType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class HornAndEngineAudio {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var hornJob: Job? = null
    private var engineJob: Job? = null
    private var hissJob: Job? = null
    @Volatile
    private var targetRpm: Float = 0.1f
    @Volatile
    private var engineRunning: Boolean = false
    private val sampleRate = 22050

    fun playHorn(hornType: HornType) {
        if (hornJob?.isActive == true) return
        hornJob = scope.launch {
            val pcm = synthesizeHorn(hornType)
            writeOneShot(pcm, volume = 0.72f)
        }
    }

    fun playDoorChime() {
        scope.launch {
            val pcm = synthesizeChime(doubleArrayOf(587.33, 783.99), 0.14)
            writeOneShot(pcm, volume = 0.45f)
        }
    }

    fun playBoardingCoin() {
        scope.launch {
            val pcm = synthesizeChime(doubleArrayOf(880.0, 1174.66, 1567.98), 0.09)
            writeOneShot(pcm, volume = 0.40f)
        }
    }

    fun playBump() {
        scope.launch {
            val count = (sampleRate * 0.18).toInt()
            val buf = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = (1.0 - i.toDouble() / count).let { it * it }
                val freq = 110.0 - 70.0 * (i.toDouble() / count)
                val v = (sin(2.0 * PI * freq * t) * 0.8 + sin(2.0 * PI * 42.0 * t) * 0.4) * env
                buf[i] = (v.coerceIn(-1.0, 1.0) * 26000).toInt().toShort()
            }
            writeOneShot(buf, volume = 0.65f)
        }
    }

    fun playAirBrakeHiss() {
        if (hissJob?.isActive == true) return
        hissJob = scope.launch {
            val duration = 0.42
            val count = (sampleRate * duration).toInt()
            val buf = ShortArray(count)
            var seed = 0x5A3C1E79
            var prev = 0.0
            for (i in 0 until count) {
                seed = seed * 1664525 + 1013904223
                val white = ((seed ushr 8) and 0xFFFF) / 32768.0 - 1.0
                // Gentle high-pass character for authentic bus pneumatic release
                val hp = white - prev * 0.72
                prev = white
                val env = envelope(i, count, attackMs = 18, releaseMs = 190)
                buf[i] = (hp * env * 13500.0).toInt().coerceIn(-32000, 32000).toShort()
            }
            writeOneShot(buf, volume = 0.42f)
        }
    }

    fun startEngineLoop() {
        if (engineRunning) return
        engineRunning = true
        engineJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val chunkSamples = 1024
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkSamples * 4)

                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.setVolume(0.28f)
                track.play()

                val pcm = ShortArray(chunkSamples)
                var phase = 0.0
                var turboPhase = 0.0
                var smoothedRpm = targetRpm.toDouble().coerceIn(0.08, 1.0)
                var noiseSeed = 13371337

                while (isActive && engineRunning) {
                    val desired = targetRpm.toDouble().coerceIn(0.08, 1.0)
                    for (i in 0 until chunkSamples) {
                        smoothedRpm += (desired - smoothedRpm) * 0.0025
                        val baseFreq = 34.0 + smoothedRpm * 74.0
                        phase += 2.0 * PI * baseFreq / sampleRate
                        if (phase > 2.0 * PI * 100.0) phase -= 2.0 * PI * 100.0

                        // Diesel chug fundamental + cylinder harmonics
                        val chug = sin(phase) * 0.45 +
                            sin(phase * 2.0) * 0.28 +
                            sin(phase * 3.0) * 0.16 +
                            sin(phase * 0.5) * 0.18

                        // Subtle turbo whine rising above 40% RPM
                        val turboLevel = ((smoothedRpm - 0.35) / 0.65).coerceIn(0.0, 1.0)
                        val turboFreq = 620.0 + smoothedRpm * 1450.0
                        turboPhase += 2.0 * PI * turboFreq / sampleRate
                        if (turboPhase > 2.0 * PI * 100.0) turboPhase -= 2.0 * PI * 100.0
                        val turbo = sin(turboPhase) * turboLevel * 0.09

                        // Soft diesel air rattle
                        noiseSeed = noiseSeed * 1664525 + 1013904223
                        val n = (((noiseSeed ushr 16) and 0xFF) / 128.0 - 1.0) * 0.05

                        val sample = (chug * (0.48 + smoothedRpm * 0.35) + turbo + n)
                            .coerceIn(-1.0, 1.0)
                        pcm[i] = (sample * 21000.0).toInt().toShort()
                    }
                    track.write(pcm, 0, chunkSamples)
                }
            } catch (_: Exception) {
                // Safe fallback if AudioTrack is unavailable
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun updateEngineRpm(rpmFraction: Float) {
        targetRpm = rpmFraction.coerceIn(0.08f, 1f)
    }

    fun stopEngineLoop() {
        engineRunning = false
        engineJob?.cancel()
        engineJob = null
    }

    private fun synthesizeHorn(hornType: HornType): ShortArray {
        return when (hornType) {
            HornType.AIR_HORN -> {
                val duration = 0.68
                val n = (sampleRate * duration).toInt()
                ShortArray(n) { i ->
                    val t = i.toDouble() / sampleRate
                    val env = envelope(i, n, attackMs = 25, releaseMs = 90)
                    val s = (richTone(t, 415.0) * 0.52 + richTone(t, 523.25) * 0.48) * env
                    (s.coerceIn(-1.0, 1.0) * 26000).toInt().toShort()
                }
            }
            HornType.MUSICAL_FOLK -> {
                // Iconic upbeat Indian highway multi-tone horn melody
                val notes = listOf(
                    523.25 to 0.12,
                    587.33 to 0.12,
                    659.25 to 0.13,
                    587.33 to 0.11,
                    783.99 to 0.22,
                    659.25 to 0.20
                )
                synthesizeSequence(notes)
            }
            HornType.PRESSURE_BASS -> {
                val duration = 0.72
                val n = (sampleRate * duration).toInt()
                ShortArray(n) { i ->
                    val t = i.toDouble() / sampleRate
                    val env = envelope(i, n, attackMs = 30, releaseMs = 110)
                    val s = (richTone(t, 165.0) * 0.55 + richTone(t, 207.65) * 0.45 +
                        sin(2.0 * PI * 82.4 * t) * 0.35) * env
                    (s.coerceIn(-1.0, 1.0) * 28000).toInt().toShort()
                }
            }
            HornType.TRAIN_CHIME -> {
                val duration = 0.85
                val n = (sampleRate * duration).toInt()
                ShortArray(n) { i ->
                    val t = i.toDouble() / sampleRate
                    val env = envelope(i, n, attackMs = 45, releaseMs = 160)
                    val s = (richTone(t, 311.13) * 0.36 +
                        richTone(t, 392.00) * 0.34 +
                        richTone(t, 466.16) * 0.30) * env
                    (s.coerceIn(-1.0, 1.0) * 25000).toInt().toShort()
                }
            }
            HornType.BULB_CLASSIC -> {
                val notes = listOf(330.0 to 0.14, 0.0 to 0.07, 330.0 to 0.18)
                synthesizeSequence(notes)
            }
        }
    }

    private fun synthesizeSequence(notes: List<Pair<Double, Double>>): ShortArray {
        val total = notes.sumOf { (sampleRate * it.second).toInt() }
        val out = ShortArray(total)
        var cursor = 0
        for ((freq, dur) in notes) {
            val count = (sampleRate * dur).toInt()
            for (i in 0 until count) {
                if (cursor >= out.size) break
                if (freq <= 0.0) {
                    out[cursor++] = 0
                } else {
                    val t = i.toDouble() / sampleRate
                    val env = envelope(i, count, attackMs = 12, releaseMs = 30)
                    val v = richTone(t, freq) * env
                    out[cursor++] = (v.coerceIn(-1.0, 1.0) * 24000).toInt().toShort()
                }
            }
        }
        return out
    }

    private fun synthesizeChime(freqs: DoubleArray, noteSec: Double): ShortArray {
        val notes = freqs.map { it to noteSec }
        val total = notes.sumOf { (sampleRate * it.second).toInt() }
        val out = ShortArray(total)
        var cursor = 0
        for ((freq, dur) in notes) {
            val count = (sampleRate * dur).toInt()
            for (i in 0 until count) {
                if (cursor >= out.size) break
                val t = i.toDouble() / sampleRate
                val env = (1.0 - i.toDouble() / count) * envelope(i, count, attackMs = 8, releaseMs = 20)
                val v = (sin(2.0 * PI * freq * t) * 0.75 + sin(4.0 * PI * freq * t) * 0.25) * env
                out[cursor++] = (v.coerceIn(-1.0, 1.0) * 22000).toInt().toShort()
            }
        }
        return out
    }

    private fun richTone(t: Double, freq: Double): Double {
        val w = 2.0 * PI * freq * t
        return sin(w) * 0.62 + sin(2.0 * w) * 0.26 + sin(3.0 * w) * 0.14
    }

    private fun envelope(index: Int, total: Int, attackMs: Int, releaseMs: Int): Double {
        val attackSamples = (sampleRate * attackMs / 1000).coerceAtLeast(1)
        val releaseSamples = (sampleRate * releaseMs / 1000).coerceAtLeast(1)
        return when {
            index < attackSamples -> index.toDouble() / attackSamples
            index > total - releaseSamples -> ((total - index).toDouble() / releaseSamples).coerceAtLeast(0.0)
            else -> 1.0
        }
    }

    private fun writeOneShot(pcm: ShortArray, volume: Float) {
        if (pcm.isEmpty()) return
        try {
            val bytes = pcm.size * 2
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
                .setBufferSizeInBytes(bytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.setVolume(volume.coerceIn(0f, 1f))
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / sampleRate) + 80L
            val start = System.currentTimeMillis()
            while (scope.isActive && System.currentTimeMillis() - start < sleepMs) {
                Thread.sleep(25L)
            }
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may be unavailable in headless environments
        }
    }

    fun release() {
        stopEngineLoop()
        hornJob?.cancel()
        hissJob?.cancel()
        scope.cancel()
    }
}
