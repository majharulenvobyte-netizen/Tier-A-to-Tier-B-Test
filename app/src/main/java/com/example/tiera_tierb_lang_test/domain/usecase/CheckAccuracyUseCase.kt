package com.example.tiera_tierb_lang_test.domain.usecase

import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.domain.repository.TranslationRepository
import kotlin.math.max

/**
 * Data class containing accuracy check results
 */
data class AccuracyResult(
    val backTranslation: String,
    val accuracyPercentage: Float,
    val originalText: String
)

/**
 * Use case for checking translation accuracy using back-translation
 * Translates the result back to source language and calculates similarity
 */
class CheckAccuracyUseCase(
    private val translationRepository: TranslationRepository
) {
    
    /**
     * Check translation accuracy by back-translating and comparing
     * @param translatedText The translated text
     * @param originalText The original source text
     * @param sourceLanguage The original source language (Tier A)
     * @param targetLanguage The language it was translated to (Tier B)
     * @param apiKey The Gemini API key
     * @return Result containing accuracy result with percentage
     */
    suspend operator fun invoke(
        translatedText: String,
        originalText: String,
        sourceLanguage: TierALanguage,
        targetLanguage: TierBLanguage,
        apiKey: String
    ): Result<AccuracyResult> {
        // Back-translate the text
        val backTranslationResult = translationRepository.backTranslate(
            translatedText = translatedText,
            originalSourceLanguage = sourceLanguage,
            translatedToLanguage = targetLanguage,
            apiKey = apiKey
        )
        
        return backTranslationResult.map { backTranslation ->
            val accuracy = calculateSimilarity(originalText, backTranslation)
            AccuracyResult(
                backTranslation = backTranslation,
                accuracyPercentage = accuracy,
                originalText = originalText
            )
        }
    }
    
    /**
     * Calculate similarity between two texts using Levenshtein distance
     * Returns a percentage (0-100) of how similar the texts are
     */
    private fun calculateSimilarity(original: String, backTranslated: String): Float {
        val normalizedOriginal = original.lowercase().trim()
        val normalizedBack = backTranslated.lowercase().trim()
        
        if (normalizedOriginal == normalizedBack) return 100f
        if (normalizedOriginal.isEmpty() || normalizedBack.isEmpty()) return 0f
        
        val distance = levenshteinDistance(normalizedOriginal, normalizedBack)
        val maxLength = max(normalizedOriginal.length, normalizedBack.length)
        
        val similarity = (1 - (distance.toFloat() / maxLength)) * 100
        return similarity.coerceIn(0f, 100f)
    }
    
    /**
     * Calculate Levenshtein distance between two strings
     */
    private fun levenshteinDistance(s1: String, s2: String): Int {
        val m = s1.length
        val n = s2.length
        
        if (m == 0) return n
        if (n == 0) return m
        
        val dp = Array(m + 1) { IntArray(n + 1) }
        
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j
        
        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }
        
        return dp[m][n]
    }
}
