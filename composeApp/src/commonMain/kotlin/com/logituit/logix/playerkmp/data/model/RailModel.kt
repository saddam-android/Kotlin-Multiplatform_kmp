package com.logituit.logix.playerkmp.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.logituit.logix.playerkmp.util.Constants.Api.DEFAULT_PAGE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.jetbrains.compose.resources.DrawableResource

@Serializable
class RailModel(
    val railID: String,
    val railLayout: String,
    val contentApiPath: String,
    val railTitle: String,
    val railDisplayTitle: String,
    val railDescription: String? = null,
    val contentUrlPath: String,
    var currentPage: Int = DEFAULT_PAGE,
    var totalPages: Int = Int.MAX_VALUE,
    var isLoading: Boolean = false,
    var showTrayTitle: Boolean = true,
    var showMore: Boolean = true,
    var bgImageId: List<BgImageId>? = null,
    ) {
    @Transient
    var railListAssetFlow: MutableStateFlow<NonPagingListState> =
        MutableStateFlow(NonPagingListState.Loading)
}

sealed class NonPagingListState {
    data object Loading : NonPagingListState()
    data class Error(val errorMessage: String) : NonPagingListState()
    data class Success(val response: RailCardResponse) : NonPagingListState()
}

data class RailCardResponse(
    val actionPath: String? = "",
    val data: List<RailCardData>
)


data class RailCardData(
    val id: Int,
    val contentId: String,
    val cardTitle: String,
    val cardDescription: String,
    val cardImageUrl: String,
    val portraitImage: String,
    val landscapeImage: String,
    val squareImage: String,
    val liveIconUrl: DrawableResource,
    val cardBorder: BorderStrokeItem? = null,
    val cardAspectRatio: Float = 16.9f,
    val cardRank: Int = 0,
    val contentType: ContentType,
    val subContentType: ContentType,
    val overLayImageUrl: DrawableResource,
    val displayTagText: String,
    val cast: List<RailCast>,
    val genre: List<RailCast>,
    val filterContentByType: List<FilterContentByType>
)

data class RailCast(
    val id: String? = null,
    val name: String? = null,
    val displayName: String? = null,
)

data class BorderStrokeItem(
    val borderWidth: Dp = 2.dp,
    val borderStrokeColor: Color = Color.DarkGray,
    val borderStrokeRadius: Dp = 5.dp
)

data class MultiCam(
    val contentId: String,
    val cardTitle: String,
    val image: String,
)

data class PaddingConfig(
    val start: Dp,
    val bottom: Dp
)

data class PaddingValues(
    val startPortrait: Dp,
    val startLandscape: Dp,
    val startMultiCam: Dp,
    val bottomPortrait: Dp,
    val bottomLandscape: Dp,
    val bottomMultiCam: Dp
)

@Serializable
data class BgImageId(
    val type: String? = "",
    val profile: String? = "",
    val imageLink: String? = "",
    val layoutType: String? = ""
)

@Serializable
data class FilterContentByType(
    val filterType: String? = "",
    val name: String? = "",
    val displayName: String? = "",
)




