package com.example.tiera_tierb_lang_test.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.data.remote.ModelStatus
import com.example.tiera_tierb_lang_test.domain.repository.TranslationRepository
import com.example.tiera_tierb_lang_test.domain.usecase.CheckAccuracyUseCase
import com.example.tiera_tierb_lang_test.domain.usecase.TranslateTextUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Translation Screen
 * Manages UI state and handles dual translation (Gemini + ML Kit)
 */
class TranslationViewModel(
    private val translateTextUseCase: TranslateTextUseCase,
    private val checkAccuracyUseCase: CheckAccuracyUseCase,
    private val translationRepository: TranslationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TranslationUiState())
    val uiState: StateFlow<TranslationUiState> = _uiState.asStateFlow()

    init {
        // Check ML Kit support for default languages
        updateMLKitSupport()
    }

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
     * Toggle API key section expansion
     */
    fun toggleApiKeySection() {
        _uiState.update { it.copy(showApiKeySection = !it.showApiKeySection) }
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
        updateMLKitSupport()
    }

    /**
     * Update the selected Tier B language
     */
    fun onTierBLanguageChange(language: TierBLanguage) {
        _uiState.update { it.copy(selectedTierB = language, error = null) }
        updateMLKitSupport()
    }

    /**
     * Update ML Kit support status for current language pair
     */
    private fun updateMLKitSupport() {
        val currentState = _uiState.value
        val isSupported = translationRepository.isMLKitSupported(
            currentState.selectedTierA,
            currentState.selectedTierB
        )
        _uiState.update { 
            it.copy(
                isMLKitSupported = isSupported,
                mlKitModelStatus = if (isSupported) ModelStatus.NOT_CHECKED else ModelStatus.NOT_SUPPORTED
            )
        }
    }

    /**
     * Perform dual translation (Gemini + ML Kit)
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
                    geminiTranslation = "",
                    mlKitTranslation = "",
                    translatedText = "",
                    backTranslation = "",
                    accuracyPercentage = null,
                    mlKitModelStatus = if (currentState.isMLKitSupported) ModelStatus.DOWNLOADING else ModelStatus.NOT_SUPPORTED
                ) 
            }
            
            // Run both translations in parallel
            val geminiJob = async {
                translateTextUseCase(
                    text = currentState.sourceText,
                    sourceLanguage = currentState.selectedTierA,
                    targetLanguage = currentState.selectedTierB,
                    apiKey = currentState.apiKey
                )
            }
            
            val mlKitJob = async {
                if (currentState.isMLKitSupported) {
                    translationRepository.translateWithMLKit(
                        text = currentState.sourceText,
                        sourceLanguage = currentState.selectedTierA,
                        targetLanguage = currentState.selectedTierB
                    )
                } else {
                    null
                }
            }
            
            // Wait for Gemini result
            val geminiResult = geminiJob.await()
            geminiResult.fold(
                onSuccess = { translation ->
                    _uiState.update { 
                        it.copy(
                            geminiTranslation = translation,
                            translatedText = translation // For accuracy check compatibility
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            error = "Gemini: ${exception.message ?: "Translation failed"}"
                        )
                    }
                }
            )
            
            // Wait for ML Kit result
            val mlKitResult = mlKitJob.await()
            if (mlKitResult != null) {
                mlKitResult.fold(
                    onSuccess = { translation ->
                        _uiState.update { 
                            it.copy(
                                mlKitTranslation = translation,
                                mlKitModelStatus = ModelStatus.READY
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                mlKitModelStatus = ModelStatus.ERROR,
                                mlKitTranslation = "Error: ${exception.message}"
                            )
                        }
                    }
                )
            } else {
                _uiState.update {
                    it.copy(mlKitModelStatus = ModelStatus.NOT_SUPPORTED)
                }
            }
            
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Check translation accuracy using back-translation (uses Gemini result)
     */
    fun checkAccuracy() {
        val currentState = _uiState.value
        
        // Use Gemini translation for accuracy check
        val textToCheck = currentState.geminiTranslation.ifBlank { currentState.translatedText }
        
        if (textToCheck.isBlank()) {
            _uiState.update { it.copy(error = "No translation to check accuracy for") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingAccuracy = true, error = null) }
            
            val result = checkAccuracyUseCase(
                translatedText = textToCheck,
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
                geminiTranslation = "",
                mlKitTranslation = "",
                translatedText = "",
                backTranslation = "",
                accuracyPercentage = null,
                error = null
            )
        }
    }
}
