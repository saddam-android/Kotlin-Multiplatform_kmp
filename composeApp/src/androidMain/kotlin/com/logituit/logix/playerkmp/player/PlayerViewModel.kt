package com.logituit.logix.playerkmp.player

import android.content.Context
import android.content.Context.AUDIO_SERVICE
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import co.touchlab.kermit.Logger
import com.google.ads.interactivemedia.v3.api.AdEvent
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.AudioLanguage
import com.logituit.logix.playerkmp.data.model.PlaybackVideoSettingsResponseDomainModel
import com.logituit.logix.playerkmp.data.model.VideoSettings
import com.logituit.logix.playerkmp.player.model.PlaybackSpeed
import com.logituit.logix.playerkmp.player.model.Subtitle
import com.logituit.logix.playerkmp.player.model.VideoQuality
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.Player.GO_LIVE_THRESHOLD_IN_SEC
import com.logituit.logix.playerkmp.util.Constants.Player.SUBTITLE_DISABLED_STATE_DISPLAY_NAME
import com.logituit.logix.playerkmp.util.Constants.Player.VIDEO_QUALITY_AUTO_MODE_ID
import com.logituit.logixsdk.logixplayer.ads.AdDetails
import com.logituit.logixsdk.logixplayer.ads.LogixAdsListener
import com.logituit.logixsdk.logixplayer.ads.OnClickTrackerCompanionClick
import com.logituit.logixsdk.logixplayer.error.LogixPlayerError
import com.logituit.logixsdk.logixplayer.model.AdCuePoints
import com.logituit.logixsdk.logixplayer.model.LogixTracks
import com.logituit.logixsdk.logixplayer.model.ProgressEvent
import com.logituit.logixsdk.logixplayer.model.SubtitleTrack
import com.logituit.logixsdk.logixplayer.model.ThumbnailDescription
import com.logituit.logixsdk.logixplayer.model.VideoTrack
import com.logituit.logixsdk.logixplayer.player.LogixMediaItem
import com.logituit.logixsdk.logixplayer.player.LogixPlayer
import com.logituit.logixsdk.logixplayer.player.LogixPlayerEventListener
import com.logituit.sdk.adprefetch.AdPrefetchListener
import com.logituit.sdk.adprefetch.AdType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import java.util.Timer

/**
 * ViewModel for managing Player functionalities.
 */
