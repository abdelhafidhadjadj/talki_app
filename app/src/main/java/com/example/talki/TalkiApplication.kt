package com.example.talki

import android.app.Application
import android.util.Log
import com.example.auth.di.authModule
import com.example.chat.di.chatModule
import com.example.splash.di.splashModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Application class for Talki
 * Initializes Koin for dependency injection
 */
class TalkiApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        Log.d("TalkiApplication", "Application onCreate called")

        // Initialize Koin
        startKoin {
            // Log Koin into Android logger
            androidLogger(Level.DEBUG)

            // Reference Android context
            androidContext(this@TalkiApplication)

            // Load modules
            modules(authModule, splashModule, chatModule)

        }

        Log.d("TalkiApplication", "Koin started successfully")
    }
}