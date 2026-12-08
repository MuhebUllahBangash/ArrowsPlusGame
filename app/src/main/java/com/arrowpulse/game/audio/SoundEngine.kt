package com.arrowpulse.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val sampleRate = 22050
    private val loaderExecutor = Executors.newSingleThreadExecutor()

    private val soundPool: SoundPool? = runCatching {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }.getOrNull()

    @Volatile private var exitIds = IntArray(0)
    @Volatile private var blockedId = 0
    @Volatile private var clickId = 0
    @Volatile private var hintId = 0
    @Volatile private var winId = 0
    @Volatile private var rankUpId = 0
    @Volatile private var gameOverId = 0
    @Volatile private var isReleased = false

    init {
        loaderExecutor.execute {
            runCatching {
                val sp = soundPool ?: return@execute
                val dir = File(appContext.cacheDir, "sfx_v2").apply { mkdirs() }
                val exitNotes = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.50, 1174.66, 1318.51)

                val loadedExits = IntArray(exitNotes.size)
                exitNotes.forEachIndexed { idx, freq ->
                    if (isReleased) return@execute
                    val f = writeWavIfNeeded(File(dir, "exit_$idx.wav"), buildMarimbaClip(freq, 0.18))
                    loadedExits[idx] = sp.load(f.absolutePath, 1)
                }
                exitIds = loadedExits

                blockedId  = sp.load(writeWavIfNeeded(File(dir, "blocked.wav"),  buildSweepClip(170.0, 68.0, 0.14)).absolutePath, 1)
                clickId    = sp.load(writeWavIfNeeded(File(dir, "click.wav"),    buildSweepClip(580.0, 860.0, 0.05)).absolutePath, 1)
                hintId     = sp.load(writeWavIfNeeded(File(dir, "hint.wav"),     buildTwoNoteClip(880.0, 1318.51, 0.24)).absolutePath, 1)
                winId      = sp.load(writeWavIfNeeded(File(dir, "win.wav"),      buildArpeggioClip(doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51), 0.07)).absolutePath, 1)
                rankUpId   = sp.load(writeWavIfNeeded(File(dir, "rankup.wav"),   buildArpeggioClip(doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1174.66, 1567.98), 0.08)).absolutePath, 1)
                gameOverId = sp.load(writeWavIfNeeded(File(dir, "gameover.wav"), buildArpeggioClip(doubleArrayOf(392.00, 349.23, 311.13, 246.94), 0.13)).absolutePath, 1)
            }
        }
    }

    private fun playId(id: Int, vol: Float = 0.85f) {
        if (isReleased || id <= 0) return
        runCatching { soundPool?.play(id, vol, vol, 1, 0, 1.0f) }
    }

    fun playArrowExit(comboIndex: Int) {
        val ids = exitIds
        if (ids.isNotEmpty()) playId(ids[comboIndex.mod(ids.size)], 0.85f)
    }

    fun playBlocked()  = playId(blockedId, 0.90f)
    fun playClick()    = playId(clickId, 0.65f)
    fun playHint()     = playId(hintId, 0.85f)
    fun playWin()      = playId(winId, 0.90f)
    fun playRankUp()   = playId(rankUpId, 0.95f)
    fun playGameOver() = playId(gameOverId, 0.90f)

    private fun writeWavIfNeeded(file: File, pcm: ShortArray): File {
        if (file.exists() && file.length() > 44L) return file
        val dataBytes = pcm.size * 2
        val totalSize = 36 + dataBytes
        val byteRate = sampleRate * 2
        val out = ByteArray(44 + dataBytes)

        fun putStr(pos: Int, s: String) {
            for (i in s.indices) out[pos + i] = s[i].code.toByte()
        }
        fun putInt(pos: Int, v: Int) {
            out[pos] = (v and 0xFF).toByte()
            out[pos + 1] = ((v ushr 8) and 0xFF).toByte()
            out[pos + 2] = ((v ushr 16) and 0xFF).toByte()
            out[pos + 3] = ((v ushr 24) and 0xFF).toByte()
        }
        fun putShort(pos: Int, v: Int) {
            out[pos] = (v and 0xFF).toByte()
            out[pos + 1] = ((v ushr 8) and 0xFF).toByte()
        }

        putStr(0, "RIFF"); putInt(4, totalSize); putStr(8, "WAVE")
        putStr(12, "fmt "); putInt(16, 16); putShort(20, 1); putShort(22, 1)
        putInt(24, sampleRate); putInt(28, byteRate); putShort(32, 2); putShort(34, 16)
        putStr(36, "data"); putInt(40, dataBytes)

        var p = 44
        for (s in pcm) {
            val v = s.toInt()
            out[p++] = (v and 0xFF).toByte()
            out[p++] = ((v ushr 8) and 0xFF).toByte()
        }
        FileOutputStream(file).use { it.write(out) }
        return file
    }

    private fun buildMarimbaClip(freq: Double, durSec: Double): ShortArray {
        val count = (sampleRate * durSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - exp(-t * 140.0)) * exp(-t * 15.0)
            val wave = sin(2.0 * PI * freq * t) * 0.72 +
                sin(2.0 * PI * freq * 2.0 * t) * 0.20 * exp(-t * 25.0) +
                sin(2.0 * PI * freq * 3.0 * t) * 0.08 * exp(-t * 40.0)
            out[i] = (wave * env * 16000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildSweepClip(startFreq: Double, endFreq: Double, durSec: Double): ShortArray {
        val count = (sampleRate * durSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * frac
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * frac) * exp(-frac * 2.2)
            out[i] = (sin(phase) * env * 16000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildTwoNoteClip(f1: Double, f2: Double, durSec: Double): ShortArray {
        val count = (sampleRate * durSec).toInt()
        val out = ShortArray(count)
        val half = count / 2
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            if (i < half + 1200) sample += sin(2.0 * PI * f1 * t) * exp(-t * 18.0) * 0.65
            if (i >= half / 2) {
                val t2 = (i - half / 2).toDouble() / sampleRate
                sample += sin(2.0 * PI * f2 * t2) * exp(-t2 * 14.0) * 0.70
            }
            out[i] = (sample * 15000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildArpeggioClip(freqs: DoubleArray, stepSec: Double): ShortArray {
        val stepSamples = (sampleRate * stepSec).toInt()
        val noteDurSamples = (sampleRate * 0.28).toInt()
        val total = freqs.size * stepSamples + noteDurSamples
        val mix = DoubleArray(total)
        freqs.forEachIndexed { idx, freq ->
            val start = idx * stepSamples
            for (j in 0 until noteDurSamples) {
                val t = j.toDouble() / sampleRate
                val env = (1.0 - exp(-t * 120.0)) * exp(-t * 10.0)
                val valSample = (sin(2.0 * PI * freq * t) * 0.75 + sin(2.0 * PI * freq * 2.0 * t) * 0.25) * env
                mix[start + j] += valSample
            }
        }
        return ShortArray(total) { i ->
            (mix[i] * 14000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    fun release() {
        isReleased = true
        runCatching { soundPool?.release() }
        runCatching { loaderExecutor.shutdownNow() }
    }
}