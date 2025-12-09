package com.example.tiera_tierb_lang_test.data.repository

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.data.remote.GeminiApiService
import com.example.tiera_tierb_lang_test.data.remote.MLKitTranslationService
import com.example.tiera_tierb_lang_test.domain.repository.TranslationRepository

/**
 * Implementation of TranslationRepository
 * Handles translation requests using Gemini API and ML Kit
 */
class TranslationRepositoryImpl(
    private val geminiApiService: GeminiApiService,
    private val mlKitTranslationService: MLKitTranslationService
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

    override suspend fun translateWithMLKit(
        text: String,
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage
    ): Result<String>? {
        val sourceMlKit = sourceLanguage.mlKitCode ?: return null
        val targetMlKit = targetLanguage.mlKitCode ?: return null
        
        if (text.isBlank()) {
            return Result.failure(IllegalArgumentException("Text cannot be empty"))
        }
        
        return mlKitTranslationService.translate(
            text = text,
            sourceLanguageCode = sourceMlKit,
            targetLanguageCode = targetMlKit
        )
    }

    override fun isMLKitSupported(
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage
    ): Boolean {
        return sourceLanguage.mlKitCode != null && targetLanguage.mlKitCode != null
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


