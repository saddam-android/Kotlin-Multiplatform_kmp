package com.logituit.logix.playerkmp.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells.Fixed
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import coil3.compose.AsyncImage
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.PlatformUtils
import com.logituit.logix.playerkmp.data.model.ContentItem
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigation.BackHandler
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.USER_LOGIN
import com.logituit.logix.playerkmp.ui.screens.observeAsState
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.SectionContentUiState
import com.logituit.logix.playerkmp.ui.viewmodel.SectionViewModel
import com.logituit.logix.playerkmp.urlDecoder
import com.logituit.logix.playerkmp.util.AppUtils
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.Api.PORTRAIT_IMAGE_TYPE
import com.logituit.logix.playerkmp.util.Constants.SharePerformance.LOGIN_STATUS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CARD_IMAGE_URL
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CONTENT_ID
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TRAY_NAME
import com.logituit.logix.playerkmp.util.getCardSizeByAspectRatio
import com.logituit.logix.playerkmp.util.toAspectRatio
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.gradient
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@Composable
fun ViewMoreScreen(
    trayType: String, trayName: String, apiPath: String
) {
    val viewModel = koinInject<SectionViewModel>()
    val playerDetailsViewModel: PlayerDetailsViewModel = koinInject()
    val mobileHomeViewModel: MobileHomeViewModel = koinInject()
    val navigationManager = koinInject<NavigationManager>()

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (apiPath.isBlank()) {
            viewModel.loadSectionContent(
                sectionName = trayName, railModel = null, isFromHomePage = false
            )
        } else {
            viewModel.fetchContentByCategory(
                apiPath = urlDecoder(apiPath),
                railModel = null
            )
        }
    }

    DisposableEffect(true) {
        onDispose {
            playerDetailsViewModel.setViewMoreTitle("")
        }
    }

    val lifecycleState = LocalLifecycleOwner.current.lifecycle.observeAsState()
    when (val event = lifecycleState.value) {
        Lifecycle.Event.ON_RESUME -> {
            mobileHomeViewModel.bottomMenuVisible.value = false
            LogixLogger.d("LogixLog","ViewMoreScreen :event onResume = $event")
        }

        Lifecycle.Event.ON_STOP -> {
            mobileHomeViewModel.bottomMenuVisible.value = true
            LogixLogger.d("LogixLog","ViewMoreScreen :event onPause = $event")
        }

        else -> {
            LogixLogger.d("LogixLog","ViewMoreScreen : event=$event")
        }
    }

    val isAndroid = getPlatform().name == PlatformUtils.ANDROID
    if (isAndroid) {
        navigationManager.navHostController?.let {
            BackHandler(navController = it) {
                if (Constants.IS_MINI_PLAYER_ENABLED.not()) {
                    playerDetailsViewModel.resetPlayerDetailsData()
                } else if (playerDetailsViewModel.isPlayerMinimize.value.not()) {
                    playerDetailsViewModel.isPlayerMinimize.value = true
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(top = 55.dp,bottom = 20.dp)) {
        when (val state = uiState) {
            is SectionContentUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is SectionContentUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    ErrorMessage(message = state.message)
                }
            }

            is SectionContentUiState.Success -> {
                playerDetailsViewModel.setViewMoreTitle(state.title.toString())
                LazyVerticalGrid(
                    columns = Fixed(AppUtils.getColumnCount(trayType)),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)

                ) {
                    items(state.items.size) { index ->
                        val data = state.items[index]
                        ViewMoreCard(
                            card = data, modifier = Modifier, onCardClick = {
                                navigationManager.navHostController?.currentBackStackEntry?.savedStateHandle?.apply {
                                    set(CARD_IMAGE_URL, data.images.firstOrNull()?.imageLink)
                                    set(CONTENT_ID, data.contentId)
                                    set(TRAY_NAME, trayName)
                                    set(TITLE, data.title)
                                }
                                if (!mobileHomeViewModel.isLoggedIn(LOGIN_STATUS)) {
                                    navigationManager.navigate(route = USER_LOGIN)
                                } else if (Constants.IS_MINI_PLAYER_ENABLED) {
                                    data.contentId.let { mobileHomeViewModel.playVideo(it) }
                                } else {
                                    playerDetailsViewModel.resetPlayerDetailsData()
                                    navigationManager.navigate(
                                        route = "playerDetails/${data.contentId}/${trayName}/${trayName}"
                                    )
                                }


                            }, trayType = trayType
                        )
                    }
                }
            }
        }

    }

}

@Composable
fun ViewMoreCard(
    card: ContentItem,
    modifier: Modifier = Modifier,
    onCardClick: (() -> Unit)? = null,
    trayType: String
) {
    Box(
        modifier = modifier.fillMaxSize()
            .getCardSizeByAspectRatio(
                aspectRatio = AppUtils.getCardAspectRatio(trayType).toAspectRatio(),
                noOfCards = AppUtils.getColumnCount(trayType).toFloat(),
                itemSpacing = 8,
                sideMargin = 8
            )
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                onCardClick?.invoke()
            }
    ) {
        val portraitImage = card.images.firstOrNull { it.type == PORTRAIT_IMAGE_TYPE }?.imageLink
            ?: card.images.firstOrNull()?.imageLink
        AsyncImage(
            model = portraitImage,
            contentDescription = card.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            placeholder = painterResource(Res.drawable.gradient)
        )
    }
}


@Composable
private fun ErrorMessage(
    message: String, modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(), backgroundColor = MaterialTheme.colorScheme.primary
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(16.dp),
            maxLines = 1,
        )
    }
}