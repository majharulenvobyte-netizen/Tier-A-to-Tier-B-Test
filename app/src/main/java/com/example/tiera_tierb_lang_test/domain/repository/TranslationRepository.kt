package com.example.tiera_tierb_lang_test.domain.repository

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage

/**
 * Repository interface for translation operations
 * Defined in domain layer for clean architecture separation
 */
interface TranslationRepository {
    
    /**
     * Translate text from a Tier A language to a Tier B language using Gemini
     */
    suspend fun translate(
        text: String,
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage,
        apiKey: String
    ): Result<String>

    /**
     * Translate text using ML Kit (on-device)
     * Returns null if language not supported by ML Kit
     */
    suspend fun translateWithMLKit(
        text: String,
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage
    ): Result<String>?

    /**
     * Check if ML Kit supports the given language pair
     */
    fun isMLKitSupported(
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage
    ): Boolean

    /**
     * Back-translate text for accuracy checking
     */
    suspend fun backTranslate(
        translatedText: String,
        originalSourceLanguage: TierALanguage,
        translatedToLanguage: TierBLanguage,
        apiKey: String
    ): Result<String>
}


