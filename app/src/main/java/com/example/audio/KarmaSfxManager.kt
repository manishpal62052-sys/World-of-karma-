package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator

class KarmaSfxManager {
    private var toneGen: ToneGenerator? = null
    var soundEnabled: Boolean = true

    init {
        toneGen = try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        } catch (_: Exception) {
            null
        }
    }

    fun playFootstep() {
        if (!soundEnabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 28)
        } catch (_: Exception) { }
    }

    fun playJump() {
        if (!soundEnabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 90)
        } catch (_: Exception) { }
    }

    fun playHorn() {
        if (!soundEnabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_SUP_BUSY, 260)
        } catch (_: Exception) { }
    }

    fun playBell() {
        if (!soundEnabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_SUP_PIP, 140)
        } catch (_: Exception) { }
    }

    fun playKarmaPositive() {
        if (!soundEnabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        } catch (_: Exception) { }
    }

    fun playKarmaNegative() {
        if (!soundEnabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_NACK, 240)
        } catch (_: Exception) { }
    }

    fun playRankUnlock() {
        if (!soundEnabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 320)
        } catch (_: Exception) { }
    }

    fun release() {
        try {
            toneGen?.release()
        } catch (_: Exception) { }
        toneGen = null
    }
}
