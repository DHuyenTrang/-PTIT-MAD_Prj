package com.n3t.mobile.data.repositories

import com.n3t.mobile.domain.model.VoiceAssistantIntent

/**
 * Repository interface for AI-powered intent parsing.
 */
interface GeminiAiRepository {
    /**
     * Parse user speech text into a structured app intent using Gemini AI.
     * @param userText The transcribed speech from the user.
     * @return Parsed [VoiceAssistantIntent] representing the desired action.
     */
    suspend fun parseIntent(userText: String): VoiceAssistantIntent
}
