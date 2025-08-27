package com.logituit.logix.playerkmp.player

import com.logituit.logix.playerkmp.data.model.Subtitles

/**
 * Represents a media item to be played by the VideoPlayer
 * This class is used across platforms to maintain a consistent interface
 */
data class LogixKMPMediaItem(
    val id: String,
    val sourceUrl: String,
    val title: String,
    val subtitleList: List<Subtitles> = emptyList(),
    val logixKMPAdConfig: LogixKMPAdConfig = LogixKMPAdConfig(),
    val isLive: Boolean = false
)

/**
 * Configurations for ads in the video player
 */
class LogixKMPAdConfig {
    private var imaAdTag: String? = null
    private var vastResponse: String? = null
    private var companionAdSize: String? = null
    
    fun setImaAdTag(adTag: String) {
        imaAdTag = adTag
    }
    fun setImaAdTagResponse(response: String) {
        vastResponse = response
    }

    fun setImaCompanionAdSize(size: String) {
        companionAdSize = size
    }
    fun getImaCompanionAdSize():String? {
       return companionAdSize
    }

    fun getImaAdTag(): String? = imaAdTag
    fun getVastResponse(): String? = vastResponse
}