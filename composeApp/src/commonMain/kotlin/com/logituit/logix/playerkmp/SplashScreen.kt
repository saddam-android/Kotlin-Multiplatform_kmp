package com.logituit.logix.playerkmp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.logituit.logix.playerkmp.ui.theme.BlueBlack
import com.logituit.logix.playerkmp.ui.viewmodel.ConfigurationViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.DeviceConfigurationUiState
import com.logituit.logix.playerkmp.ui.viewmodel.MenuUiState
import com.logituit.logix.playerkmp.ui.viewmodel.MenuViewModel
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.ic_splash_logo
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplashScreen() {
    val configViewModel: ConfigurationViewModel = koinInject()
    val menuViewModel: MenuViewModel = koinInject()

    val configUiState by configViewModel.deviceConfiguration.collectAsStateWithLifecycle()
    val menuUiState by menuViewModel.menuItems.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        configViewModel.loadDeviceConfiguration()
    }

    when (configUiState) {
        is DeviceConfigurationUiState.Loading -> {
            SplashUI()
        }

        is DeviceConfigurationUiState.Error -> {
            ErrorScreen("Failed to load device configuration")
        }

        is DeviceConfigurationUiState.Success -> {
            val menuGroup =
                (configUiState as DeviceConfigurationUiState.Success).data.firstOrNull()?.deviceName
            LaunchedEffect(menuGroup) {
                menuGroup?.let {
                    menuViewModel.loadMenuItemData(it)
                }
            }

            when (menuUiState) {
                is MenuUiState.Loading -> {
                    SplashUI()
                }

                is MenuUiState.Error -> {
                    ErrorScreen("Failed to load menu UI")
                }

                is MenuUiState.Success -> {
                    App()
                }
            }
        }
    }
}

@Composable
fun SplashUI() {
    Box(
        modifier = Modifier.fillMaxSize().background(BlueBlack),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                Res.drawable.ic_splash_logo
            ),
            contentDescription = "App Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.width(200.dp).height(200.dp)
        )
    }
}