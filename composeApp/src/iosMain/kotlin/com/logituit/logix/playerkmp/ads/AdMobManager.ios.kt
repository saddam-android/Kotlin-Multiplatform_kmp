package com.logituit.logix.playerkmp.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import platform.Foundation.NSLog
import com.logituit.logix.playerkmp.util.AdSizeType

private const val TAG = "AdMobManager"

class IOSAdMobManager : AdMobManager {

    @Composable
    override fun BannerAdView(trayId: String, adUnitId: String, adSizeType: AdSizeType, modifier: Modifier, adStateChangeListener: AdDisplayState) {
        NSLog("$TAG: Displaying banner ad placeholder (stub implementation): $adUnitId, size: ${adSizeType.name}")
    }
}

actual fun createAdMobManager(): AdMobManager = IOSAdMobManager()
