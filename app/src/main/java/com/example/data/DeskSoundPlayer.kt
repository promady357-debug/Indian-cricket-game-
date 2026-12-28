package com.example.data

import android.media.AudioManager
import android.media.ToneGenerator

class DeskSoundPlayer {
    @Volatile
    private var generator: ToneGenerator? = null

    private fun ensureGenerator(): ToneGenerator? {
        if (generator != null) return generator
        return try {
            ToneGenerator(AudioManager.STREAM_SYSTEM, 35).also { generator = it }
        } catch (_: Throwable) {
            null
        }
    }

    fun playKeyTick() {
        try {
            ensureGenerator()?.startTone(ToneGenerator.TONE_PROP_ACK, 18)
        } catch (_: Throwable) {
            // Silently ignore on headless/muted audio configurations
        }
    }

    fun playBip() {
        try {
            ensureGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP, 110)
        } catch (_: Throwable) {
            // Silently ignore
        }
    }

    fun playChime() {
        try {
            ensureGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
        } catch (_: Throwable) {
            // Silently ignore
        }
    }

    fun playErrorBeep() {
        try {
            ensureGenerator()?.startTone(ToneGenerator.TONE_PROP_NACK, 120)
        } catch (_: Throwable) {
            // Silently ignore
        }
    }

    fun release() {
        try {
            generator?.release()
        } catch (_: Throwable) {
        } finally {
            generator = null
        }
    }
}
