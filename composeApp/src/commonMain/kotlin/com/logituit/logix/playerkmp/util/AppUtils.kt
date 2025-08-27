package com.logituit.logix.playerkmp.util

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.logituit.logix.playerkmp.PlatformUtils
import com.logituit.logix.playerkmp.data.model.ContentItem
import com.logituit.logix.playerkmp.data.model.ContentType
import com.logituit.logix.playerkmp.data.model.FilterContentByType
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.data.model.RailCast
import com.logituit.logix.playerkmp.data.model.RailModel
import com.logituit.logix.playerkmp.data.model.RailType
import com.logituit.logix.playerkmp.getDeviceConfiguration
import com.logituit.logix.playerkmp.getDeviceType
import com.logituit.logix.playerkmp.getPlatform
import com.logituit.logix.playerkmp.getScreenWidth
import com.logituit.logix.playerkmp.util.Constants.Api.LANDSCAPE_IMAGE_TYPE
import com.logituit.logix.playerkmp.util.Constants.Api.PORTRAIT_IMAGE_TYPE
import com.logituit.logix.playerkmp.util.Constants.Api.SQUARE_IMAGE_TYPE
import com.logituit.logix.playerkmp.util.Constants.MOBILE
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.live_icons
import logixplayerkmp.composeapp.generated.resources.play_icon_logituit
import logixplayerkmp.composeapp.generated.resources.share_icon

object AppUtils {
    fun getCardsFromCarouselContentResponse(
        domainModel: List<ContentItem>?,
        trayModel: RailModel? = null
    ): List<RailCardData> {
        return domainModel?.mapIndexed { index, item ->
            getCardDataFromCarouselResponseItemDomainModel(
                asset = item,
                trayModel,
                index
            )
        } ?: listOf()
    }

    fun getColumnCount(trayType: String?): Int {
        return when (trayType) {
            RailType.PORTRAIT_3_4, RailType.PORTRAIT_NUMBERED_3_4 -> Constants.THREE_COLUMNS
            RailType.CAROUSEL_16_9, RailType.LANDSCAPE_NORMAL_BARE, RailType.LANDSCAPE_BARE_SMALL -> Constants.TWO_COLUMNS
            else -> Constants.TWO_COLUMNS
        }
    }

    fun getImageAspectRatio(trayType: String?): String {
        return when (trayType) {
            RailType.PORTRAIT_3_4, RailType.PORTRAIT_NUMBERED_3_4 -> Constants.ASPECT_RATIO_3_4
            else -> Constants.ASPECT_RATIO_16_9
        }
    }

    fun getCardAspectRatio(trayType: String?): String {
        return when (trayType) {
            RailType.PORTRAIT_3_4, RailType.PORTRAIT_NUMBERED_3_4 -> Constants.ASPECT_RATIO_3_4
            else -> Constants.ASPECT_RATIO_16_9
        }
    }

    fun getSectionDisplayName(sectionName: String): String {
        return sectionName.split("_")
            .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
    }

    fun getAspectRatioForLayout(layout: String): Float = when (layout) {
        RailType.PORTRAIT_3_4, RailType.PORTRAIT_NUMBERED_3_4 -> 0.66f
        RailType.CAROUSEL_16_9, RailType.LANDSCAPE_NORMAL_BARE, RailType.LANDSCAPE_BARE_SMALL, RailType.BRANDED_16_9 -> 16f / 9f
        RailType.ROUNDED_1_1, RailType.CIRCULAR_1_1 -> 1f
        RailType.GRID_2X2_1X1, RailType.HIGHLIGHT_TRAY_1X2, RailType.HIGHLIGHT_TRAY_2X1 -> 1f
        else -> 1f
    }

    fun getCardCountForLayout(layout: String, deviceType: String = MOBILE): Float = when (layout) {
        RailType.PORTRAIT_3_4, RailType.PORTRAIT_NUMBERED_3_4, RailType.LANDSCAPE_BARE_SMALL, RailType.PORTRAIT_NUMBERED_3_4, RailType.ROUNDED_1_1, RailType.CIRCULAR_1_1 -> 3.1f
        RailType.CAROUSEL_16_9, RailType.LANDSCAPE_NORMAL_BARE, RailType.BRANDED_16_9 -> 2.1f
        RailType.GRID_2X2_1X1, RailType.HIGHLIGHT_TRAY_1X2, RailType.HIGHLIGHT_TRAY_2X1 -> if (deviceType == MOBILE) 2.6f else 4.1f
        else -> 1.1f
    }


}

@Composable
fun rememberWindowSize(): IntSize {
    return IntSize(getDeviceConfiguration().screenWidth, getDeviceConfiguration().screenHeight)
}

@Composable
fun rememberDeviceType(): String {
    val configuration = getDeviceConfiguration()
    return remember(configuration) { getDeviceType() }
}

