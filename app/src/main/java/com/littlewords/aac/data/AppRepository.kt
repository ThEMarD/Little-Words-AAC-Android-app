package com.littlewords.aac.data

import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupStats(
    val wordCount: Int,
    val photoCount: Int
)

data class BackupPreview(
    val wordCount: Int,
    val photoCount: Int,
    val categoryCount: Int
)

data class ImportedBackup(
    val settings: AppSettings,
    val words: List<AacSymbol>,
    val categories: List<BoardCategory>,
    val wordCategories: Map<String, String>,
    val stats: BackupStats
)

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
        voiceName = prefs.getString(KEY_VOICE_NAME, null),
        hiddenCategories = prefs.getStringSet(KEY_HIDDEN_CATEGORIES, emptySet()).orEmpty().toSet(),
        hiddenWords = prefs.getStringSet(KEY_HIDDEN_WORDS, emptySet()).orEmpty().toSet()
    )

    fun saveSettings(settings: AppSettings) {
        prefs.edit().also { putSettings(it, settings) }.apply()
    }

    fun loadLastBackupTime(): Long? =
        prefs.getLong(KEY_LAST_BACKUP_TIME, 0L).takeIf { it > 0L }

    fun loadBackupTipSeen(): Boolean = prefs.getBoolean(KEY_BACKUP_TIP_SEEN, false)

    fun saveBackupTipSeen() {
        prefs.edit().putBoolean(KEY_BACKUP_TIP_SEEN, true).apply()
    }

    private fun putSettings(editor: SharedPreferences.Editor, settings: AppSettings): SharedPreferences.Editor =
        editor
            .putBoolean(KEY_WELCOME_SEEN, settings.welcomeSeen)
            .putFloat(KEY_SPEECH_RATE, settings.speechRate)
            .putFloat(KEY_SPEECH_PITCH, settings.speechPitch)
            .putBoolean(KEY_AUTO_SPEAK, settings.autoSpeakEachWord)
            .putBoolean(KEY_BIG_BUTTONS, settings.bigButtons)
            .putBoolean(KEY_FULL_BOARD_VIEW, settings.fullBoardView)
            .putString(KEY_VOICE_NAME, settings.voiceName)
            .putStringSet(KEY_HIDDEN_CATEGORIES, settings.hiddenCategories)
            .putStringSet(KEY_HIDDEN_WORDS, settings.hiddenWords)

    fun loadCustomWords(): List<AacSymbol> {
        val raw = prefs.getString(KEY_CUSTOM_WORDS, null) ?: return emptyList()
        val customCategoryIds = loadCustomCategories().map { it.id }.toSet()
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
                            categoryId = customWordCategoryId(obj.optString("categoryId"), customCategoryIds),
                            kind = if (obj.optBoolean("speakImmediately", false)) SymbolKind.Phrase else SymbolKind.Word,
                            photoPath = obj.optString("photoPath").ifBlank { null }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomWords(words: List<AacSymbol>) {
        prefs.edit().putString(KEY_CUSTOM_WORDS, customWordsJson(words)).apply()
    }

    fun loadCustomCategories(): List<BoardCategory> {
        val raw = prefs.getString(KEY_CUSTOM_CATEGORIES, null) ?: return emptyList()
        return runCatching { parseCategories(JSONArray(raw)) }.getOrDefault(emptyList())
    }

    fun saveCustomCategories(categories: List<BoardCategory>) {
        prefs.edit().putString(KEY_CUSTOM_CATEGORIES, categoriesToJson(categories).toString()).apply()
    }

    fun loadWordCategoryOverrides(): Map<String, String> {
        val raw = prefs.getString(KEY_WORD_CATEGORIES, null) ?: return emptyMap()
        val categoryIds = loadCustomCategories().map { it.id }.toSet()
        return runCatching {
            parseWordCategoryOverrides(JSONObject(raw), categoryIds)
        }.getOrDefault(emptyMap())
    }

    fun saveWordCategoryOverrides(overrides: Map<String, String>) {
        prefs.edit().putString(KEY_WORD_CATEGORIES, wordOverridesToJson(overrides).toString()).apply()
    }

    private fun customWordCategoryId(saved: String, customCategoryIds: Set<String>): String =
        if (saved == CATEGORY_MINE || saved in customCategoryIds) saved else CATEGORY_MINE

    private fun parseCategories(array: JSONArray?): List<BoardCategory> {
        if (array == null) return emptyList()
        val builtInIds = BoardContent.categories.map { it.id }.toSet()
        val seen = mutableSetOf<String>()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val title = obj.optString("title").trim().take(MAX_CATEGORY_TITLE)
                if (id.isEmpty() || title.isEmpty() || id in builtInIds || !seen.add(id)) continue
                add(
                    BoardCategory(
                        id = id,
                        title = title,
                        emoji = obj.optString("emoji").trim().ifBlank { "📁" }
                    )
                )
            }
        }
    }

    private fun categoriesToJson(categories: List<BoardCategory>): JSONArray {
        val array = JSONArray()
        categories.forEach { category ->
            array.put(
                JSONObject().apply {
                    put("id", category.id)
                    put("title", category.title)
                    put("emoji", category.emoji)
                }
            )
        }
        return array
    }

    private fun parseWordCategoryOverrides(obj: JSONObject?, categoryIds: Set<String>): Map<String, String> {
        if (obj == null) return emptyMap()
        return buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val wordId = keys.next()
                val categoryId = obj.optString(wordId)
                if (wordId in BoardContent.builtInIds && categoryId in categoryIds) put(wordId, categoryId)
            }
        }
    }

    private fun wordOverridesToJson(overrides: Map<String, String>): JSONObject =
        JSONObject().apply {
            overrides.toSortedMap().forEach { (wordId, categoryId) -> put(wordId, categoryId) }
        }

    private fun putCustomCategories(editor: SharedPreferences.Editor, categories: List<BoardCategory>): SharedPreferences.Editor =
        editor.putString(KEY_CUSTOM_CATEGORIES, categoriesToJson(categories).toString())

    private fun putWordCategoryOverrides(editor: SharedPreferences.Editor, overrides: Map<String, String>): SharedPreferences.Editor =
        editor.putString(KEY_WORD_CATEGORIES, wordOverridesToJson(overrides).toString())

    fun loadRecentSentences(): List<RecentSentence> {
        val raw = prefs.getString(KEY_RECENT_SENTENCES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val sentenceArray = array.optJSONArray(i) ?: continue
                    val words = buildList {
                        for (j in 0 until sentenceArray.length()) {
                            val obj = sentenceArray.optJSONObject(j) ?: continue
                            val label = obj.optString("label").trim()
                            if (label.isEmpty()) continue
                            add(
                                AacSymbol(
                                    id = "recent_${i}_$j",
                                    label = label,
                                    emoji = obj.optString("emoji").ifBlank { "⭐" },
                                    spoken = obj.optString("spoken").ifBlank { label },
                                    categoryId = CATEGORY_CORE
                                )
                            )
                        }
                    }
                    if (words.isNotEmpty()) add(RecentSentence(words))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveRecentSentences(sentences: List<RecentSentence>) {
        val array = JSONArray()
        sentences.forEach { sentence ->
            val wordArray = JSONArray()
            sentence.words.forEach { word ->
                wordArray.put(
                    JSONObject().apply {
                        put("label", word.label)
                        put("emoji", word.emoji)
                        put("spoken", word.spoken)
                    }
                )
            }
            array.put(wordArray)
        }
        prefs.edit().putString(KEY_RECENT_SENTENCES, array.toString()).apply()
    }

    private fun putCustomWords(editor: SharedPreferences.Editor, words: List<AacSymbol>): SharedPreferences.Editor =
        editor.putString(KEY_CUSTOM_WORDS, customWordsJson(words))

    private fun customWordsJson(words: List<AacSymbol>): String {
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
                    put("categoryId", word.categoryId)
                }
            )
        }
        return array.toString()
    }

    fun importPhoto(uri: Uri): String? {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = resolver.openInputStream(uri) ?: return null
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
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

    fun exportBackup(
        uri: Uri,
        settings: AppSettings,
        words: List<AacSymbol>,
        categories: List<BoardCategory>,
        wordCategories: Map<String, String>
    ): BackupStats {
        val stream = appContext.contentResolver.openOutputStream(uri, "wt") ?: error("Cannot open the file")
        val stats = writeBackup(stream, settings, words, categories, wordCategories)
        markBackupDone()
        return stats
    }

    fun exportBackupToDownloads(
        settings: AppSettings,
        words: List<AacSymbol>,
        categories: List<BoardCategory>,
        wordCategories: Map<String, String>
    ): BackupStats {
        val fileName = "learning-words-backup-${SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(Date())}.zip"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = appContext.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/zip")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Cannot create the file")
            try {
                val stream = resolver.openOutputStream(uri, "wt") ?: error("Cannot open the file")
                val stats = writeBackup(stream, settings, words, categories, wordCategories)
                val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                resolver.update(uri, done, null, null)
                markBackupDone()
                return stats
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
        }
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!dir.exists() && !dir.mkdirs()) error("Cannot open the Downloads folder")
        val file = File(dir, fileName)
        val temp = File(dir, "$fileName.part")
        try {
            val stats = FileOutputStream(temp).use { stream ->
                writeBackup(stream, settings, words, categories, wordCategories)
            }
            if (!temp.renameTo(file)) error("Cannot save the backup")
            markBackupDone()
            return stats
        } catch (e: Exception) {
            runCatching { temp.delete() }
            throw e
        }
    }

    private fun markBackupDone() {
        prefs.edit().putLong(KEY_LAST_BACKUP_TIME, System.currentTimeMillis()).apply()
    }

    private fun writeBackup(
        stream: OutputStream,
        settings: AppSettings,
        words: List<AacSymbol>,
        categories: List<BoardCategory>,
        wordCategories: Map<String, String>
    ): BackupStats {
        val photos = mutableListOf<Pair<String, File>>()
        val seenNames = mutableSetOf<String>()
        val wordArray = JSONArray()
        words.forEach { word ->
            val obj = JSONObject().apply {
                put("id", word.id)
                put("label", word.label)
                put("emoji", word.emoji)
                put("spoken", word.spoken)
                put("speakImmediately", word.kind == SymbolKind.Phrase)
                put("categoryId", word.categoryId)
            }
            val photoFile = word.photoPath?.let { File(it) }
            if (photoFile != null && photoFile.isFile && isSafeFileName(photoFile.name)) {
                obj.put("photo", photoFile.name)
                if (seenNames.add(photoFile.name)) {
                    photos += photoFile.name to photoFile
                }
            }
            wordArray.put(obj)
        }
        val root = JSONObject().apply {
            put("app", BACKUP_APP_NAME)
            put("settings", settingsToJson(settings))
            put("words", wordArray)
            put("categories", categoriesToJson(categories))
            put("wordCategories", wordOverridesToJson(wordCategories))
        }
        ZipOutputStream(BufferedOutputStream(stream)).use { zip ->
            zip.putNextEntry(ZipEntry(JSON_ENTRY))
            zip.write(root.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            photos.forEach { (name, file) ->
                zip.putNextEntry(ZipEntry("$PHOTO_DIR_ENTRY$name"))
                file.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        return BackupStats(wordCount = words.size, photoCount = photos.size)
    }

    fun previewBackup(uri: Uri): BackupPreview {
        val (jsonBytes, photoNames) = readBackupZip(uri, keepPhotos = false)
        val backup = parseBackup(jsonBytes, photoNames.keys)
        return BackupPreview(
            wordCount = backup.stats.wordCount,
            photoCount = backup.stats.photoCount,
            categoryCount = backup.categories.size
        )
    }

    fun importBackup(uri: Uri): ImportedBackup {
        val (jsonBytes, photos) = readBackupZip(uri, keepPhotos = true)
        val parsed = parseBackup(jsonBytes, photos.keys)

        // Write new photos under new names first. Old photos stay in place until
        // the new words and settings are saved.
        val oldPhotoPaths = loadCustomWords().mapNotNull { it.photoPath }
        val writtenFiles = mutableListOf<File>()
        try {
            if (!photoDir.exists()) photoDir.mkdirs()
            val photoTargets = mutableMapOf<String, String>()
            val words = parsed.words.map { word ->
                val photoPath = word.photoPath?.let { name ->
                    photoTargets.getOrPut(name) {
                        val target = newPhotoFile(name)
                        try {
                            target.outputStream().use { it.write(photos.getValue(name)) }
                        } catch (e: Exception) {
                            runCatching { target.delete() }
                            throw e
                        }
                        writtenFiles += target
                        target.absolutePath
                    }
                }
                word.copy(photoPath = photoPath)
            }
            val saved = prefs.edit().also { editor ->
                putCustomWords(editor, words)
                putCustomCategories(editor, parsed.categories)
                putWordCategoryOverrides(editor, parsed.wordCategories)
                putSettings(editor, parsed.settings)
            }.commit()
            if (!saved) error("Could not save the backup")

            val newPaths = words.mapNotNull { it.photoPath }.toSet()
            oldPhotoPaths.filterNot { it in newPaths }.forEach { deletePhoto(it) }
            return parsed.copy(words = words)
        } catch (e: Exception) {
            writtenFiles.forEach { file -> runCatching { file.delete() } }
            throw e
        }
    }

    private fun readBackupZip(uri: Uri, keepPhotos: Boolean): Pair<ByteArray, Map<String, ByteArray>> {
        val input = appContext.contentResolver.openInputStream(uri) ?: error("Cannot open the file")
        var json: ByteArray? = null
        val photos = mutableMapOf<String, ByteArray>()
        ZipInputStream(BufferedInputStream(input)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val name = entry.name
                    if (name == JSON_ENTRY) {
                        json = zip.readEntryBytes(MAX_JSON_BYTES)
                    } else if (name.startsWith(PHOTO_DIR_ENTRY)) {
                        val photoName = name.removePrefix(PHOTO_DIR_ENTRY)
                        if (isSafeFileName(photoName) && photos.size < MAX_PHOTOS) {
                            photos[photoName] = if (keepPhotos) zip.readEntryBytes(MAX_PHOTO_BYTES) else ByteArray(0)
                        }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        return (json ?: error("Not a Learning Words backup")) to photos
    }

    private fun parseBackup(jsonBytes: ByteArray, photoNames: Set<String>): ImportedBackup {
        val root = runCatching { JSONObject(String(jsonBytes, Charsets.UTF_8)) }
            .getOrElse { error("Not a Learning Words backup") }
        if (root.optString("app") != BACKUP_APP_NAME) error("Not a Learning Words backup")

        val settings = settingsFromJson(root.optJSONObject("settings"))
        val categories = parseCategories(root.optJSONArray("categories"))
        val categoryIds = categories.map { it.id }.toSet()
        val wordCategoryOverrides = parseWordCategoryOverrides(root.optJSONObject("wordCategories"), categoryIds)
        val wordArray = root.optJSONArray("words") ?: JSONArray()
        val words = buildList {
            for (i in 0 until wordArray.length()) {
                val obj = wordArray.optJSONObject(i) ?: continue
                val label = obj.optString("label").trim()
                if (label.isEmpty()) continue
                val photoName = obj.optString("photo").takeIf { isSafeFileName(it) && it in photoNames }
                add(
                    AacSymbol(
                        id = obj.optString("id").ifBlank { "custom_${UUID.randomUUID()}" },
                        label = label,
                        emoji = obj.optString("emoji").ifBlank { "⭐" },
                        spoken = obj.optString("spoken").ifBlank { label },
                        categoryId = customWordCategoryId(obj.optString("categoryId"), categoryIds),
                        kind = if (obj.optBoolean("speakImmediately", false)) SymbolKind.Phrase else SymbolKind.Word,
                        photoPath = photoName
                    )
                )
            }
        }
        return ImportedBackup(
            settings = settings,
            words = words,
            categories = categories,
            wordCategories = wordCategoryOverrides,
            stats = BackupStats(
                wordCount = words.size,
                photoCount = words.mapNotNull { it.photoPath }.toSet().size
            )
        )
    }

    private fun newPhotoFile(originalName: String): File {
        val existing = File(photoDir, originalName)
        if (!existing.exists()) return existing
        return File(photoDir, "word_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg")
    }

    private fun settingsToJson(settings: AppSettings): JSONObject = JSONObject().apply {
        put("speechRate", settings.speechRate.toDouble())
        put("speechPitch", settings.speechPitch.toDouble())
        put("autoSpeakEachWord", settings.autoSpeakEachWord)
        put("bigButtons", settings.bigButtons)
        put("fullBoardView", settings.fullBoardView)
        put("voiceName", settings.voiceName ?: "")
        put("hiddenCategories", JSONArray(settings.hiddenCategories.sorted()))
        put("hiddenWords", JSONArray(settings.hiddenWords.sorted()))
    }

    private fun settingsFromJson(obj: JSONObject?): AppSettings {
        val defaults = AppSettings()
        if (obj == null) return defaults.copy(welcomeSeen = true)
        fun number(key: String, fallback: Float, range: ClosedFloatingPointRange<Float>): Float =
            obj.optDouble(key, fallback.toDouble()).toFloat()
                .takeIf { it.isFinite() }?.coerceIn(range) ?: fallback
        return AppSettings(
            welcomeSeen = true,
            speechRate = number("speechRate", defaults.speechRate, 0.5f..1.4f),
            speechPitch = number("speechPitch", defaults.speechPitch, 0.7f..1.3f),
            autoSpeakEachWord = obj.optBoolean("autoSpeakEachWord", defaults.autoSpeakEachWord),
            bigButtons = obj.optBoolean("bigButtons", defaults.bigButtons),
            fullBoardView = obj.optBoolean("fullBoardView", defaults.fullBoardView),
            voiceName = obj.optString("voiceName").ifBlank { null },
            hiddenCategories = readIds(obj.optJSONArray("hiddenCategories"), BoardContent.hideableCategoryIds),
            hiddenWords = readIds(obj.optJSONArray("hiddenWords"), BoardContent.builtInIds)
        )
    }

    private fun readIds(array: JSONArray?, valid: Set<String>): Set<String> {
        if (array == null) return emptySet()
        return buildSet {
            for (i in 0 until array.length()) {
                val id = array.optString(i)
                if (id in valid) add(id)
            }
        }
    }

    private fun ZipInputStream.readEntryBytes(limit: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = read(buffer)
            if (count < 0) break
            if (out.size() + count > limit) error("Backup file is too large")
            out.write(buffer, 0, count)
        }
        return out.toByteArray()
    }

    private fun isSafeFileName(name: String): Boolean =
        name.isNotBlank() && name != "." && name != ".." && name.length <= 120 &&
            name.none { it == '/' || it == '\\' }

    private companion object {
        const val BACKUP_APP_NAME = "Learning Words"
        const val JSON_ENTRY = "backup.json"
        const val PHOTO_DIR_ENTRY = "photos/"
        const val MAX_JSON_BYTES = 1_000_000
        const val MAX_PHOTO_BYTES = 5_000_000
        const val MAX_PHOTOS = 500
        const val KEY_WELCOME_SEEN = "welcome_seen"
        const val KEY_BACKUP_TIP_SEEN = "backup_tip_seen"
        const val KEY_SPEECH_RATE = "speech_rate"
        const val KEY_SPEECH_PITCH = "speech_pitch"
        const val KEY_AUTO_SPEAK = "auto_speak_each_word"
        const val KEY_BIG_BUTTONS = "big_buttons"
        const val KEY_FULL_BOARD_VIEW = "full_board_view"
        const val KEY_VOICE_NAME = "voice_name"
        const val KEY_HIDDEN_CATEGORIES = "hidden_categories"
        const val KEY_HIDDEN_WORDS = "hidden_words"
        const val KEY_CUSTOM_WORDS = "custom_words"
        const val KEY_LAST_BACKUP_TIME = "last_backup_time"
        const val KEY_RECENT_SENTENCES = "recent_sentences"
        const val KEY_CUSTOM_CATEGORIES = "custom_categories"
        const val KEY_WORD_CATEGORIES = "word_categories"
        const val MAX_CATEGORY_TITLE = 24
    }
}
