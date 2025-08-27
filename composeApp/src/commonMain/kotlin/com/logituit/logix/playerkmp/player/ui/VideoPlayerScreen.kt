package com.logituit.logix.playerkmp.player.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.Orientation
import com.logituit.logix.playerkmp.PlatformUtils
import com.logituit.logix.playerkmp.data.model.Data
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.getDeviceCategory
import com.logituit.logix.playerkmp.getDeviceConfiguration
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.player.DeviceOrientation
import com.logituit.logix.playerkmp.player.ErrorMessage
import com.logituit.logix.playerkmp.player.LoadingIndicator
import com.logituit.logix.playerkmp.player.PlaybackState
import com.logituit.logix.playerkmp.player.PlayerControls
import com.logituit.logix.playerkmp.player.PrefetchAdPlayerView
import com.logituit.logix.playerkmp.player.PrefetchAdState
import com.logituit.logix.playerkmp.player.VideoPlayerView
import com.logituit.logix.playerkmp.player.rememberVideoPlayerViewModel
import com.logituit.logix.playerkmp.ui.player.OrientationChangeListener
import com.logituit.logix.playerkmp.ui.player.OrientationNotifier
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutState
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutValue
import com.logituit.logix.playerkmp.ui.theme.shimmer
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.CONTENT_IDS_FOR_MULTICAM
import com.logituit.logix.playerkmp.util.Constants.CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY
import com.logituit.logix.playerkmp.util.Constants.CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH
import com.logituit.logix.playerkmp.util.Constants.IS_PREROLL_PREFETCH_ENABLED
import com.logituit.logix.playerkmp.util.commonUI.CommonImage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.l_band_ad
import org.jetbrains.compose.resources.painterResource

