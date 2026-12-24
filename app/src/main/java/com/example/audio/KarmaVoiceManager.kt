package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import com.example.R
import java.util.Locale

class KarmaVoiceManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isReady = false
    var speakerEnabled: Boolean = true

    init {
        tts = TextToSpeech(appContext) { status ->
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

    fun playPlaygroundIntro(volume: Float = 1.0f) {
        if (!speakerEnabled) return
        try {
            tts?.stop()
            releaseIntroPlayer()
            val player = MediaPlayer.create(appContext, R.raw.karma_playground_intro) ?: return
            val clampedVol = volume.coerceIn(0f, 1f)
            player.setVolume(clampedVol, clampedVol)
            player.setOnCompletionListener { mp ->
                try {
                    mp.release()
                } catch (_: Exception) { }
                if (mediaPlayer === mp) mediaPlayer = null
            }
            player.setOnErrorListener { mp, _, _ ->
                try {
                    mp.release()
                } catch (_: Exception) { }
                if (mediaPlayer === mp) mediaPlayer = null
                true
            }
            mediaPlayer = player
            player.start()
        } catch (_: Exception) {
            releaseIntroPlayer()
        }
    }

    fun speak(text: String) {
        if (!speakerEnabled || !isReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wok_${System.currentTimeMillis()}")
    }

    private fun releaseIntroPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) { }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) { }
        mediaPlayer = null
    }

    fun shutdown() {
        releaseIntroPlayer()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
