package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.db.BibleVerseEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class TtsUiState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeVerseNumber: Int? = null,
    val activeLabel: String = "",
    val speechRate: Float = 0.88f,
    val autoDuckWorship: Boolean = true,
    val preferMaleVoice: Boolean = true,
    val activeVoiceLabel: String = "",
    val errorMessage: String? = null
)

/**
 * On-device Android TextToSpeech manager that reads Scripture verses or morning devotionals
 * aloud ON TOP OF background worship music, automatically ducking the worship volume while speaking.
 * Prefers a calm, offline male Russian/Ukrainian voice when available.
 */
class ScriptureTtsManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var verseQueue: List<BibleVerseEntity> = emptyList()
    private var queueIndex: Int = 0
    private var readingChapterMode: Boolean = false
    private var lastLangCode: String = "ru"

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    init {
        initEngine()
    }

    private fun initEngine() {
        tts = TextToSpeech(context.applicationContext) { status ->
            val ok = status == TextToSpeech.SUCCESS
            if (ok) {
                applyLanguageAndVoice(lastLangCode)
                tts?.setSpeechRate(_state.value.speechRate)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (_state.value.autoDuckWorship) {
                            WorshipAudioController.setDucking(context, true)
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        if (readingChapterMode && queueIndex + 1 < verseQueue.size) {
                            queueIndex++
                            speakCurrentQueuedVerse()
                        } else {
                            finishSpeaking()
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        finishSpeaking("Ошибка озвучки текста")
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        finishSpeaking("Не удалось озвучить отрывок (код $errorCode)")
                    }
                })
            }
            _state.update {
                it.copy(
                    isReady = ok,
                    errorMessage = if (ok) null else "Движок синтеза речи недоступен на устройстве"
                )
            }
        }
    }

    private fun applyLanguageAndVoice(langCode: String) {
        val engine = tts ?: return
        lastLangCode = langCode
        val normalized = langCode.lowercase()
        val targetLangPrefix = when {
            normalized.startsWith("en") -> "en"
            normalized.startsWith("uk") -> "uk"
            else -> "ru"
        }
        val locale = when (targetLangPrefix) {
            "en" -> Locale.US
            "uk" -> Locale.forLanguageTag("uk-UA")
            else -> Locale.forLanguageTag("ru-RU")
        }

        val result = engine.setLanguage(locale)
        val effectiveLangPrefix = if (
            result == TextToSpeech.LANG_MISSING_DATA ||
            result == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            if (targetLangPrefix == "uk") {
                val ruRes = engine.setLanguage(Locale.forLanguageTag("ru-RU"))
                if (ruRes == TextToSpeech.LANG_MISSING_DATA || ruRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.getDefault())
                    Locale.getDefault().language.lowercase()
                } else {
                    "ru"
                }
            } else {
                engine.setLanguage(Locale.getDefault())
                Locale.getDefault().language.lowercase()
            }
        } else {
            targetLangPrefix
        }

        val preferMale = _state.value.preferMaleVoice
        val bestVoice = selectBestVoice(engine, effectiveLangPrefix, preferMale)
        if (bestVoice != null) {
            runCatching { engine.voice = bestVoice }
            val explicitMale = isLikelyMaleVoice(bestVoice)
            val pitch = when {
                preferMale && explicitMale -> 0.94f
                preferMale -> 0.86f
                else -> 0.98f
            }
            engine.setPitch(pitch)
            val label = when {
                preferMale && explicitMale -> "Мужской спокойный"
                preferMale -> "Смягчённый мужской тон"
                else -> "Стандартный голос"
            }
            _state.update { it.copy(activeVoiceLabel = label) }
        } else {
            engine.setPitch(if (preferMale) 0.86f else 0.98f)
            _state.update {
                it.copy(
                    activeVoiceLabel = if (preferMale) "Смягчённый мужской тон" else "Стандартный голос"
                )
            }
        }
        engine.setSpeechRate(_state.value.speechRate)
    }

    private fun selectBestVoice(
        engine: TextToSpeech,
        langPrefix: String,
        preferMale: Boolean
    ): Voice? {
        val allVoices = runCatching { engine.voices }.getOrNull().orEmpty()
        val matching = allVoices.filter { v ->
            v.locale?.language?.lowercase()?.startsWith(langPrefix) == true
        }
        if (matching.isEmpty()) return null

        return matching.maxByOrNull { v ->
            var score = 0
            // Strongly prefer offline voices so reading works without internet
            if (!v.isNetworkConnectionRequired) score += 200 else score -= 50
            // Prefer higher natural quality
            score += when {
                v.quality >= Voice.QUALITY_VERY_HIGH -> 100
                v.quality >= Voice.QUALITY_HIGH -> 70
                v.quality >= Voice.QUALITY_NORMAL -> 30
                else -> 0
            }
            // Prefer less latency
            if (v.latency <= Voice.LATENCY_NORMAL) score += 15

            val nameLower = v.name.lowercase()
            // Bonus for natural neural/wavenet/network-less modern voices
            if (nameLower.contains("neural") || nameLower.contains("natural") || nameLower.contains("wavenet")) {
                score += 45
            }
            if (preferMale) {
                if (isLikelyMaleVoice(v)) score += 180
                if (isLikelyFemaleVoice(v)) score -= 120
            }
            score
        }
    }

    private fun isLikelyMaleVoice(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        val maleTokens = listOf(
            "male", "man", "rud", "ruf", "rur", "rus", "rxc", "rxd", "rxe",
            "pavel", "dmitry", "dmitri", "dmytro", "yuri", "yury", "sergey", "sergei",
            "maxim", "maksym", "alexander", "aleksandr", "ivan", "nikolai", "nicolai",
            "oleg", "igor", "andrey", "andrii", "anton", "artem", "taras", "ostap",
            "bogdan", "bohdan", "vasyl", "petro", "victor", "viktor", "vladimir", "volodymyr"
        )
        return maleTokens.any { token ->
            if (token.length <= 3) name.contains("-$token-") || name.endsWith("-$token") || name.contains("_$token")
            else name.contains(token)
        } && !isLikelyFemaleVoice(voice)
    }

    private fun isLikelyFemaleVoice(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        val femaleTokens = listOf(
            "female", "woman", "rue", "ruc", "rug", "sfg",
            "irina", "elena", "anna", "katya", "kate", "maria", "mila", "daria",
            "oksana", "natasha", "olga", "victoria", "vika", "svetlana", "yulia",
            "sofia", "kateryna", "olena", "nadiya", "lesya", "marina", "alyona"
        )
        return femaleTokens.any { token ->
            if (token.length <= 3) name.contains("-$token-") || name.endsWith("-$token") || name.contains("_$token")
            else name.contains(token)
        }
    }

    fun readChapter(verses: List<BibleVerseEntity>, startFromVerse: Int = 1, langCode: String = "ru") {
        if (verses.isEmpty()) return
        if (!_state.value.isReady) {
            _state.update { it.copy(errorMessage = "Озвучка (TTS) ещё запускается или не установлена") }
            return
        }
        applyLanguageAndVoice(langCode)
        verseQueue = verses
        val idx = verses.indexOfFirst { it.verse >= startFromVerse }
        queueIndex = if (idx >= 0) idx else 0
        readingChapterMode = true
        _state.update { it.copy(isSpeaking = true, errorMessage = null, activeLabel = "Чтение главы") }
        speakCurrentQueuedVerse()
    }

    fun speakSingle(text: String, label: String, langCode: String = "ru") {
        if (text.isBlank()) return
        if (!_state.value.isReady) {
            _state.update { it.copy(errorMessage = "Озвучка (TTS) недоступна на устройстве") }
            return
        }
        applyLanguageAndVoice(langCode)
        readingChapterMode = false
        verseQueue = emptyList()
        _state.update {
            it.copy(
                isSpeaking = true,
                activeVerseNumber = null,
                activeLabel = label,
                errorMessage = null
            )
        }
        if (_state.value.autoDuckWorship) {
            WorshipAudioController.setDucking(context, true)
        }
        tts?.setSpeechRate(_state.value.speechRate)
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f) }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "single_${System.currentTimeMillis()}")
    }

    fun skipNextVerse() {
        if (readingChapterMode && queueIndex + 1 < verseQueue.size) {
            queueIndex++
            speakCurrentQueuedVerse()
        }
    }

    fun skipPrevVerse() {
        if (readingChapterMode && queueIndex - 1 >= 0) {
            queueIndex--
            speakCurrentQueuedVerse()
        }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.65f, 1.5f)
        _state.update { it.copy(speechRate = clamped) }
        tts?.setSpeechRate(clamped)
    }

    fun setPreferMaleVoice(preferMale: Boolean) {
        _state.update { it.copy(preferMaleVoice = preferMale) }
        if (_state.value.isReady) {
            applyLanguageAndVoice(lastLangCode)
        }
    }

    fun setAutoDuckWorship(enabled: Boolean) {
        _state.update { it.copy(autoDuckWorship = enabled) }
        if (_state.value.isSpeaking) {
            WorshipAudioController.setDucking(context, enabled)
        }
    }

    fun stop() {
        readingChapterMode = false
        tts?.stop()
        finishSpeaking()
    }

    private fun speakCurrentQueuedVerse() {
        val verse = verseQueue.getOrNull(queueIndex) ?: run {
            finishSpeaking()
            return
        }
        _state.update {
            it.copy(
                isSpeaking = true,
                activeVerseNumber = verse.verse,
                activeLabel = "Стих ${verse.verse}"
            )
        }
        if (_state.value.autoDuckWorship) {
            WorshipAudioController.setDucking(context, true)
        }
        tts?.setSpeechRate(_state.value.speechRate)
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f) }
        tts?.speak(verse.text, TextToSpeech.QUEUE_FLUSH, params, "verse_${verse.verse}_${System.currentTimeMillis()}")
    }

    private fun finishSpeaking(error: String? = null) {
        WorshipAudioController.setDucking(context, false)
        _state.update {
            it.copy(
                isSpeaking = false,
                activeVerseNumber = null,
                activeLabel = "",
                errorMessage = error
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun release() {
        WorshipAudioController.setDucking(context, false)
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
