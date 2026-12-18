package com.littlewords.aac.data

const val CATEGORY_ALL = "all"
const val CATEGORY_CORE = "core"
const val CATEGORY_PHRASES = "phrases"
const val CATEGORY_NEEDS = "needs"
const val CATEGORY_FEELINGS = "feelings"
const val CATEGORY_PEOPLE = "people"
const val CATEGORY_FOOD = "food"
const val CATEGORY_PLAY = "play"
const val CATEGORY_ROUTINES = "routines"
const val CATEGORY_MINE = "mine"

object BoardContent {

    val categories: List<BoardCategory> = listOf(
        BoardCategory(CATEGORY_ALL, "Full board", "🗂️"),
        BoardCategory(CATEGORY_CORE, "Core words", "🗣️"),
        BoardCategory(CATEGORY_PHRASES, "Quick phrases", "💬"),
        BoardCategory(CATEGORY_NEEDS, "Needs", "🙋"),
        BoardCategory(CATEGORY_FEELINGS, "Feelings", "💛"),
        BoardCategory(CATEGORY_PEOPLE, "People & pets", "👪"),
        BoardCategory(CATEGORY_FOOD, "Food & drink", "🍎"),
        BoardCategory(CATEGORY_PLAY, "Play", "🧸"),
        BoardCategory(CATEGORY_ROUTINES, "Routines", "🌙"),
        BoardCategory(CATEGORY_MINE, "My words", "⭐")
    )

    private fun words(categoryId: String, vararg entries: Pair<String, String>): List<AacSymbol> =
        entries.mapIndexed { index, (label, emoji) ->
            AacSymbol(
                id = "${categoryId}_$index",
                label = label,
                emoji = emoji,
                spoken = label,
                categoryId = categoryId,
                kind = SymbolKind.Word
            )
        }

    private fun phrases(vararg entries: Pair<String, String>): List<AacSymbol> =
        entries.mapIndexed { index, (label, emoji) ->
            AacSymbol(
                id = "phrase_$index",
                label = label,
                emoji = emoji,
                spoken = label,
                categoryId = CATEGORY_PHRASES,
                kind = SymbolKind.Phrase
            )
        }

    private val coreWords = words(
        CATEGORY_CORE,
        "me" to "🙋", "you" to "👉", "my" to "👋", "want" to "🤲",
        "more" to "➕", "all done" to "✅", "go" to "🟢", "stop" to "✋",
        "help" to "🆘", "it" to "👆", "this" to "👇", "yes" to "👍",
        "no" to "👎", "please" to "🙏", "thank you" to "💐", "look" to "👀",
        "again" to "🔁", "up" to "⬆️", "down" to "⬇️", "in" to "📥",
        "out" to "📤", "on" to "🔛", "off" to "🔕", "open" to "🔓",
        "close" to "🔒", "give" to "🤝", "like" to "❤️", "need" to "🙌",
        "get" to "🫴", "put" to "📦", "where" to "❓", "what" to "🤔",
        "who" to "🧑", "here" to "📍", "there" to "➡️", "mine" to "🎒",
        "some" to "🤏", "big" to "🐘", "small" to "🐜", "no more" to "🚫",
        "can" to "💪", "can't" to "❌", "see" to "👁️", "say" to "🗣️",
        "finished" to "🏁", "make" to "🛠️"
    )

    private val quickPhrases = phrases(
        "I want a drink" to "🥤",
        "I need the toilet" to "🚽",
        "I want more" to "➕",
        "I don't like it" to "👎",
        "I like it" to "❤️",
        "I need help" to "🆘",
        "I'm hungry" to "🍽️",
        "I'm tired" to "😴",
        "I feel sick" to "🤒",
        "Stop it" to "✋",
        "My turn" to "🙋",
        "Your turn" to "👉",
        "Let's go" to "🚶",
        "All done" to "✅",
        "I love you" to "🥰",
        "I want to play" to "🧸",
        "Can I have a hug?" to "🤗",
        "It hurts" to "🤕",
        "I'm scared" to "😨",
        "Look at that" to "👀",
        "Not now" to "⏳",
        "I want to go home" to "🏠"
    )

