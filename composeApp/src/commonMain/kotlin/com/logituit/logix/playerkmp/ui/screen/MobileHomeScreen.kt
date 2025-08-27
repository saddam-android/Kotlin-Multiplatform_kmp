package com.logituit.logix.playerkmp.ui.screen

import RenderHomePageRailsByLayoutType
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import app.cash.paging.LoadStateError
import app.cash.paging.compose.LazyPagingItems
import app.cash.paging.compose.collectAsLazyPagingItems
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.PlatformUtils
import com.logituit.logix.playerkmp.ads.AdState
import com.logituit.logix.playerkmp.data.model.AdConfigContainer
import com.logituit.logix.playerkmp.data.model.Carousel
import com.logituit.logix.playerkmp.data.model.MenuItemDetails
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.compose.AdMobBanner
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.USER_LOGIN
import com.logituit.logix.playerkmp.ui.viewmodel.ConfigurationViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.ThemeViewModel
import com.logituit.logix.playerkmp.util.AdConfigHelper
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.SharePerformance.LOGIN_STATUS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CARD_IMAGE_URL
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CONTENT_ID
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TRAY_NAME
import org.koin.compose.koinInject


/**
 * Screen for displaying mobile home data with infinite scroll pagination using Paging 3.
 * Automatically loads more data as the user scrolls.
 */
@Composable
fun MobileHomeScreen(
    menuItemDetails: MenuItemDetails,
) {
    val mobileHomeViewModel = koinInject<MobileHomeViewModel>()
    val configViewModel = koinInject<ConfigurationViewModel>()
    val route = remember { menuItemDetails.name }
    val navigationManager = koinInject<NavigationManager>()
    // Collect the paging data as LazyPagingItems
    val carouselPagingItems = remember(route) {
        mobileHomeViewModel.getCarouselFlow(
            route,
            menuItemDetails.primaryParameter?:""
        )
    }.collectAsLazyPagingItems()

    val effect by mobileHomeViewModel.effect.collectAsState(initial = null)

    val lazyListState = rememberLazyListState()

    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.firstVisibleItemIndex to lazyListState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                mobileHomeViewModel.saveScrollPosition(route, index, offset)
            }
    }

    val (savedIndex, savedOffset) = mobileHomeViewModel.getScrollPosition(route)
    LaunchedEffect(route) {
        lazyListState.scrollToItem(savedIndex, savedOffset)
    }

    val adConfig = configViewModel.adConfigContainer.collectAsState().value
    val remoteTheme = configViewModel.remoteTheme.collectAsStateWithLifecycle().value
    val themeViewModel = koinInject<ThemeViewModel>()
    LaunchedEffect(Unit) {
        remoteTheme?.let {
            themeViewModel.updateTheme(it)
        }
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CarouselList(
            carouselPagingItems = carouselPagingItems,
            modifier = Modifier.fillMaxWidth().weight(1f),
            viewModel = mobileHomeViewModel,
            lazyListState = lazyListState,
            adConfig = adConfig,
        )
    }

    LaunchedEffect(effect) {
        when (effect) {
            is HomeScreenMVI.HomeEffect.CarouselClicked -> {
                val assetClicked = effect as HomeScreenMVI.HomeEffect.CarouselClicked
                LogixLogger.d("LogixLog","Tray Type: ${assetClicked.trayType}, Content ID: ${assetClicked.contentID} :trayName ${assetClicked.trayName}")

                navigationManager.navHostController?.currentBackStackEntry?.savedStateHandle?.apply {
                    set(CARD_IMAGE_URL, assetClicked.cardData.cardImageUrl)
                    set(CONTENT_ID, assetClicked.contentID)
                    set(TRAY_NAME, assetClicked.trayName)
                    set(TITLE, assetClicked.cardData.cardTitle)
                }

                if (!mobileHomeViewModel.isLoggedIn(LOGIN_STATUS)) {
                    navigationManager.navigate( route = USER_LOGIN)
                } else if (Constants.IS_MINI_PLAYER_ENABLED) {
                    assetClicked.contentID?.let { mobileHomeViewModel.playVideo(it) }
                } else {
                    navigationManager.navigate(route = "playerDetails/${assetClicked.contentID}/${assetClicked.trayName}/${assetClicked.cardData.cardTitle}")
                }
            }

            is HomeScreenMVI.HomeEffect.ViewMoreClicked -> {
                val viewMoreClicked = effect as HomeScreenMVI.HomeEffect.ViewMoreClicked
                LogixLogger.d("LogixLog","View More Clicked: ${viewMoreClicked.trayTitle}")
            }

            else -> Unit
        }
    }
}

/**
 * Composable for displaying the list of carousels with Paging 3 support.
 */
@Composable
private fun CarouselList(
    carouselPagingItems: LazyPagingItems<Carousel>,
    modifier: Modifier = Modifier,
    viewModel: MobileHomeViewModel,
    lazyListState: LazyListState,
    adConfig: AdConfigContainer? = null
) {
        when (carouselPagingItems.loadState.refresh) {
            is LoadState.Loading -> {
                // Show loading spinner when initially loading
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is LoadState.Error -> {
                val error = (carouselPagingItems.loadState.refresh as LoadStateError).error
                ErrorItem(
                    message = error.message ?: "Unknown error occurred",
                    onRetry = { carouselPagingItems.retry() }
                )
            }

            else -> {
                LazyColumn(
                    state = lazyListState,
                    modifier = modifier,
                ) {
                    items(
                        count = carouselPagingItems.itemCount,
                        key = { index -> carouselPagingItems[index]?.id ?: index }
                    ) { index ->
                        val carousel = carouselPagingItems[index]
                        if (carousel != null) {
                            val railModel = remember(carousel.id) {
                                viewModel.getRailModel(carousel)
                            }

                            // Disabling the ads for iOS
                            if(carousel.carouselType.name.lowercase() == "ads" && getPlatform().name == PlatformUtils.ANDROID) {
                                var adState by remember(carousel.id) {
                                    mutableStateOf(AdState.Loaded)
                                }

                                if (adState == AdState.Loaded) {
                                    key(carousel.id) {
                                        val adUnitId = remember(carousel.id, adConfig) {
                                            AdConfigHelper.getAdUnitId(carousel, adConfig)
                                        }
                                        val (width, height) = remember(carousel.id, adConfig) {
                                            AdConfigHelper.getAdDimensions(carousel, adConfig)
                                        }
                                        val adSizeType = remember(carousel.id) {
                                            AdConfigHelper.getAdSizeTypeForCarousel(carousel)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(height.dp)
                                        ) {
                                            AdMobBanner(
                                                trayId = carousel.id.toString(),
                                                adUnitId = adUnitId,
                                                adSizeType = adSizeType,
                                                modifier = Modifier.fillMaxWidth()
                                            ) { state ->
                                                adState = state
                                            }
                                        }
                                    }
                                }
                            } else {
                                /**
                                 * Composable for displaying a single carousel item with a horizontal section content list.
                                 */
                                if (carousel.carouselType.name.lowercase() != "ads") {
                                    RenderHomePageRailsByLayoutType(
                                        railModel = railModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

}

/**
 * Composable for displaying an error with a retry button.
 */
@Composable
private fun ErrorItem(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        backgroundColor = MaterialTheme.colors.error.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = message,
                color = MaterialTheme.colors.error
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primary)
            ) {
                Text("Retry")
            }
        }
    }
}
