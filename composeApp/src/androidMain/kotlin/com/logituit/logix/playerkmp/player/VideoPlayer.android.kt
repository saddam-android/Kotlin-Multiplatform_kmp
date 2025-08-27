package com.logituit.logix.playerkmp.player

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.media.AudioManager
import android.provider.Settings
import android.util.Log
import android.view.SurfaceView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
import com.logituit.logix.playerkmp.data.model.AudioLanguage
import com.logituit.logix.playerkmp.data.model.AudioTrack
import com.logituit.logix.playerkmp.data.model.MultiAudioTracks
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.Subtitle
import com.logituit.logix.playerkmp.data.model.SubtitleTracks
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.player.PlayerCallbackHolder
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutState
import com.logituit.logix.playerkmp.util.Constants.Player.SELECTION_FLAG_AUTO_SELECT
import com.logituit.logix.playerkmp.util.Constants.Player.SELECTION_FLAG_DEFAULT_AUTO_SELECT
import com.logituit.logix.playerkmp.util.Constants.Player.SELECTION_FLAG_DEFAULT_AUTO_SELECT_FORCED
import com.logituit.logixsdk.logixplayer.LogixPlayerSDK
import com.logituit.logixsdk.logixplayer.model.AdConfigs
import com.logituit.logixsdk.logixplayer.model.AdObstructionPurpose
import com.logituit.logixsdk.logixplayer.model.AdObstructionView
import com.logituit.logixsdk.logixplayer.model.MultiAudioTrack
import com.logituit.logixsdk.logixplayer.model.SubtitleTrack
import com.logituit.logixsdk.logixplayer.model.VideoTrack
import com.logituit.logixsdk.logixplayer.player.LogixMediaItem
import com.logituit.logixsdk.logixplayer.player.LogixPlayer
import com.logituit.logixsdk.logixplayer.player.LogixPlayerView
import com.logituit.logixsdk.logixplayer.player.LogixSubtitle
import com.logituit.sdk.adprefetch.AdPrefetchHelper
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val TAG = "VideoPlayer"

/**
 * Android implementation of the VideoPlayer
 */
