package com.logituit.logix.playerkmp.player

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import co.touchlab.kermit.Logger
import com.logituit.logix.playerkmp.DataManager
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.AudioLanguage
import com.logituit.logix.playerkmp.data.model.AudioTrack
import com.logituit.logix.playerkmp.data.model.MultiAudioTracks
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.Subtitle
import com.logituit.logix.playerkmp.data.model.SubtitleTracks
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutState
import com.logituit.logix.playerkmp.util.Constants.Player.SUBTITLE_DISABLED_STATE_DISPLAY_NAME
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.useContents
import kotlinx.cinterop.value
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import platform.AVFoundation.AVAssetTrack
import platform.AVFoundation.AVKeyValueStatusLoaded
import platform.AVFoundation.AVMediaCharacteristicAudible
import platform.AVFoundation.AVMediaCharacteristicLegible
import platform.AVFoundation.AVMediaCharacteristicTranscribesSpokenDialogForAccessibility
import platform.AVFoundation.AVMediaCharacteristicVisual
import platform.AVFoundation.AVMediaSelectionOption
import platform.AVFoundation.AVMetadataItem
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVURLAsset
import platform.AVFoundation.asset
import platform.AVFoundation.commonKey
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentMediaSelection
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.estimatedDataRate
import platform.AVFoundation.mediaSelectionGroupForMediaCharacteristic
import platform.AVFoundation.naturalSize
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.preferredPeakBitRate
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.AVFoundation.selectMediaOption
import platform.AVFoundation.selectedMediaOptionInMediaSelectionGroup
import platform.AVFoundation.tracksWithMediaCharacteristic
import platform.AVFoundation.volume
import platform.AVKit.AVPlayerViewController
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSArray
import platform.Foundation.NSError
import platform.Foundation.NSString
import platform.Foundation.NSTimer
import platform.Foundation.NSURL
import platform.Foundation.indexOfObject
import platform.Foundation.languageCode
import platform.Foundation.stringWithFormat
import platform.UIKit.UIApplication
import platform.UIKit.UIInterfaceOrientationLandscapeLeft
import platform.UIKit.UIInterfaceOrientationLandscapeRight
import platform.UIKit.UIInterfaceOrientationMaskLandscape
import platform.UIKit.UIInterfaceOrientationMaskPortrait
import platform.UIKit.UIInterfaceOrientationPortrait
import platform.UIKit.UIScreen
import platform.UIKit.UIWindowScene
import platform.UIKit.UIWindowSceneGeometryPreferencesIOS
import platform.darwin.NSEC_PER_SEC
import kotlin.math.abs
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIColor
import platform.UIKit.UIView
import platform.UIKit.UILabel
import platform.UIKit.*
import platform.AVFoundation.*
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSOperationQueue
import platform.darwin.dispatch_get_main_queue
import platform.QuartzCore.CALayer
import platform.CoreGraphics.CGFloat
import platform.CoreGraphics.CGSizeMake


/**
 * iOS implementation of the VideoPlayer
 */
