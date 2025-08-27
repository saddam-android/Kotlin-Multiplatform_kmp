package com.logituit.logix.playerkmp.ui.search

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.logituit.logix.playerkmp.data.model.NonPagingListState
import com.logituit.logix.playerkmp.data.model.RailCardResponse
import com.logituit.logix.playerkmp.data.model.RailModel
import com.logituit.logix.playerkmp.data.model.SectionContentResponse
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadSectionContentUseCase
import com.logituit.logix.playerkmp.ui.viewmodel.SectionContentUiState
import com.logituit.logix.playerkmp.util.AppUtils
import com.logituit.logix.playerkmp.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

class SearchViewModel(
    private val loadSectionContentUseCase: LoadSectionContentUseCase,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) : ViewModel(), KoinComponent {

    var searchQuery = mutableStateOf("")

    private var currentPage = Constants.Api.DEFAULT_PAGE
    private var pageSize = 40
    private var totalPages = 1
    private var currentSectionName: String? = null

    private val _uiState = MutableStateFlow<SectionContentUiState>(SectionContentUiState.Loading)
    val uiState: StateFlow<SectionContentUiState> = _uiState.asStateFlow()

    fun loadSectionContent(
        sectionName: String,
        railModel: RailModel?,
        page: Int = 40,
        limit: Int = Constants.Api.DEFAULT_LIMIT
    ) {
        currentSectionName = sectionName
        currentPage = page
        pageSize = limit
        _uiState.value = SectionContentUiState.Loading

        coroutineScope.launch {
            loadSectionContentUseCase.getLoadSectionContentPageUI(sectionName, page, limit).fold(
                { error ->
                    _uiState.value = SectionContentUiState.Error(error.message ?: "Unknown error")
                },
                { response ->
                    railModel?.let {
                        handleContentSuccess(response, it)
                    }
                    totalPages = response.totalPages
                    _uiState.value = SectionContentUiState.Success(
                        items = response.data,
                        currentPage = response.currentPage,
                        totalPages = response.totalPages,
                        totalItems = response.totalCount
                    )
                }
            )
        }
    }

    private fun handleContentSuccess(
        data: SectionContentResponse,
        trayModel: RailModel,
    ) {
        val trays = AppUtils.getCardsFromCarouselContentResponse(data.data, trayModel)
        trayModel.railListAssetFlow.value =
            NonPagingListState.Success(RailCardResponse(actionPath = data.actionPath, data = trays))
    }
}