package com.logituit.logix.playerkmp.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Label
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SheetState
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.touchlab.kermit.Logger
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.PlatformUtils
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.VideoSettings
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.player.OrientationNotifier
import com.logituit.logix.playerkmp.ui.screen.HomeScreenMVI
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutState
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutValue
import com.logituit.logix.playerkmp.ui.theme.RobotoFontFamily
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.Api.GO_LIVE
import com.logituit.logix.playerkmp.util.Constants.Api.LIVE
import com.logituit.logix.playerkmp.util.Constants.CONTENT_IDS_FOR_MULTICAM
import com.logituit.logix.playerkmp.util.Constants.Player.SEEK_VALUE_IN_SEC
import com.logituit.logix.playerkmp.util.Constants.Player.TAB_ID_LANGUAGE
import com.logituit.logix.playerkmp.util.Constants.Player.TAB_ID_QUALITY
import com.logituit.logix.playerkmp.util.Constants.Player.TAB_ID_SPEED
import com.logituit.logix.playerkmp.util.Constants.Player.TAB_ID_SUBTITLES
import com.logituit.logix.playerkmp.util.Constants.Player.TITLE_SETTINGS
import com.logituit.logix.playerkmp.util.commonUI.CommonButton
import com.logituit.logix.playerkmp.util.commonUI.CommonButtonTextProperties
import com.logituit.logix.playerkmp.util.commonUI.CommonButtonType
import com.logituit.logix.playerkmp.util.commonUI.CommonIconButtonProperties
import com.logituit.logix.playerkmp.util.commonUI.CommonImage
import com.logituit.logix.playerkmp.util.commonUI.CommonText
import com.logituit.logix.playerkmp.util.commonUI.CommonTextProperty
import com.logituit.logix.playerkmp.util.commonUI.ImagePosition
import com.logituit.logix.playerkmp.util.commonUI.PlatformInformation
import kotlinx.coroutines.launch
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.ic_back
import logixplayerkmp.composeapp.generated.resources.ic_brightness
import logixplayerkmp.composeapp.generated.resources.ic_check
import logixplayerkmp.composeapp.generated.resources.ic_chevron_down
import logixplayerkmp.composeapp.generated.resources.ic_close
import logixplayerkmp.composeapp.generated.resources.ic_forward
import logixplayerkmp.composeapp.generated.resources.ic_fullscreen
import logixplayerkmp.composeapp.generated.resources.ic_fullscreen_exit
import logixplayerkmp.composeapp.generated.resources.ic_pause
import logixplayerkmp.composeapp.generated.resources.ic_play
import logixplayerkmp.composeapp.generated.resources.ic_player_error
import logixplayerkmp.composeapp.generated.resources.ic_player_retry
import logixplayerkmp.composeapp.generated.resources.ic_rewind
import logixplayerkmp.composeapp.generated.resources.ic_settings
import logixplayerkmp.composeapp.generated.resources.ic_thumb
import logixplayerkmp.composeapp.generated.resources.ic_volume_high
import logixplayerkmp.composeapp.generated.resources.ic_volume_low
import logixplayerkmp.composeapp.generated.resources.ic_volume_mute
import logixplayerkmp.composeapp.generated.resources.multi_cam
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import tech.annexflow.constraintlayout.compose.ConstraintLayout
import tech.annexflow.constraintlayout.compose.Dimension

