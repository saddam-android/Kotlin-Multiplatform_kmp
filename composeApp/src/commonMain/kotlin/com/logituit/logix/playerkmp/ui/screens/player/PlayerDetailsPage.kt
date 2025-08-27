package com.logituit.logix.playerkmp.ui.screens.player

import RenderHomePageRailsByLayoutType
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.logituit.logix.playerkmp.Orientation
import com.logituit.logix.playerkmp.PlatformUtils
import com.logituit.logix.playerkmp.ads.AdMobManager
import com.logituit.logix.playerkmp.ads.AdState
import com.logituit.logix.playerkmp.data.model.Data
import com.logituit.logix.playerkmp.data.model.NonPagingListState
import com.logituit.logix.playerkmp.data.model.PlaybackDetailsPageItem
import com.logituit.logix.playerkmp.data.model.PlaybackDetailsPageResponse
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.RailModel
import com.logituit.logix.playerkmp.data.model.RailType
import com.logituit.logix.playerkmp.data.model.gradientBrushFromTheme
import com.logituit.logix.playerkmp.getDeviceConfiguration
import com.logituit.logix.playerkmp.getDeviceType
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.getYearFromDate
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.player.VideoPlayer
import com.logituit.logix.playerkmp.player.ui.VideoPlayerScreen
import com.logituit.logix.playerkmp.shareContent
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigation.BackHandler
import com.logituit.logix.playerkmp.ui.screen.HomeScreenMVI
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutState
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutValue
import com.logituit.logix.playerkmp.ui.screens.rememberMinimizeLayoutState
import com.logituit.logix.playerkmp.ui.theme.BlueBlack
import com.logituit.logix.playerkmp.ui.theme.LogituitViolet
import com.logituit.logix.playerkmp.ui.theme.LogituitWhite00
import com.logituit.logix.playerkmp.ui.theme.LogituitWhite70
import com.logituit.logix.playerkmp.ui.theme.RobotoFontFamily
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerContentURLState
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsPageUiState
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.SectionViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.ThemeViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.MOBILE
import com.logituit.logix.playerkmp.util.emptyString
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.add_to_wish_list_icon
import logixplayerkmp.composeapp.generated.resources.download_icon
import logixplayerkmp.composeapp.generated.resources.rate_us_icon
import logixplayerkmp.composeapp.generated.resources.share_icon
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun PlayerDetailsPage(
    minimizeLayoutState: MinimizeLayoutState = rememberMinimizeLayoutState(MinimizeLayoutValue.Expanded),
    swappableModifier: Modifier = Modifier,
    contentId: String?
) {
    val playerDetailsViewModel: PlayerDetailsViewModel = koinInject()
    val mobileHomeViewModel: MobileHomeViewModel = koinInject()
    val sectionViewModel: SectionViewModel = koinInject()
    val navigationManager = koinInject<NavigationManager>()
    val videoPlayer: VideoPlayer = koinInject()

    val playerDetailsUiState by playerDetailsViewModel.playerDetailsData.collectAsStateWithLifecycle()
    val isAdPlaying by videoPlayer.isAdPlaying().collectAsStateWithLifecycle()

    val effect by mobileHomeViewModel.effect.collectAsState(initial = null)
    var previousPlayerDetails by remember { mutableStateOf<PlayerDetailsPageUiState?>(null) }
    var lastClickedItem = remember { playerDetailsViewModel.lastClickedItem }
    val currentPlayingItem = remember { playerDetailsViewModel.currentPlayingItem }
    val menuResponse = navigationManager.menuItemResponse.collectAsStateWithLifecycle().value


    val isPlayerMinimized = remember { playerDetailsViewModel.isPlayerMinimize }

    if (Constants.IS_MINI_PLAYER_ENABLED) {
        LaunchedEffect(key1 = isPlayerMinimized.value) {
            if (isPlayerMinimized.value) {
                minimizeLayoutState.minimize()
                playerDetailsViewModel.isPlayerMinimize.value = false
            }
        }
    }

    LaunchedEffect(playerDetailsUiState) {
        if (playerDetailsUiState is PlayerDetailsPageUiState.Success) {
            previousPlayerDetails = playerDetailsUiState
        }
    }

    val menuList =
        menuResponse?.data?.firstOrNull()?.menuItems?.filter { it.displayType.name == "bottom-menu" }
            ?: emptyList()
    val menuRoutes = menuList.map { it.details.name }
    val currentRoute =
        navigationManager.navHostController?.currentBackStackEntry?.destination?.route.orEmpty()

    LaunchedEffect(contentId) {
        if (contentId?.isNotEmpty() == true /*&& menuRoutes.none {
                currentRoute.contains(
                    it,
                    ignoreCase = true
                )
            }*/) {
            playerDetailsViewModel.loadPlayerDetailsIfNeeded(contentId)
        }
    }

    val orientation = getDeviceConfiguration().orientation
    val scope = rememberCoroutineScope()
    val isAndroid = getPlatform().name == PlatformUtils.ANDROID
    if (isAndroid) {
        navigationManager.navHostController?.let {
            BackHandler(navController = it) {
                if (Constants.IS_MINI_PLAYER_ENABLED) {
                    if (minimizeLayoutState.currentValue == MinimizeLayoutValue.Expanded) {
                        if (orientation == Orientation.PORTRAIT &&
                            minimizeLayoutState.currentValue == MinimizeLayoutValue.Expanded
                        ) {
                            scope.launch {
                                minimizeLayoutState.minimize()
                            }
                        }
                    }
                } else {
                    if (menuRoutes.any { currentRoute.contains(it, ignoreCase = true) }) {
                        playerDetailsViewModel.resetPlayerDetailsData()
                    }
                }

            }
        }
    }

    LaunchedEffect(effect) {
        when (effect) {
            is HomeScreenMVI.HomeEffect.CarouselClicked -> {
                val assetClicked = effect as HomeScreenMVI.HomeEffect.CarouselClicked
                val clickedContentId = assetClicked.contentID

                currentPlayingItem.value = assetClicked.cardData
                if (lastClickedItem.value == clickedContentId) {
                    return@LaunchedEffect
                }
                lastClickedItem.value = clickedContentId
                clickedContentId?.let {
                    playerDetailsViewModel.loadContentURLData(it)
                    playerDetailsViewModel.loadPlayerDetailsData(it)
                }
            }

            else -> Unit
        }
    }

    when (val state = playerDetailsUiState) {
        is PlayerDetailsPageUiState.Success -> {
            previousPlayerDetails = state
            val cardData =
                (playerDetailsUiState as PlayerDetailsPageUiState.Success).playerDetailsPageResponse

            AnimatedVisibility(visible = playerDetailsUiState is PlayerDetailsPageUiState.Success) {
                LoadRailModel(
                    cardData,
                    sectionViewModel,
                    currentPlayingItem.value,
                    swappableModifier,
                    minimizeLayoutState,
                    navController = navigationManager,
                    isAdPlaying,
                    playerDetailsViewModel,
                    mobileHomeViewModel
                )
            }
        }

        is PlayerDetailsPageUiState.Error -> {
            ErrorScreen(message = state.playerDetailPageErrorResponse)
        }

        PlayerDetailsPageUiState.Idle -> {}
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun PlayerDetailUi(
    navController: NavigationManager,
    playbackDetailsPageItem: PlaybackDetailsPageItem?,
    carouselResult: RailModel?,
    commonCardData: RailCardData?,
    popularMoviesRail: RailModel,
    swappableModifier: Modifier,
    minimizeLayoutState: MinimizeLayoutState,
    isAdPlaying: Boolean,
    playerDetailsViewModel: PlayerDetailsViewModel,
    mobileHomeViewModel: MobileHomeViewModel,
) {

    val viewModel: PlayerDetailsViewModel = koinInject()
    val playerUrlDetailState by viewModel.playerContentUrlData.collectAsStateWithLifecycle()
    val isNewAssetPlaying = viewModel.isNewAssetPlaying.collectAsStateWithLifecycle()
    val prefetchAdState by viewModel.videoPlayer.adState().collectAsStateWithLifecycle()
    val videoUrlResponseData = remember { mutableStateOf<Data?>(null)}

    when (val state = playerUrlDetailState) {

        is PlayerContentURLState.Success -> {
            val playerContentUrl = state.playerContentURLResponse.data?.firstOrNull()?.contentUrl
            LaunchedEffect(playerContentUrl) {
                playerContentUrl?.let {
                    videoUrlResponseData.value = state.playerContentURLResponse.data.firstOrNull()
                    viewModel.resetNewAssetPlaying(true)
                }
            }
        }

        is PlayerContentURLState.Error -> {
            ErrorScreen(message = state.playerContentURLErrorResponse)
        }

        PlayerContentURLState.Idle -> {}
    }

    val orientation = getDeviceConfiguration().orientation
    val cornerRadius by remember {
        derivedStateOf {
            if (minimizeLayoutState.progress.fraction == 1f &&
                minimizeLayoutState.progress.to == MinimizeLayoutValue.Minimized
            ) {
                8
            } else {
                0
            }
        }
    }

    val swipeTransitionOffset by remember {
        derivedStateOf {
            when {
                minimizeLayoutState.progress.from == MinimizeLayoutValue.Minimized &&
                        minimizeLayoutState.progress.to == MinimizeLayoutValue.Expanded -> {
                    minimizeLayoutState.progress.fraction
                }

                minimizeLayoutState.progress.from == MinimizeLayoutValue.Expanded &&
                        minimizeLayoutState.progress.to == MinimizeLayoutValue.Minimized -> {
                    1 - minimizeLayoutState.progress.fraction
                }

                minimizeLayoutState.progress.from == MinimizeLayoutValue.Expanded -> 1f
                else -> 0f
            }
        }
    }

    val statusBarHeight = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(this).toDp()
    }

    val statusBarPlaceholderBoxHeight by remember(statusBarHeight) {
        derivedStateOf {
            if (swipeTransitionOffset > 0.875f) {
                statusBarHeight * (8 * swipeTransitionOffset - 7)
            } else {
                0.dp
            }
        }
    }

    val color by remember {
        derivedStateOf {
            if (orientation == Orientation.LANDSCAPE) {
                Color.Black
            } else {
                Color.White
            }
        }
    }
    val modifier = if (Constants.IS_MINI_PLAYER_ENABLED) {
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .clip(RoundedCornerShape(cornerRadius.dp))
    } else {
        Modifier
            .fillMaxSize()
            .background(BlueBlack)
            .clip(RoundedCornerShape(4.dp))
    }

    var adState = remember("1") { mutableStateOf(AdState.Failed) }
    val adUnitId = remember { AdMobManager.TEST_BANNER_AD_UNIT_ID }
    val themeViewModel = koinInject<ThemeViewModel>()
    val dynamicTheme by themeViewModel.dynamicTheme.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier,
        elevation = 16.dp,
        color = if (Constants.IS_MINI_PLAYER_ENABLED) colorScheme.surface else colorScheme.surface,
        contentColor = contentColorFor(colorScheme.surface),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxSize().background(gradientBrushFromTheme(dynamicTheme)),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                if (Constants.IS_MINI_PLAYER_ENABLED) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .requiredHeight(statusBarPlaceholderBoxHeight)
                            .background(BlueBlack),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.Black)
                ) {
                    val showMultiCam by playerDetailsViewModel.showMultiCam.collectAsStateWithLifecycle()
                    val isPipMode = viewModel.videoPlayer.isPipMode()

                    val multiCamPlayerRatio = if (getDeviceType().contains(MOBILE)) 0.7f else 0.8f
                    val multiCamRatio = if (getDeviceType().contains(MOBILE)) 0.3f else 0.2f

                    val playerSpace =
                        if (orientation == Orientation.LANDSCAPE && showMultiCam && isPipMode.not()) multiCamPlayerRatio else 1f
                    val multiCamWeight = if (playerSpace < 1f) multiCamRatio else 0f
                    val animatedPlayerWidth by animateFloatAsState(
                        targetValue = playerSpace,
                        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
                    )
                    val multiCamModifier = if (orientation == Orientation.LANDSCAPE) {
                        Modifier.weight(animatedPlayerWidth).fillMaxHeight()
                            .background(Color.Black)
                    } else {
                        Modifier.fillMaxWidth(animatedPlayerWidth)
                            .background(Color.Black)
                    }
                    Box(
                        modifier = multiCamModifier,
                        contentAlignment = Alignment.Center,
                    ) {
                        VideoPlayerScreen(
                            videourlresponseData = videoUrlResponseData.value,
                            posterUrl = playbackDetailsPageItem?.images?.firstOrNull { it.type == "landscape_16x9" }?.imageLink
                                ?: emptyString(),
                            swappableModifier = swappableModifier,
                            minimizeLayoutState = minimizeLayoutState,
                            isLive = playbackDetailsPageItem?.contentType?.name?.equals(
                                Constants.Api.LIVE,
                                ignoreCase = true
                            ) ?: false,
                            navController = navController,
                            newAssetPlaying = isNewAssetPlaying,
                            playerDetailsViewModel = viewModel,
                            currentPlayingItem = commonCardData,
                        )
                    }
                    if (playerSpace < 1f) {
                        Box(
                            modifier = Modifier.weight(multiCamWeight).fillMaxHeight().background(BlueBlack),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (showMultiCam) {
                                MultiCam(
                                    mobileHomeViewModel,
                                    navController,
                                    playerDetailsViewModel,
                                    showMultiCam,
                                    commonCardData
                                )
                            }
                        }
                    }
                }
                //disabling fence ad. Enable when req.
                /*Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (!isAdPlaying && adState.value == AdState.Loaded) 60.dp else 0.dp)
                        .alpha(if (!isAdPlaying && adState.value == AdState.Loaded) 1f else 0f)
                ) {
                    AdMobBanner(
                        trayId = "1",
                        adUnitId = adUnitId,
                        modifier = Modifier.fillMaxWidth()
                    ) { state ->
                        LogixLogger.d(message = "Ad State: $state")
                        adState.value = state
                    }
                }*/

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = playbackDetailsPageItem?.title ?: "",
                        modifier = Modifier
                            .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                            .fillMaxWidth(),
                        color = colorScheme.onPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight(700),
                        lineHeight = 24.sp,
                        softWrap = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        letterSpacing = 0.15.sp,
                        fontFamily = RobotoFontFamily
                    )
                    Row(
                        modifier = Modifier
                            .padding(start = 16.dp, end = 16.dp, top = 4.dp)
                            .fillMaxWidth()
                    ) {
                        val cast = playbackDetailsPageItem?.cast?.getOrNull(0)?.displayName
                        val releasedYear =
                            if (playbackDetailsPageItem?.releaseStatus?.releasedDate.isNullOrEmpty()
                                    .not()
                            ) {
                                getYearFromDate(playbackDetailsPageItem?.releaseStatus?.releasedDate)
                                    .toString()
                            } else {
                                ""
                            }
                        val contentType = playbackDetailsPageItem?.contentType?.displayName
                        val rating = playbackDetailsPageItem?.rating?.getOrNull(0)?.ratingLimit
                        val language = playbackDetailsPageItem?.language?.displayName
                        val ageRating = if (rating != 0) "+" else ""

                        val detailsList = mutableListOf<String>()
                        if (releasedYear.isNotEmpty()) detailsList.add(releasedYear.toString())
                        if (!cast.isNullOrEmpty()) detailsList.add(cast)
                        if (!contentType.isNullOrEmpty()) detailsList.add(contentType ?: "")
                        if (!language.isNullOrEmpty()) detailsList.add(language)
                        if (rating != 0) detailsList.add("$rating$ageRating")

                        Text(
                            text = detailsList.joinToString("  •  "),
                            color = colorScheme.onSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            lineHeight = 16.sp,
                            fontFamily = RobotoFontFamily

                        )
                    }
                    Box(
                        modifier =
                            Modifier
                                .padding(top = 20.dp)
                                .wrapContentSize()
                    )
                    {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            val isShareClicked = remember { mutableStateOf(false) }
                            if (playbackDetailsPageItem?.contentType?.name?.equals(
                                    Constants.Api.LIVE,
                                    ignoreCase = true
                                ) != true
                            ) {
                                DetailsPageActionsUi(
                                    modifier = Modifier,
                                    onDownloadClick = {

                                    },
                                    onShareClick = {
                                        isShareClicked.value = true
                                    },
                                    onRateClick = {
                                    },
                                    onAddToListClick = {
                                    }
                                )
                                if (isShareClicked.value) {
                                    shareContent(videoUrlResponseData.value?.contentUrl.toString())
                                    isShareClicked.value = false
                                }
                            }

                            if (playbackDetailsPageItem?.overView.isNullOrEmpty().not()) {
                                Text(
                                    text = playbackDetailsPageItem?.overView ?: "",
                                    modifier = Modifier
                                        .padding(
                                            top = 16.dp,
                                            start = 16.dp,
                                            end = 16.dp,
                                            bottom = 16.dp
                                        )
                                        .fillMaxWidth(),
                                    color = LogituitWhite00,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    letterSpacing = 0.25.sp,
                                    maxLines = 5,
                                    softWrap = true,
                                    fontWeight = FontWeight(400),
                                    fontFamily = RobotoFontFamily,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            PlayerDetailsSimilarTrayScreen(
                                railModel = carouselResult
                            )

                            PlayerDetailsSimilarTrayScreen(
                                railModel = popularMoviesRail
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailsPageActionsUi(
    modifier: Modifier,
    onAddToListClick: () -> Unit,
    onRateClick: () -> Unit,
    onShareClick: () -> Unit,
    onDownloadClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionButton(
            icon = Res.drawable.add_to_wish_list_icon,
            text = Constants.SecondaryActions.ADD_TO_LIST,
            contentDescription = Constants.SecondaryActions.ADD_TO_LIST,
            onClick = onAddToListClick
        )

        ActionButton(
            icon = Res.drawable.rate_us_icon,
            text = Constants.SecondaryActions.RATE_US,
            contentDescription = Constants.SecondaryActions.RATE_US,
            onClick = onRateClick
        )

        ActionButton(
            icon = Res.drawable.share_icon,
            text = Constants.SecondaryActions.SHARE,
            contentDescription = Constants.SecondaryActions.RATE_US,
            onClick = onShareClick
        )

        ActionButton(
            icon = Res.drawable.download_icon,
            text = Constants.SecondaryActions.DOWNLOAD,
            contentDescription = Constants.SecondaryActions.DOWNLOAD,
            onClick = onDownloadClick
        )
    }
}

@Composable
fun ActionButton(
    icon: DrawableResource,
    text: String,
    contentDescription: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .height(80.dp)
            .width(IntrinsicSize.Max)
            .padding(bottom = 16.dp, top = 16.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.padding(bottom = 8.dp)
                .size(18.dp),
        )
        Text(
            text = text,
            color = LogituitViolet,
            fontSize = 12.sp,
            fontWeight = FontWeight(500),
            fontFamily = RobotoFontFamily,
            lineHeight = 16.sp
        )
    }
}

@Composable
fun PlayerDetailsSimilarTrayScreen(
    railModel: RailModel?,
) {
    railModel?.let {
        RenderHomePageRailsByLayoutType(
            railModel = railModel
        )
    }
}

@Composable
private fun ErrorScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Error: $message",
            style = MaterialTheme.typography.h6,
            color = MaterialTheme.colors.error
        )
    }
}

