package com.example.tiera_tierb_lang_test.domain.usecase

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.domain.repository.TranslationRepository

/**
 * Use case for translating text from Tier A to Tier B languages
 * Follows clean architecture pattern with single responsibility
 */
class TranslateTextUseCase(
    private val translationRepository: TranslationRepository
) {
    
    /**
     * Execute the translation
     * @param text The text to translate
     * @param sourceLanguage The source language (Tier A)
     * @param targetLanguage The target language (Tier B)
     * @param apiKey The Gemini API key
     * @return Result containing the translated text or an error
     */
    suspend operator fun invoke(
        text: String,
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage,
        apiKey: String
    ): Result<String> {
        return translationRepository.translate(
            text = text,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            apiKey = apiKey
        )
    }
}
