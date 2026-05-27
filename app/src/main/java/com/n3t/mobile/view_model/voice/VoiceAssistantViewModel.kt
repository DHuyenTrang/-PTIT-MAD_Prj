package com.n3t.mobile.view_model.voice

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.core.widgets.InteractionState
import com.n3t.mobile.data.repositories.GeminiAiRepository
import com.n3t.mobile.domain.model.VoiceAssistantIntent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the AI Voice Assistant feature.
 * Manages the full pipeline: STT → Gemini LLM → Intent execution.
 *
 * The Fragment handles Android-specific concerns (SpeechRecognizer, TTS, permissions)
 * and feeds results into this ViewModel.
 */
class VoiceAssistantViewModel(
    private val geminiAiRepository: GeminiAiRepository,
) : ViewModel() {

    // --- UI State ---
    private val _uiState = MutableStateFlow(VoiceAssistantUiState())
    val uiState: StateFlow<VoiceAssistantUiState> = _uiState.asStateFlow()

    // --- One-shot events for the Fragment to execute ---
    private val _intentEvent = MutableSharedFlow<VoiceAssistantIntent>()
    val intentEvent: SharedFlow<VoiceAssistantIntent> = _intentEvent.asSharedFlow()

    /**
     * Show the overlay and move to LISTENING state.
     * The Fragment should start SpeechRecognizer after calling this.
     */
    fun startListening() {
        _uiState.update {
            it.copy(
                interactionState = InteractionState.LISTENING,
                isOverlayVisible = true,
                recognizedText = "",
                responseText = "",
                parsedIntent = null,
                errorMessage = null,
            )
        }
    }

    /**
     * Called by the Fragment when partial speech results arrive.
     */
    fun onPartialResult(text: String) {
        _uiState.update {
            it.copy(recognizedText = text)
        }
    }

    /**
     * Called by the Fragment when final speech result is received.
     * Transitions to PROCESSING and sends text to Gemini AI.
     */
    fun onSpeechResult(text: String) {
        _uiState.update {
            it.copy(
                recognizedText = text,
                interactionState = InteractionState.PROCESSING,
            )
        }
        processWithGemini(text)
    }

    /**
     * Called by the Fragment when STT encounters an error.
     */
    fun onSpeechError(errorMessage: String) {
        _uiState.update {
            it.copy(
                interactionState = InteractionState.NONE,
                errorMessage = errorMessage,
                isOverlayVisible = false,
            )
        }
    }

    /**
     * Dismiss the overlay and reset state.
     */
    fun dismiss() {
        _uiState.update { VoiceAssistantUiState() }
    }

    /**
     * Called after intent has been executed by the Fragment.
     */
    fun onIntentExecuted() {
        _uiState.update { VoiceAssistantUiState() }
    }

    /**
     * Process recognized text with Gemini AI to extract intent.
     */
    private fun processWithGemini(text: String) {
        viewModelScope.launch {
            try {
                val intent = geminiAiRepository.parseIntent(text)
                Log.d(TAG, "Parsed intent: $intent")

                val responseText = getResponseText(intent)

                _uiState.update {
                    it.copy(
                        interactionState = InteractionState.RESPONDING,
                        responseText = responseText,
                        parsedIntent = intent,
                    )
                }

                // Emit intent event for Fragment to execute
                _intentEvent.emit(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Error processing with Gemini", e)
                _uiState.update {
                    it.copy(
                        interactionState = InteractionState.NONE,
                        errorMessage = "Lỗi xử lý: ${e.message}",
                        isOverlayVisible = false,
                    )
                }
            }
        }
    }

    /**
     * Generate user-facing response text for each intent type.
     */
    private fun getResponseText(intent: VoiceAssistantIntent): String {
        return when (intent) {
            is VoiceAssistantIntent.NavigateHome -> "Đang dẫn đường về nhà..."
            is VoiceAssistantIntent.NavigateOffice -> "Đang dẫn đường đến cơ quan..."
            is VoiceAssistantIntent.NavigateTo -> "Đang tìm đường đến ${intent.destination}..."
            is VoiceAssistantIntent.CheckFine -> "Đang tra cứu phạt nguội biển số ${intent.licensePlate}..."
            is VoiceAssistantIntent.GeneralResponse -> intent.message
            is VoiceAssistantIntent.Unknown -> "Xin lỗi, tôi không hiểu yêu cầu."
        }
    }

    companion object {
        private const val TAG = "VoiceAssistantVM"
    }
}

/**
 * UI state for the Voice Assistant overlay.
 */
data class VoiceAssistantUiState(
    val interactionState: InteractionState = InteractionState.NONE,
    val recognizedText: String = "",
    val responseText: String = "",
    val parsedIntent: VoiceAssistantIntent? = null,
    val isOverlayVisible: Boolean = false,
    val errorMessage: String? = null,
)