    private val needsWords = words(
        CATEGORY_NEEDS,
        "drink" to "🥤", "water" to "💧", "food" to "🍽️", "eat" to "😋",
        "hungry" to "🥣", "toilet" to "🚽", "potty" to "🚽", "sleep" to "😴",
        "rest" to "🛌", "hurt" to "🤕", "medicine" to "💊", "doctor" to "🩺",
        "hug" to "🤗", "blanket" to "🧣", "toy" to "🧸", "listen" to "👂",
        "music" to "🎵", "light" to "💡", "dark" to "🌙", "quiet" to "🤫",
        "outside" to "🌳", "home" to "🏠", "car" to "🚗", "bath" to "🛁"
    )

    private val feelingsWords = words(
        CATEGORY_FEELINGS,
        "happy" to "😊", "sad" to "😢", "angry" to "😠", "scared" to "😨",
        "tired" to "😴", "sick" to "🤒", "excited" to "🤩", "calm" to "😌",
        "love" to "🥰", "proud" to "🥳", "worried" to "😟", "bored" to "🥱",
        "funny" to "😂", "surprised" to "😲", "safe" to "🛟", "brave" to "🦁"
    )

    private val peopleWords = words(
        CATEGORY_PEOPLE,
        "mum" to "👩", "dad" to "👨", "baby" to "👶", "grandma" to "👵",
        "grandpa" to "👴", "teacher" to "🧑‍🏫", "friend" to "👫", "brother" to "👦",
        "sister" to "👧", "family" to "👪", "dog" to "🐶", "cat" to "🐱",
        "nurse" to "👩‍⚕️", "everyone" to "👨‍👩‍👧‍👦"
    )

    private val foodWords = words(
        CATEGORY_FOOD,
        "apple" to "🍎", "banana" to "🍌", "bread" to "🍞", "milk" to "🥛",
        "juice" to "🧃", "cheese" to "🧀", "egg" to "🥚", "rice" to "🍚",
        "noodles" to "🍜", "chicken" to "🍗", "carrot" to "🥕", "grapes" to "🍇",
        "strawberry" to "🍓", "orange" to "🍊", "cookie" to "🍪", "cracker" to "🍘",
        "yogurt" to "🥣", "pasta" to "🍝", "pizza" to "🍕", "ice cream" to "🍦"
    )

    private val playWords = words(
        CATEGORY_PLAY,
        "ball" to "⚽", "book" to "📚", "blocks" to "🧱", "bubbles" to "🫧",
        "slide" to "🛝", "park" to "🏞️", "run" to "🏃", "jump" to "🤸",
        "dance" to "💃", "sing" to "🎤", "draw" to "🖍️", "puzzle" to "🧩",
        "train" to "🚂", "bike" to "🚲", "teddy" to "🧸", "sandbox" to "🏖️",
        "swim" to "🏊", "hide and seek" to "🙈", "peekaboo" to "🙌", "phone" to "📱"
    )

    private val routineWords = words(
        CATEGORY_ROUTINES,
        "wake up" to "⏰", "brush teeth" to "🪥", "wash hands" to "🧼", "get dressed" to "👕",
        "shoes" to "👟", "breakfast" to "🌅", "lunch" to "🍱", "dinner" to "🍽️",
        "nap" to "🛏️", "bath time" to "🛁", "pyjamas" to "🩳", "story" to "📖",
        "bedtime" to "🌙", "school" to "🏫", "bus" to "🚌", "hello" to "👋",
        "bye bye" to "🫡", "good night" to "🌛", "sorry" to "🙇", "wait" to "⏳"
    )

    val builtInWords: List<AacSymbol> =
        coreWords + needsWords + feelingsWords + peopleWords + foodWords + playWords + routineWords

    val all: List<AacSymbol> = builtInWords + quickPhrases

    val builtInIds: Set<String> = all.map { it.id }.toSet()

    val hideableCategories: List<BoardCategory> =
        categories.filter { it.id != CATEGORY_ALL && it.id != CATEGORY_MINE }

    val hideableCategoryIds: Set<String> = hideableCategories.map { it.id }.toSet()

    fun symbolsFor(categoryId: String): List<AacSymbol> = all.filter { it.categoryId == categoryId }
}
