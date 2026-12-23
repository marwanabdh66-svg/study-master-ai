package com.studymaster.ai.learning

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Optional on-device Arabic speech output. Device TTS data and Arabic voice
 * availability depend on the Android build and installed speech engines.
 */
class ArabicSpeechController(context: Context) : TextToSpeech.OnInitListener {
    private var engine: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    @Volatile private var ready = false
    @Volatile private var arabicAvailable = false

    override fun onInit(status: Int) {
        val activeEngine = engine
        if (status != TextToSpeech.SUCCESS || activeEngine == null) {
            arabicAvailable = false
            ready = false
            return
        }
        val languageResult = activeEngine.setLanguage(Locale("ar"))
        arabicAvailable = languageResult != TextToSpeech.LANG_MISSING_DATA &&
            languageResult != TextToSpeech.LANG_NOT_SUPPORTED
        ready = arabicAvailable
    }

    fun speakArabic(text: String): Boolean {
        if (!ready || !arabicAvailable || text.isBlank()) return false
        return engine?.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "study-master-arabic-${System.currentTimeMillis()}"
        ) == TextToSpeech.SUCCESS
    }

    fun isArabicVoiceReady(): Boolean = ready && arabicAvailable

    fun shutdown() {
        ready = false
        arabicAvailable = false
        val activeEngine = engine
        engine = null
        activeEngine?.stop()
        activeEngine?.shutdown()
    }
}
