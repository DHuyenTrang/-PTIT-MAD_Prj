package com.n3t.mobile.domain.model

/**
 * Sealed class representing parsed intents from the AI Voice Assistant.
 * Each intent maps to a specific app action.
 */
sealed class VoiceAssistantIntent {
    /** Navigate to user's saved home location */
    data object NavigateHome : VoiceAssistantIntent()

    /** Navigate to user's saved office location */
    data object NavigateOffice : VoiceAssistantIntent()

    /** Navigate to a specific destination by name/address */
    data class NavigateTo(val destination: String) : VoiceAssistantIntent()

    /** Check traffic fines for a license plate number */
    data class CheckFine(val licensePlate: String) : VoiceAssistantIntent()

    /** General conversational response from AI */
    data class GeneralResponse(val message: String) : VoiceAssistantIntent()

    /** Unable to determine user intent */
    data object Unknown : VoiceAssistantIntent()
}