@OptIn(
    ExperimentalMaterial3Api::class
)
@Composable
fun PlayerController(
    playerState: PlayerState,
    viewModel: VideoPlayerViewModel,
    navController: NavigationManager,
    showControls: MutableState<Boolean>,
    isLive: Boolean,
    playerModifier: Modifier,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    hideControlOnOrientation: MutableState<Int>,
    minimizeLayoutState: MinimizeLayoutState,
    currentPlayingItem: RailCardData?
) {
    val mobileHomeViewModel: MobileHomeViewModel = koinInject()
    val playerDetailsViewModel: PlayerDetailsViewModel = koinInject()
    val isLoading = playerState.isLoading
    val currentProgress = playerState.currentProgress

    val isUserSliding = rememberSaveable {
        mutableStateOf(false)
    }

    val targetProgress = remember { mutableFloatStateOf(-1f) }

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val showSettings = rememberSaveable {
        mutableStateOf(false)
    }

    val sheetState = rememberModalBottomSheetState()
    var videoSettings by remember { mutableStateOf<VideoSettings?>(null) }

    val orientation = rememberUpdatedState(newValue = viewModel.getCurrentOrientation())
    val isShowGoLive by viewModel.videoPlayer.isShowGoLive().collectAsStateWithLifecycle()
    val currentPosition by viewModel.videoPlayer.currentPosition().collectAsStateWithLifecycle()
    val totalDuration by viewModel.videoPlayer.totalDuration().collectAsStateWithLifecycle()

    val density = LocalDensity.current
    val screenWidth = rememberSaveable {
        mutableIntStateOf(0)
    }
    val isUserSeeking = remember { mutableStateOf(false) }
    val tempProgress = rememberSaveable { mutableFloatStateOf(0F) }
    LaunchedEffect(Unit) {
        videoSettings =
            viewModel.getVideoPlayerSettings()?.vodSettings
        if (viewModel.videoQualityList.value.isEmpty()) viewModel.getVideoTracks()
        if (viewModel.playbackSpeedList.value.isEmpty()) viewModel.getPlayBackSpeedList()
        if (viewModel.audioLanguageList.value.isEmpty()) viewModel.getAvailableAudioTracks()
        if (viewModel.subtitleList.value.isEmpty()) viewModel.getAvailableSubtitles()
    }
    LaunchedEffect(currentProgress) {
        if (!isUserSliding.value) {
            tempProgress.value = currentProgress
        }

        if (targetProgress.floatValue >= 0) {
            val difference = kotlin.math.abs(currentProgress - targetProgress.floatValue)
            if (difference <= 0.01f) { // Close enough (1%)
                isUserSliding.value = false
                showControls.value = false
                targetProgress.value = -1f // Reset
            }
        } else if (!isUserSliding.value) {
            tempProgress.value = currentProgress
        }
    }
    LaunchedEffect(sheetState) {
        showControls.value = sheetState.isVisible
    }

    val modifier = when {
        isLoading -> {
            Modifier
                .then(playerModifier)
                .background(Color(0xCC000000))
        }

        (showControls.value) -> {
            Modifier
                .then(playerModifier)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xE00D0B25),
                            Color.Transparent,
                            Color(0xE00D0B25)
                        ),
                    )
                )
        }

        (showControls.value.not()) -> {
            Modifier
                .then(playerModifier)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xE00D0B25)
                        ),
                    )
                )
        }

        else -> {
            Modifier
                .then(playerModifier)
                .background(Color.Transparent)
        }
    }
    val controlsVisible = !showSettings.value
    val isMinimized = minimizeLayoutState.currentValue == MinimizeLayoutValue.Minimized
    val miniPlayerControlsVisible = !showSettings.value && !isMinimized
    val isLandscape = orientation.value == DeviceOrientation.LANDSCAPE
    ConstraintLayout(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                screenWidth.intValue = with(density) { coordinates.size.width.toDp() }.value.toInt()
            }
    ) {
        val (brightnessIcon, brightnessSlider, volumeIcon, volumeSlider, centerControls, bottomControls) = createRefs()
        val interactionSourceSlide = remember { MutableInteractionSource() }
        val tempBrightness =
            rememberSaveable { mutableFloatStateOf(viewModel.getCurrentBrightness()) }
        val tempVolume = rememberSaveable { mutableFloatStateOf(viewModel.getCurrentVolume()) }

        // Brightness Icon
        Image(
            painter = painterResource(Res.drawable.ic_brightness),
            contentDescription = "brightness",
            modifier = Modifier
                .width(100.dp)
                .constrainAs(brightnessIcon) {
                    start.linkTo(parent.start, margin = (-20).dp)
                    bottom.linkTo(brightnessSlider.top, margin = 3.dp)
                }.alpha(if (miniPlayerControlsVisible && isLandscape) 1f else 0f)

        )

        // Brightness Slider (Vertically Centered)
        Slider(
            value = tempBrightness.floatValue,
            onValueChange = {
                isUserSeeking.value = true
                tempBrightness.value = it
                viewModel.setBrightness(it)
                showControls.value = true
            },
            onValueChangeFinished = {
                isUserSeeking.value = false  // Seeking done
                showControls.value = false
            },
            valueRange = 0f..1f,
            steps = 0,
            interactionSource = interactionSourceSlide,
            colors = SliderDefaults.colors(
                activeTrackColor = Color(0xFFF6F6F6),
                inactiveTrackColor = Color(0x66F6F6F6),
                thumbColor = Color.Transparent,
            ),
            thumb = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(20.dp) // Ensure thumb hit area is big enough
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_thumb),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Color.White
                    )
                }
            },
            track = {
                SliderDefaults.Track(
                    sliderState = it,
                    modifier = Modifier.height(2.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.4f),
                    ),
                    thumbTrackGapSize = 0.dp,
                    drawStopIndicator = null
                )
            },
            modifier = Modifier
                .width(100.dp)
                .height(100.dp)
                .rotate(270F)
                .constrainAs(brightnessSlider) {
                    start.linkTo(parent.start, margin = (-20).dp)
                    top.linkTo(parent.top, margin = 5.dp)
                    bottom.linkTo(parent.bottom)
                }.alpha(if (miniPlayerControlsVisible  && isLandscape) 1f else 0f),
            enabled = miniPlayerControlsVisible && isLandscape
        )

        // Volume Icon
        Image(
            painter = painterResource(
                when {
                    viewModel.getCurrentVolume() <= 0F -> Res.drawable.ic_volume_mute
                    viewModel.getCurrentVolume() >= viewModel.getMaxVolume() -> Res.drawable.ic_volume_high
                    else -> Res.drawable.ic_volume_low
                }
            ),
            contentDescription = "volume",
            modifier = Modifier
                .width(100.dp)
                .constrainAs(volumeIcon) {
                    end.linkTo(parent.end, margin = (-20).dp)
                    bottom.linkTo(volumeSlider.top, margin = (-3).dp)
                }.alpha(if (miniPlayerControlsVisible && isLandscape) 1f else 0f)
        )

        // Volume Slider
        Slider(
            value = tempVolume.floatValue,
            onValueChange = {
                tempVolume.value = it
                viewModel.setVolume(it)
                showControls.value = true
            },
            onValueChangeFinished = {
                showControls.value = false
            },
            valueRange = 0f..viewModel.getMaxVolume(),
            steps = 0,
            interactionSource = interactionSourceSlide,
            colors = SliderDefaults.colors(
                activeTrackColor = Color(0xFFF6F6F6),
                inactiveTrackColor = Color(0x66F6F6F6),
                thumbColor = Color.Transparent,
            ),
            thumb = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(20.dp) // Ensure thumb hit area is big enough
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_thumb),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Color.White
                    )
                }
            },
            track = {
                SliderDefaults.Track(
                    sliderState = it,
                    modifier = Modifier.height(2.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.4f),
                    ),
                    thumbTrackGapSize = 0.dp,
                    drawStopIndicator = null
                )
            },
            modifier = Modifier
                .width(100.dp)
                .height(100.dp)
                .rotate(270F)
                .constrainAs(volumeSlider) {
                    end.linkTo(parent.end, margin = (-20).dp)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }.alpha(if (miniPlayerControlsVisible && isLandscape) 1f else 0f),
            enabled = miniPlayerControlsVisible && isLandscape
        )

        val isPlayingLocal =
            remember { mutableStateOf(playerState.playbackState is PlaybackState.Playing) }

        LaunchedEffect(playerState.playbackState) {
            if (!isUserSeeking.value) {
                isPlayingLocal.value = playerState.playbackState is PlaybackState.Playing
            }
        }
        // Center Controls (play/pause, seek)
        AnimatedVisibility(
            visible = isLoading.not(),
            modifier = Modifier.constrainAs(centerControls) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                start.linkTo(
                    brightnessSlider.end,
                    margin = 20.dp
                )
                end.linkTo(
                    volumeSlider.start,
                    margin = 20.dp
                )
            }.alpha(if (controlsVisible) 1f else 0f),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {


                // Rewind
                TextButton(
                    modifier = Modifier.alpha(if (miniPlayerControlsVisible && !isLive) 1f else 0f),
                    onClick = {
                        if ((miniPlayerControlsVisible && !isLive)) {
                            if (getPlatform().name == PlatformUtils.IOS)
                                tempProgress.floatValue =
                                    currentProgress - (SEEK_VALUE_IN_SEC / viewModel.getTotalDuration())
                            viewModel.seekToPosition(true, SEEK_VALUE_IN_SEC)
                        }
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_rewind),
                        contentDescription = "rewind"
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = SEEK_VALUE_IN_SEC.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W700,
                        color = Color(0xFFF6F6F6),
                        fontFamily = RobotoFontFamily
                    )
                }

                // Play/Pause
                Image(
                    painter = painterResource(
                        if (isPlayingLocal.value) Res.drawable.ic_pause else Res.drawable.ic_play
                    ),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 28.dp, end = 28.dp)
                        .size(40.dp)
                        .alpha(if (isLoading || viewModel.isBuffering.value) 0f else 1f)
                        .clickable(
                            enabled = controlsVisible,
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            isPlayingLocal.value =
                                !isPlayingLocal.value // Optimistic UI toggle first

                            // Now trigger actual player action
                            if (playerState.playbackState is PlaybackState.Playing) {
                                viewModel.videoPlayer.pausePlayback()
                            } else {
                                viewModel.videoPlayer.resumePlayback()
                            }
                        }
                )

                // Forward
                TextButton(
                    modifier = Modifier.alpha(if (miniPlayerControlsVisible && !isLive) 1f else 0f),
                    onClick = {
                        if ((miniPlayerControlsVisible && !isLive)) {
                            if (getPlatform().name == PlatformUtils.IOS)
                                tempProgress.floatValue =
                                    currentProgress + (SEEK_VALUE_IN_SEC / viewModel.getTotalDuration())
                            viewModel.seekToPosition(false, SEEK_VALUE_IN_SEC)
                        }
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = SEEK_VALUE_IN_SEC.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W700,
                        color = Color(0xFFF6F6F6),
                        fontFamily = RobotoFontFamily
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Image(
                        painter = painterResource(Res.drawable.ic_forward),
                        contentDescription = "forward"
                    )
                }
            }
        }


        // Loading Indicator
        AnimatedVisibility(
            visible = isLoading || viewModel.isBuffering.value,
            modifier = Modifier
                .size(32.dp)
                .constrainAs(centerControls) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                },
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CircularProgressIndicator(color = Color(0xB2F6F6F6))
        }
        val coroutineScope = rememberCoroutineScope()
        // Top Controls
        TopControls(
            title = "Title",
            subtitle = "subtitle for the content",
            showControls = showControls,
            showSettings = showSettings,
            orientation = orientation,
            viewModel = viewModel,
            onBackCtaClick = {
                if (orientation.value == DeviceOrientation.LANDSCAPE) {
                    viewModel.videoPlayer.setOrientationToLandScape(false)
                    hideControlOnOrientation.value = 1
                    OrientationNotifier.notifyOrientationChanged(true)
                } else if (Constants.IS_MINI_PLAYER_ENABLED) {
                    if (isMinimized) {
                        mobileHomeViewModel.emitEvent(
                            HomeScreenMVI.HomeScreenEvent.ClosePlayer
                        )
                    } else {
                        coroutineScope.launch {
                            minimizeLayoutState.minimize()
                        }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            fullScreenClick = { ->
                if (orientation.value == DeviceOrientation.PORTRAIT) {
                    if (isMinimized) {
                        coroutineScope.launch {
                            minimizeLayoutState.expand()
                        }
                    } else {
                        hideControlOnOrientation.value = 1
                        OrientationNotifier.notifyOrientationChanged(true)
                        viewModel.videoPlayer.setOrientationToLandScape(true)
                    }
                } else {
                    hideControlOnOrientation.value = 1
                    OrientationNotifier.notifyOrientationChanged(true)
                    viewModel.videoPlayer.setOrientationToLandScape(false)
                }
            },
            hideControlOnOrientation,
            isMinimized = isMinimized,
            controlsVisible = controlsVisible,
            playerDetailsViewModel = playerDetailsViewModel,
            currentPlayingItem = currentPlayingItem
        )
        val progressPercent = if (totalDuration > 0) currentPosition.toFloat() / totalDuration else 0f
        // Bottom Controls (Progress Bar, Live Tag, Language)
        Column(
            modifier = Modifier
                .constrainAs(bottomControls) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }.alpha(if (miniPlayerControlsVisible) 1f else 0f)
                .padding(if (orientation.value == DeviceOrientation.LANDSCAPE) 10.dp else 0.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!isLive) {
                    Text(
                        text = if (isUserSliding.value) {
                            viewModel.convertMillisecondsFormat((tempProgress.floatValue * viewModel.videoPlayer.getDuration()).toLong())
                        } else {
                            viewModel.convertMillisecondsFormat(
                                (currentProgress * viewModel.videoPlayer.getDuration()).toLong()
                            )
                        },
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp),
                        color = Color(0xB2F6F6F6),
                        fontFamily = RobotoFontFamily
                    )
                }

                Slider(
                    modifier = Modifier
                        .semantics { contentDescription = "Localized Description" }
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    value = if (getPlatform().name == PlatformUtils.ANDROID) {
                        when {
                            isLive -> progressPercent
                            isUserSliding.value -> tempProgress.floatValue
                            currentProgress > 0.0001f -> currentProgress
                            else -> tempProgress.floatValue
                        }
                    } else {
                        when {
                            isLive -> 1f
                            isUserSliding.value || viewModel.isSeeking() -> tempProgress.floatValue
                            else -> currentProgress
                        }
                    },
                    onValueChange = {
                        if (!isLive) {
                            if (!isUserSliding.value) {
                                tempProgress.value = currentProgress
                            }
                            isUserSliding.value = true
                            tempProgress.value = it
                            showControls.value = true
                            Logger.e("onValueChange: Sliding = ${isUserSliding.value}, Progress = $it")
                        }
                    },
                    onValueChangeFinished = {
                        if (!isLive) {
                            Logger.e("onValueChangeFinished: isSliding=${isUserSliding.value}")
                            viewModel.seekTo(tempProgress.floatValue)
                            targetProgress.value = tempProgress.floatValue
                            showControls.value = false
                        }
                    },
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color(0xFFF6F6F6),
                        inactiveTrackColor = Color(0x66F6F6F6),
                        thumbColor = Color.Transparent
                    ),
                    interactionSource = interactionSource,
                    thumb = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(20.dp) // Ensure thumb hit area is big enough
                        ) {
                            Label(
                                label = {
                                    PlainTooltip(
                                        modifier = Modifier
                                            .sizeIn(45.dp, 23.dp)
                                            .wrapContentWidth()
                                    ) {
                                        Text(
                                            viewModel.convertMillisecondsFormat(
                                                (tempProgress.floatValue * viewModel.videoPlayer.getDuration()).toLong()
                                            )
                                        )
                                    }
                                },
                                interactionSource = interactionSource
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_thumb),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(12.dp)
                                        .border(4.dp, Color(0xFFF6F6F6), CircleShape),
                                    tint = Color(0xFFF6F6F6),
                                )
                            }
                        }
                    },
                    track = {
                        SliderDefaults.Track(
                            sliderState = it,
                            modifier = Modifier.height(2.dp).align(Alignment.CenterVertically),
                            colors = SliderDefaults.colors(
                                activeTrackColor = Color.White,
                                inactiveTrackColor = Color.White.copy(alpha = 0.4f),
                            ),
                            thumbTrackGapSize = 0.dp,
                            drawStopIndicator = null
                        )
                    },
                    enabled = isLive.not() && miniPlayerControlsVisible
                )

                if (isLive.not()) {
                    Text(
                        text = viewModel.convertMillisecondsFormat(viewModel.getTotalDuration()),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(end = 16.dp),
                        color = Color(0xB2F6F6F6),
                        fontFamily = RobotoFontFamily
                    )
                } else {
                    if (isShowGoLive) {
                        LiveTag(
                            text = GO_LIVE,
                            color = Color(0xFF222226),
                            textColor = Color(0xFFd7e3f0),
                            clickCTA = {
                                viewModel.videoPlayer.resumePlayback()
                                viewModel.videoPlayer.seekToLiveEdge()
                            }
                        )
                    } else {
                        LiveTag(
                            text = LIVE,
                            color = Color(0xFFE8202F),
                            textColor = Color(0xFFF6F6F6),
                            clickCTA = {}
                        )
                    }
                }
            }
        }


        if (showSettings.value) {
            if (orientation.value == DeviceOrientation.PORTRAIT) {
                ShowBottomSheet(viewModel, showSettings, videoSettings, showControls, sheetState)
            } else {
                showControls.value = true
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.8f))
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            if (showSettings.value) {
                                showSettings.value = false
                                showControls.value = false
                            }
                        }
                ) {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxWidth(0.4664f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { },
                    ) {
                        BottomSheetContent(viewModel, videoSettings, showSettings, showControls)
                    }
                }
            }
        }
    }

}



