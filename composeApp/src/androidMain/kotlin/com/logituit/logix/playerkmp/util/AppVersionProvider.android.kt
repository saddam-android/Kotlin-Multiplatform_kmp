package com.logituit.logix.playerkmp.util

import android.content.Context
import android.content.pm.PackageManager

lateinit var versionContext: Context

actual fun appVersionProvider(): String {
    return try {
        val packageInfo = versionContext.packageManager.getPackageInfo(versionContext.packageName, 0)
        packageInfo.versionName ?: "Unknown"
    } catch (e: PackageManager.NameNotFoundException) {
        "Unknown"
    }
}