package com.logituit.logix.playerkmp.ui.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.logituit.logix.playerkmp.data.model.MultiCam
import com.logituit.logix.playerkmp.data.model.RailCardData
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CARD_IMAGE_URL
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CONTENT_ID
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TRAY_NAME
import logixplayerkmp.composeapp.generated.resources.Res
import logixplayerkmp.composeapp.generated.resources.gradient
import org.jetbrains.compose.resources.painterResource

@Composable
fun MultiCam(
    mobileHomeViewModel: MobileHomeViewModel,
    navigationManager: NavigationManager,
    playerDetailsViewModel: PlayerDetailsViewModel,
    showMultiCam: Boolean,
    currentPlayingItem: RailCardData?,
) {
    val multiCamSelectedId by playerDetailsViewModel.multiCamSelectedId.collectAsStateWithLifecycle()
    val multiCamData = listOf(
        MultiCam(
            "pT3lkwkH7L",
            "",
            "https://logix-cms-content.s3.ap-south-1.amazonaws.com/content/actual/pT3lkwkH7L/image/f67a49653a93418b481e.jpg"
        ), MultiCam(
            "cXHhJSulrY",
            "",
            "https://logix-cms-content.s3.ap-south-1.amazonaws.com/content/actual/cXHhJSulrY/image/65586f065b7abbcab01a.jpg"
        ),  MultiCam(
            "zvwSJaKzE6",
            "",
            "https://logix-cms-content.s3.ap-south-1.amazonaws.com/content/actual/zvwSJaKzE6/image/f13acb26f4c93b8fcb66.jpg",
        )
    )
    LazyColumn(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).defaultMinSize(1.dp, 1.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(multiCamData.size) { index ->
            val item = multiCamData[index]

            val isSelected = if (multiCamSelectedId.isNullOrBlank()) {
                currentPlayingItem?.contentId == item.contentId
            } else {
                multiCamSelectedId == item.contentId
            }

            Box(
                modifier = Modifier.width(200.dp).height(110.dp).clip(RoundedCornerShape(2.dp))
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(2.dp)
                    ).clickable {
                        navigationManager.navHostController?.currentBackStackEntry?.savedStateHandle?.apply {
                            set(CARD_IMAGE_URL, item.image)
                            set(CONTENT_ID, item.contentId)
                            set(TRAY_NAME, "Latest Hindi Movies")
                            set(TITLE, item.cardTitle)
                        }

                        if (Constants.IS_MINI_PLAYER_ENABLED) {
                            item.contentId.let { mobileHomeViewModel.playVideo(it) }
                        } else {
                            playerDetailsViewModel.resetPlayerDetailsData()
                            navigationManager.navigate(
                                route = "playerDetails/${item.contentId}/${item.cardTitle}/${item.cardTitle}"
                            )
                        }
                    }) {
                AsyncImage(
                    model = item.image,
                    contentDescription = "",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    placeholder = painterResource(Res.drawable.gradient)
                )
                Text(
                    text = item.cardTitle,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.BottomCenter).background(
                        color = Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(8.dp)
                    ).padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}