@Composable
fun LiveTag(text: String, color: Color, textColor: Color, clickCTA: () -> Unit) {
    CommonText(
        modifier = Modifier
            .padding(start = 4.dp, end = 16.dp)
            .width(60.dp)
            .background(
                color = color,
                shape = RoundedCornerShape(2.dp)
            )
            .padding(
                vertical = 4.dp,
                horizontal = 8.dp,
            )
            .clickable {
                clickCTA()
            },
        text = text,
        textColor = textColor,
        commonTextProperty = CommonTextProperty(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.W500,
            letterSpacing = 0.5.sp,
            textAlign = PlatformInformation.AlignmentType.CENTER,
            fontFamily = RobotoFontFamily
        ),
    )
}

@Composable
fun TopControls(
    title: String,
    subtitle: String,
    showControls: MutableState<Boolean>,
    showSettings: MutableState<Boolean>,
    orientation: State<DeviceOrientation>,
    viewModel: VideoPlayerViewModel,
    onBackCtaClick: () -> Unit,
    fullScreenClick: () -> Unit,
    hideControlOnOrientation: MutableState<Int>,
    isMinimized: Boolean,
    controlsVisible: Boolean,
    playerDetailsViewModel: PlayerDetailsViewModel,
    currentPlayingItem: RailCardData?
) {
    AnimatedVisibility(
        visible = controlsVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    when (orientation.value) {
                        DeviceOrientation.PORTRAIT -> 10.dp
                        DeviceOrientation.LANDSCAPE -> 20.dp
                        else -> 8.dp
                    }
                )
        ) {
            val (backButton, titleColumn, multiCamButton, settingsButton, fullscreenButton) = createRefs()

            // Back button
            Image(
                painter = painterResource(
                    if (Constants.IS_MINI_PLAYER_ENABLED && orientation.value == DeviceOrientation.PORTRAIT) {
                        if (isMinimized) {
                            Res.drawable.ic_close
                        } else {
                            Res.drawable.ic_chevron_down
                        }
                    } else {
                        Res.drawable.ic_back
                    }
                ),
                contentDescription = "Back",
                modifier = Modifier
                    .size(24.dp)
                    .constrainAs(backButton) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .clickable {
                        onBackCtaClick()
                    }
            )

            // Title and Subtitle (only visible in landscape)
            if (orientation.value == DeviceOrientation.LANDSCAPE) {
                Column(
                    modifier = Modifier
                        .constrainAs(titleColumn) {
                            start.linkTo(
                                backButton.start,
                                margin = 45.dp
                            )
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            width = Dimension.fillToConstraints
                        },
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Fullscreen button (end aligned with padding 16.dp)
            OrientationToggleButton(
                modifier = Modifier
                    .constrainAs(fullscreenButton) {
                        end.linkTo(parent.end, margin = 5.dp)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    },
                orientation = orientation,
                fullScreenClick = fullScreenClick
            )


            // Settings button (end padding 24.dp from parent)
            Image(
                painter = painterResource(Res.drawable.ic_settings),
                contentDescription = "Settings",
                modifier = Modifier
                    .size(24.dp)
                    .constrainAs(settingsButton) {
                        end.linkTo(parent.end, margin = 40.dp)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .alpha(if (!isMinimized) 1f else 0f)
                    .clickable {
                        if (!isMinimized) {
                            showSettings.value = true
                            showControls.value = true
                        }
                    }
            )

            // multi cam button
            val showMultiCam by playerDetailsViewModel.showMultiCam.collectAsStateWithLifecycle()
            if (orientation.value == DeviceOrientation.LANDSCAPE
                && CONTENT_IDS_FOR_MULTICAM.contains(currentPlayingItem?.contentId)) {
                Image(
                    painter = painterResource(Res.drawable.multi_cam),
                    contentDescription = "Multi Cam",
                    modifier = Modifier
                        .size(24.dp)
                        .constrainAs(multiCamButton) {
                            end.linkTo(parent.end, margin = 80.dp)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                        .clickable {
                            playerDetailsViewModel.setShowMultiCam(!showMultiCam)
                        }
                )
            }

        }
    }
}


@Composable
fun OrientationToggleButton(
    modifier: Modifier = Modifier,
    orientation: State<DeviceOrientation>,
    fullScreenClick: () -> Unit
) {
    val config = remember { orientation }

    val iconRes = if (config.value == DeviceOrientation.PORTRAIT) {
        Res.drawable.ic_fullscreen
    } else {
        Res.drawable.ic_fullscreen_exit
    }

    Image(
        modifier = modifier
            .clickable {
                fullScreenClick()
            },
        painter = painterResource(resource = iconRes),
        contentDescription = "Orientation Toggle"
    )
}

@Composable
fun SettingsButton(
    selected: Boolean,
    language: String,
    onClick: () -> Unit
) {
    val startPadding = if (selected) 16.dp else 40.dp
    val verticalPadding = if (selected) 4.dp else 8.dp

    CommonButton(
        onClick = onClick,
        modifier = Modifier
            .size(200.dp, 40.dp)
            .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
        buttonType = CommonButtonType.OutlinedButton(
            BorderStroke(
                width = 2.dp, color = Color(0x66F6F6F6),
            )
        ),
        shape = RoundedCornerShape(4.dp),
        buttonColor = ButtonDefaults.buttonColors(
            backgroundColor = MaterialTheme.colorScheme.primary,
            contentColor = Color(0xFFF6F6F6)
        ),
        buttonPrimaryText = language,
        primaryTextProperties = CommonButtonTextProperties(
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp),
            commonTextProperty = CommonTextProperty(
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 16.sp,
                letterSpacing = 0.5.sp,
                textAlign = PlatformInformation.AlignmentType.START,
                fontFamily = RobotoFontFamily
            )
        ),
        iconButtonConfig = if (selected)
            CommonIconButtonProperties(
                position = ImagePosition.START,
                image = Res.drawable.ic_check
            ) else CommonIconButtonProperties(image = null),
        contentPadding = PaddingValues(
            start = startPadding,
            top = verticalPadding,
            bottom = verticalPadding,
            end = 16.dp
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowBottomSheet(
    viewModel: VideoPlayerViewModel,
    showSettings: MutableState<Boolean>,
    videoSettings: VideoSettings?,
    showControls: MutableState<Boolean>,
    sheetState: SheetState
) {

    ModalBottomSheet(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxWidth()
            .fillMaxHeight(1f),
        contentColor = Color.Cyan,
        containerColor = MaterialTheme.colorScheme.primary,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = Color(0xB2F6F6F6))
        },
        onDismissRequest = {
            showSettings.value = false
            showControls.value = false
        },
        sheetState = sheetState
    ) {
        BottomSheetContent(viewModel, videoSettings, showSettings, showControls)
    }
}

@Composable
fun PlayerErrorView(
    modifier: Modifier,
    isRetry: Boolean,
    playerError: String,
    onRetryClick: () -> Unit
) {
    Box(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .align(Alignment.Center)
        ) {
            CommonImage(
                imageData = Res.drawable.ic_player_error,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                text = playerError,
                modifier = Modifier.padding(
                    top = 16.dp,
                    bottom = if (isRetry) 16.dp else 0.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                fontWeight = FontWeight.W400,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Color(0xB2F6F6F6),
                fontFamily = RobotoFontFamily,
                textAlign = TextAlign.Center
            )

            if (isRetry) {
                CommonButton(
                    onClick = onRetryClick,
                    modifier = Modifier
                        .height(32.dp)
                        .align(Alignment.CenterHorizontally)
                        .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
                    buttonType = CommonButtonType.OutlinedButton(
                        BorderStroke(
                            width = 1.dp, color = Color(0x66F6F6F6),
                        )
                    ),
                    shape = RoundedCornerShape(4.dp),
                    buttonColor = ButtonDefaults.buttonColors(
                        backgroundColor = Color.Transparent,
                        contentColor = Color(0xFFF6F6F6)
                    ),
                    buttonPrimaryText = "Retry",
                    primaryTextProperties = CommonButtonTextProperties(
                        color = Color(0xFFF6F6F6),
                        modifier = Modifier
                            .wrapContentWidth()
                            .padding(start = 2.dp),
                        commonTextProperty = CommonTextProperty(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.W500,
                            lineHeight = 16.sp,
                            letterSpacing = 0.5.sp,
                            textAlign = PlatformInformation.AlignmentType.START,
                            fontFamily = RobotoFontFamily
                        )
                    ),
                    iconButtonConfig = CommonIconButtonProperties(
                        position = ImagePosition.START,
                        image = Res.drawable.ic_player_retry
                    ),
                    contentPadding = PaddingValues(
                        start = 8.dp,
                        top = 4.dp,
                        bottom = 4.dp,
                        end = 16.dp
                    ),
                )
            }
        }
    }
}

@Composable
fun BottomSheetContent(
    viewModel: VideoPlayerViewModel,
    videoSettings: VideoSettings?,
    showSettings: MutableState<Boolean>,
    showControls: MutableState<Boolean>,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = TITLE_SETTINGS,
            modifier = Modifier.padding(start = 16.dp, top = 5.dp, end = 16.dp, bottom = 10.dp),
            fontWeight = FontWeight.W700,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp,
            color = MaterialTheme.colorScheme.onPrimary,
            fontFamily = RobotoFontFamily
        )

        val tabIndex = remember { mutableIntStateOf(0) }

        val tabs = videoSettings?.videoPlaybackSettings
        if (tabs.isNullOrEmpty().not()) {
            ScrollableTabRow(
                selectedTabIndex = tabIndex.intValue,
                modifier = Modifier.padding(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 0.dp),
                containerColor = Color.Transparent,
                indicator = { tabPositions ->
                    if (tabIndex.intValue < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex.intValue]),
                            height = 2.dp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                divider = {
                    HorizontalDivider(color = Color(0x1AF6F6F6))
                },
                edgePadding = 0.dp
            ) {
                tabs?.forEachIndexed { index, videoPlaybackSettings ->
                    Tab(
                        text = {
                            Text(
                                text = videoPlaybackSettings.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.W500,
                                lineHeight = 20.sp,
                                letterSpacing = 0.1.sp,
                                fontFamily = RobotoFontFamily
                            )
                        },
                        selectedContentColor = MaterialTheme.colorScheme.onPrimary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSecondary,
                        selected = tabIndex.intValue == index,
                        onClick = { tabIndex.intValue = index }
                    )
                }
            }
            when (tabs?.get(tabIndex.intValue)?.id) {
                TAB_ID_SUBTITLES -> {
                    val subtitle by viewModel.subtitleList.collectAsStateWithLifecycle()
                    LogixLogger.d(message = "Logix subtitle list size  :${subtitle.size}")
                    LazyColumn(
                        modifier = Modifier
                            .padding(0.dp)
                            .defaultMinSize(1.dp, 1.dp)
                            .padding(16.dp),
                    ) {
                        items(subtitle.size) { index ->
                            SettingsButton(
                                language = subtitle[index].label,
                                selected = subtitle[index].isSelected
                            ) {
                                LogixLogger.d(message = "Logix Subtitle click : ${subtitle[index]}")
                                viewModel.setSubtitleTrack(subtitle[index])
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                TAB_ID_LANGUAGE -> {
                    val audioTracks by viewModel.audioLanguageList.collectAsStateWithLifecycle()
                    LazyColumn(
                        modifier = Modifier
                            .padding(0.dp)
                            .defaultMinSize(1.dp, 1.dp)
                            .padding(16.dp),
                    ) {
                        items(audioTracks.size) { index ->
                            SettingsButton(
                                language = audioTracks[index].label,
                                selected = audioTracks[index].isSelected
                            ) {
                                Logger.e("Audio Language click : ${audioTracks[index].track}")
                                if (audioTracks[index].track?.languageCode != null) {
                                    viewModel.setAudioTrack(
                                        audioTracks[index].track?.languageCode ?: "en-US"
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                TAB_ID_QUALITY -> {
                    val videoQualityList by viewModel.videoQualityList.collectAsStateWithLifecycle()

                    LazyColumn(
                        modifier = Modifier
                            .padding(0.dp)
                            .defaultMinSize(1.dp, 1.dp)
                            .padding(16.dp),
                    ) {
                        items(videoQualityList.size) { index ->
                            SettingsButton(
                                language = viewModel.mapResolutionToLabel(
                                    height = videoQualityList[index].height ?: 0
                                ),
                                selected = videoQualityList[index].isSelected
                            ) {
                                Logger.e("Video_Quality click : ${videoQualityList[index].bitrate}")
                                viewModel.setVideoQuality(videoQualityList[index])
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                TAB_ID_SPEED -> {
                    val playbackSpeedList by viewModel.playbackSpeedList.collectAsStateWithLifecycle()
                    LazyColumn(
                        modifier = Modifier
                            .padding(0.dp)
                            .defaultMinSize(1.dp, 1.dp)
                            .padding(16.dp),
                    ) {
                        items(playbackSpeedList.size) { index ->
                            SettingsButton(
                                language = playbackSpeedList[index].label,
                                selected = playbackSpeedList[index].isSelected
                            ) {
                                Logger.e("Speed click : ${playbackSpeedList[index].speed}")
                                viewModel.setPlaybackSpeed(
                                    playbackSpeedList[index].speed
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}
