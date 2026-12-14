package com.example.speedguard.voice

import android.content.Context
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Voice Alert — ប្រើ TextToSpeech របស់ Android។
 * បើទូរស័ព្ទមានសំឡេងខ្មែរ (km-KH) វានិយាយជាខ្មែរ; បើមិនមាន វាប្រើអង់គ្លេស។
 */
class VoiceAlert(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context.applicationContext, this)
    @Volatile private var ready = false
    @Volatile private var khmer = false
    private var lastWarnMs = 0L

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        khmer = tts.setLanguage(Locale.forLanguageTag("km-KH")) >= TextToSpeech.LANG_AVAILABLE
        if (!khmer) tts.setLanguage(Locale.US)
        ready = true
    }

    fun announceLimit(limit: Int) = speak(
        if (khmer) "ល្បឿនកំណត់ $limit គីឡូម៉ែត្រក្នុងមួយម៉ោង" else "Speed limit $limit"
    )

    /** ព្រមានពេលបើកលឿនហួស — មិននិយាយញឹកជាង COOLDOWN_MS */
    fun warnOverSpeed(limit: Int) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastWarnMs < COOLDOWN_MS) return
        lastWarnMs = now
        speak(if (khmer) "សូមបន្ថយល្បឿន! ល្បឿនកំណត់ $limit" else "Slow down. Speed limit is $limit")
    }

    private fun speak(text: String) {
        if (ready) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "speedguard")
    }

    fun shutdown() { tts.stop(); tts.shutdown() }

    private companion object { const val COOLDOWN_MS = 8_000L }
}
