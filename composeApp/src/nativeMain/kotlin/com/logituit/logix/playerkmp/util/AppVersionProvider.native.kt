package com.logituit.logix.playerkmp.util

import platform.Foundation.NSBundle

actual fun appVersionProvider(): String {
    return NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
        ?: "Unknown"
}