package com.logituit.logix.playerkmp.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.logituit.logix.playerkmp.util.AdSizeType

internal typealias AdDisplayState = (AdState) -> Unit

enum class AdState {
    Loaded,
    Failed
}

interface AdMobManager {

    @Composable
    fun BannerAdView(trayId: String, adUnitId: String, adSizeType: AdSizeType = AdSizeType.BANNER, modifier: Modifier = Modifier, adStateChangeListener: AdDisplayState)
    
    companion object {
        const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    }
}

expect fun createAdMobManager(): AdMobManager