@OptIn(ExperimentalForeignApi::class)
actual class VideoPlayer {
    // AVPlayer instance for iOS
    val avPlayer = AVPlayer()
    private var currentMediaItem: LogixKMPMediaItem? = null
    private var isPlayerPrepared = false
    private var isSeeking = false

    // Default iOS-compatible video URL for testing
    private val defaultVideoUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_ts/master.m3u8"

    private val variantUrls = mutableMapOf<Double, String>()
    private var masterPlaylistUrl: String? = null

    var subtitleLabel: UILabel? = null
    var subtitleLang: String = ""
    private var timeObserver: Any? = null

    actual fun startPlayback(mediaItem: LogixKMPMediaItem) {
        LogixLogger.d("LogixLog","Source Url : ${mediaItem.sourceUrl}")
        currentMediaItem = mediaItem
        
        // Clear any existing items
        avPlayer.replaceCurrentItemWithPlayerItem(null)
        
        // Use the default URL for iOS testing instead of the provided URL
        val videoUrl = mediaItem.sourceUrl
        LogixLogger.d("LogixLog","Using default iOS video URL: $videoUrl")
        
        // Create URL and player item
        val nsUrl = NSURL.URLWithString(videoUrl)
        val playerItem = nsUrl?.let { AVPlayerItem(it) }
        
        if (playerItem != null) {
            // Set the player item
            avPlayer.replaceCurrentItemWithPlayerItem(playerItem)
            
            // Start playback
            avPlayer.play()
            isPlayerPrepared = true
            
            // Start position updates
            startPositionUpdates()
        } else {
            LogixLogger.d("LogixLog","Failed to create player item from URL: $videoUrl")
        }
    }
    
    actual fun pausePlayback() {
        avPlayer.pause()
    }
    
    actual fun resumePlayback() {
        avPlayer.play()
    }
    
    actual fun releasePlayer() {
        stopPositionUpdates()
        avPlayer.replaceCurrentItemWithPlayerItem(null)
        isPlayerPrepared = false
    }
    
    actual fun isPlaying(): Boolean {
        return avPlayer.rate > 0 && avPlayer.error == null
    }


    
    actual fun registerWithPlayer() {
        // No specific registration needed for iOS
    }
    
    actual fun resetPlayerOnBack() {
        releasePlayer()
    }
    
    actual fun pauseOnBackground() {
        pausePlayback()
    }
    
    actual fun resumeOnForeground() {
        if (isPlayerPrepared) {
            resumePlayback()
        } else if (currentMediaItem != null) {
            startPlayback(currentMediaItem!!)
        }
    }
    
    actual fun getCurrentPosition(): Long {
        val currentTime = avPlayer.currentItem?.let { CMTimeGetSeconds(it.currentTime()) }
        return currentTime?.toLong() ?: 0L
    }
    
    actual fun getDuration(): Long {
        val duration = avPlayer.currentItem?.let { CMTimeGetSeconds(it.duration) }
        return duration?.toLong() ?: 0L
    }
    
    actual fun seekTo(position: Float) {
        isSeeking = true
        val totalDuration = avPlayer.currentItem?.duration ?: CMTimeMake(value = 0, timescale = 1000)
        val totalSeconds = CMTimeGetSeconds(totalDuration)
        if (totalSeconds.isNaN() || totalSeconds.isInfinite()) {
            return
        }
        val seekSeconds = totalSeconds * position
        val seekTime = CMTimeMakeWithSeconds(seekSeconds, preferredTimescale = NSEC_PER_SEC.toInt())

        avPlayer.seekToTime(
            time = seekTime,
            toleranceBefore = CMTimeMake(value = 0, timescale = 1000),
            toleranceAfter = CMTimeMake(value = 0, timescale = 1000)
        ) { finished -> if (finished) isSeeking = false }
    }

    actual fun isAdPlaying(): StateFlow<Boolean> {
        return MutableStateFlow(false)
    }

    actual fun isShowGoLive(): StateFlow<Boolean> {
        return MutableStateFlow(false)
    }

    actual fun currentPosition(): StateFlow<Int> {
        return MutableStateFlow(0)
    }

    actual fun totalDuration(): StateFlow<Int> {
        return MutableStateFlow(0)
    }

    actual fun seekToLiveEdge(){

    }

    private fun addTimeObserver(player: AVPlayer, intervalSeconds: Double, onTimeUpdate: (Double) -> Unit): Any {
        val interval = CMTimeMakeWithSeconds(intervalSeconds, preferredTimescale = 600)

        val observer = player.addPeriodicTimeObserverForInterval(
            interval = interval,
            queue = dispatch_get_main_queue(), // runs callback on main thread
            usingBlock = { time ->
                val seconds = CMTimeGetSeconds(time)
                onTimeUpdate(seconds)
            }
        )
        return observer // Keep a strong reference so it doesn't get removed automatically
    }

    private fun removeTimeObserver(player: AVPlayer, observer: Any) {
        player.removeTimeObserver(observer)
    }

    private fun startPositionUpdates() {
        stopPositionUpdates()
        timeObserver = addTimeObserver(avPlayer, 0.5) { time ->
            if (!subtitleLang.isEmpty()){
                subtitleLabel?.text = DataManager.getSubtitleAt(time,subtitleLang)

            }

        }
    }
    
    private fun stopPositionUpdates() {
        if (timeObserver != null) {
            removeTimeObserver(avPlayer, timeObserver!!)
            timeObserver = null
        }

    }

    actual fun isSeeking(): Boolean {
        return isSeeking
    }

    actual fun seekToPosition(secondToSeek: Long) {
        isSeeking = true
        Logger.e("SEEK_TO_POSITION_IOS : Seeking to ${secondToSeek.toInt()} seconds")
        val seekTime = CMTimeMakeWithSeconds(secondToSeek.toDouble(), preferredTimescale = NSEC_PER_SEC.toInt())
        avPlayer.seekToTime(time = seekTime,
            toleranceBefore = CMTimeMake(value = 0, timescale = 1000),
            toleranceAfter = CMTimeMake(value = 0, timescale = 1000)
        ) { finished -> if (finished) isSeeking = false }
    }

    actual fun getCurrentBrightness(): Float {
        return UIScreen.mainScreen.brightness.toFloat()
    }

    actual fun setBrightness(level: Float) {
        UIScreen.mainScreen.brightness = level.toDouble()
    }

    actual fun getMaxBrightness(): Float = 1.0f

    actual fun setVolume(level: Float) {
        avPlayer.volume = level
    }

    actual fun getVolume(): Float {
        return avPlayer.volume
    }

    actual fun getMaxVolume(): Float {
       return avPlayer.volume
    }

    actual fun getAvailableAudioTracks(): List<AudioLanguage> {
        val audioTracks = mutableListOf<AudioLanguage>()
        val currentItem = avPlayer.currentItem ?: return emptyList()

        val group = currentItem.asset.mediaSelectionGroupForMediaCharacteristic(AVMediaCharacteristicAudible)

        if (group != null && group.options.isNotEmpty()) {
            val seenLanguageTags = mutableSetOf<String>()

            group.options.forEach { option ->
                if (option !is AVMediaSelectionOption) return@forEach
                val label = extractTitle(option)
                val languageTag = option.extendedLanguageTag ?: return@forEach
                if (languageTag !in seenLanguageTags) {
                    seenLanguageTags.add(languageTag)
                    audioTracks.add(
                        AudioLanguage(
                            label = label,
                            track = mapToMultiAudioTracksIos(option),
                            isSelected = getCurrentSelectedAudioTrack() == languageTag
                        )
                    )
                }
            }
        } else {
            val currentSelected = group?.let {
                currentItem.currentMediaSelection.selectedMediaOptionInMediaSelectionGroup(
                    group
                )
            }
            if (currentSelected != null) {
                audioTracks.add(
                    AudioLanguage(
                        label = extractTitle(currentSelected),
                        track = mapToMultiAudioTracksIos(currentSelected),
                        isSelected = true
                    )
                )
            }
        }

        return audioTracks
    }

    private fun mapToMultiAudioTracksIos(avMediaSelectionOption: AVMediaSelectionOption?): MultiAudioTracks? {
        avMediaSelectionOption ?: return null

        val audioTrack = AudioTrack(
            channelCount = 2,
            codecs = null,
            label = avMediaSelectionOption.displayName,
            language = avMediaSelectionOption.extendedLanguageTag ?: avMediaSelectionOption.locale?.languageCode,
            sampleRate = 44100,
            sampleMimeType = "audio/mp4a-latm",
            selectionFlags = 4
        )

        return MultiAudioTracks(
            languageCode = avMediaSelectionOption.extendedLanguageTag ?: avMediaSelectionOption.locale?.languageCode ?: "und",
            label = avMediaSelectionOption.displayName(),
            audioTrack = arrayListOf(audioTrack)
        )
    }

    private fun extractTitle(option: AVMediaSelectionOption): String {
        val metaTitle = option.commonMetadata.firstOrNull {
            it is AVMetadataItem && it.commonKey == "title"
        }?.let { (it as AVMetadataItem).value?.toString() }

        if (metaTitle != null) {
            return metaTitle
        }

        return option.displayName
    }

    actual fun setAudioTrack(audioTrack: String) {
        val currentItem = avPlayer.currentItem ?: return
        val group = currentItem.asset.mediaSelectionGroupForMediaCharacteristic(AVMediaCharacteristicAudible)
            ?: return

        val option = group.options
            .mapNotNull { it as? AVMediaSelectionOption }
            .firstOrNull { option ->
                option.extendedLanguageTag == audioTrack || option.displayName == audioTrack
            }

        if (option != null) {
            currentItem.selectMediaOption(option, inMediaSelectionGroup = group)
        } else {
            currentItem.selectMediaOption(null, inMediaSelectionGroup = group)
        }
    }

    actual fun getCurrentSelectedAudioTrack(): String? {
        val currentItem = avPlayer.currentItem ?: return null
        val group = currentItem.asset.mediaSelectionGroupForMediaCharacteristic(AVMediaCharacteristicAudible) ?: return null
        val selectedOption = currentItem.currentMediaSelection.selectedMediaOptionInMediaSelectionGroup(group)
        return selectedOption?.extendedLanguageTag
    }

    actual fun getAvailableSubtitles(): List<Subtitle> {
        val subtitles = mutableListOf<Subtitle>()
        currentMediaItem?.subtitleList?.forEach { item ->
            val url =  item.url?:""
            if (!url.isEmpty()){
                subtitles.add(
                    Subtitle(
                        label = item.displayName?: "",
                        track = SubtitleTracks(null,item.displayName,item.language,null),
                        isSelected = false
                    )
                )
            }
        }
        return subtitles
    }

    actual fun getCurrentSelectedSubtitleLanguageTag(): String? {
        val currentItem = avPlayer.currentItem ?: return null
        val asset = currentItem.asset
        val legibleGroup = asset.mediaSelectionGroupForMediaCharacteristic(AVMediaCharacteristicLegible)

        val selectedOption = legibleGroup?.let {
            currentItem.selectedMediaOptionInMediaSelectionGroup(it)
        }
        return selectedOption?.extendedLanguageTag
    }

    actual fun setSubTitleTrack(subtitleTrack: Subtitle) {
        subtitleLang = subtitleTrack.track?.language?: ""
    }

    actual fun getPlaybackSpeed(): Float {
        return avPlayer.rate
    }

    actual fun setPlaybackSpeed(speed: Float) {
        avPlayer.rate = speed
    }

    actual fun getCurrentVideoQuality(): VideoTrackInfo? {
       val currentItem = avPlayer.currentItem ?: run {
            LogixLogger.d(message ="No current item in AVPlayer")
            return null
        }

        val asset = currentItem.asset
        val group = asset.mediaSelectionGroupForMediaCharacteristic(AVMediaCharacteristicVisual)
        if (group != null) {
            val selectedOption = currentItem.selectedMediaOptionInMediaSelectionGroup(group)
            if (selectedOption != null) {
                val assetTracks = asset.tracksWithMediaCharacteristic(AVMediaCharacteristicVisual)
                val optionIndex =
                    (group.options as? NSArray)?.indexOfObject(selectedOption)?.toInt() ?: -1
                if (optionIndex >= 0 && optionIndex < assetTracks.size) {
                    val track = assetTracks[optionIndex] as? AVAssetTrack
                    if (track != null) {
                        val bitrate = track.estimatedDataRate.toDouble()
                        val size = track.naturalSize
                        val width = size.useContents { width }
                        val height = size.useContents { height }
                        return VideoTrackInfo(
                            id = "track_$optionIndex",
                            bitrate = bitrate,
                            width = width.toInt(),
                            height = height.toInt(),
                            isSelected = true
                        )
                    }
                }
            }
            // If no specific track is selected, assume Auto mode
            return VideoTrackInfo(
                id = "auto",
                bitrate = null,
                width = null,
                height = null,
                isSelected = true
            )
        } else {
            // Fallback: Estimate current track based on current playback bitrate
            val assetTracks = asset.tracksWithMediaCharacteristic(AVMediaCharacteristicVisual)
            if (assetTracks.isNotEmpty()) {
                val track = assetTracks.first() as? AVAssetTrack
                if (track != null) {
                    val bitrate = track.estimatedDataRate.toDouble()
                    val size = track.naturalSize
                    val width = size.useContents { width }
                    val height = size.useContents { height }
                    // Find closest matching bitrate from variantUrls
                    val closestBitrate = variantUrls.keys.minByOrNull { abs(bitrate - bitrate) }
                    return VideoTrackInfo(
                        id = closestBitrate?.toString() ?: "unknown",
                        bitrate = bitrate,
                        width = width.toInt(),
                        height = height.toInt(),
                        isSelected = true
                    )
                }
            }
            // Default to Auto if no tracks are found
            return VideoTrackInfo(
                id = "auto",
                bitrate = null,
                width = null,
                height = null,
                isSelected = true
            )
        }
    }

    actual fun setVideoQuality(videoQuality: VideoTrackInfo) {
        val currentItem = avPlayer.currentItem ?: run {
            LogixLogger.d(message ="No current item in AVPlayer")
            return
        }

        // Handle Auto mode
        if (videoQuality.bitrate == null) { // Auto mode
            val masterUrl = masterPlaylistUrl ?: run {
                LogixLogger.d(message ="Master playlist URL not available")
                return
            }
            val nsUrl = NSURL.URLWithString(masterUrl) ?: run {
                LogixLogger.d(message ="Invalid master URL: $masterUrl")
                return
            }
            // Check if current item is already using the master playlist
            val currentAsset = currentItem.asset as? AVURLAsset
            if (currentAsset?.URL?.absoluteString == masterUrl) {
                LogixLogger.d(message ="Already in Auto mode with master playlist: $masterUrl")
                return
            }
            val newAsset = AVURLAsset(uRL = nsUrl, options = null)
            val newItem = AVPlayerItem(asset = newAsset)
            newItem.preferredPeakBitRate = Double.NaN
            val currentTime = avPlayer.currentTime()
            avPlayer.replaceCurrentItemWithPlayerItem(newItem)
            avPlayer.seekToTime(currentTime)
            avPlayer.play()
            LogixLogger.d(message ="Switched to Auto mode with master playlist: $masterUrl")
            return
        }

        // Try selecting via AVMediaSelectionGroup
        val asset = currentItem.asset
        val group = asset.mediaSelectionGroupForMediaCharacteristic(AVMediaCharacteristicVisual)
        if (group != null) {
            val options = group.options as? NSArray
            if (options != null) {
                var closestOption: AVMediaSelectionOption? = null
                var closestBitrateDiff = Double.MAX_VALUE
                var selectedIndex = -1

                for (i in 0 until options.count.toInt()) {
                    val option = options.objectAtIndex(i.toULong()) as? AVMediaSelectionOption
                    if (option != null) {
                        val assetTracks = asset.tracksWithMediaCharacteristic(AVMediaCharacteristicVisual)
                        if (i < assetTracks.size) {
                            val track = assetTracks[i] as? AVAssetTrack
                            if (track != null) {
                                val trackBitrate = track.estimatedDataRate.toDouble() ?: continue
                                val diff = abs(trackBitrate - (videoQuality.bitrate ?: 0.0))
                                LogixLogger.d(message ="Checking option: Index=$i, Bitrate=$trackBitrate, Diff=$diff")
                                if (diff < closestBitrateDiff) {
                                    closestBitrateDiff = diff
                                    closestOption = option
                                    selectedIndex = i
                                }
                            }
                        }
                    }
                }

                if (closestOption != null) {
                    currentItem.selectMediaOption(closestOption, group)
                    LogixLogger.d(message ="Selected track with closest bitrate: $${videoQuality.bitrate} at index $selectedIndex")
                    return
                } else {
                    LogixLogger.d(message ="No matching track found for bitrate $${videoQuality.bitrate} in media selection group")
                }
            }
        } else {
            LogixLogger.d(message ="No visual media selection group available, attempting variant URL switch")

            // Fallback to switching AVPlayerItem to variant playlist
            val closestBitrate = variantUrls.keys.minByOrNull { abs(it - (videoQuality.bitrate ?: 0.0)) }
            if (closestBitrate != null) {
                val variantUrl = variantUrls[closestBitrate]
                if (variantUrl != null) {
                    val variantNsUrl = NSURL.URLWithString(variantUrl) ?: run {
                        LogixLogger.d(message ="Invalid variant URL: $variantUrl")
                        return
                    }
                    // Check if current item is already using the variant URL
                    val currentAsset = currentItem.asset as? AVURLAsset
                    if (currentAsset?.URL?.absoluteString == variantUrl) {
                        LogixLogger.d(message ="Already using variant playlist for bitrate: $closestBitrate")
                        LogixLogger.d(message ="Already using variant playlist for bitrate_2: ${currentAsset.URL.absoluteString}")
                        return
                    }
                    val newAsset = AVURLAsset(uRL = variantNsUrl, options = null)
                    val newItem = AVPlayerItem(asset = newAsset)
                    val currentTime = avPlayer.currentTime()
                    avPlayer.replaceCurrentItemWithPlayerItem(newItem)
                    avPlayer.seekToTime(currentTime)
                    avPlayer.play()
                    LogixLogger.d(message ="Switched to variant playlist for bitrate: $closestBitrate, URL: $variantUrl")
                } else {
                    LogixLogger.d(message ="No variant URL found for bitrate $closestBitrate")
                }
            } else {
                LogixLogger.d(message ="No matching bitrate found in variant URLs for ${videoQuality.bitrate}")
            }
        }
    }

    actual fun setOrientationToLandScape(isLandScape: Boolean) {
        val windowScene =
            UIApplication.sharedApplication.connectedScenes.firstOrNull() as? UIWindowScene
        windowScene?.requestGeometryUpdateWithPreferences(
            UIWindowSceneGeometryPreferencesIOS(
                interfaceOrientations = if (isLandScape) {
                    UIInterfaceOrientationMaskLandscape
                } else {
                    UIInterfaceOrientationMaskPortrait
                }
            )
        ) { error ->
            if (error != null) {
                LogixLogger.d(message ="Failed to change orientation: ${error.localizedDescription}")
            }
        }

//        val player = avPlayer
//
//        val playerViewController = AVPlayerViewController()
//        playerViewController.player = player
//        playerViewController.modalPresentationStyle = UIModalPresentationFullScreen
//
//        val keyWindow = UIApplication.sharedApplication.delegate?.window
//        val rootViewController = keyWindow?.rootViewController
//
//        if (rootViewController != null) {
//            rootViewController.presentViewController(playerViewController, animated = true) {
//                player.play()
//            }
//        } else {
//            LogixLogger.d(message ="RootViewController is null!")
//        }
    }

    actual fun getCurrentOrientation(): DeviceOrientation {
        val windowScene = UIApplication.sharedApplication.connectedScenes.firstOrNull() as? UIWindowScene
        val interfaceOrientation = windowScene?.interfaceOrientation

        return when (interfaceOrientation) {
            UIInterfaceOrientationPortrait -> DeviceOrientation.PORTRAIT

            UIInterfaceOrientationLandscapeRight,
            UIInterfaceOrientationLandscapeLeft -> DeviceOrientation.LANDSCAPE

            else -> DeviceOrientation.UNKNOWN
        }
    }

//    actual suspend fun getVideoTracks(url: String): List<VideoTrackInfo> {
//        val playerItem = avPlayer.currentItem ?: return emptyList()
//        val accessLog = playerItem.accessLog() ?: return emptyList()
//        val events = accessLog.events ?: return emptyList()
//
//        val trackList = mutableListOf<AVPlayerItemAccessLogEvent>()
//
//        for (i in 0 until events.count()) {
//            val event = events as? AVPlayerItemAccessLogEvent
//            Logger.e()
//            if (event != null) {
//                trackList.add(event)
//            }
//        }
//
//        val tempList = trackList.map { tracks ->
//            val width = (tracks.valueForKey("indicatedVideoWidth") as? NSNumber)?.intValue ?: 0
//            val height = (tracks.valueForKey("indicatedVideoHeight") as? NSNumber)?.intValue ?: 0
//            VideoTrackInfo(
//                id = tracks.playbackSessionID,
//                bitrate = tracks.indicatedBitrate,
//                width = width,
//                height = height,
//                isSelected = false
//            )
//        }
//
//        return tempList
//    }

    @OptIn(BetaInteropApi::class)
    actual suspend fun getVideoTracks(url: String): List<VideoTrackInfo> {
        variantUrls.clear()
        masterPlaylistUrl = url

        val nsUrl = NSURL.URLWithString(url) ?: return emptyList<VideoTrackInfo>().also {
            LogixLogger.d(message ="Invalid URL: $url")
        }

        // Try AVFoundation first
        val avTracks = getTracksFromAVFoundation(nsUrl)
        val tracks = if (avTracks.isNotEmpty()) {
            avTracks
        } else {
            // Fallback to manifest parsing
            LogixLogger.d(message ="No tracks found via AVFoundation, falling back to manifest parsing")
            runBlocking { parseHLSManifest(url) }
        }

        // Add Auto track as the first option, selected by default
        return listOf(
            VideoTrackInfo(
                id = "auto",
                bitrate = null,
                width = null,
                height = null,
                isSelected = true // Default to Auto
            )
        ) + tracks.map { it.copy(isSelected = false) }
    }

    @OptIn(BetaInteropApi::class)
    suspend fun getTracksFromAVFoundation(nsUrl: NSURL): List<VideoTrackInfo> =
        suspendCancellableCoroutine { continuation ->
            val asset = AVURLAsset(uRL = nsUrl, options = null)
            val keys = listOf("tracks", "availableMediaCharacteristicsWithMediaSelectionOptions")

            asset.loadValuesAsynchronouslyForKeys(keys) {
                memScoped {
                    val errorPtr = alloc<ObjCObjectVar<NSError?>>()
                    val tracksStatus = asset.statusOfValueForKey("tracks", errorPtr.ptr)
                    val mediaStatus = asset.statusOfValueForKey(
                        "availableMediaCharacteristicsWithMediaSelectionOptions",
                        errorPtr.ptr
                    )

                    val tracks = mutableListOf<VideoTrackInfo>()

                    if (tracksStatus == AVKeyValueStatusLoaded && mediaStatus == AVKeyValueStatusLoaded) {
                        val group = asset.mediaSelectionGroupForMediaCharacteristic(
                            AVMediaCharacteristicVisual
                        )
                        if (group != null) {
                            val options = group.options as? NSArray
                            val assetTracks =
                                asset.tracksWithMediaCharacteristic(AVMediaCharacteristicVisual)
                            if (options != null) {
                                for (i in 0 until options.count.toInt()) {
                                    val option =
                                        options.objectAtIndex(i.toULong()) as? AVMediaSelectionOption
                                    if (option != null) {
                                        val id = option.mediaType ?: "track_$i"
                                        val track = assetTracks.getOrNull(i) as? AVAssetTrack
                                        val bitrate = track?.estimatedDataRate?.toDouble()
                                        val size = track?.naturalSize
                                        val width = size?.useContents { width }?.toInt()
                                        val height = size?.useContents { height }?.toInt()

                                        tracks.add(
                                            VideoTrackInfo(
                                                id = id,
                                                bitrate = bitrate,
                                                width = width,
                                                height = height,
                                                isSelected = false
                                            )
                                        )
                                    }
                                }
                            }
                        } else {
                            LogixLogger.d(message ="No visual media selection group found, trying AVAssetTrack")
                            val assetTracks =
                                asset.tracksWithMediaCharacteristic(AVMediaCharacteristicVisual)
                            assetTracks.forEachIndexed { i, trackObj ->
                                val track = trackObj as? AVAssetTrack
                                if (track != null) {
                                    val bitrate = track.estimatedDataRate.toDouble()
                                    val size = track.naturalSize
                                    val width = size.useContents { width }.toInt()
                                    val height = size.useContents { height }.toInt()
                                    tracks.add(
                                        VideoTrackInfo(
                                            id = "track_$i",
                                            bitrate = bitrate,
                                            width = width,
                                            height = height,
                                            isSelected = false
                                        )
                                    )
                                }
                            }
                        }
                        continuation.resume(tracks) { cause, _, _ -> cause }
                    } else {
                        val error = errorPtr.value?.localizedDescription ?: "Unknown error"
                        LogixLogger.d(message ="Failed to load asset: $error")
                        continuation.resume(emptyList()) { cause, _, _ -> cause }
                    }
                }
            }
        }

    private suspend fun parseHLSManifest(url: String): List<VideoTrackInfo> {
        try {
            val client = HttpClient(Darwin) {
                install(ContentNegotiation) {
                    json(Json {
                        prettyPrint = true
                        isLenient = true
                    })
                }
            }
            val manifest: String = client.get(url).body()
            val tracks = mutableListOf<VideoTrackInfo>()
            val lines = manifest.split("\n")
            var index = 0
            var currentBitrate: Double? = null

            lines.forEach { line ->
                if (line.startsWith("#EXT-X-STREAM-INF")) {
                    val attributes = line.split(",").associate {
                        val parts = it.split("=")
                        parts[0].trim() to parts.getOrNull(1)?.trim().orEmpty()
                    }
                    val bitrate = attributes["BANDWIDTH"]?.toDoubleOrNull()
                    val resolution = attributes["RESOLUTION"]?.split("x")
                    val width = resolution?.getOrNull(0)?.toIntOrNull()
                    val height = resolution?.getOrNull(1)?.toIntOrNull()
                    currentBitrate = bitrate
                    tracks.add(
                        VideoTrackInfo(
                            id = "track_$index",
                            bitrate = bitrate,
                            width = width,
                            height = height,
                            isSelected = false
                        )
                    )
                } else if (currentBitrate != null && line.isNotBlank() && !line.startsWith("#")) {
                    // Store the variant playlist URL
                    val variantUrl = if (line.startsWith("http")) {
                        line
                    } else {
                        val baseUrl = url.substringBeforeLast("/") + "/"
                        baseUrl + line
                    }
                    variantUrls[currentBitrate!!] = variantUrl
                    index++
                    currentBitrate = null
                }
            }

            client.close()
            return tracks
        } catch (e: Exception) {
            LogixLogger.d(message ="Failed to parse HLS manifest: ${e.message}")
            return emptyList()
        }
    }

    actual fun isSubtitlesDisabled(): Boolean {
        val playerItem = avPlayer.currentItem
        val legibleGroup = playerItem?.asset?.mediaSelectionGroupForMediaCharacteristic(AVMediaCharacteristicLegible)
        val selectedOption = legibleGroup?.let {
            playerItem.currentMediaSelection.selectedMediaOptionInMediaSelectionGroup(it)
        }
        return selectedOption == null
    }

    actual fun setSubtitleState(isEnabled: Boolean) {
        subtitleLang = ""
        subtitleLabel?.hidden =  !isEnabled
    }

    actual fun isPipMode(): Boolean {
        return false
    }

    actual fun preparePlayback(mediaItem: LogixKMPMediaItem, autoplay: Boolean) {
        LogixLogger.d("LogixLog","Source Url : ${mediaItem.sourceUrl}")
        currentMediaItem = mediaItem

        // Clear any existing items
        avPlayer.replaceCurrentItemWithPlayerItem(null)
        val languages:MutableMap<String, String> = mutableMapOf()
        currentMediaItem?.subtitleList?.forEach { item ->
            languages[item.language?: ""] =  item.url?: ""
        }
        DataManager.resetProperties()
        DataManager.loadSubtitles(languages)
        timeObserver = null

        // Use the default URL for iOS testing instead of the provided URL
        val videoUrl = mediaItem.sourceUrl
        LogixLogger.d("LogixLog","Using default iOS video URL: $videoUrl")

        // Create URL and player item
        val nsUrl = NSURL.URLWithString(videoUrl)
        val playerItem = nsUrl?.let { AVPlayerItem(it) }

        if (playerItem != null) {
            // Set the player item
            avPlayer.replaceCurrentItemWithPlayerItem(playerItem)
        } else {
            LogixLogger.d("LogixLog","Failed to create player item from URL: $videoUrl")
        }
    }

    actual fun play() {
        // Start playback
        avPlayer.play()
        isPlayerPrepared = true

        // Start position updates
        startPositionUpdates()
    }

    actual fun stop() {
    }

    actual fun preFetchAd(adTagUrl: String) {
    }

    actual fun playPreFetchAd() {
    }

    actual fun adState(): StateFlow<PrefetchAdState> {
        return MutableStateFlow(PrefetchAdState.PREFETCH_AD_PLAYBACK_COMPLETED)
    }

    actual fun pausePrefetchAd() {
    }

    actual fun destroyPrefetchAd() {
    }

    actual fun onTrackChanged(): StateFlow<Boolean> {
       return MutableStateFlow(false)
    }

}