fun Modifier.getCardSizeByAspectRatio(
    aspectRatio: Float,
    noOfCards: Float,
    sideMargin: Int,
    itemSpacing: Int
) = composed {
    val screenWidth = if (getPlatform().name == PlatformUtils.ANDROID) {
        rememberWindowSize().width
    } else {
        getScreenWidth()
    }
    val cardWidth = getCardWidth(
        screenWidth = screenWidth,
        noOfCards = noOfCards,
        sideMargin = sideMargin,
        itemSpacing = itemSpacing
    )
    this
        .width(cardWidth.dp)
        .aspectRatio(aspectRatio)
}

fun Modifier.getBigCardSizeByAspectRatio(
    aspectRatio: Float,
    noOfCards: Float,
    sideMargin: Int, itemSpacing: Int,
    isBigCard: Boolean = false,
    railLayout: String = ""
) = composed {

    val screenWidth = if (getPlatform().name == PlatformUtils.ANDROID) {
        rememberWindowSize().width
    } else {
        getScreenWidth()
    }
    val newCards = if (isBigCard) noOfCards / 2 else noOfCards
    var cardWidth = getCardWidth(
        screenWidth = screenWidth,
        noOfCards = newCards,
        sideMargin = sideMargin,
        itemSpacing = itemSpacing
    )
    if (isBigCard) {
        cardWidth = if (railLayout == RailType.HIGHLIGHT_TRAY_2X1) {
            (cardWidth / 2) + (itemSpacing / 4)
        } else {
            (cardWidth / 2)
        }
    }

    this
        .width(cardWidth.dp).aspectRatio(
            if (isBigCard) aspectRatio / 2 else aspectRatio
        )
}

private fun getCardWidth(screenWidth: Int, noOfCards: Float, sideMargin: Int = 0, itemSpacing: Int = 0): Int =
    screenWidth.minus(noOfSideMargin(noOfCards) * sideMargin).
    minus(itemSpacing* (noOfCards).toInt()).div(noOfCards).toInt()

private fun noOfSideMargin(noOfCards: Float) =
    if(noOfCards > 1.0f) 1 else 2

fun getCardDataFromCarouselResponseItemDomainModel(
    asset: ContentItem,
    trayModel: RailModel?,
    index: Int,
): RailCardData {
    val overlayImageUrl = if (trayModel?.railLayout == RailType.MAST_HEAD) {
        Res.drawable.play_icon_logituit
    } else {
        Res.drawable.play_icon_logituit
    }

    val commonImageUrl = asset.images.firstOrNull()?.imageLink
    val cardImageUrl = if (trayModel?.railLayout != RailType.MAST_HEAD) {
        asset.images.firstOrNull {
            it.type == trayModel?.railLayout
        }?.imageLink
    } else {
        commonImageUrl
    }

    val portraitImage =
        asset.images.firstOrNull { it.type == PORTRAIT_IMAGE_TYPE }?.imageLink ?: commonImageUrl
    val landscapeImage =
        asset.images.firstOrNull { it.type == LANDSCAPE_IMAGE_TYPE }?.imageLink ?: commonImageUrl
    val squareImage =
        asset.images.firstOrNull { it.type == SQUARE_IMAGE_TYPE }?.imageLink ?: commonImageUrl

    return RailCardData(
        id = asset.id,
        cardTitle = asset.title,
        cardDescription = asset.description ?: "",
        cardImageUrl = cardImageUrl ?:"",
        portraitImage = portraitImage ?: "",
        landscapeImage = landscapeImage ?: "",
        squareImage = squareImage ?: "",
        cardRank = if (trayModel?.railLayout == RailType.PORTRAIT_NUMBERED_3_4) index.inc() else 0,
        contentId = asset.contentId ?: "",
        contentType = ContentType(
            id = asset.contentType?.id,
            name = asset.contentType?.name,
            displayName = asset.contentType?.displayName
        ),
        subContentType = ContentType(
            id = asset.subContentType?.id,
            name = asset.subContentType?.name,
            displayName = asset.subContentType?.displayName
        ),
        liveIconUrl = if (asset.contentType?.name == "live") Res.drawable.live_icons else Res.drawable.share_icon,
        overLayImageUrl = overlayImageUrl,
        displayTagText = asset.displayTags.firstOrNull()?.displayName ?: "",
        cast = asset.cast.map {
            RailCast(
                id = it.id,
                name = it.name,
                displayName = it.displayName
            )
        },
        genre = asset.genre.map {
            RailCast(
                id = it.id,
                name = it.name,
                displayName = it.displayName
            )
        },
        filterContentByType = asset.filterContentByType.map {
            FilterContentByType(
                filterType = it.filterType,
                name = it.name,
                displayName = it.displayName
            )
        }
    )
}


 fun String.toAspectRatio(): Float {
    val parts = this.split("x",)
    return if (parts.size == 2) {
        parts[0].toFloat() / parts[1].toFloat()
    } else {
        this.toFloat()
    }
}

