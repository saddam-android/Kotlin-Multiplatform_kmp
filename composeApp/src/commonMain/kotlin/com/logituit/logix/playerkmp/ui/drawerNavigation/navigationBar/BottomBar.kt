package com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.PlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.svg.SvgDecoder
import com.logituit.logix.playerkmp.data.model.MenuItem
import com.logituit.logix.playerkmp.data.model.MenuItemDetails
import com.logituit.logix.playerkmp.getContext

@Composable
fun BottomNavBar(
    currentScreen: MenuItemDetails,
    elevation: Dp = 6.dp,
    iconSize: Dp = 22.dp,
    modifier: Modifier = Modifier,
    textSize: TextUnit = 12.sp,
    selectedFontWeight: FontWeight = FontWeight.W700,
    unselectedFontWeight: FontWeight? = FontWeight.W400,
    textMaxLines: Int = 1,
    textOverflow: TextOverflow = TextOverflow.Ellipsis,
    screens: List<MenuItem>,
    onClickNavigator: (MenuItemDetails) -> Unit
) {

    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = elevation,
    ) {

        screens.forEach { screen ->
            val isSelected = currentScreen.displayName == screen.details.displayName
            NavigationBarItem(
                icon = {
                    val icon = remember {
                        if (isSelected) {
                            screen.details.selectedImageLink
                        } else {
                            screen.details.unselectedImageLink
                        }
                    }
                    LoadSvgUrlImage(
                        imageUrl = icon,
                        contentDescription = screen.details.displayName,
                        modifier = Modifier.size(iconSize),
                        tint = if (isSelected) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                },
                label = {
                    Text(
                        text = screen.details.displayName,
                        fontSize = textSize,
                        fontWeight = if (isSelected) selectedFontWeight else unselectedFontWeight,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = modifier.semantics {
                            contentDescription = screen.details.displayName
                        },
                        maxLines = textMaxLines,
                        overflow = textOverflow,
                    )
                },
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        onClickNavigator(screen.details)
                    }

                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                    selectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}

@Composable
fun LoadSvgUrlImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null
) {
    val context = getContext()
    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(context = context as PlatformContext)
            .data(imageUrl)
            .decoderFactory(SvgDecoder.Factory())
            .build()
    )

    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = tint?.let { ColorFilter.tint(it) },
        contentScale = ContentScale.Fit
    )
}