package com.littlewords.aac.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import java.util.UUID

data class VoiceOption(
    val name: String,
    val label: String,
    val sublabel: String
)

class SpeechController(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? = null
    private var ready = false
    private var shuttingDown = false
    private var defaultLocale: Locale = Locale.US

    private var rate = 0.85f
    private var pitch = 1.0f
    private var voiceName: String? = null
    private var pendingText: String? = null

    var isReady by mutableStateOf(false)
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var speakingText by mutableStateOf<String?>(null)
        private set
    var unavailable by mutableStateOf(false)
        private set
    var voices by mutableStateOf<List<VoiceOption>>(emptyList())
        private set

    init {
        startEngine()
    }

    private fun startEngine() {
        if (shuttingDown) return
        unavailable = false
        ready = false
        val listener = TextToSpeech.OnInitListener { status -> onInit(status) }
        tts = runCatching { TextToSpeech(appContext, listener) }.getOrNull()
        if (tts == null) {
            mainHandler.post { unavailable = true }
        }
    }

    private fun onInit(status: Int) {
        if (shuttingDown) return
        val engine = tts
        if (status != TextToSpeech.SUCCESS || engine == null) {
            ready = false
            isReady = false
            unavailable = true
            return
        }

        defaultLocale = chooseLocale(engine)
        val languageResult = engine.setLanguage(defaultLocale)
        if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            ready = false
            isReady = false
            unavailable = true
            return
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    isSpeaking = false
                    speakingText = null
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    isSpeaking = false
                    speakingText = null
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                mainHandler.post {
                    isSpeaking = false
                    speakingText = null
                }
            }
        })

        ready = true
        isReady = true
        unavailable = false
        loadVoices(engine)
        applySettings()

        val waiting = pendingText
        pendingText = null
        if (waiting != null) speak(waiting)
    }

    private fun chooseLocale(engine: TextToSpeech): Locale {
        val device = Locale.getDefault()
        if (device.language.equals("en", ignoreCase = true)) {
            return device
        }
        val candidates = listOf(Locale.US, Locale.UK, Locale.ENGLISH)
        for (candidate in candidates) {
            val result = engine.isLanguageAvailable(candidate)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                return candidate
            }
        }
        return Locale.US
    }

    private fun loadVoices(engine: TextToSpeech) {
        val list = runCatching {
            engine.voices
                ?.filter { it.locale.language.equals("en", ignoreCase = true) }
                ?.sortedWith(compareBy({ it.locale.displayName }, { it.name }))
                ?.map { voice -> toOption(voice) }
                .orEmpty()
        }.getOrDefault(emptyList())
        voices = list
    }

    private fun toOption(voice: Voice): VoiceOption {
        val online = if (voice.isNetworkConnectionRequired) " (online)" else ""
        return VoiceOption(
            name = voice.name,
            label = voice.locale.displayName + online,
            sublabel = voice.name
        )
    }

    fun configure(rate: Float, pitch: Float, voiceName: String?) {
        this.rate = rate
        this.pitch = pitch
        this.voiceName = voiceName
        if (ready) applySettings()
    }

    private fun applySettings() {
        val engine = tts ?: return
        engine.setSpeechRate(rate.coerceIn(0.3f, 2.0f))
        engine.setPitch(pitch.coerceIn(0.5f, 1.6f))
        val chosen = voiceName?.let { name -> engine.voices?.firstOrNull { it.name == name } }
        if (chosen != null) {
            engine.setLanguage(chosen.locale)
            engine.setVoice(chosen)
        } else {
            engine.setLanguage(defaultLocale)
        }
    }

    fun speak(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val engine = tts
        if (!ready || engine == null) {
            if (!unavailable) pendingText = clean
            return
        }
        speakingText = clean
        isSpeaking = true
        val utteranceId = UUID.randomUUID().toString()
        val result = engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            isSpeaking = false
            speakingText = null
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        isSpeaking = false
        speakingText = null
    }

    fun retryIfUnavailable() {
        if (!unavailable) return
        runCatching { tts?.shutdown() }
        tts = null
        startEngine()
    }

    fun shutdown() {
        shuttingDown = true
        pendingText = null
        ready = false
        isSpeaking = false
        speakingText = null
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
    }
}