/**
 * iOS implementation of the VideoPlayerView composable
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun VideoPlayerView(
    modifier: Modifier,
    videoPlayer: VideoPlayer
) {
    // Create a player view controller to handle the video display
    val playerViewController = remember { AVPlayerViewController() }
    
    // Set the player in the view controller
    playerViewController.player = videoPlayer.avPlayer
    
    // By default, show the playback controls for better user experience
    playerViewController.allowsPictureInPicturePlayback = true
    playerViewController.canStartPictureInPictureAutomaticallyFromInline = true
    playerViewController.showsPlaybackControls = false

    var lblWidth = DataManager.screenWidth
    var lblHeight = DataManager.screenWidth*9/16
    if (videoPlayer.getCurrentOrientation() == DeviceOrientation.LANDSCAPE) {
        lblWidth =  DataManager.screenHeight
        lblHeight = DataManager.screenWidth

    }
    configureSubtitleLabel(videoPlayer,lblWidth,lblHeight)
    playerViewController.view.addSubview(videoPlayer.subtitleLabel!!)
    
    // Use UIKitView to integrate the native iOS view into Compose
    UIKitView(
        factory = {
            // Return the view controller's view directly
            playerViewController.view
        },
        modifier = modifier.fillMaxSize(),
        update = { view ->
            // Ensure the player is properly set
            playerViewController.player = videoPlayer.avPlayer
        },
        onRelease = {
            // Pause playback when the view is released
            videoPlayer.pausePlayback()
        },
        properties = UIKitInteropProperties(
            isInteractive = true,
            isNativeAccessibilityEnabled = true
        )
    )
}

@OptIn(ExperimentalForeignApi::class)
fun configureSubtitleLabel(videoPlayer: VideoPlayer,width: Double,height: Double) {
    var fontSize = 12.0
    var spacing = 65.0
    if (videoPlayer.getCurrentOrientation() == DeviceOrientation.LANDSCAPE) {
        fontSize = 15.0
        spacing = 85.0
    }
    val frame = CGRectMake(x = 0.0, y = height -spacing, width = width, height = 50.0)
    videoPlayer.subtitleLabel?.removeFromSuperview()
    videoPlayer.subtitleLabel = UILabel(frame = frame)
    videoPlayer.subtitleLabel?.text = ""
    videoPlayer.subtitleLabel?.textColor = UIColor.whiteColor
    videoPlayer.subtitleLabel?.numberOfLines = 0
    videoPlayer.subtitleLabel?.textAlignment = NSTextAlignmentCenter
    videoPlayer.subtitleLabel?.lineBreakMode = NSLineBreakByWordWrapping
    videoPlayer.subtitleLabel?.font = UIFont.boldSystemFontOfSize(fontSize)
    val layer = videoPlayer.subtitleLabel!!.layer
    layer.shadowColor = UIColor.blackColor.CGColor
    layer.shadowOpacity = 0.5f
    layer.shadowOffset = CGSizeMake(2.0, 2.0)
    layer.shadowRadius = 2.0
    layer.masksToBounds = false
}
/**
 * iOS implementation of the LoadingIndicator composable
 */
