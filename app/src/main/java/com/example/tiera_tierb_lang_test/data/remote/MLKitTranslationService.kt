package com.example.tiera_tierb_lang_test.data.remote

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Model download status for UI
 */
enum class ModelStatus {
    NOT_CHECKED,
    CHECKING,
    NOT_DOWNLOADED,
    DOWNLOADING,
    READY,
    ERROR,
    NOT_SUPPORTED
}

/**
 * Service for ML Kit on-device translation
 */
class MLKitTranslationService {
    
    private val modelManager = RemoteModelManager.getInstance()
    private val translators = mutableMapOf<String, Translator>()
    
    /**
     * Check if a language model is downloaded
     */
    suspend fun isModelDownloaded(languageCode: String): Boolean {
        return suspendCancellableCoroutine { continuation ->
            val model = TranslateRemoteModel.Builder(languageCode).build()
            modelManager.isModelDownloaded(model)
                .addOnSuccessListener { isDownloaded ->
                    continuation.resume(isDownloaded)
                }
                .addOnFailureListener {
                    continuation.resume(false)
                }
        }
    }
    
    /**
     * Download a language model
     * @param languageCode ML Kit language code
     * @param onProgress Optional progress callback (0.0 - 1.0)
     * @return Result indicating success or failure
     */
    suspend fun downloadModel(
        languageCode: String,
        onProgress: ((Float) -> Unit)? = null
    ): Result<Unit> {
        return suspendCancellableCoroutine { continuation ->
            val model = TranslateRemoteModel.Builder(languageCode).build()
            val conditions = DownloadConditions.Builder()
                .requireWifi()
                .build()
            
            // Report initial progress
            onProgress?.invoke(0f)
            
            modelManager.download(model, conditions)
                .addOnSuccessListener {
                    onProgress?.invoke(1f)
                    continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { exception ->
                    continuation.resume(Result.failure(exception))
                }
        }
    }
    
    /**
     * Translate text using ML Kit
     * @param text Text to translate
     * @param sourceLanguageCode ML Kit source language code
     * @param targetLanguageCode ML Kit target language code
     * @return Result containing translated text or error
     */
    suspend fun translate(
        text: String,
        sourceLanguageCode: String,
        targetLanguageCode: String
    ): Result<String> {
        return suspendCancellableCoroutine { continuation ->
            val key = "$sourceLanguageCode-$targetLanguageCode"
            
            val translator = translators.getOrPut(key) {
                val options = TranslatorOptions.Builder()
                    .setSourceLanguage(sourceLanguageCode)
                    .setTargetLanguage(targetLanguageCode)
                    .build()
                Translation.getClient(options)
            }
            
            // Ensure models are downloaded
            val conditions = DownloadConditions.Builder()
                .requireWifi()
                .build()
            
            translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    // Models ready, perform translation
                    translator.translate(text)
                        .addOnSuccessListener { translatedText ->
                            continuation.resume(Result.success(translatedText))
                        }
                        .addOnFailureListener { exception ->
                            continuation.resume(Result.failure(exception))
                        }
                }
                .addOnFailureListener { exception ->
                    continuation.resume(Result.failure(Exception("Failed to download model: ${exception.message}")))
                }
        }
    }
    
    /**
     * Close all translators to free resources
     */
    fun close() {
        translators.values.forEach { it.close() }
        translators.clear()
    }
}
