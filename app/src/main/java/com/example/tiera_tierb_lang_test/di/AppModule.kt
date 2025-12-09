package com.example.tiera_tierb_lang_test.di

import com.example.tiera_tierb_lang_test.data.remote.GeminiApiService
import com.example.tiera_tierb_lang_test.data.remote.MLKitTranslationService
import com.example.tiera_tierb_lang_test.data.repository.TranslationRepositoryImpl
import com.example.tiera_tierb_lang_test.domain.repository.TranslationRepository
import com.example.tiera_tierb_lang_test.domain.usecase.CheckAccuracyUseCase
import com.example.tiera_tierb_lang_test.domain.usecase.TranslateTextUseCase
import com.example.tiera_tierb_lang_test.presentation.TranslationViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin modules for dependency injection
 */

/**
 * Network module - provides HttpClient
 */
val networkModule = module {
    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = false
                })
            }
            install(Logging) {
                level = LogLevel.BODY
            }
        }
    }
}

/**
 * Data module - provides API services and repository
 */
val dataModule = module {
    single { GeminiApiService(get()) }
    single { MLKitTranslationService() }
    single<TranslationRepository> { TranslationRepositoryImpl(get(), get()) }
}

/**
 * Domain module - provides use cases
 */
val domainModule = module {
    factory { TranslateTextUseCase(get()) }
    factory { CheckAccuracyUseCase(get()) }
}

/**
 * Presentation module - provides ViewModels
 */
val presentationModule = module {
    viewModel { TranslationViewModel(get(), get(), get()) }
}

/**
 * All app modules combined
 */
val appModules = listOf(
    networkModule,
    dataModule,
    domainModule,
    presentationModule
)

