package com.logituit.logix.playerkmp.manager

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

class SettingsManager(private val settings: Settings) {

    // Save String
    fun saveString(key: String, value: String) = settings.set(key, value)
    fun getString(key: String, default: String = ""): String = settings.getStringOrNull(key) ?: default

    // Save Boolean
    fun saveBoolean(key: String, value: Boolean) = settings.set(key, value)
    fun getBoolean(key: String): Boolean = settings.getBoolean(key, false)

    // Save Int
    fun saveInt(key: String, value: Int) = settings.set(key, value)
    fun getInt(key: String, default: Int = 0): Int = settings.getInt(key, default)

}