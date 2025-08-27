package com.logituit.logix.playerkmp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import co.touchlab.kermit.Logger
import com.logituit.logix.playerkmp.data.model.gradientBrushFromTheme
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.compose.navigation.CustomToolbar
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.AppNavigationGraph
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.BottomNavBar
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.Screen
import com.logituit.logix.playerkmp.ui.screen.HomeScreenMVI
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayout
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutValue
import com.logituit.logix.playerkmp.ui.screens.player.PlayerDetailsPage
import com.logituit.logix.playerkmp.ui.screens.rememberMinimizeLayoutState
import com.logituit.logix.playerkmp.ui.search.SearchViewModel
import com.logituit.logix.playerkmp.ui.theme.BlueBlack
import com.logituit.logix.playerkmp.ui.theme.LogicPlayTheme
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerContentURLState
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsPageUiState
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.ThemeViewModel
import com.logituit.logix.playerkmp.util.ApplyStatusBarAndNavigationBarTheme
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.SharePerformance.LOGIN_STATUS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.BOTTOM_MENU
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.compose.KoinContext
import org.koin.compose.koinInject
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun App() {
    val navController = rememberNavController()
    val navigationManager = koinInject<NavigationManager>()
    navigationManager.setNavController(navController)
    val orientation = getDeviceConfiguration().orientation
    val isPortrait = orientation == Orientation.PORTRAIT
    val TAG = "APP.kt"

    val themeViewModel = koinInject<ThemeViewModel>()

    LogicPlayTheme(themeViewModel) {
        KoinContext {
            if (isPortrait) {
                ApplyStatusBarAndNavigationBarTheme(Color.Transparent)
            }

            val menuResponse =
                navigationManager.menuItemResponse.collectAsStateWithLifecycle().value

            val dynamicMenuScreensList =
                menuResponse?.data?.firstOrNull()?.menuItems?.filter { it.displayType.name == BOTTOM_MENU }
                    ?: emptyList()

            val defaultMenuTab = dynamicMenuScreensList.firstOrNull()?.details
                ?: return@KoinContext ErrorScreen("No default screens available")

            val listState = rememberLazyListState()
            val topBarVisible = remember { mutableStateOf(true) }
            val mobileHomeViewModel = koinInject<MobileHomeViewModel>()
            val searchViewModel = koinInject<SearchViewModel>()
            val searchQuery by searchViewModel.searchQuery

            val currentBackStackEntry by navController.currentBackStackEntryAsState()
            val currentScreenRoute =
                currentBackStackEntry?.destination?.route ?: defaultMenuTab.name
            val currentScreen =
                dynamicMenuScreensList.find { it.details.name == currentScreenRoute }?.details
                    ?: defaultMenuTab
            val dynamicScreenRoutes = dynamicMenuScreensList.map { it.details.name }

            LaunchedEffect(listState.firstVisibleItemScrollOffset) {
                topBarVisible.value = listState.firstVisibleItemScrollOffset < 50
            }

            LogixLogger.d(message =
                "CurrentScreenKey $currentScreenRoute dynamicScreenKey :$dynamicScreenRoutes " + "default Screen :$defaultMenuTab"
            )

            val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
                state = rememberTopAppBarState()
            )
            val playerDetailsViewModel: PlayerDetailsViewModel = koinInject()

            LaunchedEffect(currentScreenRoute) {
                scrollBehavior.state.heightOffset = 0f
                scrollBehavior.state.contentOffset = 0f
            }

            val isSettingScreen = currentScreenRoute.contains(NavRoutes.SETTINGS)

            val minimizeLayoutState = rememberMinimizeLayoutState(MinimizeLayoutValue.Expanded)

            val minimizedLayoutMinimumHeight = 120.0f
            val offsetX = remember { mutableFloatStateOf(0f) }
            val swipedHorizontalOffset = remember { mutableFloatStateOf(0f) }


            val playerState = mobileHomeViewModel.playerState.collectAsStateWithLifecycle()
            var contentId by rememberSaveable { mutableStateOf("") }


            val playerDetailsUiState by playerDetailsViewModel.playerDetailsData.collectAsStateWithLifecycle()
            val playerUrlDetailState by playerDetailsViewModel.playerContentUrlData.collectAsStateWithLifecycle()
            val viewMoreTitle by playerDetailsViewModel.viewMoreTitle.collectAsStateWithLifecycle()

            val playbackVideoDetails =
                (playerDetailsUiState as? PlayerDetailsPageUiState.Success)?.playerDetailsPageResponse
            val playbackUrlDetails =
                (playerUrlDetailState as? PlayerContentURLState.Success)?.playerContentURLResponse

            var bottomBarHeightPx by remember { mutableStateOf(0) }

            Scaffold(
                modifier = Modifier.fillMaxSize().then(
                    if (!isSettingScreen) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    else Modifier
                ),
                topBar = {
                    val isPlayerScreen: Boolean = if (Constants.IS_MINI_PLAYER_ENABLED) {
                        playerDetailsViewModel.homeToolBarVisibility.collectAsStateWithLifecycle().value.not()
                    } else {
                        currentScreenRoute.contains(NavRoutes.PLAYER_DETAILS)
                    }
                    val isLoginScreen = currentScreenRoute.contains(NavRoutes.USER_LOGIN)


                    if (!isPlayerScreen) {
                        when {
                            currentScreenRoute == Screen.SearchScreen.route -> {
                                CustomToolbar(
                                    showBackButton = true,
                                    onBackClick = {
                                        navController.popBackStack()
                                        searchViewModel.searchQuery.value = ""
                                    },
                                    onClearClick = {
                                        searchViewModel.searchQuery.value = ""
                                    },
                                    isSearchMode = true,
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = {
                                        searchViewModel.searchQuery.value = it
                                    }, menuResponse = menuResponse?.data
                                )
                            }

                            isSettingScreen -> {
                                CustomToolbar(
                                    showBackButton = true, onBackClick = {
                                        navController.popBackStack()
                                    }, showActions = false, menuResponse = menuResponse?.data
                                )
                            }

                            isLoginScreen -> {
                                CustomToolbar(
                                    showBackButton = true, onBackClick = {
                                        navController.popBackStack()
                                    }, showActions = false, menuResponse = menuResponse?.data
                                )
                            }

                            topBarVisible.value && currentScreenRoute in dynamicScreenRoutes -> {
                                CustomToolbar(
                                    showBackButton = false, onSearchClick = {
                                        navigationManager.navigate(
                                            route = Screen.SearchScreen.route
                                        )
                                    }, onProfileClick = {
                                        navigationManager.navigate(
                                            route = NavRoutes.SETTINGS
                                        )
                                    },
                                    scrollBehavior = scrollBehavior,
                                    menuResponse = menuResponse?.data
                                )
                            }

                            else -> {
                                CustomToolbar(
                                    showBackButton = true, onBackClick = {
                                        if (Constants.IS_MINI_PLAYER_ENABLED.not())
                                            playerDetailsViewModel.resetPlayerDetailsData()
                                        navController.popBackStack()
                                    },
                                    viewMoreTitle = viewMoreTitle,
                                    menuResponse = menuResponse?.data
                                )
                            }
                        }
                    }
                },
                containerColor = Color.Transparent,
                bottomBar = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coordinates ->
                                bottomBarHeightPx = coordinates.size.height
                            }
                    ) {
                        AnimatedVisibility(
                            visible = mobileHomeViewModel.bottomMenuVisible.value && currentScreenRoute in dynamicScreenRoutes,
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        ) {
                            BottomNavBar(
                                currentScreen = currentScreen,
                                screens = dynamicMenuScreensList,
                                onClickNavigator = { screenDetails ->
                                    if (currentScreen.name != screenDetails.name) {
                                        navigationManager.navigate(
                                            route = screenDetails.name,
                                            popUpToRoute = defaultMenuTab.name,
                                            isInclusive = false,
                                            saveState = true,
                                            restoreState = true,
                                            launchSingleTop = true
                                        )
                                    }
                                })
                        }
                    }
                },
                content = { innerPadding ->
                    if (Constants.IS_MINI_PLAYER_ENABLED) {
                        val coroutineScope = rememberCoroutineScope()
                        val configuration = getDeviceConfiguration()
                        val dynamicTheme by themeViewModel.dynamicTheme.collectAsStateWithLifecycle()
                        Box(
                            modifier = Modifier.fillMaxSize()
                                .background(
                                    gradientBrushFromTheme(dynamicTheme)
                                )
                        ) {
                            MinimizeLayout(
                                coroutineScope = coroutineScope,
                                minimizeLayoutState = minimizeLayoutState,
                                minimumHeight = minimizedLayoutMinimumHeight,
                                minimizedContentHeight = { 120.dp },
                                minimizableContent = { swappable ->
                                    val screenWidth = configuration.screenWidth.dp.value
                                    val isHovered = remember { mutableStateOf(false) }
                                    val hoverModifier = Modifier.pointerInput(Unit) {
                                        awaitPointerEventScope {
                                            while (true) {
                                                val event = awaitPointerEvent()
                                                val isInside =
                                                    event.changes.any { it.pressed || it.positionChanged() }
                                                isHovered.value = isInside
                                            }
                                        }
                                    }

                                    val minimizedYOffset = -bottomBarHeightPx
                                    val targetOffsetY = if (
                                        minimizeLayoutState.progress.from == MinimizeLayoutValue.Minimized &&
                                        minimizeLayoutState.progress.to == MinimizeLayoutValue.Expanded
                                    ) {
                                        val clampedFraction = minimizeLayoutState.progress.fraction.coerceIn(0f, 1f)
                                        lerp(
                                            start = minimizedYOffset.toFloat(),
                                            stop = 0f,
                                            fraction = clampedFraction
                                        ).roundToInt()
                                    } else if (minimizeLayoutState.currentValue == MinimizeLayoutValue.Minimized) {
                                        minimizedYOffset
                                    } else {
                                            0
                                    }

                                    val animatedOffset by animateIntOffsetAsState(
                                        targetValue = IntOffset(offsetX.value.roundToInt(), targetOffsetY),
                                        label = ""
                                    )

                                    Box(
                                        modifier = Modifier
                                            .then(hoverModifier)
                                            .offset { animatedOffset }
                                            .let {
                                                it.pointerInput(Unit) {
                                                    try {
                                                        detectDragGestures(
                                                            onDrag = { swipeable, dragAmount ->
                                                                swipeable.consume()
                                                                if (minimizeLayoutState.currentValue == MinimizeLayoutValue.Minimized) {
                                                                    offsetX.floatValue += dragAmount.x
                                                                    swipedHorizontalOffset.floatValue += dragAmount.x
                                                                }
                                                            },
                                                            onDragEnd = {
                                                                if (abs(swipedHorizontalOffset.value / 4) > screenWidth / 3) {
                                                                    mobileHomeViewModel.emitEvent(
                                                                        HomeScreenMVI.HomeScreenEvent.ClosePlayer
                                                                    )
                                                                    playerDetailsViewModel.lastClickedItem.value =
                                                                        ""
                                                                    coroutineScope.launch {
                                                                        delay(500)
                                                                        offsetX.value = 0F
                                                                        swipedHorizontalOffset.value =
                                                                            0F
                                                                    }
                                                                } else {
                                                                    offsetX.value = 0F
                                                                    swipedHorizontalOffset.value =
                                                                        0F
                                                                }
                                                            },
                                                        )
                                                    } catch (e: IllegalStateException) {
                                                        Logger.w("$TAG PointerInput crashed with: ${e.message}")
                                                    }
                                                }
                                            },
                                    ) {
                                        AnimatedVisibility(
                                            visible = mobileHomeViewModel.isLoggedIn(LOGIN_STATUS),
                                            enter = fadeIn() + slideInVertically(),
                                            exit = fadeOut() + slideOutVertically()
                                        ) {
                                            PlayerDetailsPage(
                                                minimizeLayoutState = minimizeLayoutState,
                                                swappableModifier = Modifier.then(swappable),
                                                contentId = contentId
                                            )
                                        }
                                    }
                                },
                            ) { paddingValues ->
                                val topBarHeight = 48.dp
                                val dynamicTopPadding = when {
                                    isSettingScreen -> {
                                        WindowInsets.statusBars.asPaddingValues()
                                            .calculateTopPadding() + topBarHeight
                                    }

                                    topBarVisible.value && currentScreenRoute in dynamicScreenRoutes -> {
                                        with(LocalDensity.current) {
                                            val statusBarPadding =
                                                WindowInsets.statusBars.asPaddingValues()
                                                    .calculateTopPadding()
                                            val totalPaddingPx =
                                                (statusBarPadding + topBarHeight).toPx()
                                            ((1f - scrollBehavior.state.collapsedFraction) * totalPaddingPx).toDp()
                                        }
                                    }

                                    else -> {
                                        WindowInsets.statusBars.asPaddingValues()
                                            .calculateTopPadding()
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            top = dynamicTopPadding,
                                            bottom = innerPadding.calculateBottomPadding()
                                        )
                                ) {
                                    AppNavigationGraph(
                                        startDestination = defaultMenuTab.name,
                                        screenList = dynamicMenuScreensList
                                    )
                                }
                            }
                        }

                        if (minimizeLayoutState.currentValue == MinimizeLayoutValue.Expanded &&
                            playbackUrlDetails?.data != null && playbackVideoDetails?.data != null
                        ) {
                            mobileHomeViewModel.bottomMenuVisible.value = false
                        }

                        LaunchedEffect(key1 = minimizeLayoutState.currentValue) {
                            playerDetailsViewModel.updateMinimizeState(minimizeLayoutState.currentValue)
                            LogixLogger.d("LogixLog","minimizeLayoutState currentValue ${minimizeLayoutState.currentValue}")
                            if (contentId.isNotEmpty()) {
                                if (minimizeLayoutState.currentValue == MinimizeLayoutValue.Minimized) {
                                    mobileHomeViewModel.bottomMenuVisible.value =
                                        !currentScreenRoute.contains("details", true) &&
                                                !currentScreenRoute.contains(
                                                    "search",
                                                    ignoreCase = true
                                                )
                                    playerDetailsViewModel.setHomeToolBarVisibility(true)
                                } else {
                                    mobileHomeViewModel.bottomMenuVisible.value = false
                                    playerDetailsViewModel.setHomeToolBarVisibility(false)
                                }
                            }
                        }

                        val pipState = playerDetailsViewModel.pipVisibility.collectAsStateWithLifecycle().value
                        LaunchedEffect(pipState) {
                            if (!pipState && minimizeLayoutState.currentValue == MinimizeLayoutValue.Minimized) {
                                minimizeLayoutState.expand()
                            }
                        }

                        LaunchedEffect(minimizeLayoutState.progress.to) {
                            when (minimizeLayoutState.progress.to) {
                                MinimizeLayoutValue.Expanded -> playerDetailsViewModel.setHomeToolBarVisibility(false)
                                MinimizeLayoutValue.Minimized -> {}
                            }
                        }

                        LaunchedEffect(minimizeLayoutState.progress.fraction) {
                            val fraction = minimizeLayoutState.progress.fraction
                            if (fraction > 0.5f && minimizeLayoutState.progress.to == MinimizeLayoutValue.Minimized) {
                                playerDetailsViewModel.setHomeToolBarVisibility(true)
                            } else if (fraction < 0.5f && minimizeLayoutState.progress.to == MinimizeLayoutValue.Expanded) {
                                playerDetailsViewModel.setHomeToolBarVisibility(false)
                            }
                        }

                        LaunchedEffect(key1 = true) {
                            snapshotFlow {
                                minimizeLayoutState.currentValue == MinimizeLayoutValue.Expanded &&
                                        minimizeLayoutState.targetValue != MinimizeLayoutValue.Minimized
                            }.distinctUntilChanged()
                                .collectLatest { isFullyMaximize ->
                                    LogixLogger.d("LogixLog","minimizeLayoutState isFullyMaximize $isFullyMaximize")
                                }
                        }

                        LaunchedEffect(Unit) {
                            LogixLogger.d("LogixLog","minimizeLayoutState Hide")
                            minimizeLayoutState.hide()
                        }

                        LaunchedEffect(playerState.value) {
                            when (playerState.value) {
                                is HomeScreenMVI.PlayerState.NoAsset -> {
                                    playerDetailsViewModel.setHomeToolBarVisibility(true)
                                    LogixLogger.d("LogixLog","minimizeLayoutState NoAsset")
                                    minimizeLayoutState.hide()
                                    contentId = ""
                                    playerDetailsViewModel.resetPlayerDetailsData()
                                    playerDetailsViewModel.setMultiCamSelectId("")
                                }

                                is HomeScreenMVI.PlayerState.PlayAsset -> {
                                    playerDetailsViewModel.setHomeToolBarVisibility(false)
                                    val contentID =
                                        (playerState.value as HomeScreenMVI.PlayerState.PlayAsset).contentId
                                    LogixLogger.d("LogixLog","minimizeLayoutState PlayAsset $contentID")
                                    contentId = contentID
                                    if (orientation == Orientation.PORTRAIT)
                                        minimizeLayoutState.expand()

                                    playerDetailsViewModel.setMultiCamSelectId(contentId)
                                }
                            }
                        }
                    } else {
                        val topBarHeight = 48.dp
                        val dynamicTopPadding = when {
                            isSettingScreen -> {
                                WindowInsets.statusBars.asPaddingValues()
                                    .calculateTopPadding() + topBarHeight
                            }

                            topBarVisible.value && currentScreenRoute in dynamicScreenRoutes -> {
                                with(LocalDensity.current) {
                                    val statusBarPadding =
                                        WindowInsets.statusBars.asPaddingValues()
                                            .calculateTopPadding()
                                    val totalPaddingPx =
                                        (statusBarPadding + topBarHeight).toPx()
                                    ((1f - scrollBehavior.state.collapsedFraction) * totalPaddingPx).toDp()
                                }
                            }

                            else -> {
                                WindowInsets.statusBars.asPaddingValues()
                                    .calculateTopPadding()
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = dynamicTopPadding,
                                    bottom = innerPadding.calculateBottomPadding()
                                )
                        ) {
                            AppNavigationGraph(
                                startDestination = defaultMenuTab.name,
                                screenList = dynamicMenuScreensList
                            )
                        }
                    }
                }
            )
        }
    }
}


@Composable
fun ErrorScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(BlueBlack), contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = Color.White)
    }
}
