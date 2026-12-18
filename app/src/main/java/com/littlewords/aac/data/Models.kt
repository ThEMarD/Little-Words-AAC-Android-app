package com.littlewords.aac.data

enum class SymbolKind { Word, Phrase }

data class AacSymbol(
    val id: String,
    val label: String,
    val emoji: String = "⭐",
    val spoken: String = label,
    val categoryId: String,
    val kind: SymbolKind = SymbolKind.Word,
    val photoPath: String? = null
)

data class BoardCategory(
    val id: String,
    val title: String,
    val emoji: String
)

data class AppSettings(
    val welcomeSeen: Boolean = false,
    val speechRate: Float = 0.85f,
    val speechPitch: Float = 1.0f,
    val autoSpeakEachWord: Boolean = false,
    val bigButtons: Boolean = false,
    val fullBoardView: Boolean = false,
    val voiceName: String? = null,
    val hiddenCategories: Set<String> = emptySet(),
    val hiddenWords: Set<String> = emptySet()
) {
    fun hides(symbol: AacSymbol): Boolean =
        symbol.categoryId in hiddenCategories || symbol.id in hiddenWords
}

data class RecentSentence(val words: List<AacSymbol>) {
    val spoken: String = words.joinToString(" ") { it.spoken }
}

data class CustomWordInput(
    val id: String? = null,
    val label: String,
    val spoken: String,
    val emoji: String,
    val photoPath: String? = null,
    val speakImmediately: Boolean = false,
    val categoryId: String = CATEGORY_MINE
)