/**
 * Main composable for the video player screen
 * This is the entry point for using the video player in the UI
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun VideoPlayerScreen(
    videourlresponseData: Data?,
    posterUrl: String,
    swappableModifier: Modifier,
    minimizeLayoutState: MinimizeLayoutState,
    isLive: Boolean,
    navController: NavigationManager,
    newAssetPlaying: State<Boolean>,
    playerDetailsViewModel: PlayerDetailsViewModel,
    currentPlayingItem: RailCardData?
) {
    // Get the ViewModel
    val viewModel = rememberVideoPlayerViewModel()
    val playerState by viewModel.playerState.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val showControls = remember { mutableStateOf(false) }
    val hideControlOnOrientation = remember { mutableStateOf(0) }
    val startControlsTimer = remember { mutableStateOf(false) }
    var interactionJob by remember { mutableStateOf<Job?>(null) }
    val orientation = rememberUpdatedState(newValue = viewModel.getCurrentOrientation())
    val prefetchAdState by viewModel.videoPlayer.adState().collectAsStateWithLifecycle()
    val isPrefetchAdPlaying = remember { mutableStateOf(false) }

    val onTrackChanged  = viewModel.videoPlayer.onTrackChanged()

    LaunchedEffect(onTrackChanged.value){
        if(onTrackChanged.value){
            LogixLogger.d("Logix","onTrackChanged VideoPlayer: ${onTrackChanged.value}")
            viewModel.getAvailableSubtitles()
        }
    }

    fun startAutoHideTimer() {
        interactionJob?.cancel()
        interactionJob = coroutineScope.launch {
            delay(3000)
            startControlsTimer.value = false
        }
    }

    fun onUserInteraction() {
        playerDetailsViewModel.setShowMultiCam(false)
        if (startControlsTimer.value) {
            interactionJob?.cancel()
            startControlsTimer.value = false
        } else {
            startControlsTimer.value = true
            startAutoHideTimer()
        }
    }

    LaunchedEffect(minimizeLayoutState.offset.value) {
        var lastOffset = minimizeLayoutState.offset.value

        snapshotFlow { minimizeLayoutState.offset.value }
            .collect { offset ->
                if (offset != lastOffset) {
                    interactionJob?.cancel()
                    startControlsTimer.value = false
                }
                lastOffset = offset
            }
    }

    LaunchedEffect(minimizeLayoutState.currentValue) {
        onUserInteraction()
    }
    val isAdPlaying by viewModel.videoPlayer.isAdPlaying().collectAsStateWithLifecycle()
    LaunchedEffect(showControls.value) {
        if (showControls.value) {
            interactionJob?.cancel()
            showControls.value = true
        } else {
            startAutoHideTimer()
        }
    }

    LaunchedEffect(viewModel.getCurrentOrientation()) {
        if (getPlatform().name == PlatformUtils.IOS) {
            hideControlOnOrientation.value = 1
        }
    }

    // Orientation Listener setup
    LaunchedEffect(true) {
        snapshotFlow { OrientationNotifier.listener }
    }
    DisposableEffect(true) {
        OrientationNotifier.listener = object : OrientationChangeListener {
            override fun onOrientationChanged(isLandscape: Boolean) {
                hideControlOnOrientation.value = if (isLandscape) 1 else 0
                startControlsTimer.value =false
            }
        }
        onDispose { OrientationNotifier.listener = null }
    }
    LaunchedEffect(hideControlOnOrientation.value) {
        if (hideControlOnOrientation.value == 1){
            interactionJob?.cancel()
            startControlsTimer.value = false
            hideControlOnOrientation.value = 0
        }
    }

    LogixLogger.d(message = "Preparing player for  adState  :$prefetchAdState  :: isPreFetchAdPlaying :$isPrefetchAdPlaying")

    LaunchedEffect(videourlresponseData, newAssetPlaying.value) {
        if (!newAssetPlaying.value)
            return@LaunchedEffect//return for same content

        LogixLogger.d(message = "Reference contentId = "+currentPlayingItem?.contentId.toString()+ " , "+currentPlayingItem?.cardTitle)
        viewModel.setSubtitleTrack(null)    // Reset Subtitle whenever new asset is playing
        if (viewModel.videoPlayer.isPlaying() || viewModel.videoPlayer.isAdPlaying().value) {
            viewModel.pausePlayback()
            viewModel.stop()
        }
        val mediaItem = viewModel.createMediaItem(
            currentPlayingItem?.contentId.toString(),
            currentPlayingItem?.cardTitle.toString(),
             playbackResponseData = videourlresponseData)
        var shouldAutoplay = false
        if (CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY.contains(currentPlayingItem?.contentId.toString())
            || CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH.contains(currentPlayingItem?.contentId.toString())) {
            shouldAutoplay = true
        }
        viewModel.prepareContentPlayer(mediaItem, autoplay = shouldAutoplay)

        if (CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY.contains(currentPlayingItem?.contentId.toString()).not()) {
            if (CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH.contains(currentPlayingItem?.contentId.toString())
                    .not()
                && getPlatform().name == PlatformUtils.ANDROID && Constants.IS_PREROLL_PREFETCH_ENABLED
            ) {
                if (newAssetPlaying.value && prefetchAdState == PrefetchAdState.PREFETCH_AD_PLAYING) {
                    viewModel.videoPlayer.pausePrefetchAd()
                    viewModel.videoPlayer.preFetchAd(Constants.PREORLL_PREFETCH_AD_TAG)
                }
            } else {
                viewModel.startContentPlayback()
                playerDetailsViewModel.resetNewAssetPlaying(false)
            }
        } else {
            viewModel.startContentPlayback()
            playerDetailsViewModel.resetNewAssetPlaying(false)
        }
    }
    if (CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY.contains(currentPlayingItem?.contentId.toString()).not()) {
        if (CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH.contains(currentPlayingItem?.contentId.toString())
                .not() &&
            IS_PREROLL_PREFETCH_ENABLED && getPlatform().name == PlatformUtils.ANDROID
        ) {
            LaunchedEffect(prefetchAdState, videourlresponseData?.contentUrl) {
                when (prefetchAdState) {
                    PrefetchAdState.PREFETCH_AD_LOADED -> {
                        coroutineScope.launch {
                            delay(100)
                            if (newAssetPlaying.value) {
                                isPrefetchAdPlaying.value = true
                                viewModel.playPrefetchAds()
                            }
                        }
                    }

                    PrefetchAdState.PREFETCH_AD_ERROR,
                    PrefetchAdState.PREFETCH_AD_PLAYBACK_COMPLETED -> {
                        isPrefetchAdPlaying.value = false
                        viewModel.startContentPlayback()
                        playerDetailsViewModel.resetNewAssetPlaying(false)
                    }

                    PrefetchAdState.PREFETCH_AD_IDEAL -> {
                        isPrefetchAdPlaying.value = false
                    }

                    PrefetchAdState.PREFETCH_AD_PLAYING -> {}
                }
            }
        }
    }
    // Register with player when the screen is first displayed
    LaunchedEffect(Unit) {
        viewModel.registerWithPlayer()
    }
    LaunchedEffect(playerState.playbackState) {
        if (playerState.playbackState is PlaybackState.Playing && !showControls.value) {
            startControlsTimer.value = true
            startAutoHideTimer()
        }
    }

    val orientations = getDeviceConfiguration().orientation
    val isPipMode = viewModel.videoPlayer.isPipMode()
    val isMiniPlayerEnabled = Constants.IS_MINI_PLAYER_ENABLED

    val playerModifier = when {
        isMiniPlayerEnabled -> {
            when {
                isPipMode -> {
                    LogixLogger.d("LogixLog","modifier_Player - PinMode")
                    Modifier.fillMaxWidth().height(120.dp)
                }
                else -> {
                    LogixLogger.d("LogixLog","modifier_Player - else")
                    swappableModifier.fillMaxWidth()
                }
            }
        }
        orientations == Orientation.LANDSCAPE -> {
            Modifier.fillMaxSize()
        }
        else -> {
            LogixLogger.d("LogixLog","modifier_Player - out of else")
            Modifier.fillMaxWidth()
        }
    }

    val isMiniLayout = minimizeLayoutState.currentValue == MinimizeLayoutValue.Minimized
    val showMultiCam by playerDetailsViewModel.showMultiCam.collectAsStateWithLifecycle()

    var showLBand by remember { mutableStateOf(false) }
    val multiCamSelectedId by playerDetailsViewModel.multiCamSelectedId.collectAsStateWithLifecycle()
    LaunchedEffect(currentPlayingItem?.contentId, multiCamSelectedId) {
        delay(5000)
        showLBand = true
        delay(5000)
        showLBand = false
        delay(30000)
        showLBand = true
        delay(5000)
        showLBand = false
    }

    val shouldShowLBand = showLBand &&
            !isMiniLayout &&
            !isPipMode &&
            CONTENT_IDS_FOR_MULTICAM.contains(currentPlayingItem?.contentId)

    val deviceCategory = getDeviceCategory()
    val paddingConfig = remember(deviceCategory, orientations, showMultiCam, shouldShowLBand) {
        playerDetailsViewModel.getPaddingConfig(
            deviceCategory,
            orientations,
            showMultiCam,
            shouldShowLBand
        )
    }

    val startPadding by animateDpAsState(
        targetValue = paddingConfig.start,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "LeftPadding"
    )

    val bottomPadding by animateDpAsState(
        targetValue = paddingConfig.bottom,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "BottomPadding"
    )

    val lBandModifier = if (orientations == Orientation.LANDSCAPE) {
        Modifier.fillMaxSize()
    } else {
        Modifier.fillMaxWidth().aspectRatio(16f / 9f)
    }

        Box(
            modifier = lBandModifier,
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(targetState = isPrefetchAdPlaying.value) { isPrefetchAdPlaying ->
                LogixLogger.d("LogixLog","Preparing player for me : isPrefetchAdPlaying :$isPrefetchAdPlaying")
                if (isPrefetchAdPlaying) {
                    PrefetchAdPlayerView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                        videoPlayer = viewModel.videoPlayer
                    )
                } else {
                    if (isPipMode.not()) {
                        Image(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(Res.drawable.l_band_ad),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds
                        )
                    }
                    Box(
                        modifier = playerModifier.padding(
                            start = startPadding, bottom = bottomPadding
                        ).background(Color.Black).pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (event.changes.any { it.changedToUpIgnoreConsumed() }) {
                                        onUserInteraction()
                                    }
                                }
                            }
                        }) {
                        val modifier =
                            if (viewModel.getCurrentOrientation() == DeviceOrientation.LANDSCAPE) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                            }
                        VideoPlayerView(
                            modifier = modifier, videoPlayer = viewModel.videoPlayer
                        )
                    }
                }
            }

            // Loading indicator
            var showPosterAndLoader = true
            if (CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY.contains(currentPlayingItem?.contentId)) {
                LogixLogger.d(message = "showPosterAndLoader 1")
                showPosterAndLoader = playerState.isLoading
            } else if(IS_PREROLL_PREFETCH_ENABLED) {
                if (!(CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH.contains(currentPlayingItem?.contentId))) {
                    LogixLogger.d(message = "showPosterAndLoader  2")
                    showPosterAndLoader =
                        (prefetchAdState == PrefetchAdState.PREFETCH_AD_IDEAL || prefetchAdState == PrefetchAdState.PREFETCH_AD_LOADED) && newAssetPlaying.value
                } else {
                    LogixLogger.d(message = "showPosterAndLoader  3")
                    showPosterAndLoader = playerState.isLoading
                }
            } else {
                LogixLogger.d(message = "showPosterAndLoader 4")
                showPosterAndLoader = playerState.isLoading
            }
            LogixLogger.d(message = "showPosterAndLoader $showPosterAndLoader")
            AnimatedVisibility(
                visible = showPosterAndLoader,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = if (orientations == Orientation.PORTRAIT) {
                        Modifier
                            .aspectRatio(16f / 9f)
                            .background(shimmer)
                    } else {
                        Modifier
                            .fillMaxSize()
                            .background(shimmer)
                    },
                    contentAlignment = Alignment.Center
                ) {
                    CommonImage(
                        modifier = Modifier.fillMaxSize(),
                        imageData = posterUrl,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds
                    )
                    startControlsTimer.value = false
                    LoadingIndicator()
                }
            }

        // Error message
        if (playerState.playbackState is PlaybackState.Error) {
            ErrorMessage(message = (playerState.playbackState as PlaybackState.Error).message)
        }
    }

    if (startControlsTimer.value && !isAdPlaying && !viewModel.videoPlayer.isPipMode()
        && prefetchAdState != PrefetchAdState.PREFETCH_AD_PLAYING) {
        PlayerControls(
            playerState = playerState,
            viewModel = viewModel,
            navController=navController,
            showControls = showControls,
            isLive = isLive,
            onPlayPause = {
                if (playerState.playbackState == PlaybackState.Playing) {
                    viewModel.pausePlayback()
                } else {
                    viewModel.resumePlayback()
                }
            },
            onSeek = { position ->
                viewModel.seekTo(position)
            },
            hideControlOnOrientation= hideControlOnOrientation,
            minimizeLayoutState = minimizeLayoutState,
            currentPlayingItem = currentPlayingItem
        )
    }
}
