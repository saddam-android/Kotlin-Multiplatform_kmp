
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import coil3.compose.AsyncImage
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.NonPagingListState
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.RailModel
import com.logituit.logix.playerkmp.data.model.RailType
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigation.BackHandler
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.USER_LOGIN
import com.logituit.logix.playerkmp.ui.screens.observeAsState
import com.logituit.logix.playerkmp.ui.search.SearchViewModel
import com.logituit.logix.playerkmp.ui.theme.LogituitWhite70
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.SharePerformance.LOGIN_STATUS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CARD_IMAGE_URL
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CONTENT_ID
import com.logituit.logix.playerkmp.util.Constants.UIConstants.RESULT_SHOWS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.RESULT_VIDEOS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TRAY_NAME
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TREADING_SHOWS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TREADING_VIDEOS
import com.logituit.logix.playerkmp.util.getCardSizeByAspectRatio
import kotlinx.coroutines.flow.MutableStateFlow
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.gradient
import logixplayerkmp.composeapp.generated.resources.ic_error
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen() {

    val viewModel = koinInject<SearchViewModel>()
    val mobileHomeViewModel = koinInject<MobileHomeViewModel>()
    val searchViewModel = koinInject<SearchViewModel>()
    val searchQuery by searchViewModel.searchQuery
    val navigationManager = koinInject<NavigationManager>()

    val sectionContentStates = remember {
        mutableStateMapOf<String, MutableStateFlow<NonPagingListState>>()
    }

    val hindiSectionId = "5"
    val sectionContentState = remember {
        getSectionContentState(hindiSectionId, sectionContentStates)
    }

    val englishSectionId = "6"
    val englishSectionContentState = remember {
        getSectionContentState(englishSectionId, sectionContentStates)
    }

    val hindiRailModel = remember {
        createRailModel(
            sectionId = hindiSectionId,
            displayTitle = "Classic Movies",
            contentTitle = "classic_movies",
            sectionContentStates = sectionContentStates
        )
    }

    val englishRailModel = remember {
        createRailModel(
            sectionId = englishSectionId,
            displayTitle = "Hollywood Movies",
            contentTitle = "hollywood_movies",
            sectionContentStates = sectionContentStates
        )
    }

    LaunchedEffect(Unit) {
        viewModel.loadSectionContent("classic_movies", hindiRailModel, page = 1, limit = 50)
        viewModel.loadSectionContent(
            "hollywood_movies",
            englishRailModel,
            page = 1,
            limit = 20
        )
    }

    val currentState by sectionContentState.collectAsState()
    val englishState by englishSectionContentState.collectAsState()

    val hindiData = remember(currentState) {
        if (currentState is NonPagingListState.Success) {
            (currentState as NonPagingListState.Success).response.data
        } else {
            emptyList()
        }
    }
    val englishData = remember(englishState) {
        if (englishState is NonPagingListState.Success) {
            (englishState as NonPagingListState.Success).response.data
        } else {
            emptyList()
        }
    }

    val filteredHindiData = remember(searchQuery, hindiData) {
        if (searchQuery.isBlank()) hindiData else hindiData.filter {
            it.cardTitle.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredEnglishData = remember(searchQuery, englishData) {
        if (searchQuery.isBlank()) englishData else englishData.filter {
            it.cardTitle.contains(searchQuery, ignoreCase = true)
        }
    }

    val lifecycleState = LocalLifecycleOwner.current.lifecycle.observeAsState()
    when (val event = lifecycleState.value) {
        Lifecycle.Event.ON_RESUME -> {
            mobileHomeViewModel.bottomMenuVisible.value = false
            LogixLogger.d("LogixLog","SearchScreen :event onResume = $event")
        }

        Lifecycle.Event.ON_STOP -> {
            mobileHomeViewModel.bottomMenuVisible.value = true
            LogixLogger.d("LogixLog","SearchScreen :event onPause = $event")
        }

        else -> {
            LogixLogger.d("LogixLog","SearchScreen : event=$event")
        }
    }


    Surface(color = Color.Transparent) {
        Column(modifier = Modifier.fillMaxSize()) {
            LoadSearchResult(
                hindiSearchResults = filteredHindiData,
                englishSearchResult = filteredEnglishData,
                searchedText = searchQuery,
            )

        }
    }

    if (getPlatform().name == com.logituit.logix.playerkmp.PlatformUtils.ANDROID){
        navigationManager.navHostController?.let {
            BackHandler(
                navController = it
            ) {
                searchViewModel.searchQuery.value = ""
            }
        }
    }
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
        railTitle = displayTitle,
        contentApiPath = Constants.Api.CONTENT_API_ENDPOINT + (contentTitle ?: "")
    ).apply {
        railListAssetFlow =
            sectionContentStates[sectionId] ?: MutableStateFlow(NonPagingListState.Loading)

    }
}

@Composable
fun LoadSearchResult(
    hindiSearchResults: List<RailCardData>,
    englishSearchResult: List<RailCardData>,
    searchedText: String,
) {
    val videoTitle = if (searchedText.isBlank()) TREADING_VIDEOS else RESULT_VIDEOS
    val showTitle = if (searchedText.isBlank()) TREADING_SHOWS else RESULT_SHOWS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(16.dp)
    ) {
        SectionWithPosters(
            data = hindiSearchResults,
            title = videoTitle,
            searchedText = searchedText
        )

        Spacer(modifier = Modifier.height(32.dp))

        SectionWithPosters(
            data = englishSearchResult,
            title = showTitle,
            searchedText = searchedText
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}


@Composable
fun SectionWithPosters(
    data: List<RailCardData>,
    title: String,
    searchedText: String,
) {
    val navigationManager = koinInject<NavigationManager>()
    val playerDetailsViewModel = koinInject<PlayerDetailsViewModel>()
    val mobileHomeViewModel = koinInject<MobileHomeViewModel>()

    Column {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
        )

        if (data.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(data.size) { index ->
                    AsyncImage(
                        model = data[index].portraitImage,
                        contentDescription = "Image",
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(Res.drawable.gradient),
                        modifier = Modifier
                            .fillMaxWidth()
                            .getCardSizeByAspectRatio(
                                aspectRatio = 3f/4f,
                                noOfCards = 3.1f,
                                itemSpacing = 8,
                                sideMargin = 8
                            )
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                navigationManager.navHostController?.currentBackStackEntry?.savedStateHandle?.apply {
                                    set(CARD_IMAGE_URL, data[index].cardImageUrl)
                                    set(CONTENT_ID, data[index].contentId)
                                    set(TRAY_NAME, title)
                                    set(TITLE, data[index].cardTitle)
                                }
                                if (!mobileHomeViewModel.isLoggedIn(LOGIN_STATUS)) {
                                    navigationManager.navigate(route = USER_LOGIN)
                                } else if (Constants.IS_MINI_PLAYER_ENABLED) {
                                    data[index].contentId.let { mobileHomeViewModel.playVideo(it) }
                                } else {
                                    playerDetailsViewModel.resetPlayerDetailsData()
                                    navigationManager.navigate(
                                        route = "playerDetails/${data[index].contentId}/${data[index].cardTitle}/${data[index].cardTitle}"
                                    )
                                }
                            }
                    )
                }
            }
        } else if (searchedText.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_error),
                    contentDescription = "Error Icon",
                    modifier = Modifier.padding(end = 8.dp),
                    tint = Color(LogituitWhite70.toArgb())
                )
                Text(
                    text = "Sorry, we couldn't find any ${title.lowercase()}.",
                    color = Color(LogituitWhite70.toArgb()),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }
    }
}

fun getSectionContentState(
    carouselId: String,
    sectionContentStates: SnapshotStateMap<String, MutableStateFlow<NonPagingListState>>
): MutableStateFlow<NonPagingListState> {
    return sectionContentStates.getOrPut(carouselId) {
        MutableStateFlow(NonPagingListState.Loading)
    }
}