package com.logituit.logix.playerkmp.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import com.logituit.logix.playerkmp.DeviceCategory
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.Orientation
import com.logituit.logix.playerkmp.data.model.PaddingConfig
import com.logituit.logix.playerkmp.data.model.PaddingValues
import com.logituit.logix.playerkmp.data.model.PlaybackDetailsPageResponse
import com.logituit.logix.playerkmp.data.model.PlaybackUrlResponseModel
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.repository.PlayerDetailPageRepository
import com.logituit.logix.playerkmp.player.VideoPlayer
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PlayerDetailsViewModel(
    private val playerDetailPageRepository: PlayerDetailPageRepository
) : KoinComponent {

    private val viewModelScope = CoroutineScope(Dispatchers.Main)
    val videoPlayer: VideoPlayer by inject()

    private val _playerDetailsData =
        MutableStateFlow<PlayerDetailsPageUiState>(PlayerDetailsPageUiState.Idle)
    val playerDetailsData: StateFlow<PlayerDetailsPageUiState> = _playerDetailsData.asStateFlow()

    private val _playerContentUrlData =
        MutableStateFlow<PlayerContentURLState>(PlayerContentURLState.Idle)
    val playerContentUrlData: StateFlow<PlayerContentURLState> =
        _playerContentUrlData.asStateFlow()

    private val _minimizeState = MutableStateFlow(MinimizeLayoutValue.Minimized)
    val minimizeState: StateFlow<MinimizeLayoutValue> = _minimizeState

    fun updateMinimizeState(value: MinimizeLayoutValue) {
        _minimizeState.value = value
    }

    private val _isNewAssetPlaying = MutableStateFlow(false)
    val isNewAssetPlaying: StateFlow<Boolean> = _isNewAssetPlaying.asStateFlow()

    fun resetNewAssetPlaying(isNewAsset: Boolean) {
        LogixLogger.d(message = " Resetting prefetch Ads preFetchAds Shown :$isNewAsset")
        _isNewAssetPlaying.value = isNewAsset
    }

    private val _viewMoreTitle = MutableStateFlow<String?>(null)
    val viewMoreTitle: StateFlow<String?> = _viewMoreTitle.asStateFlow()
    fun setViewMoreTitle(title: String) {
        _viewMoreTitle.value = title
    }

    private val _multiCamSelectedId = MutableStateFlow<String?>(null)
    val multiCamSelectedId: StateFlow<String?> = _multiCamSelectedId.asStateFlow()
    private val _showMultiCam = MutableStateFlow(false)
    val showMultiCam: StateFlow<Boolean> = _showMultiCam.asStateFlow()

    fun setShowMultiCam(value: Boolean) {
        _showMultiCam.value = value
    }

    fun setMultiCamSelectId(id: String) {
        _multiCamSelectedId.value = id
    }

    val isPlayerMinimize = mutableStateOf(false)
    val currentPlayingItem = mutableStateOf<RailCardData?>(null)
    val lastClickedItem = mutableStateOf<String?>(null)

    private val _homeToolBarVisibility = MutableStateFlow(true)
    val homeToolBarVisibility: StateFlow<Boolean> = _homeToolBarVisibility

    fun setHomeToolBarVisibility(value: Boolean) {
        _homeToolBarVisibility.value = value
    }

    private val _pipVisibility = MutableStateFlow(true)
    val pipVisibility: StateFlow<Boolean> = _pipVisibility

    fun setPipVisibility(value: Boolean) {
        _pipVisibility.value = value
    }

    fun resetPlayerDetailsData() {
        _playerDetailsData.value = PlayerDetailsPageUiState.Idle
        _playerContentUrlData.value = PlayerContentURLState.Idle
    }

    fun loadPlayerDetailsIfNeeded(contentId: String) {
        loadContentURLData(contentId)
        loadPlayerDetailsData(contentId)
    }

    fun loadPlayerDetailsData(contentId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            playerDetailPageRepository.loadPlayerDetailPageData(contentId).fold({ error ->
                LogixLogger.d("LogixLog", "PLAYER_DETAIL_ERROR ${error.message}")
                _playerDetailsData.value =
                    PlayerDetailsPageUiState.Error(error.message)
            }, { playerDetailResponse ->
                LogixLogger.d(
                    "LogixLog",
                    "PLAYER_DETAIL_RESPONSE ${playerDetailResponse.data?.title}"
                )
                _playerDetailsData.value = PlayerDetailsPageUiState.Success(playerDetailResponse)
            })
        }
    }

    fun loadContentURLData(contentId: String) {

        viewModelScope.launch(Dispatchers.IO) {
            playerDetailPageRepository.loadPlayerDetailPageURLData(contentId).fold({ error ->
                _playerContentUrlData.value =
                    PlayerContentURLState.Error(
                        error.message
                    )
            }, { contentResponse ->
                _playerContentUrlData.value = PlayerContentURLState.Success(contentResponse)
            })
        }
    }

    fun getPaddingConfig(
        deviceCategory: DeviceCategory,
        orientations: Orientation,
        showMultiCam: Boolean,
        shouldShowLBand: Boolean
    ): PaddingConfig {
        val (startPortrait, startLandscape, startMultiCam,
            bottomPortrait, bottomLandscape, bottomMultiCam) = when (deviceCategory) {
            DeviceCategory.HDPI -> PaddingValues(70.dp, 180.dp, 120.dp, 35.dp, 200.dp, 70.dp)
            DeviceCategory.XHDPI -> PaddingValues(80.dp, 180.dp, 140.dp, 45.dp, 155.dp, 80.dp)
            DeviceCategory.XXHDPI -> PaddingValues(140.dp, 400.dp, 500.dp, 80.dp, 150.dp, 150.dp)
            DeviceCategory.XXXHDPI -> PaddingValues(160.dp, 300.dp, 500.dp, 115.dp, 170.dp, 170.dp)
        }

        val start = if (shouldShowLBand) {
            when {
                showMultiCam -> startMultiCam
                orientations == Orientation.LANDSCAPE -> startLandscape
                else -> startPortrait
            }
        } else 0.dp

        val bottom = if (shouldShowLBand) {
            when {
                showMultiCam -> bottomMultiCam
                orientations == Orientation.LANDSCAPE -> bottomLandscape
                else -> bottomPortrait
            }
        } else 0.dp

        return PaddingConfig(start, bottom)
    }
}


sealed class PlayerDetailsPageUiState {
    object Idle : PlayerDetailsPageUiState()

    data class Success(val playerDetailsPageResponse: PlaybackDetailsPageResponse) :
        PlayerDetailsPageUiState()

    data class Error(val playerDetailPageErrorResponse: String) : PlayerDetailsPageUiState()
}

sealed class PlayerContentURLState {
    object Idle : PlayerContentURLState()

    data class Success(val playerContentURLResponse: PlaybackUrlResponseModel) :
        PlayerContentURLState()

    data class Error(val playerContentURLErrorResponse: String) : PlayerContentURLState()
}