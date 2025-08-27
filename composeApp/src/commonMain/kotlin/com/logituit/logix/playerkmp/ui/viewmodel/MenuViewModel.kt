package com.logituit.logix.playerkmp.ui.viewmodel

import com.logituit.logix.playerkmp.data.model.MenuResponse
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadMenuUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

/**
 * ViewModel for managing menu data.
 */
class MenuViewModel(
    private val loadMenuUseCase: LoadMenuUseCase,
    private val navigationManager: NavigationManager
) : KoinComponent {

    // Create a coroutine scope for this ViewModel
    private val viewModelScope = CoroutineScope(Dispatchers.Main)

    private val _menuItems = MutableStateFlow<MenuUiState>(MenuUiState.Loading)
    val menuItems: StateFlow<MenuUiState> = _menuItems.asStateFlow()

    /**
     * Loads the menu items.
     */
    fun loadMenuItemData(menuGroup: String) {
        _menuItems.value = MenuUiState.Loading

        viewModelScope.launch {
            try {
                val result = loadMenuUseCase.getLoadButtonMenu(menuGroup)
                result.fold(
                    { error ->
                        _menuItems.value = MenuUiState.Error(error.message)
                    },
                    { menuResponse ->
                        _menuItems.value = MenuUiState.Success(menuResponse)
                        navigationManager.updateMenuList(menuResponse)
                    }
                )
            } catch (e: Exception) {
                _menuItems.value = MenuUiState.Error("Exception: ${e.message}")
            }
        }
    }
}

/**
 * UI state for menu data.
 */
sealed class MenuUiState {
    /**
     * Loading state.
     */
    object Loading : MenuUiState()

    /**
     * Success state with menu data.
     */
    data class Success(val menuResponse: MenuResponse) : MenuUiState()

    /**
     * Error state with error message.
     */
    data class Error(val message: String) : MenuUiState()
}



