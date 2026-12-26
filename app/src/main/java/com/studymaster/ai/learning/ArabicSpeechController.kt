package com.studymaster.ai.learning

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

data class ArabicVoiceOption(
    val name: String,
    val label: String,
    val quality: Int,
    val localeTag: String
)

/**
 * Lazily initializes Android's installed TTS engine and exposes its available Arabic voices.
 */
class ArabicSpeechController(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("study_master_speech", Context.MODE_PRIVATE)
    private var engine: TextToSpeech? = null
    @Volatile private var initializationStarted = false
    @Volatile private var ready = false
    @Volatile private var arabicAvailable = false
    @Volatile private var pendingSpeech: String? = null
    @Volatile private var voicesCallback: ((List<ArabicVoiceOption>) -> Unit)? = null

    override fun onInit(status: Int) {
        val activeEngine = engine
        if (status != TextToSpeech.SUCCESS || activeEngine == null) {
            arabicAvailable = false
            ready = false
            pendingSpeech = null
            voicesCallback?.invoke(emptyList())
            voicesCallback = null
            return
        }
        val languageResult = activeEngine.setLanguage(Locale("ar"))
        arabicAvailable = languageResult != TextToSpeech.LANG_MISSING_DATA &&
            languageResult != TextToSpeech.LANG_NOT_SUPPORTED
        ready = arabicAvailable
        applySavedVoice(activeEngine)
        publishArabicVoices(activeEngine)
        val queued = pendingSpeech
        pendingSpeech = null
        if (ready && !queued.isNullOrBlank()) speakWithEngine(activeEngine, queued)
    }

    @Synchronized
    fun loadArabicVoices(callback: (List<ArabicVoiceOption>) -> Unit) {
        val activeEngine = engine
        if (activeEngine != null && ready) {
            callback(getArabicVoiceOptions(activeEngine))
            return
        }
        voicesCallback = callback
        if (!initializationStarted) {
            initializationStarted = true
            engine = TextToSpeech(appContext, this)
        }
    }

    @Synchronized
    fun selectArabicVoice(name: String): Boolean {
        val activeEngine = engine ?: return false
        val voice = activeEngine.voices?.firstOrNull { it.name == name && it.locale.language == "ar" } ?: return false
        val result = activeEngine.setVoice(voice)
        if (result == TextToSpeech.SUCCESS) preferences.edit().putString("selected_arabic_voice", name).apply()
        return result == TextToSpeech.SUCCESS
    }

    @Synchronized
    fun previewArabicVoice(name: String): Boolean {
        val activeEngine = engine ?: return false
        if (!selectArabicVoice(name)) return false
        return speakWithEngine(activeEngine, "مرحباً، هذا مثال على الصوت العربي المختار. يسعدني أن أساعدك في التعلم.")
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
        return speakWithEngine(activeEngine, text)
    }

    @Synchronized
    fun stopSpeaking() {
        engine?.stop()
        pendingSpeech = null
    }

    fun speechRate(): Float = preferences.getFloat("speech_rate", 1.0f)

    fun speechPitch(): Float = preferences.getFloat("speech_pitch", 1.0f)

    @Synchronized
    fun setSpeechRate(value: Float): Boolean {
        val safeValue = value.coerceIn(0.75f, 1.35f)
        preferences.edit().putFloat("speech_rate", safeValue).apply()
        return engine?.setSpeechRate(safeValue) == TextToSpeech.SUCCESS
    }

    @Synchronized
    fun setSpeechPitch(value: Float): Boolean {
        val safeValue = value.coerceIn(0.8f, 1.25f)
        preferences.edit().putFloat("speech_pitch", safeValue).apply()
        return engine?.setPitch(safeValue) == TextToSpeech.SUCCESS
    }

    fun isArabicVoiceReady(): Boolean = ready && arabicAvailable

    fun selectedArabicVoiceName(): String? = preferences.getString("selected_arabic_voice", null)

    private fun speakWithEngine(activeEngine: TextToSpeech, text: String): Boolean {
        activeEngine.setSpeechRate(speechRate())
        activeEngine.setPitch(speechPitch())
        return activeEngine.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "study-master-arabic-${System.currentTimeMillis()}"
        ) == TextToSpeech.SUCCESS
    }

    private fun applySavedVoice(activeEngine: TextToSpeech) {
        val savedName = preferences.getString("selected_arabic_voice", null) ?: return
        activeEngine.voices?.firstOrNull { it.name == savedName && it.locale.language == "ar" }?.let {
            activeEngine.setVoice(it)
        }
    }

    private fun publishArabicVoices(activeEngine: TextToSpeech) {
        voicesCallback?.invoke(getArabicVoiceOptions(activeEngine))
        voicesCallback = null
    }

    private fun getArabicVoiceOptions(activeEngine: TextToSpeech): List<ArabicVoiceOption> =
        activeEngine.voices.orEmpty()
            .filter { it.locale.language == "ar" }
            .distinctBy { it.name }
            .sortedWith(compareByDescending<Voice> { it.quality }.thenBy { it.locale.country }.thenBy { it.name })
            .mapIndexed { index, voice ->
                val regionName = when (voice.locale.country.uppercase(Locale.ROOT)) {
                    "YE" -> "اليمن"
                    "SA" -> "السعودية"
                    "EG" -> "مصر"
                    "AE" -> "الإمارات"
                    "JO" -> "الأردن"
                    "LB" -> "لبنان"
                    "MA" -> "المغرب"
                    "KW" -> "الكويت"
                    "QA" -> "قطر"
                    "BH" -> "البحرين"
                    "OM" -> "عُمان"
                    "IQ" -> "العراق"
                    "DZ" -> "الجزائر"
                    "TN" -> "تونس"
                    else -> voice.locale.getDisplayName(Locale("ar"))
                }
                val qualityLabel = if (voice.quality >= Voice.QUALITY_HIGH) "جودة عالية" else "جودة قياسية"
                ArabicVoiceOption(
                    name = voice.name,
                    label = "العربية • ${regionName} • ${qualityLabel}",
                    quality = voice.quality,
                    localeTag = voice.locale.toLanguageTag()
                )
            }

    @Synchronized
    fun shutdown() {
        ready = false
        arabicAvailable = false
        pendingSpeech = null
        voicesCallback = null
        val activeEngine = engine
        engine = null
        activeEngine?.stop()
        activeEngine?.shutdown()
    }
}
