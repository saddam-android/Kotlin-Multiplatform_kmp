package com.logituit.logix.playerkmp.ui.compose.navigation


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.logituit.logix.playerkmp.LoadGifImage
import com.logituit.logix.playerkmp.PlatformUtils
import com.logituit.logix.playerkmp.data.model.MenuGroup
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayTitleStartPadding
import com.logituit.logix.playerkmp.ui.viewmodel.ConfigurationViewModel
import com.logituit.logix.playerkmp.util.Constants.UIConstants.BACK_BUTTON
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CLEAR
import com.logituit.logix.playerkmp.util.Constants.UIConstants.LOGO
import com.logituit.logix.playerkmp.util.Constants.UIConstants.PERSON
import com.logituit.logix.playerkmp.util.Constants.UIConstants.SEARCH
import com.logituit.logix.playerkmp.util.Constants.UIConstants.SEARCH_TEXTFEILD
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TOP_MENU
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.ic_logo_icon
import logixplayerkmp.composeapp.generated.resources.ic_back
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomToolbar(
    showBackButton: Boolean = false,
    showActions: Boolean = true,
    onBackClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    isSearchMode: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onClearClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    viewMoreTitle: String? = "",
    menuResponse: List<MenuGroup>? = emptyList()
) {
    val toolBarList =
        menuResponse?.firstOrNull()?.menuItems?.filter { it.displayType.name == TOP_MENU }
            ?: emptyList()
    val topBarLogo =
        toolBarList.firstOrNull { it.details.name == LOGO }?.details?.selectedImageLink
            ?: ""
    val backIcon =
        toolBarList.firstOrNull { it.details.name == BACK_BUTTON }?.details?.selectedImageLink
            ?: ""

    val configViewModel = koinInject<ConfigurationViewModel>()
    val remoteTheme = configViewModel.remoteTheme.collectAsStateWithLifecycle().value

    TopAppBar(
        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
        scrollBehavior = scrollBehavior,
        title = {
            if (isSearchMode) {
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = SEARCH_TEXTFEILD,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
                )
            } else {
                if (!viewMoreTitle.isNullOrBlank()) {
                    Text(
                        text = viewMoreTitle,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = {
                    onBackClick()
                }) {
                    SetImageUrlOrDefault(backIcon, Res.drawable.ic_back, Modifier.size(24.dp))
                }
            } else {
                val appBarLogo = remoteTheme?.appbarLogo
                val appBarLogoGif = remoteTheme?.appbarLogoGif
                val isAndroid = getPlatform().name == PlatformUtils.ANDROID

                val imageUrl = when {
                    isAndroid && !appBarLogoGif.isNullOrEmpty() -> appBarLogoGif
                    !appBarLogo.isNullOrEmpty() -> appBarLogo
                    else -> topBarLogo
                }

                SetImageUrlOrDefault(
                    imageUrl,
                    Res.drawable.ic_logo_icon,
                    Modifier.padding(start = CarousalTrayTitleStartPadding).size(36.dp)
                )
            }
        },
        actions = {
            if (showActions) {
                if (!showBackButton) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = SEARCH,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                onSearchClick()
                            }
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = PERSON,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                onProfileClick()
                            }
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                } else if (isSearchMode) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = CLEAR,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                onClearClick()
                            }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            scrolledContainerColor = MaterialTheme.colorScheme.tertiary
        )
    )
}

@Composable
private fun SetImageUrlOrDefault(
    imageUrl: String,
    defaultImage: DrawableResource,
    modifier: Modifier
) {
    if (imageUrl.isNotBlank()) {
        val isAndroid = getPlatform().name == PlatformUtils.ANDROID
        if (isAndroid) {
            LoadGifImage(
                imageUrl = imageUrl,
                modifier = modifier
            )
        } else {
            AsyncImage(
                modifier = modifier,
                model = imageUrl,
                contentDescription = LOGO,
                contentScale = ContentScale.FillBounds,
            )
        }
    } else {
        Icon(
            painter = painterResource(defaultImage),
            contentDescription = LOGO,
            tint = Color.Unspecified,
            modifier = modifier
        )
    }
}

