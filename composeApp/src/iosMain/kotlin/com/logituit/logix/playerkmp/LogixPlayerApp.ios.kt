package com.logituit.logix.playerkmp

import com.logituit.logix.playerkmp.di.initKoin
import com.logituit.logix.playerkmp.di.platformModule
import com.logituit.logix.playerkmp.di.providePlayerModule

/**
 * iOS-specific implementation of LogixPlayerApp
 */
actual object LogixPlayerApp {
    /**
     * Initialize the app for iOS
     */
    actual fun initialize() {
        // Initialize Koin for dependency injection
        initKoin(
            platformModule = platformModule,
            appDeclaration = {
                modules(
                    providePlayerModule()
                )
            }
        )
    }
}

