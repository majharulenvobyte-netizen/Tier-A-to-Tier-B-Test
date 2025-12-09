package com.example.tiera_tierb_lang_test.presentation

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.data.remote.ModelStatus

/**
 * Default API key for Gemini
 */
const val DEFAULT_API_KEY = "AIzaSyBoVcasEaPdnmAafQ_Rke113pE0fhqpUiw"

/**
 * UI State for the Translation Screen
 */
data class TranslationUiState(
    val apiKey: String = DEFAULT_API_KEY,
    val sourceText: String = "",
    val selectedTierA: TierALanguage = TierALanguage.ENGLISH,
    val selectedTierB: TierBLanguage = TierBLanguage.SWEDISH,
    val isLoading: Boolean = false,
    val error: String? = null,
    val showApiKey: Boolean = false,
    val showApiKeySection: Boolean = false, // Collapsed by default
    
    // Dual translation results
    val geminiTranslation: String = "",
    val mlKitTranslation: String = "",
    val translatedText: String = "", // Keep for backward compatibility with accuracy check
    
    // ML Kit model status
    val mlKitModelStatus: ModelStatus = ModelStatus.NOT_CHECKED,
    val isMLKitSupported: Boolean = true,
    
    // Accuracy checking fields
    val backTranslation: String = "",
    val accuracyPercentage: Float? = null,
    val isCheckingAccuracy: Boolean = false,
    val showCopiedToast: Boolean = false
)


