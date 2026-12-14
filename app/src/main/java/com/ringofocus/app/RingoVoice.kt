package com.ringofocus.app

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Local, explicitly opted-in spoken check-ins.
 * No recording, speech recognition, cloud API, or microphone permission.
 *
 * The Android-installed TTS engine handles synthesis. Whether it is fully
 * offline depends on that engine and its installed voice data.
 */
class RingoVoice(private val context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var closed = false

    fun initialize() {
        if (tts == null && !closed) tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (closed) return
        if (status != TextToSpeech.SUCCESS) {
            ready = false
            return
        }
        val locale = if (RingoLanguage.isPersian(context)) Locale("fa", "IR") else Locale.US
        val engine = tts ?: return
        val result = engine.setLanguage(locale)
        ready = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        if (ready) {
            engine.setSpeechRate(0.94f)
            engine.setPitch(1.0f)
        }
    }

    fun speakCheckin() {
        val phrase = if (RingoLanguage.isPersian(context))
            "هنوز روی همون کاری که انتخاب کردی تمرکز داری؟"
        else "Still with your focus? Take a moment to check in."
        speak(phrase)
    }

    fun speakGoalReached() {
        val phrase = if (RingoLanguage.isPersian(context))
            "به زمان هدفت رسیدی. دوست داری ادامه بدی یا تموم کنی؟"
        else "You reached your focus goal. Continue or finish whenever you're ready."
        speak(phrase)
    }

    private fun speak(phrase: String) {
        if (closed || !ready || !canSpeakNow()) return
        try {
            tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "ringo-focus-cue")
        } catch (_: Exception) {
            // Voice is best-effort: never crash or interrupt an active focus.
        }
    }

    /** Respect calls, silent/vibrate modes, DND and existing media playback. */
    private fun canSpeakNow(): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (audio.mode != AudioManager.MODE_NORMAL) return false
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL) return false
        if (audio.isMusicActive) return false
        if (audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val notifications = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
            if (notifications.currentInterruptionFilter ==
                NotificationManager.INTERRUPTION_FILTER_NONE) return false
        }
        return true
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        closed = true
        ready = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
