package com.logituit.logix.playerkmp.ui.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.logituit.logix.playerkmp.ads.AdDisplayState
import com.logituit.logix.playerkmp.ads.AdMobManager
import com.logituit.logix.playerkmp.ui.viewmodel.AdMobViewModel
import com.logituit.logix.playerkmp.util.AdSizeType
import org.koin.compose.koinInject

@Composable
fun AdMobBanner(
    trayId: String,
    adUnitId: String = AdMobManager.TEST_BANNER_AD_UNIT_ID,
    adSizeType: AdSizeType = AdSizeType.BANNER,
    modifier: Modifier = Modifier.fillMaxWidth(),
    adStateChangeListener: AdDisplayState
) {
    val viewModel = koinInject<AdMobViewModel>()
    viewModel.adMobManager.BannerAdView(
        trayId = trayId,
        adUnitId = adUnitId,
        adSizeType = adSizeType,
        modifier = modifier,
        adStateChangeListener = adStateChangeListener
    )
}