@UnstableApi
class PlayerViewModel(
    val playerManager: PlayerManager,
) : KoinComponent, LogixPlayerEventListener, LogixAdsListener, AdPrefetchListener {

    private val _isFreePreview = MutableStateFlow(false)
    val isFreePreview = _isFreePreview.asStateFlow()

    private val _showFreePreviewTimer = MutableStateFlow(false)
    val showFreePreviewTimer = _showFreePreviewTimer.asStateFlow()

    private val _isLive = MutableStateFlow(false)
    val isLive = _isLive.asStateFlow()

    private val _isShowGoLive = MutableStateFlow(false)
    val isShowGoLive = _isShowGoLive.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private var isInitialLoadingDone = false

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering = _isBuffering.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private var isPausedOnBackground = false

    private val _isPipMode = MutableStateFlow(false)
    val isPipMode = _isPipMode.asStateFlow()

    private val _isAdPlaying = MutableStateFlow(false)
    val isAdPlaying = _isAdPlaying.asStateFlow()

   /* private val _isError = MutableStateFlow<PlayerError?>(null)
    val isError = _isError.asStateFlow()*/

    private val _isSeekForwardEnabled = MutableStateFlow(true)
    val isSeekForwardEnabled = _isSeekForwardEnabled.asStateFlow()

    private val _showContentRating = MutableStateFlow(false)
    val showContentRating = _showContentRating.asStateFlow()

    private val _showLanguageRail = MutableStateFlow(false)
    val showLanguageRail = _showLanguageRail.asStateFlow()

    private val _currentProgress = MutableStateFlow(0f)
    val currentProgress = _currentProgress.asStateFlow()

    private val _currentPosition = MutableStateFlow(0)
    val currentPosition = _currentPosition.asStateFlow()

    private val _totalDuration = MutableStateFlow(0)
    val totalDuration = _totalDuration.asStateFlow()

    private val _showUpNext = MutableStateFlow(false)
    val showUpNext = _showUpNext.asStateFlow()

    private val _upNextRemainingTimeInMs = MutableStateFlow(0L)
    val upNextRemainingTimeInMs = _upNextRemainingTimeInMs.asStateFlow()

    private val _subtitleList = MutableStateFlow<List<Subtitle>>(emptyList())
    val subtitleList: StateFlow<List<Subtitle>> = _subtitleList.asStateFlow()

    private val _audioLanguageList = MutableStateFlow<List<AudioLanguage>>(emptyList())
    val audioLanguageList: StateFlow<List<AudioLanguage>> = _audioLanguageList.asStateFlow()

    private val _videoQualityList = MutableStateFlow<List<VideoQuality>>(emptyList())
    val videoQualityList: StateFlow<List<VideoQuality>> = _videoQualityList.asStateFlow()

    private val _playbackSpeedList = MutableStateFlow<List<PlaybackSpeed>>(emptyList())
    val playbackSpeedList: StateFlow<List<PlaybackSpeed>> = _playbackSpeedList.asStateFlow()

    private val _onTrackChangedCalled  = MutableStateFlow(false)
    var onTrackChangedCalled  = _onTrackChangedCalled.asStateFlow()

    private val mHandler = Handler(Looper.getMainLooper())
    private var contentRatingTotalDisplayTime = 0L
    private var contentRatingStartTime = 0L
    private val runnableContentRatingManager: Runnable =
        Runnable { hideContentRating() }

    private val _brightnessLevel = MutableStateFlow(0F)
    val brightnessLevel = _brightnessLevel.asStateFlow()

    private val _currentVolume = MutableStateFlow(0F)
    val currentVolume = _currentVolume.asStateFlow()

    private var audioManager: AudioManager? = null
    private var freePreviewTimer: Timer? = null
    private var freePreviewCounter: Int = 0
    private val _freePreviewRemainingDuration = MutableStateFlow("0:00")
    val freePreviewRemainingDuration = _freePreviewRemainingDuration.asStateFlow()

    var playbackVideoSettingsResponseDomainModel: PlaybackVideoSettingsResponseDomainModel? = null

    private val viewModelScope = CoroutineScope(Dispatchers.Main)

    // Prefetch Ads
    private val _prefetchAdState = MutableStateFlow<PrefetchAdState>(PrefetchAdState.PREFETCH_AD_IDEAL)
    val prefetchAdState: StateFlow<PrefetchAdState> = _prefetchAdState.asStateFlow()
    private var contexts : Context? = null

    fun prefetchAd(context: Context, adTagUrl: String) {
        _prefetchAdState.update { PrefetchAdState.PREFETCH_AD_IDEAL }
        contexts = context
        playerManager.initPrefetchAd(context = context, adTagUrl = adTagUrl, prefetchAdsListener = this )
    }

    fun playPreFetchAd(){
        playerManager.playPreFetchAd()
    }
    fun pausePreFetchAd(){
        playerManager.pausePreFetchAd()
    }

    fun destroyPrefetchAd(){
        playerManager.destroyPrefetchAd()
    }

    override fun onInitialChunkLoaded() {}

    override fun onMediaItemChanged(
        mediaItem: LogixMediaItem,
        position: Int
    ) {
        LogixLogger.d(tag = "Logix", message = "onMediaItemChanged...")
        _onTrackChangedCalled.value = false
    }

    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {}

    override fun onPlayerError(playerError: LogixPlayerError) {}

    override fun onPlayerProgress(event: ProgressEvent) {
        if (isAdPlaying.value.not()) {
            val currentPos = event.progressInMs / 1000
            val defaultPos = playerManager.getWindowDefaultPositionMs() / 1000
            val diff = defaultPos - currentPos
            LogixLogger.d("Logix","Live diff = $diff seconds")
            _isShowGoLive.update { (diff >= GO_LIVE_THRESHOLD_IN_SEC) }

            val duration = playerManager.getDuration().div(1000).toInt()
            _totalDuration.update { duration }
            val currentPosition = playerManager.getCurrentPosition().div(1000).toInt()
            _currentPosition.update { currentPosition }
        }
    }

    override fun onPlayerStateChanged(state: Int) {}

    override fun onPlaylistChanged(event: LogixPlayer.Playlist) {}

    override fun onRenderedFirstFrame() {}

    override fun onSeekPreviewLoaded(map: HashMap<Uri, ThumbnailDescription>) {}

    override fun onTimelineChanged(timeline: Timeline, reason: Int) {}

    override fun onTracksChanged(logixTracks: LogixTracks) {
        LogixLogger.d(tag = "Logix", message = "onTracksChanged...subtitleTrack :${logixTracks.subtitleTracks}")
        _onTrackChangedCalled.value = true
    }

    override fun isCustomCompanionEnable(): Boolean {
        return false
    }
    override fun onAdEvent(adEvent: AdEvent) {}

    override fun onAdFailed(
        adType: AdType,
        adDetails: com.logituit.sdk.adprefetch.model.AdDetails?
    ) {
        LogixLogger.d("LogixLog","onAdFailed")
        _prefetchAdState.update { PrefetchAdState.PREFETCH_AD_ERROR }
        viewModelScope.launch {
            delay(2000)
            contexts?.let { prefetchAd(it, Constants.PREORLL_PREFETCH_AD_TAG) }
        }
    }

    override fun onAdLoaded(
        adType: AdType,
        adDetails: com.logituit.sdk.adprefetch.model.AdDetails?
    ) {
        LogixLogger.d("LogixLog","onAdLoaded")
        _prefetchAdState.update { PrefetchAdState.PREFETCH_AD_LOADED }
    }

    override fun onAdStarted(
        adType: AdType,
        adDetails: com.logituit.sdk.adprefetch.model.AdDetails?
    ) {
        LogixLogger.d("LogixLog","onAdStarted")
        _prefetchAdState.update { PrefetchAdState.PREFETCH_AD_PLAYING }
    }

    override fun onAdCompleted(
        adType: AdType,
        adDetails: com.logituit.sdk.adprefetch.model.AdDetails?
    ) {
        LogixLogger.d("LogixLog","onAdCompleted")
        _prefetchAdState.update { PrefetchAdState.PREFETCH_AD_PLAYBACK_COMPLETED }
    }
    override fun onContentResume(
        adType: AdType,
        adDetails: com.logituit.sdk.adprefetch.model.AdDetails?
    ) {
        LogixLogger.d("LogixLog","onContentResume")
        viewModelScope.launch {
            delay(2000)
            contexts?.let { prefetchAd(it, Constants.PREORLL_PREFETCH_AD_TAG) }
        }
    }

    override fun onAdCtaClick(
        adType: AdType,
        adDetails: com.logituit.sdk.adprefetch.model.AdDetails?
    ) {
        LogixLogger.d("LogixLog","onAdCtaClick")
    }

    override fun onAdEngagedEvent(
        adType: AdType,
        adEngagement: String,
        adDetails: com.logituit.sdk.adprefetch.model.AdDetails?
    ) {
        LogixLogger.d("LogixLog","onAdEngagedEvent")
    }


    override fun onAdBreakDiscarded(
        adType: AdCuePoints.AdType,
        adDetails: AdDetails?,
        adTagUrl: String
    ) {}

    override fun onAdCompleted(
        adType: AdCuePoints.AdType,
        adDetails: AdDetails?
    ) {
        _isAdPlaying.update { false }
    }

    override fun onAdCtaClick(
        adType: AdCuePoints.AdType,
        adDetails: AdDetails?
    ) {}

    override fun onAdCuePointReached(adType: AdCuePoints.AdType) {}

    override fun onAdEngagedEvent(
        adType: AdCuePoints.AdType,
        adEngagement: String,
        adDetails: AdDetails?
    ) {}


    override fun onAdFailed(
        adType: AdCuePoints.AdType,
        adDetails: AdDetails?
    ) {}

    override fun onAdLoaded(
        adType: AdCuePoints.AdType,
        adDetails: AdDetails?
    ) {}

    override fun onAdStarted(
        adType: AdCuePoints.AdType,
        adDetails: AdDetails?
    ) {
        _isAdPlaying.update { true }
    }

    override fun onCompanionAdVisibilityChange(isVisible: Boolean) {}

    override fun onContentResume(
        adType: AdCuePoints.AdType,
        adDetails: AdDetails?
    ) {}

    override fun onMinimizeClicked(adDetails: AdDetails?) {}

    override fun onOrientationChange(
        adType: AdCuePoints.AdType,
        orientation: Int,
        adDetails: AdDetails?
    ) {}

    override fun renderCompanionAd(adParamsResponse: String) {}

    override fun setOnClickTrackerCompanionClick(listener: OnClickTrackerCompanionClick?) {}

    fun startPlayback(mediaItem: LogixMediaItem) {
        playerManager.preparewithAutoplay(mediaItem,true)
        //playerManager.play()
    }

    fun seekTo(value: Float) {
        playerManager.seekTo(value)
   //     _currentProgress.update { value }
    }

    fun seekTo(position: Long) {
        val progress = position.toFloat() / playerManager.getDuration().toFloat()
        playerManager.seekToPosition(position)
        /*Log.d(com.logituit.referenceapp.viewmodels.TAG, "seekToPosition : $position $progress")
        _currentProgress.update { progress }
        _currentPosition.update { convertMillisecondsToMinSecsFormat(position) }*/
    }

    fun seekToPosition(rewind: Boolean, secondToSeek: Int) {
        val position = if (rewind) {
            (playerManager.getCurrentPosition() - (secondToSeek * 1000L)).coerceAtLeast(
                0
            )
        } else {
            (playerManager.getCurrentPosition() + (secondToSeek * 1000L)).coerceAtMost(
                playerManager.getDuration()
            )
        }
        seekTo(position)
    }

    fun pauseOnBackground() {
        hideContentRating()
        if(isPlaying.value) {
            isPausedOnBackground = true
            playerManager.pause()
            _showFreePreviewTimer.update { false }
            freePreviewTimer?.cancel()
            freePreviewTimer = null
        }
    }

    fun resumeOnForeground() {
        if(isPausedOnBackground) {
            playerManager.resume()
            isPausedOnBackground = false
        }
    }

    fun resetPlayerState(resetVideoDetail: Boolean) {
        hideContentRating()
        playerManager.stop()
        isPausedOnBackground = false
        isInitialLoadingDone = false
        _isFreePreview.update { false }
        _isLoading.update { true }
        _isBuffering.update { false }
        _isPlaying.update { false }

        contentRatingTotalDisplayTime = 0L
        contentRatingStartTime = 0L
        _showFreePreviewTimer.update { false }
        freePreviewTimer?.cancel()
        freePreviewTimer = null
        freePreviewCounter = 0
        _freePreviewRemainingDuration.update { "0:00" }
        _showUpNext.update { false }
        _upNextRemainingTimeInMs.update { 0L }
    }

    fun resetPlayerOnBack() {
        resetPlayerState(true)
        playerManager.stop()
    }

    fun setPlayerListener(listener: PlayerListener?) {
        playerManager.playerListener = listener
    }

    fun updateOrientation(orientation: Int) {
        playerManager.playerListener?.onOrientationChange(orientation)
    }

    fun hideContentRating() {
        mHandler.removeCallbacks(runnableContentRatingManager)
        _showContentRating.update { false }
        _showLanguageRail.update { false }
        contentRatingTotalDisplayTime += (System.currentTimeMillis() - contentRatingStartTime)
        contentRatingStartTime = 0L
    }


    fun initAudioManager(context: Context) {
        if (audioManager == null) {
            audioManager = context.getSystemService(AUDIO_SERVICE) as AudioManager
        }
        val volumeLevel = getCurrentVolumeLevel()
        val maxVolumeLevel = getMaxVolumeLevel()
        val volumePercent = (volumeLevel / maxVolumeLevel)
        _currentVolume.update { volumeLevel }
    }

    fun getCurrentVolumeLevel(): Float {
        return audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC)?.toFloat() ?: 0F
    }

    fun getMaxVolumeLevel(): Float {
        return audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.toFloat() ?: 0F
    }

    fun setVolumeLevel(level: Int) {
        audioManager?.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            level, AudioManager.FLAG_PLAY_SOUND
        )
        updateCurrentVolume()
    }

    fun increaseVolume() {
        audioManager?.adjustVolume(
            AudioManager.ADJUST_RAISE,
            AudioManager.FLAG_PLAY_SOUND
        )
        updateCurrentVolume()
    }

    fun decreaseVolume() {
        audioManager?.adjustVolume(
            AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_PLAY_SOUND
        )
        updateCurrentVolume()
    }

    private fun updateCurrentVolume() {
        _currentVolume.update { getCurrentVolumeLevel() }
    }

    fun cancelContentRating() {
        mHandler.removeCallbacks(runnableContentRatingManager)
    }


    fun registerWithPlayer() {
    //    playerManager.setPreFetchAdsListener(this)
        playerManager.setPlayerListener(this)
        playerManager.setAdListener(this)
    }

    private fun createSubtitleList(subtitleTracks: List<SubtitleTrack>) {
        _subtitleList.update { emptyList() }
        val tempSubtitleList = arrayListOf<Subtitle>()
        tempSubtitleList.add(
            Subtitle(
                SUBTITLE_DISABLED_STATE_DISPLAY_NAME,
                null,
                playerManager.isSubtitlesDisabled().not()
            )
        )
        subtitleTracks.forEach {
            tempSubtitleList.add(
                Subtitle(
                    it.label ?: it.language ?: it.id ?: "",
                    it,
                    false
                )
            )
        }
        _subtitleList.update { tempSubtitleList }
    }


    private fun createVideoQualityList(videoTracks: List<VideoTrack>) {
        _videoQualityList.update { emptyList() }
        val tempVideoQualityList = arrayListOf<VideoQuality>()
        getVideoSettings()?.videoQuality?.forEach { videoQuality ->
            if (videoQuality.id == VIDEO_QUALITY_AUTO_MODE_ID) {
                tempVideoQualityList.add(
                    VideoQuality(videoQuality.quality, null, true)
                )
            } else {
                videoTracks.sortedBy { it.bitrate }
                    .findLast {
                        Logger.e("Video_Quality : $videoQuality > $it")
                        it.height >= videoQuality.heightFrom &&
                                it.height <= videoQuality.heightTo
                    }?.let {
                        tempVideoQualityList.add(
                            VideoQuality(
                                videoQuality.quality,
                                it,
                                false
                            )
                        )
                    }
            }
        }
        _videoQualityList.update { tempVideoQualityList }
    }

    fun getVideoSettings(): VideoSettings? {
        return if(_isLive.value) {
            playbackVideoSettingsResponseDomainModel?.liveSettings
        } else {
            playbackVideoSettingsResponseDomainModel?.vodSettings
        }
    }

    private fun createPlaybackSpeedList() {
        val tempPlaybackSpeedList = arrayListOf<PlaybackSpeed>()
        getVideoSettings()?.videoPlaybackSpeed?.forEach {
            tempPlaybackSpeedList.add(PlaybackSpeed(it.title, it.speed ?: 0F, it.speed == 1F))
        }
        _playbackSpeedList.update { tempPlaybackSpeedList }
    }
}

interface PlayerListener {
    fun onOrientationChange(orientation: Int)

    fun onBackArrowClick()

    fun onBrightnessChange(level: Float)
}