@SuppressLint("ServiceCast")
@UnstableApi
actual class VideoPlayer : KoinComponent {
    // Inject LogixPlayer and PlayerManager from Koin
    private val logixPlayer: LogixPlayer by inject()
    val playerManager: PlayerManager by inject()
    private val context: Context by inject()
    private val viewModel: PlayerViewModel by inject()
    private var isPausedOnBackground = false

    // Audio manager for volume control
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    actual fun startPlayback(mediaItem: LogixKMPMediaItem) {
        /*Log.d(TAG, "Starting playback for ${mediaItem.id}")
        val logixMediaItem = createLogixMediaItem(mediaItem)
        playerManager.prepare(logixMediaItem)
        playerManager.play()*/
    }

    actual fun preparePlayback(mediaItem: LogixKMPMediaItem, autoplay: Boolean) {
        Log.d(TAG, "Preparing player for  ${mediaItem.title}")
        val logixMediaItem = createLogixMediaItem(mediaItem)
        playerManager.preparewithAutoplay(logixMediaItem,autoplay)
    }

    actual fun play() {
        Log.d(TAG, "Playing content player")
        playerManager.play()
    }

    actual fun stop() {
        Log.d(TAG, "Stopping content player")
        playerManager.stop()
    }

    // PreFetch Ads
    actual fun playPreFetchAd() {
        viewModel.playPreFetchAd()
    }

    actual fun preFetchAd(adTagUrl: String){
        viewModel.prefetchAd(context, adTagUrl)
    }

    actual fun pausePrefetchAd(){
        viewModel.pausePreFetchAd()
    }

    actual fun destroyPrefetchAd(){
        viewModel.destroyPrefetchAd()
    }

    actual fun adState(): StateFlow<PrefetchAdState> {
       return viewModel.prefetchAdState
    }


    actual fun pausePlayback() {
        Log.d(TAG, "Pausing playback")
        playerManager.pause()
    }
    
    actual fun resumePlayback() {
        Log.d(TAG, "Resuming playback")
        playerManager.play()
    }

    actual fun releasePlayer() {
        Log.d(TAG, "Releasing player")
        playerManager.releasePlayer()
    }
    
    actual fun isPlaying(): Boolean {
        return playerManager.isPlaying()
    }
    
    actual fun registerWithPlayer() {
        Log.d(TAG, "Registering with player")
        // Implementation depends on your existing LogixPlayerSDK
    }
    
    actual fun resetPlayerOnBack() {
        Log.d(TAG, "Resetting player on back")
        releasePlayer()
    }
    
    actual fun pauseOnBackground() {
        Log.d(TAG, "Pausing on background")
        pausePlayback()
        isPausedOnBackground = true
    }
    
    actual fun resumeOnForeground() {
        Log.d(TAG, "Resuming on foreground")
        if(isPausedOnBackground) {
            resumePlayback()
            isPausedOnBackground = false
        }
    }
    
    actual fun getCurrentPosition(): Long {
        return playerManager.getCurrentPosition()
    }
    
    actual fun getDuration(): Long {
        return playerManager.getDuration()
    }
    
    actual fun seekTo(position: Float) {
        playerManager.seekTo(position)
    }

    actual fun seekToPosition(secondToSeek: Long) {
        playerManager.seekToPosition(secondToSeek)
    }

    actual fun isSeeking(): Boolean {
        return false
    }

    actual fun setVolume(level: Float) {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, level.toInt(), 0)
    }

    actual fun isAdPlaying(): StateFlow<Boolean> {
        return viewModel.isAdPlaying
    }

    actual fun isShowGoLive(): StateFlow<Boolean> {
        return viewModel.isShowGoLive
    }

    actual fun currentPosition(): StateFlow<Int> {
        return viewModel.currentPosition
    }

    actual fun totalDuration(): StateFlow<Int> {
        return viewModel.totalDuration
    }

    actual fun seekToLiveEdge() {
        playerManager.seekToLiveEdge()
    }

    actual fun getVolume(): Float {
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return currentVolume.toFloat()
    }

    actual fun getMaxVolume(): Float {
        return audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat()
    }
    
    /**
     * Create a LogixMediaItem from the common MediaItem
     */
    private fun createLogixMediaItem(mediaItem: LogixKMPMediaItem): com.logituit.logixsdk.logixplayer.player.LogixMediaItem {
        Log.d("Logix","Subtitle details--> ${mediaItem.subtitleList}")
        return com.logituit.logixsdk.logixplayer.player.LogixMediaItem(
            id = mediaItem.id,
            sourceUrl = mediaItem.sourceUrl,
            title = mediaItem.title,
            streamType = if (mediaItem.isLive) LogixMediaItem.StreamType.LIVE else LogixMediaItem.StreamType.VOD,
            adConfigs = AdConfigs().apply {
                if (mediaItem.logixKMPAdConfig.getVastResponse().isNullOrEmpty().not()) {
                    setAdMaxMediaBitrateInBps(700000)
                    setImaAdTagResponse(mediaItem.logixKMPAdConfig.getVastResponse())
                } else if (mediaItem.logixKMPAdConfig.getImaAdTag().isNullOrEmpty().not()){
                    setImaAdTag(mediaItem.logixKMPAdConfig.getImaAdTag())
                }
                setImaCompanionAdSize(mediaItem.logixKMPAdConfig.getImaCompanionAdSize())
            },
            subtitleList =
                mediaItem.subtitleList.map {
                    LogixSubtitle(
                        id = "1",
                        language = it.language?:"",
                        label = it.displayName?:"",
                        url = it.url?:"",
                        mimeType = it.mimetype?:""
                    )
                }
            )
    }

    actual fun getCurrentBrightness(): Float {
        val activity = context as? Activity ?: return 0.5f
        val layoutParams = activity.window.attributes

        return if (layoutParams.screenBrightness >= 0f) {
            layoutParams.screenBrightness
        } else {
            try {
                val brightness = Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS
                )
                brightness / 255f
            } catch (e: Exception) {
                e.printStackTrace()
                0.5f
            }
        }
    }

    actual fun setBrightness(level: Float) {
        val activity = context as Activity
        val window = activity.window
        val layoutParams = window?.attributes
        layoutParams?.screenBrightness = level
        window?.attributes = layoutParams
    }

    actual fun getMaxBrightness(): Float = 255f

    actual fun getCurrentSelectedAudioTrack(): String? {
        return playerManager.getCurrentSelectedAudioLanguage()
    }

    actual fun getAvailableAudioTracks(): List<AudioLanguage> {
        val audioTracks = mutableListOf<AudioLanguage>()
        playerManager.getMultiAudioTracks()?.forEach { audio ->
            val isAutoSelected = audio.audioTrack.any { track ->
                track.selectionFlags == SELECTION_FLAG_AUTO_SELECT ||
                        track.selectionFlags == SELECTION_FLAG_DEFAULT_AUTO_SELECT ||
                        track.selectionFlags == SELECTION_FLAG_DEFAULT_AUTO_SELECT_FORCED
            }

            audioTracks.add(
                AudioLanguage(
                    label = audio.label,
                    track = mapToMultiAudioTracks(audio),
                    isSelected = isAutoSelected
                )
            )
        }
        return audioTracks
    }

    private fun mapToMultiAudioTracks(audioLanguage: MultiAudioTrack): MultiAudioTracks {
        val audioTracksList = audioLanguage.audioTrack.map { track ->
            AudioTrack(
                channelCount = track.channelCount,
                codecs = track.codecs,
                label = track.label,
                language = track.language,
                sampleRate = track.sampleRate,
                sampleMimeType = track.sampleMimeType,
                selectionFlags = track.selectionFlags
            )
        }.toCollection(ArrayList())

        return MultiAudioTracks(
            languageCode = audioLanguage.languageCode,
            label = audioLanguage.label,
            audioTrack = audioTracksList,
        )
    }

    actual fun setAudioTrack(audioTrack: String) {
        playerManager.setAudioLanguage(audioTrack)
    }

    actual fun getAvailableSubtitles(): List<Subtitle> {
        return playerManager.getSubtitleTracks()?.map { track ->
            Subtitle(
                label = track.label ?: "Unknown",
                track = mapToSubtitleTracks(track),
                isSelected = false
            )
        } ?: emptyList()
    }

    private fun mapToSubtitleTracks(subtitleTrack: SubtitleTrack): SubtitleTracks {
        return SubtitleTracks(
            id = subtitleTrack.id,
            label = subtitleTrack.label ?: "Off",
            language = subtitleTrack.language,
            mimeType = subtitleTrack.sampleMimeType
        )
    }

    actual fun getCurrentSelectedSubtitleLanguageTag(): String? {
        TODO()
        //return playerManager.getSubtitleTracks()
    }

    actual fun setSubTitleTrack(subtitleTrack: Subtitle) {
        playerManager.setSubtitle(subtitleTrack)
    }

    actual fun getPlaybackSpeed(): Float {
        return playerManager.getPlaybackSpeed()
    }

    actual fun setPlaybackSpeed(speed: Float) {
        playerManager.setPlaybackSpeed(speed)
    }

    actual fun getCurrentVideoQuality(): VideoTrackInfo? {
        return playerManager.getCurrentVideoTrack()?.let { track ->
            VideoTrackInfo(
                id = track.id,
                bitrate = track.bitrate,
                width = track.height,
                height = track.width
            )
        }
    }

    actual fun setVideoQuality(videoQuality: VideoTrackInfo) {
        val format = Format.Builder()
            .setId(videoQuality.id ?: "auto")
            .setWidth(videoQuality.width ?: 0)
            .setHeight(videoQuality.height ?: 0)
            .setPeakBitrate(videoQuality.bitrate?.toInt() ?: 0)
            .setSelectionFlags(0)
            .build()
        val videoTrack = VideoTrack(format = format)

        if (videoTrack.id == "auto") playerManager.setVideoTrack(null)
        else playerManager.setVideoTrack(videoTrack)
    }

    actual fun setOrientationToLandScape(isLandScape: Boolean) {
        playerManager.setOrientationToLandscapeMode(isLandScape)
        PlayerCallbackHolder.callback?.onOrientationChange(isLandScape)
    }

    actual fun getCurrentOrientation(): DeviceOrientation {
        val orientation = context.resources.configuration.orientation

        return when (orientation) {
            Configuration.ORIENTATION_PORTRAIT -> DeviceOrientation.PORTRAIT
            Configuration.ORIENTATION_LANDSCAPE -> DeviceOrientation.LANDSCAPE
            else -> DeviceOrientation.UNKNOWN
        }
    }

    actual suspend fun getVideoTracks(url: String): List<VideoTrackInfo> {
        val videoTracks = playerManager.getVideoTracks()

        val mappedTracks = videoTracks?.map { track ->
            VideoTrackInfo(
                id = track.id,
                bitrate = track.bitrate.toDouble(),
                width = track.width,
                height = track.height,
                isSelected = false
            )
        } ?: emptyList()

        val autoTrack = VideoTrackInfo(
            id = "auto",
            bitrate = null,
            width = null,
            height = null,
            isSelected = true
        )

        val finalList = listOf(autoTrack) + mappedTracks
        return finalList
    }

    actual fun isSubtitlesDisabled(): Boolean {
        return playerManager.isSubtitlesDisabled()
    }

    actual fun setSubtitleState(isEnabled: Boolean) {
        playerManager.setSubtitleState(isEnabled)
    }

    actual fun isPipMode(): Boolean {
        return playerManager.isPipMode()
    }

    actual fun onTrackChanged() : StateFlow<Boolean> {
       return viewModel.onTrackChangedCalled
    }

}

