package com.example.tiera_tierb_lang_test.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for Gemini API
 */
@Serializable
data class GeminiRequest(
    val contents: List<Content>
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String
)

/**
 * Response from Gemini API
 */
@Serializable
data class GeminiResponse(
    val candidates: List<Candidate>? = null,
    val error: GeminiError? = null
)

@Serializable
data class Candidate(
    val content: ContentResponse? = null,
    val finishReason: String? = null
)

@Serializable
data class ContentResponse(
    val parts: List<PartResponse>? = null,
    val role: String? = null
)

@Serializable
data class PartResponse(
    val text: String? = null
)

@Serializable
data class GeminiError(
    val code: Int? = null,
    val message: String? = null,
    val status: String? = null
)

/**
 * Helper function to create translation request
 */
fun createTranslationRequest(
    text: String,
    sourceLanguage: String,
    targetLanguage: String
): GeminiRequest {
    val prompt = """
        Translate the following text from $sourceLanguage to $targetLanguage.
        Only provide the translation, no explanations or additional text.
        
        Text to translate:
        $text
    """.trimIndent()
    
    return GeminiRequest(
        contents = listOf(
            Content(
                parts = listOf(Part(text = prompt))
            )
        )
    )
}

/**
 * Extract translated text from response
 */
fun GeminiResponse.extractTranslation(): String? {
    return candidates?.firstOrNull()
        ?.content?.parts?.firstOrNull()
        ?.text?.trim()
}
