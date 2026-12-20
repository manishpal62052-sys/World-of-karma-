package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class KarmaVoiceManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    var speakerEnabled: Boolean = true

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("en", "IN"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.US
                }
                tts?.setPitch(0.88f)
                tts?.setSpeechRate(0.92f)
                isReady = true
            }
        }
    }

    fun speak(text: String) {
        if (!speakerEnabled || !isReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wok_${System.currentTimeMillis()}")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
