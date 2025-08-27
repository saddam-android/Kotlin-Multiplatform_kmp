package com.logituit.logix.playerkmp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.SETTINGS
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.USER_LOGIN
import com.logituit.logix.playerkmp.ui.viewmodel.SettingsViewModel
import com.logituit.logix.playerkmp.util.Constants.Navigation.SOURCE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.ACCOUNT_SETTING
import com.logituit.logix.playerkmp.util.Constants.UIConstants.ACCOUNT_SUBTITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.APP_LANGUAGE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.APP_VERSION
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CLOSE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.DEFAULT_DOWNLOAD_TITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.DOT
import com.logituit.logix.playerkmp.util.Constants.UIConstants.DOWNLOAD
import com.logituit.logix.playerkmp.util.Constants.UIConstants.DOWNLOAD_OPTION1
import com.logituit.logix.playerkmp.util.Constants.UIConstants.DOWNLOAD_OPTION2
import com.logituit.logix.playerkmp.util.Constants.UIConstants.DOWNLOAD_SUBTITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.EXPAND
import com.logituit.logix.playerkmp.util.Constants.UIConstants.GO
import com.logituit.logix.playerkmp.util.Constants.UIConstants.GUEST
import com.logituit.logix.playerkmp.util.Constants.UIConstants.HELP_SUPPORT
import com.logituit.logix.playerkmp.util.Constants.UIConstants.HELP_SUPPORT_SUBTITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.LOGIN
import com.logituit.logix.playerkmp.util.Constants.UIConstants.LOGOUT
import com.logituit.logix.playerkmp.util.Constants.UIConstants.PRIVACY_POLICY
import com.logituit.logix.playerkmp.util.Constants.UIConstants.PROFILE_ICON
import com.logituit.logix.playerkmp.util.Constants.UIConstants.SELECTED
import com.logituit.logix.playerkmp.util.Constants.UIConstants.SUBSCRIBER_AGREEMENT
import com.logituit.logix.playerkmp.util.Constants.UIConstants.USER_NAME
import com.logituit.logix.playerkmp.util.appVersionProvider
import org.koin.compose.koinInject

@Composable
fun SettingsUiScreen() {
    val viewModel = koinInject<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val navigationManager = koinInject<NavigationManager>()
    val version = appVersionProvider()

    Surface(
        modifier = Modifier.fillMaxSize()
            .padding(horizontal = 16.dp),
        color = Color.Transparent
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = PROFILE_ICON,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(80.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                    .padding(16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if(isLoggedIn){
                Text(
                    text = USER_NAME,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }else {
                Text(
                    text = GUEST,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if(isLoggedIn){
                        viewModel.logout()
                    }else{
                        if (!isLoggedIn) {
                            navigationManager.navHostController?.currentBackStackEntry?.savedStateHandle?.set(SOURCE, SETTINGS)
                            navigationManager.navigate(USER_LOGIN)
                        } else {
                            navigationManager.navigate(route = SETTINGS)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor =  MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .width(120.dp)
                    .height(40.dp)
            ) {
                if (isLoggedIn) {
                    Text(
                        text = LOGOUT, color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 16.sp
                    )
                }else{
                    Text(
                        text = LOGIN, color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoggedIn) {
                SettingItem(
                    title = ACCOUNT_SETTING,
                    subtitle = ACCOUNT_SUBTITLE,
                    icon = Icons.Default.Person
                )
                Divider(color = MaterialTheme.colorScheme.primary, thickness = 1.dp)
            }

            if (isLoggedIn) {
                SettingItem(
                    title = DOWNLOAD,
                    subtitle = DOWNLOAD_SUBTITLE,
                    icon = Icons.Default.Download,
                    hasExpand = true,
                    trailingIcon = {
                        Icon(
                            imageVector = if (uiState.isDownloadsExpanded)
                                Icons.Default.KeyboardArrowUp
                            else
                                Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    onClick = { viewModel.toggleDownloadsExpanded() }
                )
                Divider(color = MaterialTheme.colorScheme.primary, thickness = 1.dp)
            }

            if (uiState.isDownloadsExpanded) {
                Spacer(modifier = Modifier.height(8.dp))

                Column(modifier = Modifier.padding(start = 40.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = DOWNLOAD_OPTION1, color = MaterialTheme.colorScheme.onSecondary,
                            fontSize = 13.sp
                        )
                        Switch(
                            checked = uiState.downloadOnlyOnWifi,
                            onCheckedChange = { viewModel.toggleDownloadOnlyOnWifi(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.primary, thickness = 1.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clickable { viewModel.showDownloadQualitySheet(true) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = DOWNLOAD_OPTION2,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = uiState.selectedQuality,
                                color = MaterialTheme.colorScheme.onSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = GO,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            SettingItem(
                title = APP_LANGUAGE,
                subtitle = uiState.selectedLanguage,
                icon = Icons.Default.Language,
                hasExpand = true,
                onClick = { viewModel.showLanguageSelectionSheet(true) }
            )
            Divider(color = MaterialTheme.colorScheme.primary, thickness = 1.dp)

            SettingItem(
                title = HELP_SUPPORT,
                subtitle = HELP_SUPPORT_SUBTITLE,
                icon = Icons.Default.QuestionMark
            )
            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = PRIVACY_POLICY,
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 12.sp
                )
                Text(text = DOT, color = MaterialTheme.colorScheme.onSecondary, fontSize = 12.sp)
                Text(
                    text = SUBSCRIBER_AGREEMENT,
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = APP_VERSION + version, color = MaterialTheme.colorScheme.onSecondary,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    if (uiState.showLanguageSheet) {
        LanguageSelectionBottomSheet(
            availableLanguages = viewModel.languages,
            selectedLanguage = uiState.selectedLanguage,
            onLanguageSelected = {
                viewModel.selectLanguage(it)
                viewModel.showLanguageSelectionSheet(false)
            },
            onDismissRequest = { viewModel.showLanguageSelectionSheet(false) }
        )
    }

    if (uiState.showDownloadSheet) {
        VideoQualitySelectionBottomSheet(
            availableDownloadQualities = viewModel.qualities,
            selectedQuality = uiState.selectedQuality,
            onQualitySelected = {
                viewModel.selectQuality(it)
                viewModel.showDownloadQualitySheet(false)
            },
            onDismissRequest = { viewModel.showDownloadQualitySheet(false) }
        )
    }
}


@Composable
fun SettingItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    hasExpand: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick?.invoke() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color =  MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Text(
                text = subtitle, color = MaterialTheme.colorScheme.onSecondary,
                fontSize = 13.sp
            )
        }

        trailingIcon?.invoke() ?: run {
            if (hasExpand) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = EXPAND,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}


@Composable
fun LanguageSelectionBottomSheet(
    availableLanguages: List<String>,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x80000000))
            .clickable(onClick = onDismissRequest)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = APP_LANGUAGE,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = CLOSE,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                availableLanguages.forEach { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLanguageSelected(language) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = language, color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )

                        if (language == selectedLanguage) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = SELECTED,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun VideoQualitySelectionBottomSheet(
    availableDownloadQualities: List<String>,
    selectedQuality: String,
    onQualitySelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x80000000))
            .clickable(onClick = onDismissRequest)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = DEFAULT_DOWNLOAD_TITLE,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = CLOSE,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                availableDownloadQualities.forEach { quality ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onQualitySelected(quality) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = quality, color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )

                        if (quality == selectedQuality) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = SELECTED,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}