@Composable
private fun LoadRailModel(
    data: PlaybackDetailsPageResponse,
    sectionViewModel: SectionViewModel,
    railCardData: RailCardData?,
    swappableModifier: Modifier,
    minimizeLayoutState: MinimizeLayoutState,
    navController: NavigationManager,
    isAdPlaying: Boolean,
    playerDetailsViewModel: PlayerDetailsViewModel,
    mobileHomeViewModel: MobileHomeViewModel
) {
    val content = data.data
    val similarShowsState by sectionViewModel.getSectionContentState("5").collectAsState()
    val popularMoviesState by sectionViewModel.getSectionContentState("6").collectAsState()

    val similarShowsRail = createRailModel(
        "5", "Latest Hindi Movies", "award-winning", sectionViewModel.sectionContentStates
    )
    val popularMoviesRail = createRailModel(
        "6", "Latest English Movies", "bollywood_movies", sectionViewModel.sectionContentStates
    )

    LaunchedEffect(similarShowsState) {
        if (similarShowsState is NonPagingListState.Loading) {
            sectionViewModel.loadSectionContent(
                "award-winning", similarShowsRail, page = 1, limit = 10
            )
        }
    }
    LaunchedEffect(popularMoviesState) {
        if (popularMoviesState is NonPagingListState.Loading) {
            sectionViewModel.loadSectionContent(
                "bollywood_movies", popularMoviesRail, page = 1, limit = 10
            )
        }
    }

    PlayerDetailUi(
        navController = navController,
        playbackDetailsPageItem = content,
        carouselResult = similarShowsRail,
        popularMoviesRail = popularMoviesRail,
        commonCardData = railCardData,
        swappableModifier = swappableModifier,
        minimizeLayoutState = minimizeLayoutState,
        isAdPlaying = isAdPlaying,
        playerDetailsViewModel = playerDetailsViewModel,
        mobileHomeViewModel = mobileHomeViewModel
    )
}

fun createRailModel(
    sectionId: String,
    displayTitle: String,
    contentTitle: String?,
    sectionContentStates: SnapshotStateMap<String, MutableStateFlow<NonPagingListState>>
): RailModel {
    return RailModel(
        railDisplayTitle = displayTitle,
        railID = sectionId,
        railLayout = RailType.PORTRAIT_3_4,
        contentUrlPath = Constants.Api.BASE_URL,
        railTitle = contentTitle ?: emptyString(),
        contentApiPath = Constants.Api.CONTENT_API_ENDPOINT + (contentTitle
            ?: "")
    ).apply {
        railListAssetFlow =
            sectionContentStates[sectionId] ?: MutableStateFlow(NonPagingListState.Loading)

    }
}