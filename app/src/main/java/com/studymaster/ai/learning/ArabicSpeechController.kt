package com.studymaster.ai.learning

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Lazily initializes on-device Arabic speech only when the student first requests it,
 * keeping TTS service startup out of the app's first-render path.
 */
class ArabicSpeechController(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var engine: TextToSpeech? = null
    @Volatile private var initializationStarted = false
    @Volatile private var ready = false
    @Volatile private var arabicAvailable = false
    @Volatile private var pendingSpeech: String? = null

    override fun onInit(status: Int) {
        val activeEngine = engine
        if (status != TextToSpeech.SUCCESS || activeEngine == null) {
            arabicAvailable = false
            ready = false
            pendingSpeech = null
            return
        }
        val languageResult = activeEngine.setLanguage(Locale("ar"))
        arabicAvailable = languageResult != TextToSpeech.LANG_MISSING_DATA &&
            languageResult != TextToSpeech.LANG_NOT_SUPPORTED
        ready = arabicAvailable
        val queued = pendingSpeech
        pendingSpeech = null
        if (ready && !queued.isNullOrBlank()) {
            activeEngine.speak(
                queued,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "study-master-arabic-${System.currentTimeMillis()}"
            )
        }
    }

    @Synchronized
    fun speakArabic(text: String): Boolean {
        if (text.isBlank()) return false
        val activeEngine = engine
        if (activeEngine == null) {
            pendingSpeech = text
            if (!initializationStarted) {
                initializationStarted = true
                engine = TextToSpeech(appContext, this)
            }
            return true
        }
        if (!ready || !arabicAvailable) {
            pendingSpeech = text
            return false
        }
        return activeEngine.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "study-master-arabic-${System.currentTimeMillis()}"
        ) == TextToSpeech.SUCCESS
    }

    fun isArabicVoiceReady(): Boolean = ready && arabicAvailable

    @Synchronized
    fun shutdown() {
        ready = false
        arabicAvailable = false
        pendingSpeech = null
        val activeEngine = engine
        engine = null
        activeEngine?.stop()
        activeEngine?.shutdown()
    }
}
