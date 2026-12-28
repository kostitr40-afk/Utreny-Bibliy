package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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
    val speechRate: Float = 0.92f,
    val autoDuckWorship: Boolean = true,
    val errorMessage: String? = null
)

/**
 * On-device Android TextToSpeech manager that reads Scripture verses or morning devotionals
 * aloud ON TOP OF background worship music, automatically ducking the worship volume while speaking.
 */
class ScriptureTtsManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var verseQueue: List<BibleVerseEntity> = emptyList()
    private var queueIndex: Int = 0
    private var readingChapterMode: Boolean = false

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    init {
        initEngine()
    }

    private fun initEngine() {
        tts = TextToSpeech(context.applicationContext) { status ->
            val ok = status == TextToSpeech.SUCCESS
            if (ok) {
                setLanguage("ru")
                tts?.setSpeechRate(_state.value.speechRate)
                tts?.setPitch(0.96f)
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

    private fun setLanguage(langCode: String) {
        val normalized = langCode.lowercase()
        val locale = when {
            normalized.startsWith("en") -> Locale.US
            normalized.startsWith("uk") -> Locale.forLanguageTag("uk-UA")
            else -> Locale.forLanguageTag("ru-RU")
        }
        val result = tts?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fall back to Russian or device default if Ukrainian voice pack isn't installed
            val fallback = if (normalized.startsWith("uk")) {
                tts?.setLanguage(Locale.forLanguageTag("ru-RU"))
            } else {
                TextToSpeech.LANG_NOT_SUPPORTED
            }
            if (fallback == TextToSpeech.LANG_MISSING_DATA || fallback == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.getDefault())
            }
        }
    }

    fun readChapter(verses: List<BibleVerseEntity>, startFromVerse: Int = 1, langCode: String = "ru") {
        if (verses.isEmpty()) return
        if (!_state.value.isReady) {
            _state.update { it.copy(errorMessage = "Озвучка (TTS) ещё запускается или не установлена") }
            return
        }
        setLanguage(langCode)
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
        setLanguage(langCode)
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
