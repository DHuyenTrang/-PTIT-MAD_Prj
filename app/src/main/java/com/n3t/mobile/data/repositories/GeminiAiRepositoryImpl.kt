package com.n3t.mobile.data.repositories

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.n3t.mobile.BuildConfig
import com.n3t.mobile.domain.model.VoiceAssistantIntent
import org.json.JSONObject

/**
 * Implementation of [GeminiAiRepository] using Google Gemini AI SDK.
 * Sends user speech text to Gemini with a structured system prompt,
 * and parses the JSON response into a [VoiceAssistantIntent].
 */
class GeminiAiRepositoryImpl : GeminiAiRepository {

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                temperature = 0.1f
                maxOutputTokens = 256
            },
            systemInstruction = content {
                text(SYSTEM_PROMPT)
            }
        )
    }

    /** Xu ly nghiep vu cua ham parseIntent. */
    override suspend fun parseIntent(userText: String): VoiceAssistantIntent {
        return try {
            val response = generateContentWithRetry(userText)
            val responseText = response?.text?.trim().orEmpty()
            Log.d(TAG, "Gemini raw response: $responseText")
            if (responseText.isBlank()) {
                VoiceAssistantIntent.GeneralResponse("Xin lỗi, không nhận được phản hồi. Vui lòng thử lại.")
            } else {
                parseJsonResponse(responseText)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API error", e)
            val errorMsg = when {
                e.message?.contains("quota", ignoreCase = true) == true ->
                    "Đã vượt quá giới hạn API. Vui lòng thử lại sau."
                e.message?.contains("UNAVAILABLE", ignoreCase = true) == true ||
                    e.message?.contains("503", ignoreCase = true) == true ->
                    "Dịch vụ AI đang quá tải. Vui lòng thử lại sau ít giây."
                else -> "Xin lỗi, đã xảy ra lỗi khi xử lý yêu cầu."
            }
            VoiceAssistantIntent.GeneralResponse(errorMsg)
        }
    }

    /**
     * Calls Gemini API with retry logic (exponential backoff) for transient errors.
     */
    private suspend fun generateContentWithRetry(
        userText: String,
        maxRetries: Int = 3,
    ): com.google.ai.client.generativeai.type.GenerateContentResponse? {
        var lastException: Exception? = null
        repeat(maxRetries) { attempt ->
            try {
                return generativeModel.generateContent(userText)
            } catch (e: Exception) {
                lastException = e
                val isRetryable = e.message?.contains("503") == true ||
                    e.message?.contains("UNAVAILABLE", ignoreCase = true) == true ||
                    e.message?.contains("quota", ignoreCase = true) == true ||
                    e.message?.contains("high demand", ignoreCase = true) == true
                if (isRetryable && attempt < maxRetries - 1) {
                    val delayMs = (attempt + 1) * 2000L // 2s, 4s
                    Log.w(TAG, "Gemini API retry #${attempt + 1} after ${delayMs}ms: ${e.message}")
                    kotlinx.coroutines.delay(delayMs)
                } else {
                    throw e
                }
            }
        }
        throw lastException ?: RuntimeException("Gemini API failed after $maxRetries retries")
    }

    /**
     * Parse the JSON response from Gemini into a [VoiceAssistantIntent].
     * Expected format:
     * ```json
     * { "intent": "NAVIGATE_HOME" }
     * { "intent": "NAVIGATE_TO", "destination": "Hồ Gươm" }
     * { "intent": "CHECK_FINE", "license_plate": "30A-123.45" }
     * { "intent": "GENERAL", "message": "..." }
     * ```
     */
    private fun parseJsonResponse(responseText: String): VoiceAssistantIntent {
        return try {
            // Extract JSON from response (might be wrapped in markdown code block)
            val jsonString = extractJson(responseText)
            val json = JSONObject(jsonString)
            val intent = json.optString("intent", "UNKNOWN").uppercase()

            when (intent) {
                "NAVIGATE_HOME" -> VoiceAssistantIntent.NavigateHome
                "NAVIGATE_OFFICE" -> VoiceAssistantIntent.NavigateOffice
                "NAVIGATE_TO" -> {
                    val destination = json.optString("destination", "")
                    if (destination.isNotBlank()) {
                        VoiceAssistantIntent.NavigateTo(destination)
                    } else {
                        VoiceAssistantIntent.GeneralResponse("Bạn muốn đi đâu?")
                    }
                }
                "CHECK_FINE" -> {
                    val plate = json.optString("license_plate", "")
                    if (plate.isNotBlank()) {
                        VoiceAssistantIntent.CheckFine(plate)
                    } else {
                        VoiceAssistantIntent.GeneralResponse("Vui lòng cho biết biển số xe.")
                    }
                }
                "GENERAL" -> {
                    val message = json.optString("message", "Tôi không hiểu yêu cầu của bạn.")
                    VoiceAssistantIntent.GeneralResponse(message)
                }
                else -> VoiceAssistantIntent.Unknown
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing Gemini JSON response: $responseText", e)
            // Fallback: treat entire response as general message
            if (responseText.isNotBlank()) {
                VoiceAssistantIntent.GeneralResponse(responseText)
            } else {
                VoiceAssistantIntent.Unknown
            }
        }
    }

    /**
     * Extract JSON from response text that might be wrapped in markdown code blocks.
     */
    private fun extractJson(text: String): String {
        // Try to extract from ```json ... ``` block
        val jsonBlockRegex = Regex("```(?:json)?\\s*\\n?(.*?)\\n?```", RegexOption.DOT_MATCHES_ALL)
        val match = jsonBlockRegex.find(text)
        if (match != null) {
            return match.groupValues[1].trim()
        }
        // If starts with { it's already JSON
        val trimmed = text.trim()
        if (trimmed.startsWith("{")) {
            return trimmed
        }
        return trimmed
    }

    companion object {
        private const val TAG = "GeminiAiRepo"

        private const val SYSTEM_PROMPT = """
Bạn là trợ lý AI cho ứng dụng điều hướng bản đồ N3T Navigation tại Việt Nam.
Nhiệm vụ: phân tích câu nói của người dùng và trả về JSON với intent phù hợp.

Các intent hỗ trợ:
1. NAVIGATE_HOME — Khi người dùng muốn đi về nhà, ví dụ: "dẫn đường về nhà", "đi về nhà", "về nhà đi"
2. NAVIGATE_OFFICE — Khi người dùng muốn đi đến cơ quan, ví dụ: "đi làm", "đến văn phòng", "dẫn đường đến cơ quan"
3. NAVIGATE_TO — Khi người dùng muốn đi đến một địa điểm cụ thể, ví dụ: "dẫn đường đến Hồ Gươm", "đi đến sân bay Nội Bài"
   - Trả về thêm trường "destination" chứa tên địa điểm
4. CHECK_FINE — Khi người dùng muốn tra cứu phạt nguội, ví dụ: "tra cứu phạt nguội biển số 30A-123.45", "kiểm tra vi phạm xe 51F-456.78"
   - Trả về thêm trường "license_plate" chứa biển số xe
5. GENERAL — Cho các câu hỏi chung, chào hỏi, hoặc không thuộc các intent trên
   - Trả về thêm trường "message" chứa câu trả lời ngắn gọn bằng tiếng Việt

Luôn trả về ĐÚNG MỘT JSON object, không có text thêm. Ví dụ:
{"intent": "NAVIGATE_HOME"}
{"intent": "NAVIGATE_TO", "destination": "Hồ Gươm"}
{"intent": "CHECK_FINE", "license_plate": "30A-123.45"}
{"intent": "GENERAL", "message": "Xin chào! Tôi có thể giúp gì cho bạn?"}
"""
    }
}
