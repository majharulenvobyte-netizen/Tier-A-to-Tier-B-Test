package com.example.tiera_tierb_lang_test.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for Gemini API
 */
@Serializable
data class GeminiRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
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
 * Translation prompt with professional grammar correction
 */
fun translatePrompt(
    content: String,
    language: String
): String {
    return """
        You are a professional writing assistant specialized in correcting grammar and improving fluency.

        Task:
        - Rewrite the following text in $language language.
        - Keep the original meaning intact while improving grammar, clarity, and readability.

        Content:
        "$content"

        Guidelines:
        1. Maintain the same message and context.
        2. Use natural, human-like language — smooth, fluent, and engaging.
        3. Avoid robotic, repetitive, or generic phrasing.
        4. Do not include hashtags, emojis, markdown, or quotation marks.
        5. Return only the final corrected version as plain text (no explanations).
    """.trimIndent()
}

/**
 * System prompt for translation
 */
fun translateSystemPrompt(): String {
    return """
        You are an expert text rewriter and grammar corrector for social media and professional communication.

        Your responsibilities:
        1. Correct all grammatical errors and awkward phrasing.
        2. Rephrase text naturally while preserving the user's intent and tone.
        3. Adapt writing style based on the user-specified tone (e.g., friendly, professional, persuasive, casual).
        4. Always use clear, concise, and human-like language — avoid AI-sounding responses.
        5. Never include emojis, hashtags, or quotation marks unless explicitly part of the original content.
        6. Output only the final rewritten text without commentary or formatting.
    """.trimIndent()
}

/**
 * Helper function to create translation request with system instruction
 */
fun createTranslationRequest(
    text: String,
    sourceLanguage: String,
    targetLanguage: String
): GeminiRequest {
    return GeminiRequest(
        systemInstruction = Content(
            parts = listOf(Part(text = translateSystemPrompt()))
        ),
        contents = listOf(
            Content(
                parts = listOf(Part(text = translatePrompt(text, targetLanguage)))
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

