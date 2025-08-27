package com.logituit.logix.playerkmp.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import com.logituit.logix.playerkmp.data.model.AudioLanguage
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.Subtitle
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutState
import kotlinx.coroutines.flow.StateFlow

/**
 * Cross-platform video player interface
 * This is the main entry point for the video player functionality
 */
expect class VideoPlayer() {
    fun startPlayback(mediaItem: LogixKMPMediaItem)
    fun preparePlayback(mediaItem: LogixKMPMediaItem, autoplay: Boolean)
    fun play()
    fun stop()
    fun pausePlayback()
    fun resumePlayback()
    fun releasePlayer()
    fun isPlaying(): Boolean
    fun registerWithPlayer()
    fun resetPlayerOnBack()
    fun pauseOnBackground()
    fun resumeOnForeground()
    fun getCurrentPosition(): Long
    fun getDuration(): Long
    fun seekTo(position: Float)
    fun seekToPosition(secondToSeek: Long)
    fun isSeeking(): Boolean
    fun getCurrentBrightness(): Float
    fun setBrightness(level: Float)
    fun getMaxBrightness(): Float
    fun setVolume(level: Float)
    fun getVolume(): Float
    fun getMaxVolume(): Float
    fun getAvailableAudioTracks(): List<AudioLanguage>
    fun setAudioTrack(audioTrack: String)
    fun getCurrentSelectedAudioTrack(): String?
    fun getAvailableSubtitles(): List<Subtitle>
    fun getCurrentSelectedSubtitleLanguageTag(): String?
    fun setSubTitleTrack(subtitleTrack: Subtitle)
    fun isSubtitlesDisabled(): Boolean
    fun setSubtitleState(isEnabled: Boolean)
    fun getPlaybackSpeed(): Float
    fun setPlaybackSpeed(speed: Float)
    fun getCurrentVideoQuality(): VideoTrackInfo?
    fun setVideoQuality(videoQuality: VideoTrackInfo)
    fun setOrientationToLandScape(isLandScape: Boolean)
    fun getCurrentOrientation(): DeviceOrientation
    suspend fun getVideoTracks(url: String): List<VideoTrackInfo>
    fun isPipMode(): Boolean
    fun isAdPlaying(): StateFlow<Boolean>
    fun isShowGoLive(): StateFlow<Boolean>
    fun currentPosition(): StateFlow<Int>
    fun totalDuration(): StateFlow<Int>
    fun seekToLiveEdge()
    fun preFetchAd(adTagUrl: String)
    fun playPreFetchAd()
    fun adState(): StateFlow<PrefetchAdState>
    fun pausePrefetchAd()
    fun destroyPrefetchAd()
    fun onTrackChanged() : StateFlow<Boolean>
}

/**
 * Cross-platform composable function to display the video player
 */
@Composable
expect fun VideoPlayerView(
    modifier: Modifier,
    videoPlayer: VideoPlayer
)

@Composable
expect fun PrefetchAdPlayerView(
    modifier: Modifier,
    videoPlayer: VideoPlayer
)

@Composable
expect fun LoadingIndicator()

@Composable
expect fun ErrorMessage(message: String)

@Composable
expect fun PlayerControls(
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

    )

expect fun convertMillisecondsToMinSecsFormat(milliSec: Long): String

enum class DeviceOrientation {
    PORTRAIT,
    LANDSCAPE,
    UNKNOWN
}

enum class PrefetchAdState {
    PREFETCH_AD_IDEAL,
    PREFETCH_AD_LOADED,
    PREFETCH_AD_ERROR,
    PREFETCH_AD_PLAYING,
    PREFETCH_AD_PLAYBACK_COMPLETED,
}

data class VideoTrackInfo(
    val id: String?,
    val bitrate: Double?,
    val width: Int?,
    val height: Int?,
    val isSelected: Boolean = false
)