/**
 * Android implementation of the VideoPlayerView composable
 */
@OptIn(UnstableApi::class)
@Composable
actual fun VideoPlayerView(
    modifier: Modifier,
    videoPlayer: VideoPlayer
) {
    LaunchedEffect(Unit) {
        Log.d("Logix", "Preparing player for : VideoPlayerView Composed")
    }
    val orientation = LocalConfiguration.current.orientation
    val isLandscape = orientation == Configuration.ORIENTATION_LANDSCAPE
    val isPIPMode = videoPlayer.isPipMode()
    //val isMiniLayout = minimizeLayoutState.currentValue == MinimizeLayoutValue.Expanded
    val playerModifier = if (isPIPMode) {
        Modifier.fillMaxWidth()
    } else if (isLandscape) {
        Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    } else {
        Modifier
            .fillMaxWidth()
            .aspectRatio(16 / 9f)
    }
    AndroidView(
        modifier = playerModifier,
        factory = { ctx ->
            Log.d("Logix", "Preparing player for : Attaching PlayerView...")
            LogixPlayerView(ctx).apply {
                setSecureSurface(false)
                useController = false
                setZoomMode(LogixPlayerView.ZOOM_MODE_NONE)
                resizeMode = RESIZE_MODE_ZOOM
                (videoSurfaceView as SurfaceView).setZOrderMediaOverlay(true)
                videoPlayer.playerManager.attachPlayerView(this)
                controllerShowTimeoutMs = 3000
                controllerHideOnTouch = false
                setSubtitleBottomMargin(20)
            }
        }
    )

    // Ad view
    AndroidView(
        factory = { ctx ->
            FrameLayout(ctx).apply {
                Log.d("Logix", "Preparing player for : Attaching content AD PlayerView...")
                videoPlayer.playerManager.setAdPlayer(this)
                LogixPlayerSDK.addFriendlyObstructionViews(
                    AdObstructionView(
                        this,
                        AdObstructionPurpose.VIDEO_CONTROLS,
                        true,
                    ),
                )
            }
        }
    )
}


