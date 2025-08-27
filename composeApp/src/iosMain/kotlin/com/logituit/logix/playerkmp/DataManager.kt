package com.logituit.logix.playerkmp

interface PlatformCallback {
    fun loadSubtitles(subtitleDict: Map<String, String>)
    fun getSubtitleAt(time: Double, languageCode:String):String
}

object  DataManager {
    private var callback: PlatformCallback? = null
    var isSubtitleLoaded: Boolean = false
    var screenWidth: Double = 0.0
    var screenHeight: Double = 0.0

    fun registerCallback(cb: PlatformCallback) {
        callback = cb
    }

    fun loadSubtitles(subtitleDict: Map<String, String>) {
        isSubtitleLoaded = false
        callback?.loadSubtitles(subtitleDict)
    }

    fun getSubtitleAt(time: Double,languageCode:String): String {
        if (isSubtitleLoaded) {
            return callback?.getSubtitleAt(time,languageCode)?: ""
        }
        return ""
    }

    fun resetProperties() {
        isSubtitleLoaded = false
    }
}