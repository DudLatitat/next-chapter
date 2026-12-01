package com.dudlatitat.nextchapter.speech

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Saves recordings as standard 16-bit mono WAV files in Downloads/NextChapter, so they can be
 * played, rescored by a person, or run through another recognizer later. Never part of backups.
 */
object WavFile {
    fun bytes(clip: Clip): ByteArray {
        val pcm = ByteArrayOutputStream(clip.samples.size * 2)
        clip.samples.forEach { f ->
            val v = (f.coerceIn(-1f, 1f) * 32767).toInt()
            pcm.write(v and 0xff); pcm.write((v shr 8) and 0xff)
        }
        val data = pcm.toByteArray()
        val out = ByteArrayOutputStream(44 + data.size)
        fun str(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun int(v: Int) { out.write(v and 0xff); out.write((v shr 8) and 0xff); out.write((v shr 16) and 0xff); out.write((v shr 24) and 0xff) }
        fun short(v: Int) { out.write(v and 0xff); out.write((v shr 8) and 0xff) }
        str("RIFF"); int(36 + data.size); str("WAVE")
        str("fmt "); int(16); short(1); short(1); int(clip.rate); int(clip.rate * 2); short(2); short(16)
        str("data"); int(data.size); out.write(data)
        return out.toByteArray()
    }

    /** Writes [name] (e.g. "placement-2026-12-01-free.wav"); returns where it went, or null. */
    fun save(context: Context, name: String, clip: Clip): String? = runCatching {
        val b = bytes(clip)
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "audio/wav")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/NextChapter")
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            context.contentResolver.openOutputStream(uri)?.use { it.write(b) }
            "Downloads/NextChapter/$name"
        } else {
            val dir = File(context.getExternalFilesDir(null), "NextChapter").apply { mkdirs() }
            File(dir, name).writeBytes(b)
            File(dir, name).absolutePath
        }
    }.getOrNull()

    /** Seconds of [clip] with voice in it (quarter-second frames louder than −45 dBFS). */
    fun voicedSeconds(clip: Clip): Int {
        val frame = clip.rate / 4
        var voiced = 0
        var i = 0
        while (i + frame <= clip.samples.size) { if (clip.rmsDb(i, i + frame) > -45f) voiced++; i += frame }
        return voiced / 4
    }
}
