package com.logituit.logix.playerkmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import com.logituit.logix.playerkmp.data.model.ContentItem

interface Platform {
    val name: PlatformUtils
}

expect val isDebug: Boolean

expect fun getPlatform(): Platform

expect fun getScreenWidth(): Int

@Composable
expect fun getContext(): Any

@Composable
expect fun getDensity(): Float


data class DeviceConfiguration(
    val screenWidth: Int,
    val screenHeight: Int,
    val orientation: Orientation
)

enum class Orientation {
    PORTRAIT,
    LANDSCAPE
}

@Composable
expect fun getDeviceConfiguration(): DeviceConfiguration


expect val getConfiguration: Any

expect fun loadJsonFallback(fileName: String): String?

expect fun parseJson(json: String): List<ContentItem>?

expect fun stopKoinOnExit()

expect fun getYearFromDate(dateString: String?, dateFormat: String = "yyyy-MM-dd"): Int

@Composable
expect fun getDrawablePainter(drawableName: String): Painter

@Composable
expect fun getRobotoFontFamily(): FontFamily

enum class PlatformUtils {
    ANDROID,
    IOS
}
@Composable
expect fun shareContent(videoUrl: String)

enum class DeviceCategory {
    HDPI, XHDPI, XXHDPI, XXXHDPI
}

@Composable
expect fun getDeviceCategory(): DeviceCategory

expect fun getDeviceType(): String

expect fun urlEncoder(url: String): String

expect fun urlDecoder(url: String): String

expect fun parseColor(color: String): androidx.compose.ui.graphics.Color

@Composable
expect fun LoadGifImage(imageUrl: String, modifier: Modifier = Modifier)