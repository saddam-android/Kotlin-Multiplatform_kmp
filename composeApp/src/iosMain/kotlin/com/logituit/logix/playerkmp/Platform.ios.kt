@file:OptIn(ExperimentalForeignApi::class)

package com.logituit.logix.playerkmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import coil3.compose.LocalPlatformContext
import com.logituit.logix.playerkmp.data.model.ContentItem
import com.logituit.logix.playerkmp.util.Constants.MOBILE
import com.logituit.logix.playerkmp.util.Constants.TABLET
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.serialization.json.Json
import org.koin.core.context.stopKoin
import platform.Foundation.NSBundle
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSMutableCharacterSet
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.Foundation.stringByRemovingPercentEncoding
import platform.Foundation.stringWithContentsOfFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIInterfaceOrientationLandscapeLeft
import platform.UIKit.UIInterfaceOrientationLandscapeRight
import platform.UIKit.UIInterfaceOrientationPortrait
import platform.UIKit.UIScreen
import platform.UIKit.UIWindowScene

class IOSPlatform : Platform {
    override val name: PlatformUtils = PlatformUtils.IOS
}

actual fun getPlatform(): Platform = IOSPlatform()

@OptIn(ExperimentalForeignApi::class)
actual fun getScreenWidth(): Int {
    return UIScreen.mainScreen.bounds.useContents { size.width.toInt() }
}

@Composable
actual fun getContext(): Any {
    return LocalPlatformContext.current
}

@Composable
actual fun getDensity(): Float {
    return UIScreen.mainScreen.scale.toFloat()
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun getDeviceConfiguration(): DeviceConfiguration {
    val windowScene = UIApplication.sharedApplication.connectedScenes.firstOrNull() as? UIWindowScene
    val interfaceOrientation = windowScene?.interfaceOrientation

    val screenBounds = UIScreen.mainScreen.bounds.useContents { size }
    val width = screenBounds.width
    val height = screenBounds.height

    val orientation = when (interfaceOrientation) {
        UIInterfaceOrientationPortrait -> Orientation.PORTRAIT

        UIInterfaceOrientationLandscapeRight,
        UIInterfaceOrientationLandscapeLeft -> Orientation.LANDSCAPE

        else -> Orientation.PORTRAIT
    }

    return DeviceConfiguration(
        screenWidth = width.toInt(),
        screenHeight = height.toInt(),
        orientation = orientation
    )
}

actual val getConfiguration: Any
    @Composable get() = Unit

@OptIn(ExperimentalForeignApi::class)
actual fun loadJsonFallback(fileName: String): String? {
    return try {
        val path = NSBundle.mainBundle.pathForResource(fileName, ofType = null) ?: return null
        NSString.stringWithContentsOfFile(path, encoding = NSUTF8StringEncoding, error = null)
    } catch (e: Exception) {
        LogixLogger.d("LogixLog","Error loading JSON: ${e.message}")
        null
    }
}

actual fun parseJson(json: String): List<ContentItem>? {
    return try {
        Json.decodeFromString<List<ContentItem>>(json)
    } catch (e: Exception) {
        LogixLogger.d("Logix","Error parsing JSON: ${e.message}")
        null
    }
}

actual fun stopKoinOnExit() {
    stopKoin()
}

actual fun getYearFromDate(dateString: String?, dateFormat: String): Int {
    return try {
        dateString?.let {
            val formatter = NSDateFormatter()
            formatter.dateFormat = dateFormat
            val date = formatter.dateFromString(it)
            val calendar = NSCalendar.currentCalendar
            date?.let { parsedDate ->
                calendar.component(NSCalendarUnitYear, parsedDate).toInt()
            } ?: -1
        } ?: -1
    } catch (e: Exception) {
        LogixLogger.d("LogixLog","Error parsing date: ${e.message}")
        -1
    }
}

@Composable
actual fun getDrawablePainter(drawableName: String): Painter {
    val image = loadUIImage(drawableName)
        ?: throw IllegalArgumentException("Image not found for iOS: $drawableName")
    return BitmapPainter(image as ImageBitmap)
}

private fun loadUIImage(name: String): UIImage? {
    // Load from Assets.xcassets
    return UIImage.imageNamed(name)
        ?: NSBundle.mainBundle.pathForResource(name, "png")?.let {
            UIImage.imageWithContentsOfFile(it)
        }
}


@Composable
actual fun getRobotoFontFamily(): FontFamily {
    return FontFamily(
//        Font("Roboto-Thin", FontWeight.Thin),
//        Font("Roboto-ExtraLight", FontWeight.ExtraLight),
//        Font("Roboto-Light", FontWeight.Light),
//        Font("Roboto-Regular", FontWeight.Normal),
//        Font("Roboto-Medium", FontWeight.Medium),
//        Font("Roboto-SemiBold", FontWeight.SemiBold),
//        Font("Roboto-Bold", FontWeight.Bold),
//        Font("Roboto-ExtraBold", FontWeight.ExtraBold),
//        Font("Roboto-Black", FontWeight.Black)
    )
}

@Composable
actual fun shareContent(videoUrl: String) {
    val activityController = UIActivityViewController(listOf(videoUrl), null)
    val controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    controller?.presentViewController(activityController, animated = true, completion = null)
}

@Composable
actual fun getDeviceCategory(): DeviceCategory {
    val scale = UIScreen.mainScreen.scale.toDouble()
    return when {
        scale <= 1.0 -> DeviceCategory.HDPI
        scale <= 2.0 -> DeviceCategory.XHDPI
        scale <= 3.0 -> DeviceCategory.XXHDPI
        else -> DeviceCategory.XXXHDPI
    }
}

actual fun getDeviceType(): String {
    val scale = UIScreen.mainScreen.scale
    return if (scale >= 3.0) TABLET else MOBILE
}

actual val isDebug: Boolean
    get() = NSProcessInfo.processInfo.environment["DEBUG"] == "1"

actual fun urlEncoder(url: String): String {
    val allowed =
        NSMutableCharacterSet.alphanumericCharacterSet().mutableCopy() as NSMutableCharacterSet
    allowed.addCharactersInString("-._~")
    return (url as NSString).stringByAddingPercentEncodingWithAllowedCharacters(allowed) ?: url
}

actual fun urlDecoder(url: String): String {
    return (url as NSString).stringByRemovingPercentEncoding ?: url
}

actual fun parseColor(color: String): Color {
    val cleanHex = color.removePrefix("#")
    if (cleanHex == "00000000") return Color.Transparent
    val int = cleanHex.toLong(16)
    val r = ((int shr 16) and 0xFF).toDouble() / 255.0
    val g = ((int shr 8) and 0xFF).toDouble() / 255.0
    val b = (int and 0xFF).toDouble() / 255.0
    return Color(red = r.toFloat(), green = g.toFloat(), blue = b.toFloat())
}

@Composable
actual fun LoadGifImage(imageUrl: String, modifier: Modifier) {
}