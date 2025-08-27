package com.logituit.logix.playerkmp

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.widget.ImageView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import com.bumptech.glide.Glide
import com.logituit.logix.playerkmp.data.model.ContentItem
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.MOBILE
import com.logituit.logix.playerkmp.util.Constants.TABLET
import kotlinx.serialization.json.Json
import org.koin.core.context.stopKoin
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.min


private lateinit var appContext: Context

class AndroidPlatform : Platform {
    override val name: PlatformUtils = PlatformUtils.ANDROID
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun getScreenWidth(): Int {
    return (Resources.getSystem().displayMetrics.widthPixels / Resources.getSystem().displayMetrics.density).toInt()
}

fun initContext(context: Context) {
    appContext = context.applicationContext
}

@Composable
actual fun getContext(): Any {
    return LocalContext.current
}

@Composable
actual fun getDensity(): Float {
    return LocalContext.current.resources.displayMetrics.density
}

@Composable
actual fun getDeviceConfiguration(): DeviceConfiguration {
    val configuration = LocalConfiguration.current
    return DeviceConfiguration(
        screenWidth = configuration.screenWidthDp,
        screenHeight = configuration.screenHeightDp,
        orientation = if (Resources.getSystem().configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            Orientation.LANDSCAPE
        } else {
            Orientation.PORTRAIT
        }
    )
}

actual val getConfiguration: Any
    @Composable get() = LocalConfiguration.current


actual fun loadJsonFallback(fileName: String): String? {
    return try {
        val context: Context = appContext
        context.assets.open("files/$fileName").bufferedReader().use { it.readText() }
    } catch (e: Exception) {
        LogixLogger.d("LogixLog","Error loading JSON file: ${e.message}")
        null
    }
}


actual fun parseJson(json: String): List<ContentItem>? {
    return try {
        Json.decodeFromString<List<ContentItem>>(json)
    } catch (e: Exception) {
        LogixLogger.d("LogixLog","Error parsing JSON: ${e.message}")
        null
    }
}

actual fun stopKoinOnExit() {
    stopKoin()
}

actual fun getYearFromDate(dateString: String?, dateFormat: String): Int {
    val formatter = SimpleDateFormat(dateFormat, Locale.getDefault())
    return try {
        dateString?.let {
            val date = formatter.parse(it)
            val calendar = Calendar.getInstance()
            date?.let { parsedDate -> calendar.time = parsedDate }
            calendar.get(Calendar.YEAR)
        } ?: -1
    } catch (e: Exception) {
        LogixLogger.d("LogixLog","Error parsing date: ${e.message}")
        -1
    }
}

@Composable
actual fun getDrawablePainter(drawableName: String): Painter {
    val context = LocalContext.current
    val resourceId = getDrawableIdByName(context, drawableName)
        ?: throw IllegalArgumentException("Drawable not found: $drawableName")
    return painterResource(id = resourceId)
}

fun getDrawableIdByName(context: Context, name: String): Int? {
    val resourceId = context.resources.getIdentifier(name, "drawable", context.packageName)
    return if (resourceId != 0) resourceId else null
}

@Composable
actual fun getRobotoFontFamily(): FontFamily {
    return FontFamily(
        Font(R.font.roboto_thin, FontWeight.Thin),
        Font(R.font.roboto_extra_light, FontWeight.ExtraLight),
        Font(R.font.roboto_light, FontWeight.Light),
        Font(R.font.roboto_regular, FontWeight.Normal),
        Font(R.font.roboto_medium, FontWeight.Medium),
        Font(R.font.roboto_semi_bold, FontWeight.SemiBold),
        Font(R.font.roboto_bold, FontWeight.Bold),
        Font(R.font.roboto_extra_bold, FontWeight.ExtraBold),
        Font(R.font.roboto_black, FontWeight.Black)
    )
}

@Composable
actual fun shareContent(videoUrl: String) {
    val context = LocalContext.current
    val shareText = "${Constants.SecondaryActionsClickMessage.SHARE_MESSAGE}$videoUrl"
    val shareIntent = Intent.createChooser(Intent().apply {
        action = Intent.ACTION_SEND
        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }, "Sharing text")
    context.startActivity(shareIntent)
}

@Composable
actual fun getDeviceCategory(): DeviceCategory {

    val metrics = Resources.getSystem().displayMetrics
    val minDp = min(
        metrics.widthPixels / metrics.density,
        metrics.heightPixels / metrics.density
    )

    return when {
        minDp < 360 -> DeviceCategory.HDPI
        minDp < 420 -> DeviceCategory.XHDPI
        minDp < 680 -> DeviceCategory.XXHDPI
        minDp <= 800 -> DeviceCategory.XXXHDPI
        else -> DeviceCategory.XXXHDPI
    }
}

actual fun getDeviceType(): String {
    val metrics = Resources.getSystem().displayMetrics
    val minDp = min(
        metrics.widthPixels / metrics.density,
        metrics.heightPixels / metrics.density
    )
    return if (minDp <= 600) MOBILE else TABLET
}

actual val isDebug: Boolean
    get() = BuildConfig.DEBUG

actual fun urlEncoder(url: String): String {
    return URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
}

actual fun urlDecoder(url: String): String {
    return URLDecoder.decode(url, StandardCharsets.UTF_8.toString())
}

actual fun parseColor(color: String): Color {
    return Color(color.toColorInt())
}

@Composable
actual fun LoadGifImage(imageUrl: String, modifier: Modifier) {
    AndroidView(
        factory = { context ->
            ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                Glide.with(context)
                    .asGif()
                    .load(imageUrl)
                    .into(this)
            }
        },
        modifier = modifier
    )
}