package com.logituit.logix.playerkmp.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.PlatformUtils

import com.logituit.logix.playerkmp.data.model.AudioLanguage
import com.logituit.logix.playerkmp.data.model.Data
import com.logituit.logix.playerkmp.data.model.PlaybackSpeed
import com.logituit.logix.playerkmp.data.model.PlaybackVideoSettingsResponseDomainModel
import com.logituit.logix.playerkmp.data.model.Subtitle
import com.logituit.logix.playerkmp.data.util.FileReader
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY
import com.logituit.logix.playerkmp.util.Constants.CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH
import com.logituit.logix.playerkmp.util.Constants.Player.SUBTITLE_DISABLED_STATE_DISPLAY_NAME
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.collections.contains

/**
 * ViewModel for the VideoPlayer
 * Handles state management and interactions with the platform-specific implementations
 */
class VideoPlayerViewModel : KoinComponent {
    // Inject the platform-specific VideoPlayer implementation
    val videoPlayer: VideoPlayer by inject()
    private val fileReader: FileReader by inject()

    // Use a single state object to manage all player states
    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    // Convenience properties for common state values
    val isLoading: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
        MutableStateFlow(flow.value.isLoading)
    }
    val isFreePreview: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
        MutableStateFlow(flow.value.isFreePreview)
    }
    val isLive: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
        MutableStateFlow(flow.value.isLive)
    }
    val isPipMode: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
        MutableStateFlow(flow.value.isPipMode)
    }

