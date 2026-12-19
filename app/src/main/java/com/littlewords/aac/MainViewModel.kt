package com.littlewords.aac

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.littlewords.aac.data.AacSymbol
import com.littlewords.aac.data.AppRepository
import com.littlewords.aac.data.BackupPreview
import com.littlewords.aac.data.BackupStats
import com.littlewords.aac.data.AppSettings
import com.littlewords.aac.data.BoardCategory
import com.littlewords.aac.data.BoardContent
import com.littlewords.aac.data.CATEGORY_ALL
import com.littlewords.aac.data.CATEGORY_CORE
import com.littlewords.aac.data.CATEGORY_MINE
import com.littlewords.aac.data.CustomWordInput
import com.littlewords.aac.data.RecentSentence
import com.littlewords.aac.data.SymbolKind
import com.littlewords.aac.speech.SpeechController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class Screen { Welcome, Board, Parent }

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    val speech = SpeechController(application)

    val categories: List<BoardCategory>
        get() {
            val builtIn = BoardContent.categories.filter {
                it.id != CATEGORY_MINE && (it.id !in BoardContent.hideableCategoryIds || it.id !in settings.hiddenCategories)
            }
            val mine = BoardContent.categories.first { it.id == CATEGORY_MINE }
            return builtIn + customCategories + mine
        }

    var screen by mutableStateOf(if (repository.loadSettings().welcomeSeen) Screen.Board else Screen.Welcome)
        private set
    var settings by mutableStateOf(repository.loadSettings())
        private set
    var customWords by mutableStateOf(repository.loadCustomWords())
        private set
    var customCategories by mutableStateOf(repository.loadCustomCategories())
        private set
    var wordCategoryOverrides by mutableStateOf(repository.loadWordCategoryOverrides())
        private set
    var lastBackupTime by mutableStateOf(repository.loadLastBackupTime())
        private set
    private var backupTipSeen by mutableStateOf(repository.loadBackupTipSeen())
    var showGate by mutableStateOf(false)
        private set
    var selectedCategoryId by mutableStateOf(CATEGORY_CORE)
        private set
    var quickCoreActive by mutableStateOf(false)
        private set
    val showQuickCore: Boolean
        get() = quickCoreActive || (selectedCategoryId != CATEGORY_CORE && selectedCategoryId != CATEGORY_ALL)
    val showBackupTip: Boolean
        get() = settings.welcomeSeen && !backupTipSeen && lastBackupTime == null
    val selectedCategory: BoardCategory?
        get() = categories.firstOrNull { it.id == selectedCategoryId }
    var sentence by mutableStateOf(listOf<AacSymbol>())
        private set
    private val undoStack = mutableStateListOf<List<AacSymbol>>()
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    var recentSentences by mutableStateOf(repository.loadRecentSentences())
        private set

    init {
        applySpeechSettings()
    }

    private fun withMovedCategory(symbol: AacSymbol): AacSymbol {
        val categoryId = wordCategoryOverrides[symbol.id] ?: return symbol
        return symbol.copy(categoryId = categoryId)
    }

    fun allWords(): List<AacSymbol> =
        BoardContent.all.map(::withMovedCategory) + customWords

    fun allSymbols(): List<AacSymbol> =
        allWords().filterNot { settings.hides(it) }

    fun wordsInCategory(categoryId: String): List<AacSymbol> =
        allWords().filter { it.categoryId == categoryId }

    fun selectedSymbols(): List<AacSymbol> {
        val categoryId = if (quickCoreActive) CATEGORY_CORE else selectedCategoryId
        return when (categoryId) {
            CATEGORY_ALL -> allSymbols()
            CATEGORY_MINE -> customWords.filter { it.categoryId == CATEGORY_MINE }
            else -> allSymbols().filter { it.categoryId == categoryId }
        }
    }

    private fun applySpeechSettings() {
        speech.configure(settings.speechRate, settings.speechPitch, settings.voiceName)
    }

    private fun persistSettings(updated: AppSettings) {
        settings = updated
        repository.saveSettings(updated)
        applySpeechSettings()
    }

    fun finishWelcome() {
        persistSettings(settings.copy(welcomeSeen = true))
        screen = Screen.Board
    }

    fun dismissBackupTip() {
        if (backupTipSeen) return
        backupTipSeen = true
        repository.saveBackupTipSeen()
    }

    fun showWelcomeAgain() {
        persistSettings(settings.copy(welcomeSeen = false))
        screen = Screen.Welcome
    }

    fun openGate() {
        showGate = true
    }

    fun dismissGate() {
        showGate = false
    }

    fun unlockParent() {
        showGate = false
        screen = Screen.Parent
    }

    fun closeParent() {
        showGate = false
        screen = Screen.Board
    }

    fun selectCategory(categoryId: String) {
        selectedCategoryId = categoryId
        quickCoreActive = false
    }

    fun toggleQuickCore() {
        quickCoreActive = !quickCoreActive
    }

    fun onSymbolTapped(symbol: AacSymbol) {
        if (symbol.kind == SymbolKind.Phrase) {
            speech.speak(symbol.spoken)
            rememberRecent(listOf(symbol))
            return
        }
        if (sentence.size >= MAX_SENTENCE) return
        changeSentence(sentence + symbol)
        if (settings.autoSpeakEachWord) {
            speech.speak(symbol.spoken)
        }
    }

    fun speakSentence() {
        val text = sentence.joinToString(" ") { it.spoken }
        if (text.isBlank()) return
        speech.speak(text)
        rememberRecent(sentence)
    }

    fun stopSpeech() {
        speech.stop()
    }

    fun removeWordAt(index: Int) {
        if (index in sentence.indices) {
            changeSentence(sentence.toMutableList().also { it.removeAt(index) })
        }
    }

    fun backspace() {
        if (sentence.isNotEmpty()) {
            changeSentence(sentence.dropLast(1))
        }
    }

    fun clearSentence() {
        if (sentence.isNotEmpty()) {
            changeSentence(emptyList())
        }
    }

    fun undo() {
        val previous = undoStack.removeLastOrNull() ?: return
        sentence = previous
    }

    fun useRecentSentence(recent: RecentSentence) {
        changeSentence(recent.words)
        speech.speak(recent.spoken)
    }

    private fun changeSentence(updated: List<AacSymbol>) {
        if (updated == sentence) return
        undoStack.add(sentence)
        if (undoStack.size > MAX_UNDO) undoStack.removeAt(0)
        sentence = updated
    }

    private fun rememberRecent(words: List<AacSymbol>) {
        if (words.isEmpty()) return
        val entry = RecentSentence(words)
        val updated = (listOf(entry) + recentSentences.filterNot { it.spoken == entry.spoken })
            .take(MAX_RECENT)
        if (updated == recentSentences) return
        recentSentences = updated
        repository.saveRecentSentences(updated)
    }

    fun setSpeechRate(value: Float) {
        persistSettings(settings.copy(speechRate = value))
    }

    fun setSpeechPitch(value: Float) {
        persistSettings(settings.copy(speechPitch = value))
    }

    fun setVoice(name: String?) {
        persistSettings(settings.copy(voiceName = name))
    }

    fun setAutoSpeakEachWord(enabled: Boolean) {
        persistSettings(settings.copy(autoSpeakEachWord = enabled))
    }

    fun setBigButtons(enabled: Boolean) {
        persistSettings(settings.copy(bigButtons = enabled))
    }

    fun setFullBoardView(enabled: Boolean) {
        persistSettings(settings.copy(fullBoardView = enabled))
    }

    fun setCategoryHidden(categoryId: String, hidden: Boolean) {
        if (categoryId !in BoardContent.hideableCategoryIds) return
        val hiddenCategories =
            if (hidden) settings.hiddenCategories + categoryId else settings.hiddenCategories - categoryId
        persistSettings(settings.copy(hiddenCategories = hiddenCategories))
        if (hidden && selectedCategoryId == categoryId) {
            selectedCategoryId = categories.firstOrNull { it.id in BoardContent.hideableCategoryIds }?.id
                ?: CATEGORY_ALL
            quickCoreActive = false
        }
    }

    fun setWordHidden(wordId: String, hidden: Boolean) {
        if (wordId !in BoardContent.builtInIds) return
        val hiddenWords = if (hidden) settings.hiddenWords + wordId else settings.hiddenWords - wordId
        persistSettings(settings.copy(hiddenWords = hiddenWords))
    }

    fun showAllBoardWords() {
        persistSettings(settings.copy(hiddenCategories = emptySet(), hiddenWords = emptySet()))
    }

    fun saveCustomCategory(id: String?, title: String, emoji: String) {
        val cleanTitle = title.trim().take(24)
        val cleanEmoji = emoji.trim().ifEmpty { "📁" }
        if (cleanTitle.isEmpty()) return
        if (customCategories.any { it.id != id && it.title.equals(cleanTitle, ignoreCase = true) }) return
        if (id == null) {
            val updated = customCategories + BoardCategory("cat_${UUID.randomUUID()}", cleanTitle, cleanEmoji)
            customCategories = updated
            repository.saveCustomCategories(updated)
        } else {
            val index = customCategories.indexOfFirst { it.id == id }
            if (index < 0) return
            val updated = customCategories.toMutableList().also {
                it[index] = BoardCategory(id, cleanTitle, cleanEmoji)
            }
            customCategories = updated
            repository.saveCustomCategories(updated)
        }
    }

    fun moveCustomCategory(categoryId: String, up: Boolean) {
        val index = customCategories.indexOfFirst { it.id == categoryId }
        if (index < 0) return
        val target = if (up) index - 1 else index + 1
        if (target !in customCategories.indices) return
        val updated = customCategories.toMutableList()
        val category = updated.removeAt(index)
        updated.add(target, category)
        customCategories = updated
        repository.saveCustomCategories(updated)
    }

    fun deleteCustomCategory(categoryId: String) {
        if (customCategories.none { it.id == categoryId }) return
        val updatedCategories = customCategories.filterNot { it.id == categoryId }
        customCategories = updatedCategories
        repository.saveCustomCategories(updatedCategories)
        if (categoryId in wordCategoryOverrides.values) {
            val updatedOverrides = wordCategoryOverrides.filterValues { it != categoryId }
            wordCategoryOverrides = updatedOverrides
            repository.saveWordCategoryOverrides(updatedOverrides)
        }
        if (customWords.any { it.categoryId == categoryId }) {
            val updatedWords = customWords.map {
                if (it.categoryId == categoryId) it.copy(categoryId = CATEGORY_MINE) else it
            }
            customWords = updatedWords
            repository.saveCustomWords(updatedWords)
        }
        if (selectedCategoryId == categoryId) {
            selectedCategoryId = CATEGORY_ALL
            quickCoreActive = false
        }
    }

    fun assignWordToCategory(wordId: String, categoryId: String) {
        if (customCategories.none { it.id == categoryId }) return
        if (wordId in BoardContent.builtInIds) {
            if (wordCategoryOverrides[wordId] == categoryId) return
            val updated = wordCategoryOverrides + (wordId to categoryId)
            wordCategoryOverrides = updated
            repository.saveWordCategoryOverrides(updated)
            if (wordId in settings.hiddenWords) {
                persistSettings(settings.copy(hiddenWords = settings.hiddenWords - wordId))
            }
            return
        }
        val index = customWords.indexOfFirst { it.id == wordId }
        if (index < 0 || customWords[index].categoryId == categoryId) return
        val updated = customWords.toMutableList().also {
            it[index] = it[index].copy(categoryId = categoryId)
        }
        customWords = updated
        repository.saveCustomWords(updated)
    }

    fun resetWordCategory(wordId: String) {
        if (wordId in BoardContent.builtInIds) {
            if (wordId !in wordCategoryOverrides) return
            val updated = wordCategoryOverrides - wordId
            wordCategoryOverrides = updated
            repository.saveWordCategoryOverrides(updated)
            return
        }
        val index = customWords.indexOfFirst { it.id == wordId }
        if (index < 0 || customWords[index].categoryId == CATEGORY_MINE) return
        val updated = customWords.toMutableList().also {
            it[index] = it[index].copy(categoryId = CATEGORY_MINE)
        }
        customWords = updated
        repository.saveCustomWords(updated)
    }

    fun resetVoiceSettings() {
        val defaults = AppSettings()
        persistSettings(
            settings.copy(
                speechRate = defaults.speechRate,
                speechPitch = defaults.speechPitch,
                voiceName = defaults.voiceName
            )
        )
    }

    fun speakTest() {
        speech.speak("Hello! This is the voice of Learning Words.")
    }

    fun saveCustomWord(input: CustomWordInput) {
        val label = input.label.trim()
        if (label.isEmpty()) return
        val spoken = input.spoken.trim().ifEmpty { label }
        val existingIndex = input.id?.let { id -> customWords.indexOfFirst { it.id == id } } ?: -1
        val old = if (existingIndex >= 0) customWords[existingIndex] else null
        val id = input.id ?: "custom_${UUID.randomUUID()}"
        val saved = AacSymbol(
            id = id,
            label = label,
            emoji = input.emoji.ifBlank { "⭐" },
            spoken = spoken,
            categoryId = customCategories.firstOrNull { it.id == input.categoryId }?.id ?: CATEGORY_MINE,
            kind = if (input.speakImmediately) SymbolKind.Phrase else SymbolKind.Word,
            photoPath = input.photoPath
        )
        val updated = if (existingIndex >= 0) {
            customWords.toMutableList().also { it[existingIndex] = saved }
        } else {
            customWords + saved
        }
        customWords = updated
        repository.saveCustomWords(updated)
        if (old != null && old.photoPath != saved.photoPath) {
            repository.deletePhoto(old.photoPath)
        }
    }

    fun deleteCustomWord(id: String) {
        val removed = customWords.firstOrNull { it.id == id } ?: return
        val updated = customWords.filterNot { it.id == id }
        customWords = updated
        repository.saveCustomWords(updated)
        repository.deletePhoto(removed.photoPath)
        sentence = sentence.filterNot { it.id == id }
    }

    fun importPhoto(uri: Uri, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching { repository.importPhoto(uri) }.getOrNull()
            }
            onResult(path)
        }
    }

    fun discardPhoto(path: String?) {
        if (path.isNullOrBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.deletePhoto(path)
        }
    }

    fun exportBackup(uri: Uri, onResult: (Result<BackupStats>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    repository.exportBackup(uri, settings, customWords, customCategories, wordCategoryOverrides)
                }
            }
            result.onSuccess { lastBackupTime = repository.loadLastBackupTime() }
            onResult(result)
        }
    }

    fun exportBackupToDownloads(onResult: (Result<BackupStats>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    repository.exportBackupToDownloads(settings, customWords, customCategories, wordCategoryOverrides)
                }
            }
            result.onSuccess { lastBackupTime = repository.loadLastBackupTime() }
            onResult(result)
        }
    }

    fun previewBackup(uri: Uri, onResult: (Result<BackupPreview>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { repository.previewBackup(uri) }
            }
            onResult(result)
        }
    }

    fun importBackup(uri: Uri, onResult: (Result<BackupStats>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { repository.importBackup(uri) }
            }
            result.onSuccess { backup ->
                settings = backup.settings
                customWords = backup.words
                customCategories = backup.categories
                wordCategoryOverrides = backup.wordCategories
                backupTipSeen = true
                repository.saveBackupTipSeen()
                quickCoreActive = false
                if (categories.none { it.id == selectedCategoryId }) {
                    selectedCategoryId = CATEGORY_ALL
                }
                sentence = emptyList()
                undoStack.clear()
                applySpeechSettings()
            }
            onResult(result.map { it.stats })
        }
    }

    fun onResume() {
        speech.retryIfUnavailable()
    }

    override fun onCleared() {
        speech.shutdown()
        super.onCleared()
    }

    private companion object {
        const val MAX_SENTENCE = 12
        const val MAX_UNDO = 10
        const val MAX_RECENT = 5
    }
}
