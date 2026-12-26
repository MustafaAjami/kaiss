package com.qais.poet.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class PoemReciter(context: Context) {

    private val _speakingPoemId = MutableStateFlow<String?>(null)
    val speakingPoemId: StateFlow<String?> = _speakingPoemId.asStateFlow()

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var arabicAvailable: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val arabicLocale = Locale.forLanguageTag("ar")
                val res = engine.setLanguage(arabicLocale)
                arabicAvailable = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                engine.setSpeechRate(0.86f)
                engine.setPitch(0.95f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        _speakingPoemId.value = null
                    }

                    @Suppress("OVERRIDE_DEPRECATION")
                    override fun onError(utteranceId: String?) {
                        _speakingPoemId.value = null
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _speakingPoemId.value = null
                    }
                })
                isReady = true
            }
        }
    }

    /**
     * Toggles recitation for the given poem ID.
     * Returns null on success, or an Arabic feedback message if TTS is unavailable.
     */
    fun toggleSpeak(poemId: String, text: String): String? {
        val engine = tts
        if (!isReady || engine == null) {
            return "محرك الإلقاء الصوتي قيد التهيئة، حاول بعد لحظة 🌙"
        }
        if (_speakingPoemId.value == poemId) {
            stop()
            return null
        }
        if (!arabicAvailable) {
            return "صوت القراءة العربية غير مثبّت في إعدادات جهازك؛ يمكنك تفعيله من إعدادات تحويل النص إلى كلام."
        }
        _speakingPoemId.value = poemId
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, poemId)
        return null
    }

    fun stop() {
        tts?.stop()
        _speakingPoemId.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        _speakingPoemId.value = null
    }
}
