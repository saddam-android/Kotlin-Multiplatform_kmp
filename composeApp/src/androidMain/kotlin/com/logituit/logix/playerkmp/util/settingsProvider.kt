package com.logituit.logix.playerkmp.util

import android.content.Context
import com.logituit.logix.playerkmp.util.Constants.SharePerformance.SETTINGS
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

private lateinit var appContext: Context

fun initKmpSettings(context: Context) {
    appContext = context.applicationContext
}

actual fun settingsProvider(): Settings {
    val prefs = appContext.getSharedPreferences(SETTINGS, Context.MODE_PRIVATE)
    return SharedPreferencesSettings(prefs)
}