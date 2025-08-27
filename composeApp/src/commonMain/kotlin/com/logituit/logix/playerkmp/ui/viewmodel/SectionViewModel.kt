package com.logituit.logix.playerkmp.ui.viewmodel

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.ContentItem
import com.logituit.logix.playerkmp.data.model.NonPagingListState
import com.logituit.logix.playerkmp.data.model.RailCardResponse
import com.logituit.logix.playerkmp.data.model.RailModel
import com.logituit.logix.playerkmp.data.model.SectionContentResponse
import com.logituit.logix.playerkmp.ui.domainUseCase.FetchContentByCategoryUseCase
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadSectionContentUseCase
import com.logituit.logix.playerkmp.util.AppUtils
import com.logituit.logix.playerkmp.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for handling section content data.
 * Manages loading and pagination of section content.
 */
class SectionViewModel(
    private val loadSectionContentUseCase: LoadSectionContentUseCase,
    private val fetchContentByCategoryUseCase: FetchContentByCategoryUseCase,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : ViewModel() {
    private val _uiState = MutableStateFlow<SectionContentUiState>(SectionContentUiState.Loading)
    val uiState: StateFlow<SectionContentUiState> = _uiState.asStateFlow()

    private var currentPage = Constants.Api.DEFAULT_PAGE
    private var pageSize = Constants.Api.DEFAULT_LIMIT
    private var totalPages = 1
    private var currentSectionName: String? = null
    val sectionContentStates = mutableStateMapOf<String, MutableStateFlow<NonPagingListState>>()

    fun getSectionContentState(sectionId: String): StateFlow<NonPagingListState> {
        return sectionContentStates.getOrPut(sectionId) { MutableStateFlow(NonPagingListState.Loading) }
    }

    /**
     * Loads section content for the specified section name.
     *
     * @param sectionName The name of the section to load content for.
     * @param page The page number to load (1-based indexing).
     * @param limit The number of items per page.
     */
    fun loadSectionContent(
        sectionName: String,
        railModel: RailModel?,
        page: Int = Constants.Api.DEFAULT_PAGE,
        limit: Int = Constants.Api.DEFAULT_LIMIT,
        isFromHomePage: Boolean = true
    ) {
        currentSectionName = sectionName
        currentPage = page
        pageSize = limit


        _uiState.value = SectionContentUiState.Loading
        railModel?.railListAssetFlow?.value = NonPagingListState.Loading


        viewModelScope.launch(Dispatchers.IO) {
            loadSectionContentUseCase.getLoadSectionContentPageUI(sectionName, page, limit)
                .fold({ error ->
                    LogixLogger.d("LogixLog","LOAD_SECTION_ERROR $error")
                    _uiState.value = SectionContentUiState.Error(error.message)
                }, { response ->
                    LogixLogger.d("LogixLog","LOAD_SECTION_RESPONSE $response")
                    if (isFromHomePage) {
                        railModel?.let { handleContentSuccess(response, railModel) }
                    } else {
                        _uiState.value = SectionContentUiState.Success(
                            items = response.data,
                            currentPage = response.currentPage,
                            totalPages = response.totalPages,
                            totalItems = response.totalCount,
                            actionPath = response.actionPath
                        )
                    }
                    totalPages = response.totalPages

                })
        }
    }

    fun fetchContentByCategory(
        apiPath: String,
        railModel: RailModel?,
        page: Int = Constants.Api.DEFAULT_PAGE,
        limit: Int = Constants.Api.DEFAULT_LIMIT,
    ) {
        currentPage = page
        pageSize = limit


        _uiState.value = SectionContentUiState.Loading
        railModel?.railListAssetFlow?.value = NonPagingListState.Loading


        viewModelScope.launch(Dispatchers.IO) {
            fetchContentByCategoryUseCase.fetchContentByCategoryPageUI(apiPath, page, limit)
                .fold({ error ->
                    LogixLogger.d("LogixLog", "FETCH_CONTENT_BY_CATEGORY_ERROR $error")
                    _uiState.value = SectionContentUiState.Error(error.message)
                }, { response ->
                    LogixLogger.d("LogixLog", "FETCH_CONTENT_BY_CATEGORY_RESPONSE ${response.data}")

                    _uiState.value = SectionContentUiState.Success(
                        items = response.data,
                        currentPage = response.currentPage,
                        totalPages = response.totalPages,
                        totalItems = response.totalCount,
                        title = response.title,
                    )

                    totalPages = response.totalPages

                })
        }
    }

    private fun handleContentSuccess(
        data: SectionContentResponse,
        trayModel: RailModel,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val trays = AppUtils.getCardsFromCarouselContentResponse(
                domainModel = data.data, trayModel
            )
            trayModel.railListAssetFlow.value = NonPagingListState.Success(
                RailCardResponse(
                    data = trays, actionPath = data.actionPath
                )
            )
        }
    }

    /**
     * Loads the next page of section content.
     */
    fun loadNextPage() {
        if (currentPage < totalPages && currentSectionName != null) {
            loadSectionContent(
                sectionName = currentSectionName!!,
                page = currentPage + 1,
                limit = pageSize,
                railModel = null
            )
        }
    }

    /**
     * Loads the previous page of section content.
     */
    fun loadPreviousPage() {
        if (currentPage > 1 && currentSectionName != null) {
            loadSectionContent(
                sectionName = currentSectionName!!,
                page = currentPage - 1,
                limit = pageSize,
                railModel = null
            )
        }
    }

    /**
     * Refreshes the current section content.
     */
    fun refresh() {
        if (currentSectionName != null) {
            loadSectionContent(
                sectionName = currentSectionName!!,
                page = currentPage,
                limit = pageSize,
                railModel = null
            )
        }
    }
}

/**
 * UI state for section content.
 */
sealed class SectionContentUiState {
    /**
     * Loading state.
     */
    data object Loading : SectionContentUiState()

    /**
     * Success state with section content data.
     */
    data class Success(
        val items: List<ContentItem>,
        val currentPage: Int,
        val totalPages: Int,
        val totalItems: Int,
        val title: String? = "",
        val actionPath: String? = ""
    ) : SectionContentUiState()

    /**
     * Error state with error message.
     */
    data class Error(val message: String) : SectionContentUiState()
}
