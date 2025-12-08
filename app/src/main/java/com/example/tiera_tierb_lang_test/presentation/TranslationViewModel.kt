package com.example.tiera_tierb_lang_test.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.domain.usecase.CheckAccuracyUseCase
import com.example.tiera_tierb_lang_test.domain.usecase.TranslateTextUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Translation Screen
 * Manages UI state and handles translation requests
 */
class TranslationViewModel(
    private val translateTextUseCase: TranslateTextUseCase,
    private val checkAccuracyUseCase: CheckAccuracyUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TranslationUiState())
    val uiState: StateFlow<TranslationUiState> = _uiState.asStateFlow()

    /**
     * Update the API key
     */
    fun onApiKeyChange(apiKey: String) {
        _uiState.update { it.copy(apiKey = apiKey, error = null) }
    }

    /**
     * Toggle API key visibility
     */
    fun toggleApiKeyVisibility() {
        _uiState.update { it.copy(showApiKey = !it.showApiKey) }
    }

    /**
     * Update the source text
     */
    fun onSourceTextChange(text: String) {
        _uiState.update { it.copy(sourceText = text, error = null) }
    }

    /**
     * Update the selected Tier A language
     */
    fun onTierALanguageChange(language: TierALanguage) {
        _uiState.update { it.copy(selectedTierA = language, error = null) }
    }

    /**
     * Update the selected Tier B language
     */
    fun onTierBLanguageChange(language: TierBLanguage) {
        _uiState.update { it.copy(selectedTierB = language, error = null) }
    }

    /**
     * Perform the translation
     */
    fun translate() {
        val currentState = _uiState.value
        
        // Validate inputs
        if (currentState.apiKey.isBlank()) {
            _uiState.update { it.copy(error = "Please enter your API key") }
            return
        }
        
        if (currentState.sourceText.isBlank()) {
            _uiState.update { it.copy(error = "Please enter text to translate") }
            return
        }

        viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    isLoading = true, 
                    error = null, 
                    translatedText = "",
                    backTranslation = "",
                    accuracyPercentage = null
                ) 
            }
            
            val result = translateTextUseCase(
                text = currentState.sourceText,
                sourceLanguage = currentState.selectedTierA,
                targetLanguage = currentState.selectedTierB,
                apiKey = currentState.apiKey
            )
            
            result.fold(
                onSuccess = { translation ->
                    _uiState.update { 
                        it.copy(
                            translatedText = translation,
                            isLoading = false,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Translation failed"
                        )
                    }
                }
            )
        }
    }

    /**
     * Check translation accuracy using back-translation
     */
    fun checkAccuracy() {
        val currentState = _uiState.value
        
        if (currentState.translatedText.isBlank()) {
            _uiState.update { it.copy(error = "No translation to check accuracy for") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingAccuracy = true, error = null) }
            
            val result = checkAccuracyUseCase(
                translatedText = currentState.translatedText,
                originalText = currentState.sourceText,
                sourceLanguage = currentState.selectedTierA,
                targetLanguage = currentState.selectedTierB,
                apiKey = currentState.apiKey
            )
            
            result.fold(
                onSuccess = { accuracyResult ->
                    _uiState.update { 
                        it.copy(
                            backTranslation = accuracyResult.backTranslation,
                            accuracyPercentage = accuracyResult.accuracyPercentage,
                            isCheckingAccuracy = false,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isCheckingAccuracy = false,
                            error = exception.message ?: "Accuracy check failed"
                        )
                    }
                }
            )
        }
    }

    /**
     * Show copied toast temporarily
     */
    fun showCopiedToast() {
        viewModelScope.launch {
            _uiState.update { it.copy(showCopiedToast = true) }
            delay(2000)
            _uiState.update { it.copy(showCopiedToast = false) }
        }
    }

    /**
     * Clear the error message
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Clear all inputs
     */
    fun clearAll() {
        _uiState.update {
            it.copy(
                sourceText = "",
                translatedText = "",
                backTranslation = "",
                accuracyPercentage = null,
                error = null
            )
        }
    }
}

