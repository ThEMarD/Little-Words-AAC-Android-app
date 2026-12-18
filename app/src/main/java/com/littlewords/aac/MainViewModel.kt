package com.littlewords.aac

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.littlewords.aac.data.AacSymbol
import com.littlewords.aac.data.AppRepository
import com.littlewords.aac.data.BackupStats
import com.littlewords.aac.data.AppSettings
import com.littlewords.aac.data.BoardCategory
import com.littlewords.aac.data.BoardContent
import com.littlewords.aac.data.CATEGORY_ALL
import com.littlewords.aac.data.CATEGORY_CORE
import com.littlewords.aac.data.CATEGORY_MINE
import com.littlewords.aac.data.CustomWordInput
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
        get() = BoardContent.categories.filter {
            it.id !in BoardContent.hideableCategoryIds || it.id !in settings.hiddenCategories
        }

    var screen by mutableStateOf(if (repository.loadSettings().welcomeSeen) Screen.Board else Screen.Welcome)
        private set
    var settings by mutableStateOf(repository.loadSettings())
        private set
    var customWords by mutableStateOf(repository.loadCustomWords())
        private set
    var lastBackupTime by mutableStateOf(repository.loadLastBackupTime())
        private set
    var showGate by mutableStateOf(false)
        private set
    var selectedCategoryId by mutableStateOf(CATEGORY_CORE)
        private set
    var sentence by mutableStateOf(listOf<AacSymbol>())
        private set

    init {
        applySpeechSettings()
    }

    fun allSymbols(): List<AacSymbol> =
        BoardContent.all.filterNot { settings.hides(it) } + customWords

    fun selectedSymbols(): List<AacSymbol> = when (selectedCategoryId) {
        CATEGORY_ALL -> allSymbols()
        CATEGORY_MINE -> customWords
        else -> BoardContent.symbolsFor(selectedCategoryId).filterNot { settings.hides(it) }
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
    }

    fun onSymbolTapped(symbol: AacSymbol) {
        if (symbol.kind == SymbolKind.Phrase) {
            speech.speak(symbol.spoken)
            return
        }
        if (sentence.size >= MAX_SENTENCE) return
        sentence = sentence + symbol
        if (settings.autoSpeakEachWord) {
            speech.speak(symbol.spoken)
        }
    }

    fun speakSentence() {
        val text = sentence.joinToString(" ") { it.spoken }
        if (text.isBlank()) return
        speech.speak(text)
    }

    fun stopSpeech() {
        speech.stop()
    }

    fun removeWordAt(index: Int) {
        if (index in sentence.indices) {
            sentence = sentence.toMutableList().also { it.removeAt(index) }
        }
    }

    fun backspace() {
        if (sentence.isNotEmpty()) {
            sentence = sentence.dropLast(1)
        }
    }

    fun clearSentence() {
        sentence = emptyList()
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
        speech.speak("Hello! This is the voice of Little Words.")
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
            categoryId = CATEGORY_MINE,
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
                runCatching { repository.exportBackup(uri, settings, customWords) }
            }
            result.onSuccess { lastBackupTime = repository.loadLastBackupTime() }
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
                sentence = emptyList()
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
    }
}
