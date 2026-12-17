package com.littlewords.aac.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class AppRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("little_words", Context.MODE_PRIVATE)
    private val photoDir = File(appContext.filesDir, "word_photos")

    fun loadSettings(): AppSettings = AppSettings(
        welcomeSeen = prefs.getBoolean(KEY_WELCOME_SEEN, false),
        speechRate = prefs.getFloat(KEY_SPEECH_RATE, 0.85f),
        speechPitch = prefs.getFloat(KEY_SPEECH_PITCH, 1.0f),
        autoSpeakEachWord = prefs.getBoolean(KEY_AUTO_SPEAK, false),
        bigButtons = prefs.getBoolean(KEY_BIG_BUTTONS, false),
        fullBoardView = prefs.getBoolean(KEY_FULL_BOARD_VIEW, false),
        voiceName = prefs.getString(KEY_VOICE_NAME, null)
    )

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_WELCOME_SEEN, settings.welcomeSeen)
            .putFloat(KEY_SPEECH_RATE, settings.speechRate)
            .putFloat(KEY_SPEECH_PITCH, settings.speechPitch)
            .putBoolean(KEY_AUTO_SPEAK, settings.autoSpeakEachWord)
            .putBoolean(KEY_BIG_BUTTONS, settings.bigButtons)
            .putBoolean(KEY_FULL_BOARD_VIEW, settings.fullBoardView)
            .putString(KEY_VOICE_NAME, settings.voiceName)
            .apply()
    }

    fun loadCustomWords(): List<AacSymbol> {
        val raw = prefs.getString(KEY_CUSTOM_WORDS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val label = obj.optString("label")
                    if (label.isBlank()) continue
                    val spoken = obj.optString("spoken").ifBlank { label }
                    add(
                        AacSymbol(
                            id = obj.optString("id").ifBlank { "custom_$i" },
                            label = label,
                            emoji = obj.optString("emoji").ifBlank { "⭐" },
                            spoken = spoken,
                            categoryId = CATEGORY_MINE,
                            kind = if (obj.optBoolean("speakImmediately", false)) SymbolKind.Phrase else SymbolKind.Word,
                            photoPath = obj.optString("photoPath").ifBlank { null }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomWords(words: List<AacSymbol>) {
        val array = JSONArray()
        words.forEach { word ->
            array.put(
                JSONObject().apply {
                    put("id", word.id)
                    put("label", word.label)
                    put("emoji", word.emoji)
                    put("spoken", word.spoken)
                    put("photoPath", word.photoPath ?: "")
                    put("speakImmediately", word.kind == SymbolKind.Phrase)
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_WORDS, array.toString()).apply()
    }

    fun importPhoto(uri: Uri): String? {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
        var sampleSize = 1
        while (longestSide / (sampleSize * 2) >= 512) sampleSize *= 2

        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val scaled = scaleDown(decoded, 512)

        if (!photoDir.exists()) photoDir.mkdirs()
        val file = File(photoDir, "word_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out -> scaled.compress(Bitmap.CompressFormat.JPEG, 86, out) }
        if (scaled !== decoded) decoded.recycle()
        scaled.recycle()
        return file.absolutePath
    }

    private fun scaleDown(source: Bitmap, maxSide: Int): Bitmap {
        val longest = maxOf(source.width, source.height)
        if (longest <= maxSide) return source
        val ratio = maxSide.toFloat() / longest
        val width = (source.width * ratio).toInt().coerceAtLeast(1)
        val height = (source.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, width, height, true)
    }

    fun deletePhoto(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching { File(path).delete() }
    }

    private companion object {
        const val KEY_WELCOME_SEEN = "welcome_seen"
        const val KEY_SPEECH_RATE = "speech_rate"
        const val KEY_SPEECH_PITCH = "speech_pitch"
        const val KEY_AUTO_SPEAK = "auto_speak_each_word"
        const val KEY_BIG_BUTTONS = "big_buttons"
        const val KEY_FULL_BOARD_VIEW = "full_board_view"
        const val KEY_VOICE_NAME = "voice_name"
        const val KEY_CUSTOM_WORDS = "custom_words"
    }
}
