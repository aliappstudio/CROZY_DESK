package com.example

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class CozyAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var currentSettings = AudioSettings()

    private var ambientJob: Job? = null

    fun updateSettings(settings: AudioSettings) {
        currentSettings = settings
        val active = !settings.isMuted && (
            settings.rainVolume > 0.01f ||
                settings.thunderVolume > 0.01f ||
                settings.fireplaceVolume > 0.01f ||
                settings.cafeVolume > 0.01f ||
                settings.birdsVolume > 0.01f ||
                settings.brownNoiseVolume > 0.01f ||
                settings.lofiChordsVolume > 0.01f ||
                settings.keyboardAsmrVolume > 0.01f
            )

        if (active && ambientJob?.isActive != true) {
            startAmbientLoop()
        } else if (!active && ambientJob?.isActive == true) {
            stopAmbientLoop()
        }
    }

    private fun startAmbientLoop() {
        ambientJob?.cancel()
        ambientJob = scope.launch {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val chunkSize = 1024
            val buffer = ShortArray(chunkSize)

            var brownRain = 0f
            var brownDeep = 0f
            var fireLow = 0f
            var cafeLow = 0f
            var crackleEnv = 0f
            var thunderEnv = 0f
            var thunderLow = 0f
            var birdEnv = 0f
            var birdPhase = 0.0
            var birdFreq = 2400.0
            var keyEnv = 0f
            var keyFreq = 750.0
            var keyPhase = 0.0
            var p1 = 0.0
            var p2 = 0.0
            var p3 = 0.0
            var p4 = 0.0
            var lfoPhase = 0.0

            try {
                track.play()
                while (isActive) {
                    val s = currentSettings
                    if (s.isMuted) {
                        buffer.fill(0)
                        track.write(buffer, 0, chunkSize)
                        continue
                    }

                    for (i in 0 until chunkSize) {
                        val white = Random.nextFloat() * 2f - 1f

                        // 1. Soft Rain
                        brownRain = (brownRain + 0.045f * white) / 1.045f
                        val rain = (brownRain * 2.1f + white * 0.07f) * s.rainVolume * 0.42f

                        // 2. Thunderstorm (distant low rolls)
                        if (Random.nextFloat() < 0.000045f) {
                            thunderEnv = 0.8f + Random.nextFloat() * 0.2f
                        }
                        thunderEnv *= 0.9997f
                        thunderLow = (thunderLow + 0.008f * white) / 1.008f
                        val thunder = (thunderLow * 4.5f * thunderEnv) * s.thunderVolume * 0.65f

                        // 3. Fireplace Crackle
                        fireLow = (fireLow + 0.015f * white) / 1.015f
                        if (Random.nextFloat() < 0.002f) {
                            crackleEnv = 0.6f + Random.nextFloat() * 0.4f
                        }
                        crackleEnv *= 0.962f
                        val fire = (fireLow * 1.9f + white * crackleEnv * 0.7f) * s.fireplaceVolume * 0.48f

                        // 4. Cozy Cafe (soft warm murmur band)
                        cafeLow = (cafeLow + 0.025f * white) / 1.025f
                        val cafe = (cafeLow * 1.7f + sin(lfoPhase * 2.7).toFloat() * 0.04f) * s.cafeVolume * 0.4f

                        // 5. Forest Birds (gentle harmonic chirps)
                        if (Random.nextFloat() < 0.00018f) {
                            birdEnv = 0.55f
                            birdFreq = 1950.0 + Random.nextDouble() * 1400.0
                        }
                        birdEnv *= 0.9965f
                        birdPhase += 2.0 * PI * (birdFreq + sin(lfoPhase * 19.0) * 180.0) / sampleRate
                        if (birdPhase > 2.0 * PI) birdPhase -= 2.0 * PI
                        val birds = (sin(birdPhase).toFloat() * birdEnv * 0.22f) * s.birdsVolume

                        // 6. Deep Brown Noise
                        brownDeep = (brownDeep + 0.018f * white) / 1.018f
                        val brown = (brownDeep * 3.0f) * s.brownNoiseVolume * 0.48f

                        // 7. Lo-Fi Warm Chords (Cmaj9 pad)
                        val lfo = 0.72f + 0.28f * sin(lfoPhase).toFloat()
                        val chord = (
                            sin(p1).toFloat() +
                                sin(p2).toFloat() * 0.65f +
                                sin(p3).toFloat() * 0.45f +
                                sin(p4).toFloat() * 0.30f
                            ) * 0.11f * lfo * s.lofiChordsVolume
                        p1 += 2.0 * PI * 130.81 / sampleRate
                        p2 += 2.0 * PI * 164.81 / sampleRate
                        p3 += 2.0 * PI * 196.00 / sampleRate
                        p4 += 2.0 * PI * 246.94 / sampleRate
                        lfoPhase += 2.0 * PI * 0.16 / sampleRate
                        if (p1 > 2.0 * PI) p1 -= 2.0 * PI
                        if (p2 > 2.0 * PI) p2 -= 2.0 * PI
                        if (p3 > 2.0 * PI) p3 -= 2.0 * PI
                        if (p4 > 2.0 * PI) p4 -= 2.0 * PI
                        if (lfoPhase > 2.0 * PI) lfoPhase -= 2.0 * PI

                        // 8. Mechanical Keyboard ASMR (soft creamy thock clicks)
                        if (Random.nextFloat() < 0.00055f) {
                            keyEnv = 0.75f
                            keyFreq = 520.0 + Random.nextDouble() * 340.0
                        }
                        keyEnv *= 0.91f
                        keyPhase += 2.0 * PI * keyFreq / sampleRate
                        if (keyPhase > 2.0 * PI) keyPhase -= 2.0 * PI
                        val keyboard = (sin(keyPhase).toFloat() * 0.6f + white * 0.4f) * keyEnv * 0.32f * s.keyboardAsmrVolume

                        val mixed = (rain + thunder + fire + cafe + birds + brown + chord + keyboard)
                            .coerceIn(-0.95f, 0.95f)
                        buffer[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, chunkSize)
                }
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun stopAmbientLoop() {
        ambientJob?.cancel()
        ambientJob = null
    }

    fun playSoftPop() {
        if (currentSettings.isMuted) return
        playSynthesizedTone(listOf(440.0 to 0.04f), masterGain = 0.16f)
    }

    fun playCompletionChime(chime: AlarmChime = currentSettings.selectedChime) {
        if (currentSettings.isMuted) return
        val notes = when (chime) {
            AlarmChime.COZY_BELL -> listOf(523.25 to 0.22f, 659.25 to 0.22f, 783.99 to 0.24f, 1046.50 to 0.40f)
            AlarmChime.LOFI_ARPEGGIO -> listOf(392.0 to 0.18f, 493.88 to 0.18f, 587.33 to 0.18f, 783.99 to 0.45f)
            AlarmChime.CRYSTAL_HARP -> listOf(587.33 to 0.15f, 739.99 to 0.15f, 880.0 to 0.15f, 1174.66 to 0.42f)
            AlarmChime.SOFT_MARIMBA -> listOf(440.0 to 0.18f, 554.37 to 0.18f, 659.25 to 0.35f)
            AlarmChime.ZEN_GONG -> listOf(220.0 to 0.45f, 329.63 to 0.55f)
        }
        playSynthesizedTone(notes, masterGain = 0.25f)
    }

    private fun playSynthesizedTone(notes: List<Pair<Double, Float>>, masterGain: Float) {
        scope.launch {
            val totalSamples = notes.sumOf { (it.second * sampleRate).toInt() }
            if (totalSamples <= 0) return@launch
            val pcm = ShortArray(totalSamples)
            var cursor = 0
            for ((freq, durSec) in notes) {
                val count = (durSec * sampleRate).toInt()
                for (i in 0 until count) {
                    val t = i.toFloat() / sampleRate
                    val attack = (i / 120f).coerceIn(0f, 1f)
                    val decay = exp(-t * 6.0f)
                    val sample = sin(2.0 * PI * freq * t).toFloat() * attack * decay * masterGain
                    pcm[cursor++] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                }
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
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
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            try {
                track.write(pcm, 0, pcm.size)
                track.play()
                delay((totalSamples * 1000L) / sampleRate + 80L)
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun release() {
        stopAmbientLoop()
        scope.cancel()
    }
}
