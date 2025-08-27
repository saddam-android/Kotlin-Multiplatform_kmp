package com.logituit.logix.playerkmp.ads

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.logituit.logix.playerkmp.util.AdSizeType

object AdViewCache {
    private const val TAG = "AdViewCache"
    private val adViewCache = mutableMapOf<String, AdView>()

    fun getAdView(context: Context, adUnitId: String, trayId: String, adSizeType: AdSizeType = AdSizeType.BANNER, adStateChangeListener: AdDisplayState): AdView {
        val cacheKey = "$trayId/$adUnitId/${adSizeType.name}"
        return adViewCache.getOrPut(cacheKey) {
            Log.d(TAG, "Creating new AdView for unit ID: $adUnitId with size: ${adSizeType.name}")
            createAdView(context, adUnitId, trayId, adSizeType, adStateChangeListener).also { adView ->
                adView.loadAd(AdRequest.Builder().build())
            }
        }
    }

    private fun createAdView(context: Context, adUnitId: String, trayId: String, adSizeType: AdSizeType, adStateChangeListener: AdDisplayState): AdView {
        return AdView(context).apply {
            val adSize = when (adSizeType) {
                AdSizeType.BANNER -> AdSize.BANNER
                AdSizeType.FULL_BANNER -> AdSize.FULL_BANNER
                AdSizeType.MEDIUM_RECTANGLE -> AdSize.MEDIUM_RECTANGLE
                AdSizeType.LEADERBOARD -> AdSize.LEADERBOARD
                else-> AdSize.BANNER
            }
            setAdSize(adSize)
            this.adUnitId = adUnitId
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adStateChangeListener(AdState.Loaded)
                    Log.d(TAG, "Banner ad loaded successfully for unit ID: $adUnitId")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adStateChangeListener(AdState.Failed)
                    val cacheKey = "$trayId/$adUnitId/${adSizeType.name}"
                    adViewCache.remove(cacheKey)
                    Log.e(TAG, "Banner ad failed to load for unit ID: $adUnitId, size: ${adSizeType.name}, error: ${error.message}")
                }

                override fun onAdOpened() {
                    Log.d(TAG, "Banner ad opened for unit ID: $adUnitId")
                }

                override fun onAdClosed() {
                    Log.d(TAG, "Banner ad closed for unit ID: $adUnitId")
                }
            }
        }
    }

    fun clearCache() {
        adViewCache.values.forEach { adView ->
            adView.destroy()
        }
        adViewCache.clear()
        Log.d(TAG, "AdView cache cleared")
    }
}
