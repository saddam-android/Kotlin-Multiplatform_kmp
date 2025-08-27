package com.logituit.logix.playerkmp.player

import android.content.Context
import android.util.Log
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import com.logituit.logix.playerkmp.data.model.Subtitle
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logixsdk.logixplayer.LogixPlayerSDK
import com.logituit.logixsdk.logixplayer.ads.LogixAdsListener
import com.logituit.logixsdk.logixplayer.model.MultiAudioTrack
import com.logituit.logixsdk.logixplayer.model.SubtitleTrack
import com.logituit.logixsdk.logixplayer.model.VideoTrack
import com.logituit.logixsdk.logixplayer.player.LogixMediaItem
import com.logituit.logixsdk.logixplayer.player.LogixPlayer
import com.logituit.logixsdk.logixplayer.player.LogixPlayerEventListener
import com.logituit.logixsdk.logixplayer.player.LogixPlayerView
import com.logituit.sdk.adprefetch.AdPrefetchListener

@OptIn(UnstableApi::class)
class PlayerManager(
    private val player: LogixPlayer
) {

    var playerListener: PlayerListener? = null
    private var _isPipMode = false

    fun attachPlayerView(view: LogixPlayerView) {
        player.attachPlayerView(view)
    }

    fun detachPlayerView(view: LogixPlayerView) {
        player.detachPlayerView(view)
    }

    fun releasePlayer(){
        player.release()
    }

    fun preparewithAutoplay(mediaItem: LogixMediaItem,autoplay: Boolean) {
        LogixPlayerSDK.userAgent = "LogixPlayerSDK"
        player.setProgressUpdateInterval(1000L)
        if (mediaItem.sourceUrl?.isEmpty() == false) {
            LogixLogger.d("LogixLog","PlayerManager Source URL: ${mediaItem.sourceUrl} ")
            player.playWithAutoStart(mediaItem,autoplay)
        }
    }

    fun play() {
        player.play()
    }

    fun pause() {
        player.pause()
    }

    fun resume() {
        player.resume()
    }

    fun stop() {
        player.stop()
    }

    fun getCurrentPosition(): Long {
        return player.getCurrentPosition()
    }

    fun getDuration(): Long {
        return player.getDuration()
    }

    fun getWindowDefaultPositionMs(): Long {
        return player.getWindowDefaultPositionMs()
    }

    fun setPlayerListener(listener: LogixPlayerEventListener) {
        player.setPlayerListener(listener)
    }

    fun setAdListener(listener: LogixAdsListener) {
        player.setLogixAdsListener(listener)
    }

    // Prefetch Ads
    fun setPreFetchAdsListener(listener: AdPrefetchListener){
        Log.d("Logix", "Preparing player for : setPreFetch Ads Listener...")
        com.logituit.sdk.adprefetch.AdPrefetchHelper.setLogixAdsListener(listener)
    }

    fun initPrefetchAd(context: Context, adTagUrl: String, prefetchAdsListener: AdPrefetchListener) {
        destroyPrefetchAd()//release prefetch player before init
        Log.d("Logix", "Preparing player for : prefetching Ad...")
        com.logituit.sdk.adprefetch.AdPrefetchHelper.init(context)
        com.logituit.sdk.adprefetch.AdPrefetchHelper.setLogixAdsListener(prefetchAdsListener)
        com.logituit.sdk.adprefetch.AdPrefetchHelper.prefetchAd(adTagUrl,null)
    }

    fun playPreFetchAd(){
        com.logituit.sdk.adprefetch.AdPrefetchHelper.playAd()
    }
    fun pausePreFetchAd(){
        com.logituit.sdk.adprefetch.AdPrefetchHelper.pauseAd()
    }

    fun performPreFetchAdClick(){
        com.logituit.sdk.adprefetch.AdPrefetchHelper.performAdClick()
    }

    fun destroyPrefetchAd(){
        Log.d("Logix", "destroyPrefetchAd player for : prefetching Ad...")
        com.logituit.sdk.adprefetch.AdPrefetchHelper.destroy()
    }

    fun isPreFetchAdPlaying() : Boolean {
       return com.logituit.sdk.adprefetch.AdPrefetchHelper.isAdPlaying()
    }

    fun setAdPlayer(layout: FrameLayout) {
        player.setAdControllerView(layout)
    }

    fun removeAdPlayer(layout: FrameLayout){
        player.removeAdControllerView(layout)
    }

    fun seekToPosition(position: Long) {
        player.seekTo(position)
    }

    fun seekTo(value: Float) {
        player.seekTo((value * getDuration()).toLong())
    }

    fun isPlaying(): Boolean {
        return player.isPlaying()
    }

    fun setPipMode(value: Boolean) {
        _isPipMode = value
        player.setPipMode(value)
    }

    fun isPipMode(): Boolean = _isPipMode

    fun isAdPlaying(): Boolean {
        return player.isAdPlaying()
    }

    fun setVideoTrack(track: VideoTrack?) {
        if (track == null) {
            player.setAutoModeForVideo()
        } else {
            player.setVideoTrack(track)
        }
    }

    fun getMultiAudioTracks(): ArrayList<MultiAudioTrack>? {
        return player.getMultiAudioTracks()
    }

    fun getCurrentSelectedAudioLanguage(): String? {
        return player.getCurrentAudioTrackLanguage()
    }

    fun setAudioLanguage(languageCode: String?) {
        player.setAudioTrackByLanguage(languageCode)
    }

    fun isSubtitlesDisabled(): Boolean {
        return player.isSubtitlesDisabled()
    }

    fun getSubtitleTracks(): List<SubtitleTrack>? {
        return player.getSubtitles()
    }

    fun setSubtitleState(enable: Boolean) {
        if (enable) {
            player.enableSubtitles()
        } else {
            player.disableSubtitles()
        }
    }

    fun setSubtitle(subtitle: Subtitle) {
        val format = Format.Builder()
            .setId(subtitle.track?.id)
            .setLabel(subtitle.label)
            .setLanguage(subtitle.track?.language)
            .setSampleMimeType(subtitle.track?.mimeType)
            .setAverageBitrate(-1)
            .build()
        val subtitleTrack = SubtitleTrack(
            format = format,
        )
        subtitleTrack.let { player.setSubtitleTrack(subtitleTrack) }
    }

    fun getPlaybackSpeed(): Float {
        return player.getPlaybackSpeed()
    }

    fun setPlaybackSpeed(speed: Float) {
        player.setPlaybackSpeed(speed)
    }

    fun seekToLiveEdge() {
        player.seekToLiveEdge()
    }

    fun setOrientationToLandscapeMode(isLandscape: Boolean) {
        if (isLandscape) playerListener?.onOrientationChange(1)
        else playerListener?.onOrientationChange(0)
    }

    fun hasPostRollAd(): Boolean {
        return player.getAdCuePoints()?.hasPostRollAd() ?: false
    }

    fun getCurrentVideoTrack(): VideoTrackInfo? {
        val track = player.getCurrentVideoTrack()
        return track?.let {
            VideoTrackInfo(
                id = it.id,
                bitrate = it.bitrate.toDouble(),
                width = it.width,
                height = it.height,
            )
        }
    }

    fun getVideoTracks(): List<VideoTrack>? {
        return player.getVideoTracks()
    }

    private fun getLanguageLabel(languageTag: String?): String {
        return when (languageTag?.lowercase()) {
            "en", "en-us", "en-gb" -> "English"
            "es", "es-es", "es-mx" -> "Spanish"
            "fr", "fr-fr", "fr-ca" -> "French"
            "de", "de-de" -> "German"
            "it", "it-it" -> "Italian"
            "ja", "ja-jp" -> "Japanese"
            "zh", "zh-cn", "zh-tw" -> "Chinese"
            "ko", "ko-kr" -> "Korean"
            "hi", "hi-in" -> "Hindi"
            "ar", "ar-sa" -> "Arabic"
            "ru", "ru-ru" -> "Russian"
            "pt", "pt-pt", "pt-br" -> "Portuguese"
            else -> "Unknown"
        }
    }

    fun switchToPortrait() {
        player.switchToPortrait()
    }

    fun switchToLandscape() {
        player.switchToLandscape()
    }
}