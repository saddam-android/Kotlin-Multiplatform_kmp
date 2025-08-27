package com.logituit.logix.playerkmp

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.logituit.logix.playerkmp.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Android-specific initialization for LogixPlayerApp
 */
actual object LogixPlayerApp {
    /**
     * Initialize the app with Android-specific configuration
     * This should be called from the Application class
     */
    actual fun initialize() {
        // No-op for Android as initialization happens in initializeWithContext
    }
    
    /**
     * Android-specific initialization that takes a context
     * This should be called from the Application class
     */
    fun initializeWithContext(context: Context) {
        // Initialize Koin with Android context
        startKoin {
            androidContext(context)
            modules(
                com.logituit.logix.playerkmp.di.appModule,
                platformModule,
                com.logituit.logix.playerkmp.di.providePlayerModule()
            )
        }
    }

    fun Context.isPipSupported(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }
}
