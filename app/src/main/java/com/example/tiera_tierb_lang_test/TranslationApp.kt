package com.example.tiera_tierb_lang_test

import android.app.Application
import com.example.tiera_tierb_lang_test.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Application class for initializing Koin
 */
class TranslationApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@TranslationApp)
            modules(appModules)
        }
    }
}
