package com.example.tiera_tierb_lang_test.data.repository

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.data.remote.GeminiApiService
import com.example.tiera_tierb_lang_test.domain.repository.TranslationRepository

/**
 * Implementation of TranslationRepository
 * Handles translation requests using Gemini API
 */
class TranslationRepositoryImpl(
    private val geminiApiService: GeminiApiService
) : TranslationRepository {

    override suspend fun translate(
        text: String,
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage,
        apiKey: String
    ): Result<String> {
        if (text.isBlank()) {
            return Result.failure(IllegalArgumentException("Text cannot be empty"))
        }
        
        if (apiKey.isBlank()) {
            return Result.failure(IllegalArgumentException("API key cannot be empty"))
        }
        
        return geminiApiService.translate(
            text = text,
            sourceLanguage = sourceLanguage.displayName,
            targetLanguage = targetLanguage.displayName,
            apiKey = apiKey
        )
    }

    override suspend fun backTranslate(
        translatedText: String,
        originalSourceLanguage: TierALanguage,
        translatedToLanguage: TierBLanguage,
        apiKey: String
    ): Result<String> {
        if (translatedText.isBlank()) {
            return Result.failure(IllegalArgumentException("Translated text cannot be empty"))
        }
        
        return geminiApiService.backTranslate(
            translatedText = translatedText,
            originalSourceLanguage = originalSourceLanguage.displayName,
            translatedToLanguage = translatedToLanguage.displayName,
            apiKey = apiKey
        )
    }
}

