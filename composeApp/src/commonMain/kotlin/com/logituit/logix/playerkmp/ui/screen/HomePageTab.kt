
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.NonPagingListState
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.RailCardResponse
import com.logituit.logix.playerkmp.data.model.RailModel
import com.logituit.logix.playerkmp.data.model.RailType
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.screen.HomeScreenMVI.HomeEffect.CarouselClicked
import com.logituit.logix.playerkmp.ui.shimmerConfig.CarouselShimmer
import com.logituit.logix.playerkmp.ui.shimmerConfig.ShimmerContentScreen
import com.logituit.logix.playerkmp.ui.theme.Black80Opacity
import com.logituit.logix.playerkmp.ui.theme.BlueBlack
import com.logituit.logix.playerkmp.ui.theme.CarousalCardCornerRadius
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayCardBottomPadding
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayCardEndPadding
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayCardStartPadding
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayCardTopPadding
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayTitleEndPadding
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayTitleStartPadding
import com.logituit.logix.playerkmp.ui.theme.LogituitWhite
import com.logituit.logix.playerkmp.ui.theme.RobotoFontFamily
import com.logituit.logix.playerkmp.ui.theme.Subtitle70Opacity
import com.logituit.logix.playerkmp.ui.theme.TransparentBlack
import com.logituit.logix.playerkmp.ui.theme.itemSpacing
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.urlEncoder
import com.logituit.logix.playerkmp.util.AppUtils.getAspectRatioForLayout
import com.logituit.logix.playerkmp.util.AppUtils.getCardCountForLayout
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.Api.DEFAULT_OFFSET
import com.logituit.logix.playerkmp.util.Constants.Api.PORTRAIT_IMAGE_TYPE
import com.logituit.logix.playerkmp.util.Constants.Api.SQUARE_IMAGE_TYPE
import com.logituit.logix.playerkmp.util.getBigCardSizeByAspectRatio
import com.logituit.logix.playerkmp.util.getCardSizeByAspectRatio
import com.logituit.logix.playerkmp.util.rememberDeviceType
import kotlinx.coroutines.flow.distinctUntilChanged
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.gradient
import logixplayerkmp.composeapp.generated.resources.live_icons
import logixplayerkmp.composeapp.generated.resources.more_icon_svg
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@Composable
fun RenderHomePageRailsByLayoutType(
    railModel: RailModel,
) {
    val assetState by railModel.railListAssetFlow.collectAsStateWithLifecycle()
    val isLoading = remember { mutableStateOf(true) }
    val viewModel = koinInject<MobileHomeViewModel>()
    val playerDetailsViewModel = koinInject<PlayerDetailsViewModel>()
    val navigationManager = koinInject<NavigationManager>()
        when (assetState) {
            is NonPagingListState.Loading -> {
                // Show shimmer loading when data is loading
                isLoading.value = true
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    when (railModel.railLayout) {
                        RailType.MAST_HEAD -> {
                            CarouselShimmer(isLoading)
                        }

                        else -> {
                            ShimmerContentScreen(isLoading)
                        }
                    }

                }
            }

            is NonPagingListState.Success -> {
                isLoading.value = false
                val isTrayVisible = remember { mutableStateOf(true) }
                val railCardData = (assetState as NonPagingListState.Success).response
                isTrayVisible.value = railCardData.data.isNotEmpty() == true
                AnimatedVisibility(
                    visible = isTrayVisible.value
                ) {
                    when (railModel.railLayout) {
                        RailType.MAST_HEAD -> {
                            if (railCardData.data.isNotEmpty()) {
                                MastheadHorizontalPager(
                                    items = railCardData.data,
                                    onItemClick = { cardData ->
                                        viewModel.setEffect {
                                            CarouselClicked(
                                                trayType = railModel.railLayout,
                                                contentID = cardData.contentId,
                                                cardData = cardData,
                                                trayName = railModel.railTitle
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        RailType.BRANDED_16_9 -> {
                            BrandedTray(
                                railModel,
                                railCardData,
                                viewModel,
                                navigationManager,
                                playerDetailsViewModel
                            )
                        }

                        RailType.HIGHLIGHT_TRAY_1X2, RailType.HIGHLIGHT_TRAY_2X1, RailType.GRID_2X2_1X1 -> {
                            HighlightTray(
                                railCardData,
                                railModel,
                                viewModel,
                                navigationManager,
                                playerDetailsViewModel
                            )
                        }

                        else -> {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(
                                    top = CarousalTrayCardTopPadding,
                                    bottom = CarousalTrayCardBottomPadding
                                ),
                            ) {
                                TrayTitleMoreComposable(
                                    railModel, navigationManager, playerDetailsViewModel
                                )
                                val listState = rememberLazyListState()
                                LaunchedEffect(listState) {
                                    snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }.distinctUntilChanged()
                                        .collect { lastVisibleIndex ->
                                            val totalItems = listState.layoutInfo.totalItemsCount
                                            val shouldPaginate =
                                                lastVisibleIndex != null && lastVisibleIndex >= totalItems - DEFAULT_OFFSET
                                            if (shouldPaginate) {
                                                val pageToFetch = railModel.currentPage
                                                viewModel.loadSectionContent(
                                                    sectionName = railModel.railTitle,
                                                    railModel = railModel,
                                                    append = true,
                                                    limit = Constants.Api.DEFAULT_LIMIT,
                                                    page = pageToFetch
                                                )
                                            }
                                        }
                                }

                                LazyRow(
                                    state = listState,
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(
                                        start = CarousalTrayCardStartPadding,
                                        end = CarousalTrayCardEndPadding
                                    ),
                                    horizontalArrangement = Arrangement.spacedBy(itemSpacing.dp)
                                ) {
                                    items(
                                        railCardData.data.count(),
                                        key = { index -> railCardData.data[index].id }) { index ->
                                        RailCards(
                                            item = railCardData.data[index],
                                            railModel = railModel,
                                            modifier = Modifier,
                                            index = index,
                                            onCardClick = { cardData ->
                                                cardClickListener(
                                                    cardData,
                                                    viewModel,
                                                    railModel,
                                                    navigationManager,
                                                    playerDetailsViewModel,
                                                    railCardData.actionPath
                                                )
                                            })

                                    }
                                }
                            }
                        }
                    }
                }
            }

            is NonPagingListState.Error -> {
                isLoading.value = false

                // Handle error state
                val errorMessage = (assetState as NonPagingListState.Error).errorMessage
                ErrorScreen(
                    message = errorMessage,
                    modifier = Modifier.fillMaxWidth(),
                    onRetry = { viewModel.retryRailContent(railModel) })
            }
        }
}

@Composable
private fun TrayTitleMoreComposable(
    railModel: RailModel,
    navigationManager: NavigationManager,
    playerDetailsViewModel: PlayerDetailsViewModel
) {
    val hasContent = railModel.showTrayTitle || railModel.showMore
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = CarousalTrayTitleStartPadding, end = CarousalTrayTitleEndPadding)
            .then(
                if (hasContent) Modifier.heightIn(min = 48.dp) else Modifier.padding(
                    top = CarousalTrayCardTopPadding,
                    bottom = CarousalTrayCardBottomPadding
                )
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(0.8f), contentAlignment = Alignment.CenterStart
        ) {
            if (railModel.showTrayTitle) {
                Text(
                    text = railModel.railDisplayTitle,
                    maxLines = 1,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.15.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontFamily = RobotoFontFamily,
                    fontWeight = FontWeight(700),
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier.weight(0.2f), contentAlignment = Alignment.CenterEnd
        ) {
            if (railModel.showMore) {
                TextButton(
                    onClick = {
                        if (railModel.railLayout.isNotEmpty() || railModel.railTitle.isNotEmpty()) {
                            navigationManager.navigate("details/${railModel.railLayout}/${railModel.railTitle}/")
                            if (Constants.IS_MINI_PLAYER_ENABLED && playerDetailsViewModel.homeToolBarVisibility.value.not()) {
                                playerDetailsViewModel.isPlayerMinimize.value = true
                            }
                        }
                    },
                    modifier = Modifier.wrapContentSize(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "More",
                            maxLines = 1,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            letterSpacing = 0.15.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontFamily = RobotoFontFamily,
                            fontWeight = FontWeight(400),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            painter = painterResource(Res.drawable.more_icon_svg),
                            contentDescription = "More",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(
                                height = 12.dp, width = 8.dp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightTray(
    railCardData: RailCardResponse,
    railModel: RailModel,
    viewModel: MobileHomeViewModel,
    navigationManager: NavigationManager,
    playerDetailsViewModel: PlayerDetailsViewModel
) {

    Column(
        modifier = Modifier.padding(
            top = CarousalTrayCardTopPadding, bottom = CarousalTrayCardBottomPadding
        ).fillMaxSize(),
    ) {

        TrayTitleMoreComposable(
            railModel, navigationManager, playerDetailsViewModel
        )

        val groupedItems = remember(railCardData.data, railModel.railLayout) {
            highlightItems(railCardData.data, railModel)
        }

        val layout = railModel.railLayout
        val deviceType = rememberDeviceType()

        val aspectRatio = remember(layout) { getAspectRatioForLayout(layout) }
        val numberOfCards = remember(layout, deviceType) {
            mutableStateOf(getCardCountForLayout(layout, deviceType))
        }
        val itemSpacing = itemSpacing
        val sideMargin = itemSpacing

        LazyRow(
            contentPadding = PaddingValues(
                start = CarousalTrayCardStartPadding, end = CarousalTrayCardEndPadding
            ), horizontalArrangement = Arrangement.spacedBy(itemSpacing.dp)
        ) {
            items(groupedItems.size) { index ->
                when (val item = groupedItems[index]) {
                    is RailCardData -> {
                        if (railModel.railLayout in listOf(
                                RailType.HIGHLIGHT_TRAY_1X2,
                                RailType.HIGHLIGHT_TRAY_2X1
                            )
                        ) {
                            RailCard(
                                modifier = Modifier.getBigCardSizeByAspectRatio(
                                    aspectRatio,
                                    numberOfCards.value,
                                    itemSpacing,
                                    sideMargin,
                                    true,
                                    railModel.railLayout
                                ).clip(RoundedCornerShape(CarousalCardCornerRadius)),
                                item = item,
                                onClick = { clickedItem ->
                                    cardClickListener(
                                        clickedItem,
                                        viewModel,
                                        railModel,
                                        navigationManager,
                                        playerDetailsViewModel,
                                        railCardData.actionPath
                                    )
                                },
                                imageType = PORTRAIT_IMAGE_TYPE
                            )
                        }
                    }

                    is Pair<*, *> -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(itemSpacing.dp)
                        ) {
                            (item.first as? RailCardData)?.let { firstItem ->
                                RailCard(
                                    firstItem,
                                    onClick = {
                                        cardClickListener(
                                            it,
                                            viewModel,
                                            railModel,
                                            navigationManager,
                                            playerDetailsViewModel,
                                            railCardData.actionPath,
                                        )
                                    },
                                    SQUARE_IMAGE_TYPE,
                                    modifier = Modifier.getCardSizeByAspectRatio(
                                        aspectRatio, numberOfCards.value, itemSpacing, sideMargin
                                    ).clip(RoundedCornerShape(CarousalCardCornerRadius)),
                                )
                            } ?: Spacer(
                                modifier = Modifier.width(186.dp).height(186.dp)
                            )

                            (item.second as? RailCardData)?.let { secondItem ->
                                RailCard(
                                    secondItem,
                                    onClick = {
                                        cardClickListener(
                                            it,
                                            viewModel,
                                            railModel,
                                            navigationManager,
                                            playerDetailsViewModel,
                                            railCardData.actionPath
                                        )
                                    },
                                    SQUARE_IMAGE_TYPE,
                                    modifier = Modifier.getCardSizeByAspectRatio(
                                        aspectRatio, numberOfCards.value, itemSpacing, sideMargin
                                    ).clip(RoundedCornerShape(CarousalCardCornerRadius)),
                                )
                            } ?: Spacer(
                                modifier = Modifier.width(186.dp).height(186.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun highlightItems(
    items: List<RailCardData>,
    layout: RailModel
): List<Any> {
    val grouped = mutableListOf<Any>()
    var i = 0
    while (i < items.size) {
        when (layout.railLayout) {
            RailType.GRID_2X2_1X1 -> {
                grouped.add(Pair(items[i], items.getOrNull(i + 1)))
                i += 2
            }

            RailType.HIGHLIGHT_TRAY_1X2 -> {
                if (i % 3 == 0) {
                    grouped.add(items[i])
                    i++
                } else {
                    grouped.add(Pair(items[i], items.getOrNull(i + 1)))
                    i += 2
                }
            }

            else -> {
                if (i % 3 == 0) {
                    grouped.add(Pair(items[i], items.getOrNull(i + 1)))
                    i += 2
                } else {
                    grouped.add(items[i])
                    i++
                }
            }
        }
    }
    return grouped
}

@Composable
fun RailCard(
    item: RailCardData,
    onClick: (RailCardData) -> Unit,
    imageType: String,
    modifier: Modifier
) {
    AsyncImage(
        model = if (imageType == SQUARE_IMAGE_TYPE) item.squareImage else item.portraitImage,
        contentDescription = "",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clickable { onClick(item) }
    )
}

@Composable
private fun BrandedTray(
    railModel: RailModel,
    railCardData: RailCardResponse,
    viewModel: MobileHomeViewModel,
    navigationManager: NavigationManager,
    playerDetailsViewModel: PlayerDetailsViewModel
) {
    Box(
        modifier = Modifier.padding(
            top = CarousalTrayCardTopPadding, bottom = CarousalTrayCardBottomPadding
        ).fillMaxSize()
    ) {
        AsyncImage(
            model = railModel.bgImageId?.firstOrNull()?.imageLink,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart)
                .padding(bottom = CarousalTrayCardBottomPadding),
        ) {
            if (railModel.showTrayTitle) {
                Text(
                    modifier = Modifier.padding(start = CarousalTrayTitleStartPadding),
                    text = railModel.railDisplayTitle,
                    maxLines = 1,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.15.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontFamily = RobotoFontFamily,
                    fontWeight = FontWeight(700),
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            val layout = railModel.railLayout
            val aspectRatio =
                remember(layout) { getAspectRatioForLayout(layout) }
            val numberOfCards =
                remember(layout) { getCardCountForLayout(layout) }
            val itemSpacing = itemSpacing
            val sideMargin = itemSpacing

            LazyRow(
                modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(
                    start = CarousalTrayTitleStartPadding, end = CarousalTrayTitleEndPadding
                ), horizontalArrangement = Arrangement.spacedBy(itemSpacing.dp)
            ) {
                railCardData.data.forEach { cardData ->
                    item {
                        Box(
                            modifier = Modifier.fillMaxSize().getCardSizeByAspectRatio(
                                aspectRatio, numberOfCards, itemSpacing, sideMargin
                            ).clip(RoundedCornerShape(CarousalCardCornerRadius)).clickable {
                                cardClickListener(
                                    cardData,
                                    viewModel,
                                    railModel,
                                    navigationManager,
                                    playerDetailsViewModel,
                                    railCardData.actionPath
                                )
                            },
                        ) {
                            AsyncImage(
                                model = cardData.landscapeImage,
                                contentDescription = cardData.cardTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                placeholder = painterResource(Res.drawable.gradient)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun cardClickListener(
    cardData: RailCardData,
    viewModel: MobileHomeViewModel,
    railModel: RailModel,
    navigationManager: NavigationManager,
    playerDetailsViewModel: PlayerDetailsViewModel,
    actionPath: String?
) {
    val contentType = cardData.contentType.name.orEmpty()
    val hasDetailsData = railModel.railLayout.isNotEmpty() || railModel.railTitle.isNotEmpty()
    val posterType = contentType.equals(Constants.Api.COLLECTION, true)

    if (posterType && hasDetailsData) {
        val subContentType = cardData.subContentType.name.orEmpty()
        val filterType = cardData.filterContentByType.firstOrNull {
            it.filterType.equals(subContentType, true)
        }?.name

        val updatedUrl = actionPath?.replace("{${subContentType}}".trim(), filterType.orEmpty())
        val encodedUrl = urlEncoder(updatedUrl.toString())

        navigationManager.navigate("details/${railModel.railLayout}/${railModel.railTitle}/${encodedUrl}")
        if (Constants.IS_MINI_PLAYER_ENABLED && playerDetailsViewModel.homeToolBarVisibility.value.not()) {
            playerDetailsViewModel.isPlayerMinimize.value = true
        }
    } else {
        viewModel.setEffect {
            CarouselClicked(
                trayType = railModel.railLayout,
                contentID = cardData.contentId,
                cardData = cardData,
                trayName = railModel.railTitle
            )
        }
    }
}

@Composable
private fun MastheadHorizontalPager(
    items: List<RailCardData>,
    onItemClick: (RailCardData) -> Unit,
    itemSpacing: Dp = 8.dp,
    peekSpacing: Dp = 0.dp,
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { items.size })

    HorizontalPager(
        state = pagerState,
        userScrollEnabled = true,
        pageSpacing = itemSpacing,
        contentPadding = PaddingValues(start = peekSpacing, end = peekSpacing),
        modifier = Modifier.padding(top = 8.dp)
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
    ) { page ->
        val card = items[page]
        CarouselCard(
            card = card,
            modifier = Modifier
                .fillMaxSize().aspectRatio(16f / 9f),
            onCardClick = {
                onItemClick.invoke(card)
            }
        )
    }
}

@Composable
fun CarouselCard(
    card: RailCardData,
    modifier: Modifier,
    onCardClick: () -> Unit
) {
    val layout = RailType.CAROUSEL_16_9
    val aspectRatio = remember(layout) { getAspectRatioForLayout(layout) }
    val numberOfCards = remember(layout) { getCardCountForLayout(layout) }
    val itemSpacing = itemSpacing
    val sideMargin = itemSpacing
    Box(
        modifier = modifier.fillMaxSize().getCardSizeByAspectRatio(
            aspectRatio,
            numberOfCards,
            itemSpacing,
            sideMargin,
        ).clip(RoundedCornerShape(0.dp))
            .clickable {
                onCardClick.invoke()
            },
        contentAlignment = Alignment.TopEnd
    ) {
        AsyncImage(
            model = card.cardImageUrl,
            contentDescription = card.cardTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            placeholder = painterResource(Res.drawable.gradient)
        )
        cardDisplayTag(
            displayTag = card.displayTagText,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 4.dp, top = 4.dp)
                .wrapContentWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFBA00DA),
                            Color(0xFFFD4A4A)
                        )
                    ),
                    shape = RoundedCornerShape(5.dp)
                )
                .padding(horizontal = 5.dp, vertical = 3.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TransparentBlack, Black80Opacity)
                    )
                )
                .align(Alignment.BottomStart)
        ) {
            Column (
                modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp,
                    bottom = 8.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ){
                Text(
                    text = card.cardTitle,
                    color = LogituitWhite,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.5.sp,
                    fontFamily = RobotoFontFamily,
                    fontWeight = FontWeight(400),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically

                ) {
                    if (card.contentType.name.equals(Constants.Api.LIVE, ignoreCase = true)) {
                        Image(
                            painter = painterResource(Res.drawable.live_icons),
                            contentDescription = "Live Icon",
                            modifier = Modifier
                                .size(height = 13.dp, width = 29.dp),
                            alignment = Alignment.Center,
                            contentScale = ContentScale.FillBounds
                        )
                    }
                    Text(
                        text = card.cardDescription,
                        color = Subtitle70Opacity,
                        modifier = Modifier
                            .padding(
                                start = if (card.contentType.name.equals(
                                        Constants.Api.LIVE,
                                        ignoreCase = true
                                    )
                                ) 8.dp else 0.dp
                            ),
                        maxLines = 1,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 0.5.sp,
                        fontFamily = RobotoFontFamily,
                        fontWeight = FontWeight(400),
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

        }
    }

}


@Composable
fun RailCards(
    item: RailCardData,
    railModel: RailModel,
    modifier: Modifier = Modifier,
    onCardClick: (RailCardData) -> Unit = {},
    index: Int,
) {
    val layout = railModel.railLayout

    val aspectRatio = remember(layout) { getAspectRatioForLayout(layout) }
    val numberOfCards = remember(layout) { getCardCountForLayout(layout) }
    val itemSpacing = itemSpacing
    val sideMargin = itemSpacing

    val imageUrl = item.cardImageUrl

    when (railModel.railLayout) {
        RailType.PORTRAIT_NUMBERED_3_4 -> {
            NumberedTray(
                aspectRatio,
                numberOfCards,
                itemSpacing,
                sideMargin,
                onCardClick,
                item,
                index
            )
        }

        RailType.ROUNDED_1_1 -> {
            RoundedTrayType(
                aspectRatio,
                numberOfCards,
                itemSpacing,
                sideMargin,
                onCardClick,
                item,
            )
        }

        else -> {
            Box(
                modifier = modifier.fillMaxSize().getCardSizeByAspectRatio(
                    aspectRatio, numberOfCards, itemSpacing, sideMargin
                ).clip(RoundedCornerShape(CarousalCardCornerRadius))
                    .clickable { onCardClick(item) },
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = item.cardTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    placeholder = painterResource(Res.drawable.gradient),
                    error = painterResource(Res.drawable.gradient),
                    fallback = painterResource(Res.drawable.gradient),
                    onError = {
                        LogixLogger.e("Async Image Error", it.result.throwable.message.toString())
                    }
                )
                if (item.contentType.name.equals(Constants.Api.LIVE, ignoreCase = true)) {
                    cardDisplayTag(
                        displayTag = item.contentType.displayName ?: Constants.Api.LIVE,
                        modifier = Modifier.align(Alignment.BottomStart)
                            .padding(start = 4.dp, bottom = 4.dp).wrapContentWidth().background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFE8202F), Color(0xFFE8202F)
                                    )
                                ), shape = RoundedCornerShape(2.dp)
                            ).padding(horizontal = 5.dp, vertical = 3.dp)
                    )
                }
                cardDisplayTag(
                    displayTag = item.displayTagText,
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp, top = 4.dp)
                        .wrapContentWidth().background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFBA00DA), Color(0xFFFD4A4A)
                                )
                            ), shape = RoundedCornerShape(5.dp)
                        ).padding(horizontal = 5.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun RoundedTrayType(
    aspectRatio: Float,
    numberOfCards: Float,
    itemSpacing: Int,
    sideMargin: Int,
    onCardClick: (RailCardData) -> Unit,
    item: RailCardData,
) {
    Box(
        modifier = Modifier.fillMaxSize().getCardSizeByAspectRatio(
            aspectRatio, numberOfCards, itemSpacing, sideMargin
        ).border(
            width = 1.dp, color = Color.White, shape = CircleShape
        ).clip(CircleShape).clickable { onCardClick(item) }
    ) {
        AsyncImage(
            model = item.squareImage,
            contentDescription = item.cardDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun NumberedTray(
    aspectRatio: Float,
    numberOfCards: Float,
    itemSpacing: Int,
    sideMargin: Int,
    onCardClick: (RailCardData) -> Unit,
    item: RailCardData,
    index: Int
) {
    var boxHeight by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier.fillMaxSize().getCardSizeByAspectRatio(
            aspectRatio, numberOfCards, itemSpacing, sideMargin
        ).clip(RoundedCornerShape(CarousalCardCornerRadius)).clickable { onCardClick(item) }
            .onGloballyPositioned { coordinates ->
                boxHeight = coordinates.size.height
            },
    ) {
        AsyncImage(
            model = item.portraitImage,
            contentDescription = item.cardTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            placeholder = painterResource(Res.drawable.gradient)
        )
        if (boxHeight > 0) {
            val density = LocalDensity.current
            val fontSizeSp = with(density) { (boxHeight / 2f).toSp() }
            Text(
                text = "${index + 1}", fontSize = fontSizeSp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}

@Composable
fun cardDisplayTag(displayTag: String, modifier: Modifier = Modifier) {
    if(displayTag.isNotEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayTag,
                color = LogituitWhite,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = RobotoFontFamily,
                lineHeight = 10.sp,
                letterSpacing = 0.15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.wrapContentSize()
            )
        }
    }
}

@Composable
fun ErrorScreen(message: String, modifier: Modifier, onRetry: Any) {
    Box(
        modifier = modifier.background(BlueBlack).clickable {
            onRetry
        }, contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Text(text = message, color = Color.White)
    }
}