@OptIn(UnstableApi::class)
@Composable
actual fun PrefetchAdPlayerView(
    modifier: Modifier,
    videoPlayer: VideoPlayer
) {
    val context = LocalContext.current
    var frameLayout by remember { mutableStateOf<FrameLayout?>(null) }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            FrameLayout(ctx).apply {
                Log.d("Logix", "Preparing player for : Attaching PrefetchAd Player view...")
                frameLayout = this
            }
        },
        update = { view ->
            Log.d("Logix", "Preparing player for : Updating  PrefetchAd Player view...")
            view.removeAllViews()
            AdPrefetchHelper.getPrefetchAdPlayerView(context)?.let { oldView ->
                (oldView.parent as? ViewGroup)?.removeView(oldView)
                videoPlayer.playerManager.removeAdPlayer(view)
            }
            val prefetchAdView = AdPrefetchHelper.getPrefetchAdPlayerView(context)
            view.addView(prefetchAdView)
            videoPlayer.playerManager.setAdPlayer(view)
            LogixPlayerSDK.addFriendlyObstructionViews(
                AdObstructionView(
                    view,
                    AdObstructionPurpose.VIDEO_CONTROLS,
                    true,
                )
            )
        }
    )
}




/**
 * Android implementation of the LoadingIndicator composable
 */
@Composable
actual fun LoadingIndicator() {
    CircularProgressIndicator(
        color = Color.Magenta
    )
}

/**
 * Android implementation of the ErrorMessage composable
 */
@Composable
actual fun ErrorMessage(message: String) {
    Text(
        text = message,
        color = Color.Red
    )
}

/**
 * Android implementation of the PlayerControls composable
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
    // Implement player controls UI here based on your design requirements
    // This can be customized based on your UI requirements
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

/**
 * Helper class for managing audio volume
 */
private class AudioVolumeManager(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    
    fun increaseVolume() {
        audioManager?.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
    }
    
    fun decreaseVolume() {
        audioManager?.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
    }
}

actual fun convertMillisecondsToMinSecsFormat(milliSec: Long): String {
    if (milliSec <= 0) return "0:00"

    val totalSecs = milliSec / 1000
    val hours = totalSecs / 3600
    val mins = (totalSecs / 60) % 60
    val secs = totalSecs % 60

    val minsString = mins.toString().padStart(2, '0')
    val secsString = secs.toString().padStart(2, '0')
    val hoursString = hours.toString().padStart(2, '0')

    return when {
        hours > 0 -> "$hoursString:$minsString:$secsString"
        mins > 0 -> "$mins:$secsString"
        else -> "0:$secsString"
    }
}