package com.logituit.logix.playerkmp.data.model

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import com.logituit.logix.playerkmp.parseColor
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys


@OptIn(ExperimentalSerializationApi::class)
@JsonIgnoreUnknownKeys
@Serializable
data class DynamicTheme(
    val themeId: String = "",
    val backgroundColor: List<String> = listOf("#0D0B25", "#0D0B25", "#0D0B25"),
    val appbarBgColor: String = "#00000000",
    val appbarTextColor: String = "#ffffff",
    val menuBgColor: String = "#00000000",
    val menuTextColor: String = "#ffffff",
    val menuSelectedBgColor: String = "#42414f",
    val menuSelectedTextColor: String = "#ffffff",
    val primaryColor: String = "#41404d",
    val primaryTextColor: String = "#ffffff",
    val secondaryColor: String = "#8c89d7",
    val secondaryTextColor: String = "#e8e8eb",
    val typography: TypographyData = TypographyData(fontFamily = "Roboto"),
    val buttonStyle: ButtonStyleData = ButtonStyleData(
        background = "#e69b50",
        cornerRadius = 12
    ),
    val appbarLogo: String = "",
    val appbarLogoGif: String = "",
)


@Composable
fun gradientBrushFromTheme(theme: DynamicTheme?): Brush {
    val colors = theme?.backgroundColor?.mapNotNull { hex ->
        runCatching { parseColor(hex) }.getOrNull()
    }?.takeIf { it.isNotEmpty() } ?: listOf(
        parseColor("#0D0B25"), parseColor("#0D0B25")
    )

    return Brush.linearGradient(colors = colors)
}


@Serializable
data class TypographyData(val fontFamily: String)

@Serializable
data class ButtonStyleData(val background: String, val cornerRadius: Int)

fun DynamicTheme.toLightColorScheme(): ColorScheme {
    return lightColorScheme(
        surface = parseColor(menuBgColor),
        onSurface = parseColor(menuTextColor),
        surfaceVariant = parseColor(menuSelectedBgColor),
        onSurfaceVariant = parseColor(menuSelectedTextColor),
        primary = parseColor(primaryColor),
        onPrimary = parseColor(primaryTextColor),
        secondary = parseColor(secondaryColor),
        onSecondary = parseColor(secondaryTextColor),
        tertiary = parseColor(appbarBgColor),
        onTertiary = parseColor(appbarTextColor)
    )
}

fun DynamicTheme.toDarkColorScheme(): ColorScheme {
    return darkColorScheme(
        surface = parseColor(menuBgColor),
        onSurface = parseColor(menuTextColor),
        surfaceVariant = parseColor(menuSelectedBgColor),
        onSurfaceVariant = parseColor(menuSelectedTextColor),
        primary = parseColor(primaryColor),
        onPrimary = parseColor(primaryTextColor),
        secondary = parseColor(secondaryColor),
        onSecondary = parseColor(secondaryTextColor),
        tertiary = parseColor(appbarBgColor),
        onTertiary = parseColor(appbarTextColor)
    )
}