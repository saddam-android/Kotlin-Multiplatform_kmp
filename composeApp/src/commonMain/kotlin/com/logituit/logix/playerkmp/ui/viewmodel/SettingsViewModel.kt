package com.logituit.logix.playerkmp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.logituit.logix.playerkmp.util.Constants.AVAILABLE_DOWNLOAD_QUALITIES
import com.logituit.logix.playerkmp.util.Constants.AVAILABLE_LANGUAGES
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsUiState(
    val isDownloadsExpanded: Boolean = false,
    val downloadOnlyOnWifi: Boolean = false,
    val showDownloadSheet: Boolean = false,
    val selectedQuality: String = "HD",
    val showLanguageSheet: Boolean = false,
    val selectedLanguage: String = "English"
)

class SettingsViewModel(
    private val userSessionViewModel: UserSessionViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    val qualities = AVAILABLE_DOWNLOAD_QUALITIES
    val languages = AVAILABLE_LANGUAGES

    // Login state management
    private val _isLoggedIn = MutableStateFlow(userSessionViewModel.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()


    fun toggleDownloadsExpanded() {
        _uiState.value = _uiState.value.copy(
            isDownloadsExpanded = !_uiState.value.isDownloadsExpanded
        )
    }

    fun toggleDownloadOnlyOnWifi(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(downloadOnlyOnWifi = enabled)
    }

    fun showDownloadQualitySheet(show: Boolean) {
        _uiState.value = _uiState.value.copy(showDownloadSheet = show)
    }

    fun selectQuality(quality: String) {
        _uiState.value = _uiState.value.copy(
            selectedQuality = quality,
            showDownloadSheet = false
        )
    }

    fun showLanguageSelectionSheet(show: Boolean) {
        _uiState.value = _uiState.value.copy(showLanguageSheet = show)
    }

    fun selectLanguage(language: String) {
        _uiState.value = _uiState.value.copy(
            selectedLanguage = language,
            showLanguageSheet = false
        )
    }

    // Handle logout
    fun logout() {
        userSessionViewModel.saveLogin(false)
        _isLoggedIn.value = false
    }

    fun login() {
        userSessionViewModel.saveLogin(true)
        _isLoggedIn.value = true
    }
}
