package com.logituit.logix.playerkmp.di

import android.annotation.SuppressLint
import android.content.Context
import androidx.media3.common.util.UnstableApi
import com.logituit.logix.playerkmp.player.PlayerManager
import com.logituit.logix.playerkmp.player.PlayerViewModel
import com.logituit.logixsdk.logixplayer.LogixPlayerSDK
import com.logituit.logixsdk.logixplayer.player.LogixPlayer
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android-specific Koin module implementation.
 * This module provides Android-specific dependencies.
 */
@SuppressLint("UnsafeOptInUsageError")
actual val platformModule: Module = module {
    // Add Android-specific dependencies here
    // Provide LogixPlayer Instance (Singleton)
    single<LogixPlayer> { providePlayerInstance(androidContext()) }

    // Provide PlayerManager Instance (Singleton)
    single { PlayerManager(get()) }
    single { PlayerViewModel(get()) }
}

@androidx.annotation.OptIn(UnstableApi::class)
fun providePlayerInstance(context: Context): LogixPlayer {
    return LogixPlayerSDK.newLogixPlayerBuilder(context).build()
}
