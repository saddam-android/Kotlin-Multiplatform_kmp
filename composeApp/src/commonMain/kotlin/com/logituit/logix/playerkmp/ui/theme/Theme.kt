package com.logituit.logix.playerkmp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.logituit.logix.playerkmp.data.model.toDarkColorScheme
import com.logituit.logix.playerkmp.data.model.toLightColorScheme
import com.logituit.logix.playerkmp.ui.viewmodel.ThemeViewModel


val LogituitWhite = Color(0xFFF6F6F6)
val LogituitWhite00 = Color(0xB3F6F6F6)
val LogituitWhite70 = Color(0xB2F6F6F6)
val BlueBlack = Color(0xFF0D0B25)
val LogituitViolet = Color(0xFF8940FF)
val Subtitle70Opacity = Color(0xB3F6F6F6)
val TransparentBlack = Color(0x00000000) // 0% opacity
val Black80Opacity = Color(0xCC000000)   // 80% opacity
val shimmer = Color(0xFF0D0B25)


@Composable
fun LogicPlayTheme(themeViewModel: ThemeViewModel, content: @Composable () -> Unit) {

    val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()
    val dynamicTheme by themeViewModel.dynamicTheme.collectAsStateWithLifecycle()

    val colorScheme = remember(dynamicTheme, isDarkTheme) {
        dynamicTheme.let {
            if (isDarkTheme) it.toDarkColorScheme() else it.toLightColorScheme()
        }
    }

    androidx.compose.material3.MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}