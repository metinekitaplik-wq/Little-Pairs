package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.data.model.SpeechLang
import java.util.Locale

class VoiceSpeaker(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = (status == TextToSpeech.SUCCESS)
            if (ready) {
                tts?.setSpeechRate(0.88f)
                tts?.setPitch(1.06f)
            }
        }
    }

    fun speak(text: String, lang: SpeechLang, enabled: Boolean) {
        if (!enabled || !ready || text.isBlank()) return
        runCatching {
            val engine = tts ?: return
            val locale = Locale.forLanguageTag(lang.code)
            val result = engine.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }
            engine.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, null, "little-pairs-${System.nanoTime()}")
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
    }
}
