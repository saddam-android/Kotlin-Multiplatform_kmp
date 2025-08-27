package com.logituit.logix.playerkmp.ui.viewmodel

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import app.cash.paging.PagingConfig
import app.cash.paging.PagingData
import app.cash.paging.cachedIn
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.BgImageId
import com.logituit.logix.playerkmp.data.model.Carousel
import com.logituit.logix.playerkmp.data.model.ContentItem
import com.logituit.logix.playerkmp.data.model.NonPagingListState
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.RailCardResponse
import com.logituit.logix.playerkmp.data.model.RailModel
import com.logituit.logix.playerkmp.data.paging.MobileHomePagingSource
import com.logituit.logix.playerkmp.manager.SettingsManager
import com.logituit.logix.playerkmp.player.VideoPlayer
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadSectionContentUseCase
import com.logituit.logix.playerkmp.ui.domainUseCase.MobileHomeUseCase
import com.logituit.logix.playerkmp.ui.screen.HomeScreenMVI
import com.logituit.logix.playerkmp.util.AppUtils
import com.logituit.logix.playerkmp.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MobileHomeViewModel(
    private val mobileHomeUseCase: MobileHomeUseCase,
    private val loadSectionContentUseCase: LoadSectionContentUseCase,
    private val settingsManager: SettingsManager
) : ViewModel(), KoinComponent {

    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
    val videoPlayer: VideoPlayer by inject()

    private val _effect = MutableSharedFlow<HomeScreenMVI.HomeEffect?>()
    val effect = _effect.asSharedFlow()

    private val _scrollStates = mutableMapOf<String, Pair<Int, Int>>()

    private val _railModels = mutableStateMapOf<String, RailModel>()

    var bottomMenuVisible = mutableStateOf(true)

    fun saveScrollPosition(tabName: String, index: Int, offset: Int) {
        _scrollStates[tabName] = index to offset
    }

    fun getScrollPosition(tabName: String): Pair<Int, Int> {
        return _scrollStates[tabName] ?: (0 to 0)
    }

    private val pagingFlowMap = mutableMapOf<String, Flow<PagingData<Carousel>>>()
    fun getCarouselFlow(tabName: String, primaryParameter: String): Flow<PagingData<Carousel>> {
        return pagingFlowMap.getOrPut(tabName) {
            createPager(primaryParameter)
        }
    }

    private fun createPager(primaryParameter: String): Flow<PagingData<Carousel>> =
        Pager(
            config = PagingConfig(
                pageSize = Constants.Api.DEFAULT_LIMIT,
                prefetchDistance = 2,
                enablePlaceholders = false,
                initialLoadSize = Constants.Api.DEFAULT_LIMIT
            ),
            pagingSourceFactory = {
                MobileHomePagingSource(mobileHomeUseCase, primaryParameter)
            }
        ).flow.flowOn(Dispatchers.IO).cachedIn(viewModelScope)

    private val _playerState =
        MutableStateFlow<HomeScreenMVI.PlayerState>(HomeScreenMVI.PlayerState.NoAsset)
    val playerState = _playerState

    fun emitEvent(event: HomeScreenMVI.HomeScreenEvent) {
        when (event) {
            HomeScreenMVI.HomeScreenEvent.ClosePlayer -> {
                viewModelScope.launch {
                    videoPlayer.pausePrefetchAd()
                    videoPlayer.preFetchAd(Constants.PREORLL_PREFETCH_AD_TAG)
                    _playerState.update { HomeScreenMVI.PlayerState.NoAsset }
                }
            }

            HomeScreenMVI.HomeScreenEvent.ExpandPlayer -> {
                val currentState = _playerState.value
                if (currentState is HomeScreenMVI.PlayerState.PlayAsset) {
                    _playerState.update {
                        currentState.copy(/*isMinimized = true, changeInMinimizeOnly = true*/)
                    }
                }
            }

            HomeScreenMVI.HomeScreenEvent.MinimizedPlayer -> {
                val currentState = _playerState.value
                if (currentState is HomeScreenMVI.PlayerState.PlayAsset) {
                    _playerState.update {
                        currentState.copy(/*isMinimized = false, changeInMinimizeOnly = true*/)
                    }

                }
            }
        }
    }

    fun playVideo(contentId: String) {
        LogixLogger.d("LogixLog","playVideo $contentId")
        _playerState.update { HomeScreenMVI.PlayerState.PlayAsset(contentId) }
    }

    fun setEffect(builder: () -> HomeScreenMVI.HomeEffect) {
        viewModelScope.launch(Dispatchers.IO) {
            _effect.emit(builder())
            delay(1000L)
            _effect.emit(null)
        }
    }

    fun retryRailContent(railModel : RailModel) {
        railModel.loadRailContent()
    }

    // Function to get or create rail model for a carousel
    fun getRailModel(carousel: Carousel): RailModel {

        return _railModels.getOrPut(carousel.id.toString()) {
            RailModel(
                railDisplayTitle = carousel.displayName,
                railID = carousel.id.toString(),
                railLayout = carousel.carouselType.name,
                contentUrlPath = Constants.Api.BASE_URL,
                railTitle = carousel.name,
                contentApiPath = "${Constants.Api.CONTENT_API_ENDPOINT}${carousel.name}",
                showTrayTitle = carousel.showTrayTitle,
                showMore = carousel.showMore,
                bgImageId = carousel.bgImageId.map {
                    BgImageId(
                        type = it.type,
                        profile = it.profile,
                        imageLink = it.imageLink,
                        layoutType = it.layoutType
                    )
                }
            ).apply {
                railListAssetFlow = MutableStateFlow(NonPagingListState.Loading)
                coroutineScope.launch {
                    loadRailContent()
                }
            }
        }
    }

    private fun RailModel.loadRailContent() {
        viewModelScope.launch {
            railListAssetFlow.value = NonPagingListState.Loading
            try {
                loadSectionContent(
                    sectionName = this@loadRailContent.railTitle,
                    railModel = this@loadRailContent,
                    page = Constants.Api.DEFAULT_PAGE,
                    limit = Constants.Api.DEFAULT_LIMIT,
                    append = true
                )
            } catch (e: Exception) {
                railListAssetFlow.value = NonPagingListState.Error(e.message.toString())
            }
        }
    }


    fun loadSectionContent(
        sectionName: String,
        railModel: RailModel?,
        page: Int = Constants.Api.DEFAULT_PAGE,
        limit: Int = Constants.Api.DEFAULT_LIMIT,
        append: Boolean = false
    ) {

        railModel?.let {
            if (railModel.isLoading) return
            if (railModel.currentPage > railModel.totalPages) return
            railModel.isLoading = true
            if (!append) railModel.railListAssetFlow.value = NonPagingListState.Loading

            viewModelScope.launch(Dispatchers.IO) {
                loadSectionContentUseCase.getLoadSectionContentPageUI(sectionName, page, limit)
                    .fold(
                        { error ->
                            LogixLogger.d("LogixLog","LOAD_SECTION_ERROR $error")
                            railModel.railListAssetFlow.value =
                                NonPagingListState.Error(error.message)
                        },
                        { response ->
                            LogixLogger.d("LogixLog","LOAD_SECTION_RESPONSE $response")
                            val totalPages = (response.totalCount + limit - 1) / limit
                            railModel.totalPages = totalPages
                            LogixLogger.d("LogixLog","CURRENT_LOADING_PAGE ${railModel.currentPage} and $totalPages")
                            railModel.currentPage = page + 1
                            val newResponse = handleContentSuccess(response.data, railModel)
                            withContext(Dispatchers.Main) {
                                val currentState = railModel.railListAssetFlow.value
                                val totalData =
                                    if (append && currentState is NonPagingListState.Success) {
                                        (currentState.response.data + newResponse).distinctBy { it.id }
                                    } else {
                                        newResponse
                                    }
                                railModel.railListAssetFlow.value =
                                    NonPagingListState.Success(
                                        RailCardResponse(
                                            actionPath = response.actionPath,
                                            data = totalData
                                        )
                                    )
                                railModel.isLoading = false
                            }
                        }
                    )
            }
        }
    }


    private suspend fun handleContentSuccess(
        data: List<ContentItem>?,
        trayModel: RailModel?
    ): List<RailCardData> {
        return AppUtils.getCardsFromCarouselContentResponse(
            domainModel = data,
            trayModel = trayModel ?: throw IllegalStateException("Tray model is null")
        )
    }

    fun isLoggedIn(loginKey: String): Boolean {
        return /*settingsManager.getBoolean(loginKey)*/true
    }
}