package com.example.tiera_tierb_lang_test.presentation

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage

/**
 * UI State for the Translation Screen
 */
data class TranslationUiState(
    val apiKey: String = "",
    val sourceText: String = "",
    val translatedText: String = "",
    val selectedTierA: TierALanguage = TierALanguage.ENGLISH,
    val selectedTierB: TierBLanguage = TierBLanguage.SWEDISH,
    val isLoading: Boolean = false,
    val error: String? = null,
    val showApiKey: Boolean = false,
    // Accuracy checking fields
    val backTranslation: String = "",
    val accuracyPercentage: Float? = null,
    val isCheckingAccuracy: Boolean = false,
    val showCopiedToast: Boolean = false
)