@Composable
actual fun LoadingIndicator() {
    // Implement iOS-specific loading indicator
    CircularProgressIndicator()
}

/**
 * iOS implementation of the ErrorMessage composable
 */
@Composable
actual fun ErrorMessage(message: String) {
    // Implement iOS-specific error message
    Text(text = message)
}

/**
 * iOS implementation of the PlayerControls composable
 */
@Composable
actual fun PlayerControls(
    playerState: PlayerState,
    viewModel: VideoPlayerViewModel,
    navController: NavigationManager,
    showControls: MutableState<Boolean>,
    isLive: Boolean,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    hideControlOnOrientation: MutableState<Int>,
    minimizeLayoutState: MinimizeLayoutState,
    currentPlayingItem: RailCardData?,
    ) {
    val requester = remember { FocusRequester() }
    val playerModifier by remember {
        derivedStateOf {
            if (viewModel.getCurrentOrientation() == DeviceOrientation.LANDSCAPE) {
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .focusRequester(requester)
                    .focusable()
            } else {
                Modifier.aspectRatio(1.77f)
            }
        }
    }

    PlayerController(
        playerState,
        viewModel,
        navController,
        showControls,
        isLive,
        playerModifier,
        onPlayPause,
        onSeek,
        hideControlOnOrientation,
        minimizeLayoutState,
        currentPlayingItem
    )
}

actual fun convertMillisecondsToMinSecsFormat(milliSec: Long): String {
    if (milliSec <= 0) return "0:00"

    val hours = milliSec / 3600
    val mins = (milliSec / 60) % 60
    val secs = milliSec % 60

    val minsString = NSString.stringWithFormat("%02d", mins)
    val secsString = NSString.stringWithFormat("%02d", secs)
    val hoursString = NSString.stringWithFormat("%02d", hours)

    return when {
        hours > 0 -> "$hoursString:$minsString:$secsString"
        mins > 0 -> "$mins:$secsString"
        else -> "0:$secsString"
    }
}

@Composable
actual fun PrefetchAdPlayerView(
    modifier: Modifier,
    videoPlayer: VideoPlayer
) {
}
