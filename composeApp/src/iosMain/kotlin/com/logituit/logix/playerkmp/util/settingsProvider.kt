package com.logituit.logix.playerkmp.util

import com.russhwolf.settings.Settings
import com.russhwolf.settings.NSUserDefaultsSettings
import platform.Foundation.NSUserDefaults

actual fun settingsProvider(): Settings {
    // Get the standard UserDefaults instance
    val userDefaults = NSUserDefaults.standardUserDefaults
    // Return a SharedPreferencesSettings instance using NSUserDefaults
    return NSUserDefaultsSettings(userDefaults)
}