package com.logituit.logix.playerkmp.util

import com.logituit.logix.playerkmp.ads.AdMobManager
import com.logituit.logix.playerkmp.data.model.AdConfigContainer
import com.logituit.logix.playerkmp.data.model.Carousel

enum class AdSizeType {
    BANNER,
    FULL_BANNER,
    MEDIUM_RECTANGLE,
    LEADERBOARD,
    SMART_BANNER,
    CUSTOM
}

/**
 * Helper class for retrieving ad configurations from config api
 */
object AdConfigHelper {

    private fun getAdSizeType(adType: String): AdSizeType {
        return when (adType.uppercase()) {
            "BANNER" -> AdSizeType.BANNER
            "FULL_BANNER" -> AdSizeType.FULL_BANNER
            "MEDIUM_RECTANGLE" -> AdSizeType.MEDIUM_RECTANGLE
            "LEADERBOARD" -> AdSizeType.LEADERBOARD
            "SMART_BANNER" -> AdSizeType.SMART_BANNER
            else -> AdSizeType.BANNER
        }
    }

    fun getAdSizeTypeForCarousel(carousel: Carousel): AdSizeType {
        return getAdSizeType(carousel.actionPath)
    }

    fun getAdUnitId(carousel: Carousel, adConfigContainer: AdConfigContainer?): String {
        if (adConfigContainer == null) {
            return AdMobManager.TEST_BANNER_AD_UNIT_ID
        }
        val categoryName = carousel.carouselType.displayName.lowercase()
        val adType = carousel.actionPath.uppercase()

        val adCategoryConfig = when (categoryName) {
            "frame" -> adConfigContainer.frame
            "fence" -> adConfigContainer.fence
            "masthead" -> adConfigContainer.frame
            else -> null
        }

        val adUnitConfig = adCategoryConfig?.gam?.find { it.adType == adType }
        return adUnitConfig?.adUnitId ?: AdMobManager.TEST_BANNER_AD_UNIT_ID
    }

    fun getAdDimensions(carousel: Carousel, adConfigContainer: AdConfigContainer?): Pair<Int, Int> {
        if (adConfigContainer == null) {
            return Pair(320, 60)
        }
        
        val categoryName = carousel.carouselType.displayName.lowercase()
        val adType = carousel.actionPath.uppercase()
        
        val adCategoryConfig = when (categoryName) {
            "frame" -> adConfigContainer.frame
            "fence" -> adConfigContainer.fence
            "masthead" -> adConfigContainer.frame
            else -> null
        }
        
        val adUnitConfig = adCategoryConfig?.gam?.find { it.adType == adType }
        
        val width = adUnitConfig?.width?.toIntOrNull() ?: 320
        val height = adUnitConfig?.height?.toIntOrNull() ?: 60
        
        return Pair(width, height)
    }
}
