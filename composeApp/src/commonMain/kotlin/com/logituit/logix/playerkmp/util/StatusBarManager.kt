package com.logituit.logix.playerkmp.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb


@Composable
fun ApplyStatusBarAndNavigationBarTheme(primaryColor: Color) {
    val statusBarColor = primaryColor.toArgb().toHexString()
    val useDarkIcons = primaryColor.isLightColor()
    setStatusBarAndNavigationBarColor(statusBarColor, useDarkIcons)
}


fun Int.toHexString(): String {
    return "#${this.toUInt().toString(16).padStart(8, '0')}"
}

fun Color.isLightColor(): Boolean {
    val red = red * 255
    val green = green * 255
    val blue = blue * 255

    val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255
    return luminance > 0.5
}
