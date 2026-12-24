package com.studymaster.ai.learning

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

/**
 * On-device bilingual speech output. Availability depends on installed Android
 * speech data; this controller never downloads voices or claims guaranteed offline TTS.
 */
class BilingualSpeechController(context: Context) : TextToSpeech.OnInitListener {
    private val requestIds = AtomicLong(0L)
    @Volatile private var engine: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    @Volatile private var initialized = false
    @Volatile private var arabicAvailable = false
    @Volatile private var englishAvailable = false
    @Volatile private var englishUkAvailable = false

    override fun onInit(status: Int) {
        val active = engine
        if (status != TextToSpeech.SUCCESS || active == null) {
            initialized = false
            arabicAvailable = false
            englishAvailable = false
            englishUkAvailable = false
            return
        }
        arabicAvailable = isSupported(active.isLanguageAvailable(Locale.forLanguageTag("ar")))
        englishAvailable = isSupported(active.isLanguageAvailable(Locale.US))
        englishUkAvailable = isSupported(active.isLanguageAvailable(Locale.UK))
        initialized = true
    }

    fun isLanguageAvailable(languageCode: String): Boolean = when (languageCode.lowercase(Locale.ROOT)) {
        "ar", "ar-ye" -> initialized && arabicAvailable
        "en", "en-us" -> initialized && englishAvailable
        "en-gb" -> initialized && englishUkAvailable
        else -> false
    }

    @Synchronized
    fun speak(text: String, languageCode: String): Boolean {
        if (text.isBlank() || text.length > 20_000 || !initialized) return false
        val normalized = languageCode.lowercase(Locale.ROOT)
        val locale = when (normalized) {
            "ar", "ar-ye" -> if (arabicAvailable) Locale.forLanguageTag("ar") else return false
            "en", "en-us" -> if (englishAvailable) Locale.US else return false
            "en-gb" -> if (englishUkAvailable) Locale.UK else return false
            else -> return false
        }
        val active = engine ?: return false
        val languageResult = active.setLanguage(locale)
        if (!isSupported(languageResult)) return false
        return active.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "study-master-voice-${requestIds.incrementAndGet()}"
        ) == TextToSpeech.SUCCESS
    }

    fun stop() {
        engine?.stop()
    }

    fun shutdown() {
        initialized = false
        arabicAvailable = false
        englishAvailable = false
        englishUkAvailable = false
        val active = engine
        engine = null
        active?.stop()
        active?.shutdown()
    }

    private fun isSupported(result: Int): Boolean =
        result == TextToSpeech.LANG_AVAILABLE ||
            result == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
            result == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
}
