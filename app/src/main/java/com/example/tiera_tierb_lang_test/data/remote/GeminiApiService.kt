package com.example.tiera_tierb_lang_test.data.remote

import com.example.tiera_tierb_lang_test.data.remote.dto.GeminiResponse
import com.example.tiera_tierb_lang_test.data.remote.dto.createTranslationRequest
import com.example.tiera_tierb_lang_test.data.remote.dto.extractTranslation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * Service for interacting with Gemini Flash 2.5 Lite API
 */
class GeminiApiService(
    private val httpClient: HttpClient
) {
    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val MODEL = "gemini-2.5-flash-lite"
    }

    /**
     * Translate text using Gemini API
     * @param text The text to translate
     * @param sourceLanguage The source language name (e.g., "English")
     * @param targetLanguage The target language name (e.g., "Swedish")
     * @param apiKey The Gemini API key
     * @return Result containing the translated text or an error
     */
    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        apiKey: String
    ): Result<String> {
        return try {
            val request = createTranslationRequest(text, sourceLanguage, targetLanguage)
            val url = "$BASE_URL/$MODEL:generateContent?key=$apiKey"
            
            val response: GeminiResponse = httpClient.post(url) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
            
            // Check for API error
            response.error?.let { error ->
                return Result.failure(
                    Exception(error.message ?: "Unknown API error (${error.code})")
                )
            }
            
            // Extract translation
            val translation = response.extractTranslation()
            if (translation != null) {
                Result.success(translation)
            } else {
                Result.failure(Exception("No translation received from API"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Back-translate text for accuracy checking
     * Translates from target language back to source language
     */
    suspend fun backTranslate(
        translatedText: String,
        originalSourceLanguage: String,
        translatedToLanguage: String,
        apiKey: String
    ): Result<String> {
        // Translate back from target to source
        return translate(
            text = translatedText,
            sourceLanguage = translatedToLanguage,
            targetLanguage = originalSourceLanguage,
            apiKey = apiKey
        )
    }
}

