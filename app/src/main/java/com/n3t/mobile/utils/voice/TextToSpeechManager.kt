package com.n3t.mobile.utils.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * Wraps Android TextToSpeech engine for Vietnamese TTS output.
 *
 * Usage:
 * ```
 * val tts = TextToSpeechManager(context) { ready ->
 *     if (ready) tts.speak("Xin chào")
 * }
 * // ...
 * tts.shutdown()
 * ```
 */
class TextToSpeechManager(
    context: Context,
    private val onInitialized: ((Boolean) -> Unit)? = null,
) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var onDoneCallback: (() -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val locale = Locale("vi", "VN")
                val result = tts?.setLanguage(locale)
                isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED

                if (!isReady) {
                    // Fallback to default locale
                    tts?.setLanguage(Locale.getDefault())
                    isReady = true
                    Log.w(TAG, "Vietnamese TTS not available, using default locale")
                }

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    /** Xu ly nghiep vu cua ham onStart. */
                    override fun onStart(utteranceId: String?) {}
                    /** Xu ly nghiep vu cua ham onDone. */
                    override fun onDone(utteranceId: String?) {
                        onDoneCallback?.invoke()
                        onDoneCallback = null
                    }
                    @Deprecated("Deprecated in Java")
                    /** Xu ly nghiep vu cua ham onError. */
                    override fun onError(utteranceId: String?) {}
                })

                onInitialized?.invoke(true)
            } else {
                isReady = false
                Log.e(TAG, "TTS initialization failed with status: $status")
                onInitialized?.invoke(false)
            }
        }
    }

    /**
     * Speak the given text. If [onDone] is provided, it will be called when speech completes.
     */
    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (!isReady) {
            Log.w(TAG, "TTS not ready, skipping speak")
            onDone?.invoke()
            return
        }
        onDoneCallback = onDone
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voice_assistant_utterance")
    }

    /**
     * Stop any ongoing speech.
     */
    fun stop() {
        tts?.stop()
        onDoneCallback = null
    }

    /**
     * Release TTS resources. Must be called when no longer needed.
     */
    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    companion object {
        private const val TAG = "TextToSpeechManager"
    }
}
