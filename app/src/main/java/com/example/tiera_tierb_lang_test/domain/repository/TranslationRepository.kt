package com.example.tiera_tierb_lang_test.domain.repository

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage

/**
 * Repository interface for translation operations
 * Defined in domain layer for clean architecture separation
 */
interface TranslationRepository {
    
    /**
     * Translate text from a Tier A language to a Tier B language
     * @param text The text to translate
     * @param sourceLanguage The source language (Tier A)
     * @param targetLanguage The target language (Tier B)
     * @param apiKey The Gemini API key
     * @return Result containing the translated text or an error
     */
    suspend fun translate(
        text: String,
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage,
        apiKey: String
    ): Result<String>

    /**
     * Back-translate text for accuracy checking
     * Translates from Tier B back to Tier A
     * @param translatedText The translated text
     * @param originalSourceLanguage The original source language (Tier A)
     * @param translatedToLanguage The language it was translated to (Tier B)
     * @param apiKey The Gemini API key
     * @return Result containing the back-translated text
     */
    suspend fun backTranslate(
        translatedText: String,
        originalSourceLanguage: TierALanguage,
        translatedToLanguage: TierBLanguage,
        apiKey: String
    ): Result<String>
}

