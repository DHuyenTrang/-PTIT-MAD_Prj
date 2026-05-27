package com.n3t.mobile.utils.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

/**
 * Wraps Android SpeechRecognizer for Vietnamese speech-to-text.
 * All callbacks are dispatched on the main thread.
 *
 * Usage:
 * ```
 * val manager = SpeechRecognizerManager(context, object : SpeechRecognizerManager.Listener { ... })
 * manager.startListening()
 * // ...
 * manager.stopListening()
 * manager.destroy()
 * ```
 */
class SpeechRecognizerManager(
    private val context: Context,
    private val listener: Listener,
) {
    /** Mo ta vai tro cua Listener trong module hien tai. */
    interface Listener {
        /** Xu ly nghiep vu cua ham onReadyForSpeech. */
        fun onReadyForSpeech()
        /** Xu ly nghiep vu cua ham onPartialResult. */
        fun onPartialResult(partialText: String)
        /** Xu ly nghiep vu cua ham onResult. */
        fun onResult(text: String)
        /** Xu ly nghiep vu cua ham onError. */
        fun onError(errorCode: Int, errorMessage: String)
        /** Xu ly nghiep vu cua ham onEndOfSpeech. */
        fun onEndOfSpeech()
    }

    private var speechRecognizer: SpeechRecognizer? = null

    /** Xu ly nghiep vu cua ham startListening. */
    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            listener.onError(-1, "Speech recognition is not available on this device")
            return
        }

        destroy() // Clean up any previous instance

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(recognitionListener)
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        speechRecognizer?.startListening(intent)
    }

    /** Xu ly nghiep vu cua ham stopListening. */
    fun stopListening() {
        speechRecognizer?.stopListening()
    }

    /** Xu ly nghiep vu cua ham destroy. */
    fun destroy() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error destroying SpeechRecognizer", e)
        }
        speechRecognizer = null
    }

    private val recognitionListener = object : RecognitionListener {
        /** Xu ly nghiep vu cua ham onReadyForSpeech. */
        override fun onReadyForSpeech(params: Bundle?) {
            listener.onReadyForSpeech()
        }

        /** Xu ly nghiep vu cua ham onBeginningOfSpeech. */
        override fun onBeginningOfSpeech() {}

        /** Xu ly nghiep vu cua ham onRmsChanged. */
        override fun onRmsChanged(rmsdB: Float) {}

        /** Xu ly nghiep vu cua ham onBufferReceived. */
        override fun onBufferReceived(buffer: ByteArray?) {}

        /** Xu ly nghiep vu cua ham onEndOfSpeech. */
        override fun onEndOfSpeech() {
            listener.onEndOfSpeech()
        }

        /** Xu ly nghiep vu cua ham onError. */
        override fun onError(error: Int) {
            val message = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                SpeechRecognizer.ERROR_NETWORK -> "Network error"
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy"
                SpeechRecognizer.ERROR_SERVER -> "Server error"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout"
                else -> "Unknown error ($error)"
            }
            listener.onError(error, message)
        }

        /** Xu ly nghiep vu cua ham onResults. */
        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = matches?.firstOrNull().orEmpty()
            if (text.isNotBlank()) {
                listener.onResult(text)
            } else {
                listener.onError(SpeechRecognizer.ERROR_NO_MATCH, "No speech recognized")
            }
        }

        /** Xu ly nghiep vu cua ham onPartialResults. */
        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = matches?.firstOrNull().orEmpty()
            if (text.isNotBlank()) {
                listener.onPartialResult(text)
            }
        }

        /** Xu ly nghiep vu cua ham onEvent. */
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    companion object {
        private const val TAG = "SpeechRecognizerMgr"
    }
}
