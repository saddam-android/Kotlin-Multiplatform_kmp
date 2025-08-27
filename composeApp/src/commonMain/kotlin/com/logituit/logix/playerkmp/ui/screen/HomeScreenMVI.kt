package com.logituit.logix.playerkmp.ui.screen

import androidx.navigation.NavHostController
import com.logituit.logix.playerkmp.data.model.Carousel
import com.logituit.logix.playerkmp.data.model.RailCardData

class HomeScreenMVI {
    sealed class HomeScreenEvent {
        //data class FetchCarouselGroup(val carouselGroupName: String) : HomeScreenEvent()
         data object ClosePlayer : HomeScreenEvent()
         data object ExpandPlayer : HomeScreenEvent()
         data object MinimizedPlayer : HomeScreenEvent()
    }

    data class HomeScreenState(
        val isLoading: Boolean = false,
        val carouselsTraySuccess: List<Carousel>? = null,
        val error: String? = null
    )

    sealed class HomeEffect {
        data class CarouselClicked(
            val trayType: String?,
            val trayName: String?,
            val contentID: String?,
            val cardData: RailCardData
        ) : HomeEffect()

        data class ViewMoreClicked(
            val trayTitle: String?,
            val trayType: String?,
            val trayName: String?,
            val carouselType: String?,
            val navHostController: NavHostController,
        ) : HomeEffect()
    }

    sealed class PlayerState {
        data object NoAsset : PlayerState()

        data class PlayAsset(
            val contentId: String
        ) : PlayerState()
    }
}
