package com.logituit.logix.playerkmp.ui.viewmodel

import com.logituit.logix.playerkmp.data.model.AdConfigContainer
import com.logituit.logix.playerkmp.data.model.DeviceConfiguration
import com.logituit.logix.playerkmp.data.model.DynamicTheme
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadConfigurationUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

/**
 * ViewModel for managing configuration data.
 */
class ConfigurationViewModel(
    private val loadConfigurationUseCase: LoadConfigurationUseCase
) : KoinComponent {

    // Coroutine scope for launching coroutines
    private val viewModelScope = CoroutineScope(Dispatchers.Default)
    
    // State flow for the device configuration
    private val _deviceConfiguration = MutableStateFlow<DeviceConfigurationUiState>(DeviceConfigurationUiState.Loading)
    val deviceConfiguration: StateFlow<DeviceConfigurationUiState> = _deviceConfiguration

    private val _adConfigContainer = MutableStateFlow<AdConfigContainer?>(null)
    val adConfigContainer: StateFlow<AdConfigContainer?> = _adConfigContainer

    private val _remoteTheme = MutableStateFlow<DynamicTheme?>(null)
    val remoteTheme: StateFlow<DynamicTheme?> = _remoteTheme

    /**
     * Loads the device configuration.
     * Gets the first device configuration from the list.
     */
    fun loadDeviceConfiguration() {
        viewModelScope.launch {
            _deviceConfiguration.value = DeviceConfigurationUiState.Loading
            
            loadConfigurationUseCase.getLoadConfigurationPageUI().fold(
                { error ->
                    _deviceConfiguration.value = DeviceConfigurationUiState.Error(error.message ?: "Unknown error")
                },
                { configResponse ->
                    if (configResponse.data.isNotEmpty()) {
                        // Get the first device configuration from the list
                        val deviceConfig = configResponse.data.first()
                        _deviceConfiguration.value = DeviceConfigurationUiState.Success(listOf(deviceConfig))
                        _adConfigContainer.value = deviceConfig.configs.adConfig
                        _remoteTheme.value = deviceConfig.configs.parsedTheme
                    } else {
                        _deviceConfiguration.value = DeviceConfigurationUiState.Error("No device configurations found")
                    }
                }
            )
        }
    }
}

/**
 * UI state for the device configuration.
 */
sealed class DeviceConfigurationUiState {
    /**
     * Loading state.
     */
    object Loading : DeviceConfigurationUiState()
    
    /**
     * Success state with the loaded device configuration.
     */
    data class Success(val data: List<DeviceConfiguration>) : DeviceConfigurationUiState()
    
    /**
     * Error state with an error message.
     */
    data class Error(val message: String) : DeviceConfigurationUiState()
}
