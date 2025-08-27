package com.logituit.logix.playerkmp.di

import com.logituit.logix.playerkmp.player.VideoPlayer
import com.logituit.logix.playerkmp.player.VideoPlayerViewModel
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Koin module for video player components
 */
val playerModule = module {
    // Register the platform-specific VideoPlayer implementation
    single { VideoPlayer() }
    
    // Register the VideoPlayerViewModel
    factory { VideoPlayerViewModel() }
}

/**
 * Function to get the player module
 * This can be called from the app initialization
 */
fun providePlayerModule(): Module = playerModule