//    val isAdPlaying: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
//        MutableStateFlow(flow.value.isAdPlaying)
//    }

    val showContentRating: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
        MutableStateFlow(flow.value.showContentRating)
    }
    val showLanguageRail: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
        MutableStateFlow(flow.value.showLanguageRail)
    }
    val showUpNext: StateFlow<Boolean> = _playerState.asStateFlow().let { flow ->
        MutableStateFlow(flow.value.showUpNext)
    }

    private val _playbackSpeedList = MutableStateFlow<List<PlaybackSpeed>>(emptyList())
    val playbackSpeedList: StateFlow<List<PlaybackSpeed>> = _playbackSpeedList.asStateFlow()

    private val _videoQualityList = MutableStateFlow<List<VideoTrackInfo>>(emptyList())
    val videoQualityList: StateFlow<List<VideoTrackInfo>> = _videoQualityList.asStateFlow()

    private val _subtitleList = MutableStateFlow<List<Subtitle>>(emptyList())
    val subtitleList: StateFlow<List<Subtitle>> = _subtitleList.asStateFlow()

    private val _audioLanguageList = MutableStateFlow<List<AudioLanguage>>(emptyList())
    val audioLanguageList: StateFlow<List<AudioLanguage>> = _audioLanguageList.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering = _isBuffering.asStateFlow()
    
    // Coroutine scope for background operations
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    
    // Timer to update playback position
    private var positionUpdateJob: kotlinx.coroutines.Job? = null

    private var settings: PlaybackVideoSettingsResponseDomainModel? = null
    
    /**
     * Start playback of a media item
     */
    /*fun startPlayback(mediaItem: LogixKMPMediaItem) {
        _playerState.update { it.copy(isLoading = true) }
        // Set live flag based on media item properties
        val isLive = mediaItem.id.contains("live", ignoreCase = true)
        _playerState.update {
            it.copy(
                isLive = isLive,
                mediaUrl = mediaItem.sourceUrl
            )
        }
        
        videoPlayer.startPlayback(mediaItem)
        startPositionUpdates()
    }*/

    fun prepareContentPlayer(mediaItem: LogixKMPMediaItem, autoplay: Boolean){
        _playerState.update { it.copy(isLoading = true) }
        val isLive = mediaItem.id.contains("live", ignoreCase = true)
        _playerState.update {
            it.copy(
                isLive = isLive,
                mediaUrl = mediaItem.sourceUrl
            )
        }
        videoPlayer.preparePlayback(mediaItem, autoplay)
    }

    fun startContentPlayback(){
        LogixLogger.d(message = "startContentPlayback called")
        videoPlayer.play()
        startPositionUpdates()
    }

    fun preFetchAds(){
        videoPlayer.preFetchAd(Constants.PREORLL_PREFETCH_AD_TAG)
    }

    fun playPrefetchAds(){
        videoPlayer.playPreFetchAd()
    }

    fun pausePrefetchAds(){
        videoPlayer.pausePrefetchAd()
    }

    fun createMediaItem(
        contentId: String,
        title: String,
        playbackResponseData: Data?
    ): LogixKMPMediaItem {
        val subtitleList  =  playbackResponseData?.subtitles.orEmpty().filterNotNull().map {
            it.copy(mimetype = mapMimeType(it.mimetype))
        }
        LogixLogger.d(message = "Logix  createMedia Item subtitleList : $subtitleList")
        return LogixKMPMediaItem(
            id = contentId,
            sourceUrl = playbackResponseData?.contentUrl.toString(),
            title = title,
            isLive = playbackResponseData?.contentType?.name.toString().equals("live",true) == true,
            logixKMPAdConfig = LogixKMPAdConfig().apply {
                if (CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY.contains(contentId).not()) {
                    //LogixLogger.d("LogixLog","Ad info: ${playbackResponseData?.adInfo}")
                    setImaCompanionAdSize("728x90")
                    if (playbackResponseData?.adInfo?.adUrl?.isEmpty()?.not() == true) {
                        if (Constants.IS_PREROLL_PREFETCH_ENABLED) {
                            if (CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH.contains(contentId)) {
                                LogixLogger.d(message = "Reference $CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH contentid matched $contentId title = " + title)
                                setImaAdTag(Constants.PRE_MID_POSTROLL_AD_TAG)
                            } else {
                                //we are only loading midrolls here , coz preroll ads will play via
                                //preroll prefetch player.
                                //midroll and content will play via main content player.
                                setImaAdTag(Constants.MIDROLL_AD_TAG)
                                //setImaAdTag(adTagInfo.adUrl)
                            }
                        } else {
                            //preroll prefetch disabled. Play ad with player only. Put preroll in adtag
                            setImaAdTag(Constants.PRE_MID_POSTROLL_AD_TAG)
                        }

                    } else {
                        // setImaAdTag("https://pubads.g.doubleclick.net/gampad/ads?iu=/21775744923/external/vmap_ad_samples&sz=640x480&cust_params=sample_ar%3Dpremidpost&ciu_szs=728x90&gdfp_req=1&ad_rule=1&output=vmap&unviewed_position_start=1&env=vp&impl=s&cmsid=496&vid=short_onecue&correlator=")
                        setImaAdTagResponse(Constants.Api.AD_VAST_RESPONSE)
                    }
                }
            },
            subtitleList = subtitleList
        )
    }

    fun mapMimeType(mimetype: String?): String {
        return when (mimetype?.lowercase()) {
            "srt" -> "application/x-subrip"
            "vtt" -> "text/vtt"
            "webvtt" -> "text/vtt"
            "ttml" -> "application/ttml+xml"
            else -> ""
        }
    }

    fun getCurrentPosition(): Long {
        return videoPlayer.getCurrentPosition()
    }

    fun getTotalDuration(): Long {
        return videoPlayer.getDuration()
    }
    
    /**
     * Register with the player
     */
    fun registerWithPlayer() {
        videoPlayer.registerWithPlayer()
    }
    
    /**
     * Reset player when navigating back
     */
    fun resetPlayerOnBack() {
        stopPositionUpdates()
        videoPlayer.resetPlayerOnBack()
        _playerState.update { PlayerState() }
    }
    
    /**
     * Pause playback when app goes to background
     */
    fun pauseOnBackground() {
        videoPlayer.pauseOnBackground()
        _playerState.update { it.copy(playbackState = PlaybackState.Paused) }
    }
    
    /**
     * Resume playback when app comes to foreground
     */
    fun resumeOnForeground() {
        videoPlayer.resumeOnForeground()
        if (videoPlayer.isPlaying()) {
            _playerState.update { it.copy(playbackState = PlaybackState.Playing) }
        }
    }
    
    /**
     * Pause playback
     */
    fun pausePlayback() {
        videoPlayer.pausePlayback()
        _playerState.update { it.copy(playbackState = PlaybackState.Paused) }
    }

    fun stop() {
        videoPlayer.stop()
        _playerState.update { it.copy(playbackState = PlaybackState.Stopped) }
    }
    
    /**
     * Resume playback
     */
    fun resumePlayback() {
        videoPlayer.resumePlayback()
        _playerState.update { it.copy(playbackState = PlaybackState.Playing) }
    }

    fun isSeeking(): Boolean {
        return videoPlayer.isSeeking()
    }
    
    /**
     * Seek to a specific position
     */
    fun seekTo(position: Float) {
        val duration = videoPlayer.getDuration()
        _playerState.update {
            it.copy(
                currentProgress = position,
                duration = duration
            )
        }
        videoPlayer.seekTo(position)
    }


    fun seekToPosition(rewind: Boolean, secondToSeek: Int) {
        val currentPosition = videoPlayer.getCurrentPosition()
        val duration = videoPlayer.getDuration()

        val secondToSeekInSecond =
            if (getPlatform().name == PlatformUtils.ANDROID) secondToSeek.toLong() * 1000
            else secondToSeek.toLong()

        val position =
            if (rewind) (currentPosition - secondToSeekInSecond).coerceAtLeast(0)
            else (currentPosition + secondToSeekInSecond).coerceAtMost(duration)

        val progress = if (duration > 0) position.toFloat() / duration.toFloat() else 0f

        _playerState.update {
            it.copy(
                currentProgress = progress,
                duration = duration
            )
        }
        videoPlayer.seekToPosition(position)
    }


    /**
     * Get current volume
     */
    fun getCurrentVolume(): Float {
        return videoPlayer.getVolume()
    }

    /**
     * Set volume
     */
    fun setVolume(level: Float) {
        videoPlayer.setVolume(level)
    }

    fun getMaxVolume(): Float {
        return videoPlayer.getMaxVolume()
    }

    fun setBrightness(level: Float) {
        videoPlayer.setBrightness(level)
    }

    fun getCurrentBrightness(): Float {
        return videoPlayer.getCurrentBrightness()
    }
    
    /**
     * Start periodic updates of playback position
     */
    private fun startPositionUpdates() {
        stopPositionUpdates()
        positionUpdateJob = coroutineScope.launch {
            while (true) {
                if (videoPlayer.isPlaying()) {
                    //LogixLogger.d(message = "startPositionUpdates currentPosition=${videoPlayer.getCurrentPosition()/10000 }s, duration = ${videoPlayer.getDuration()/1000}s")
                    _playerState.update {
                        it.copy(
                            playbackState = PlaybackState.Playing,
                            isLoading = false
                            //isLive = false
                        )
                    }
                    val currentPosition = videoPlayer.getCurrentPosition()
                    val duration = videoPlayer.getDuration()
                    val progress =
                        if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f
                    _playerState.update {
                        it.copy(
                            currentPosition = currentPosition.toFloat(),
                            currentProgress = progress,
                            duration = duration
                        )
                    }
                } else {
                    _playerState.update { it.copy(playbackState = PlaybackState.Paused) }
                }
                kotlinx.coroutines.delay(1000)
            }
        }
    }
    
    /**
     * Stop periodic updates of playback position
     */
    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }
    
    /**
     * Clean up resources when the ViewModel is no longer used
     */
    fun onCleared() {
        stopPositionUpdates()
        videoPlayer.releasePlayer()
    }

    fun convertMillisecondsFormat(milliSec: Long): String {
        return convertMillisecondsToMinSecsFormat(milliSec)
    }

    //Playback Speed
    suspend fun getVideoPlayerSettings(): PlaybackVideoSettingsResponseDomainModel? {
        return try {
            val jsonString = fileReader.readPlaybackSettingsJson()
            settings = Json.decodeFromString(PlaybackVideoSettingsResponseDomainModel.serializer(), jsonString)
            settings
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getPlayBackSpeedList(): List<PlaybackSpeed> {
        val currentPlaybackSpeed = getPlaybackSpeed()
        val playbackSpeedList = settings?.vodSettings?.videoPlaybackSpeed?.map { playback ->
            PlaybackSpeed(
                label = playback.title,
                speed = playback.speed ?: 0f,
                isSelected = playback.speed == currentPlaybackSpeed
            )
        } ?: emptyList()

        _playbackSpeedList.update { playbackSpeedList }

        return playbackSpeedList
    }


    fun getAvailableAudioTracks(): List<AudioLanguage> {
        val availableTracks = videoPlayer.getAvailableAudioTracks()

        val audioLanguageList = if (availableTracks.isEmpty()) {
            listOf(
                AudioLanguage(
                    label = "Default",
                    track = null,
                    isSelected = true
                )
            )
        } else {
            availableTracks.map { audio ->
                AudioLanguage(
                    label = audio.label,
                    track = audio.track,
                    isSelected = audio.isSelected
                )
            }
        }

        _audioLanguageList.update { audioLanguageList }

        return audioLanguageList
    }


    fun setAudioTrack(audioLanguage: String) {
        videoPlayer.setAudioTrack(audioLanguage)
        _audioLanguageList.update { list ->
            list.map { it.copy(isSelected = (it.track?.languageCode == audioLanguage)) }
        }
    }

    fun getCurrentSelectedAudioTrack(): String? {
        return videoPlayer.getCurrentSelectedAudioTrack()
    }

    fun getAvailableSubtitles(): List<Subtitle> {
        val tempSubtitleList = arrayListOf<Subtitle>()

//        videoPlayer.setSubtitleState(false)
        tempSubtitleList.add(
            Subtitle(
                label = SUBTITLE_DISABLED_STATE_DISPLAY_NAME,
                track = null,
                isSelected = true
            )
        )

        videoPlayer.getAvailableSubtitles().forEach {
            tempSubtitleList.add(
                Subtitle(
                    label = it.label,
                    track = it.track,
                    isSelected = false
                )
            )
        }

        _subtitleList.update { tempSubtitleList }

        return tempSubtitleList
    }

    fun setSubtitleTrack(subtitle: Subtitle?) {
        if (subtitle?.track == null) {
            videoPlayer.setSubtitleState(false)
        } else {
            videoPlayer.setSubtitleState(true)
            videoPlayer.setSubTitleTrack(subtitle)
        }

        _subtitleList.update { list ->
            list.map {
                it.copy(isSelected = it.label == (subtitle?.label ?: SUBTITLE_DISABLED_STATE_DISPLAY_NAME))
            }
        }
    }

    fun getPlaybackSpeed(): Float {
        return videoPlayer.getPlaybackSpeed()
    }

    fun setPlaybackSpeed(speed: Float) {
        videoPlayer.setPlaybackSpeed(speed)
        _playbackSpeedList.update { list ->
            list.map { it.copy(isSelected = (it.speed == speed)) }
        }
    }

    fun getCurrentVideoTrack(): VideoTrackInfo? {
        val currentVideoTrack = videoPlayer.getCurrentVideoQuality()
        return currentVideoTrack?.let {
            VideoTrackInfo(
                id = it.id,
                bitrate = it.bitrate,
                height = it.height,
                width = it.width
            )
        }
    }

    suspend fun getVideoTracks(): List<VideoTrackInfo> {
        _videoQualityList.update { emptyList() }
        _videoQualityList.update { videoPlayer.getVideoTracks(_playerState.value.mediaUrl.toString()) }
        return videoPlayer.getVideoTracks(_playerState.value.mediaUrl.toString())
    }

    fun setVideoQuality(videoTrackInfo: VideoTrackInfo) {
        videoPlayer.setVideoQuality(videoTrackInfo)
        _videoQualityList.update { list ->
            list.map { it.copy(isSelected = (it == videoTrackInfo)) }
        }
    }

    fun mapResolutionToLabel(height: Int): String {
        return when (height) {
            in 0..0 -> "Auto"
            in 100..300 -> "Low"
            in 301..1000 -> "Medium"
            in 1001..2100 -> "High"
            in 2100..2200 -> "4K"
            else -> "Unknown"
        }
    }

    fun changeOrientation(isLandscape: Boolean) {
        videoPlayer.setOrientationToLandScape(isLandscape)
    }

    fun getCurrentOrientation(): DeviceOrientation {
        return videoPlayer.getCurrentOrientation()
    }
}

/**
 * Composable function to use the VideoPlayerViewModel with lifecycle awareness
 */
@Composable
fun rememberVideoPlayerViewModel(): VideoPlayerViewModel {
    val viewModel = remember { VideoPlayerViewModel() }
    
    DisposableEffect(Unit) {
        onDispose {
            viewModel.onCleared()
        }
    }
    
    return viewModel
}
