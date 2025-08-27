package com.logituit.logix.playerkmp.ads

import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.logituit.logix.playerkmp.util.AdSizeType

private const val TAG = "AdMobManager"

/**
 * Android implementation of AdMobManager
 */
class AndroidAdMobManager : AdMobManager {

    @Composable
    override fun BannerAdView(trayId: String, adUnitId: String, adSizeType: AdSizeType, modifier: Modifier, adStateChangeListener: AdDisplayState) {
        val localContext = LocalContext.current
        
        key(adUnitId, adSizeType) {
            val cachedView = remember(adUnitId, adSizeType) {
                AdViewCache.getAdView(localContext, adUnitId, trayId, adSizeType, adStateChangeListener)
            }
            AndroidView(
                factory = {
                    val layout = RelativeLayout(it).apply {
                        if (cachedView.parent != null) {
                            (cachedView.parent as? ViewGroup)?.removeView(cachedView)
                        }
                        val params = RelativeLayout.LayoutParams(
                            RelativeLayout.LayoutParams.MATCH_PARENT,
                            RelativeLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            addRule(RelativeLayout.CENTER_IN_PARENT)
                        }
                        addView(cachedView, params)
                    }
                    layout
                },
                update = {
                },
                onRelease = {
                },
                onReset = {
                },
            )
        }
    }
}

actual fun createAdMobManager(): AdMobManager = AndroidAdMobManager()
