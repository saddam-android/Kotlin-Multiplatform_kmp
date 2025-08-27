package com.logituit.logix.playerkmp.ui.shimmerConfig

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.logituit.logix.playerkmp.getScreenWidth
import com.logituit.logix.playerkmp.parseColor
import com.logituit.logix.playerkmp.ui.theme.CarousalCardCornerRadius
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayCardHorizontalPadding
import com.logituit.logix.playerkmp.ui.theme.CarousalTrayCardVerticalPadding

@Composable
fun ShimmerContentScreen(loading: MutableState<Boolean>) {
    if(loading.value){
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            ShimmerTitle(isVisible = loading.value)
            ShimmerCards(isVisible = loading.value)
        }
    }
}

@Composable
fun CarouselShimmer(loading: MutableState<Boolean>) {
    if(loading.value){
        Column(modifier = Modifier.fillMaxSize()) {
            ShimmerCarouselCards(isVisible = loading.value)
        }
    }

}

@Composable
fun ShimmerCards(isVisible: Boolean) {
    val screenWidth = getScreenWidth().dp
    val cardWidth = (screenWidth - 45.dp) / 3

    Row(
        modifier = Modifier
            .padding(
                horizontal = CarousalTrayCardVerticalPadding,
                vertical = CarousalTrayCardVerticalPadding
            )
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CarousalTrayCardHorizontalPadding),
    ) {
        repeat(3) {
            ShimmerPlaceHolder(
                modifier = Modifier
                    .width(cardWidth)
                    .aspectRatio(3 / 4f),
                shimmerConfig = CommonShimmerConfiguration(
                    shape = RoundedCornerShape(CarousalCardCornerRadius),
                    visible = isVisible
                )
            )
        }
    }
}

@Composable
fun ShimmerPlaceHolder(
    modifier: Modifier = Modifier,
    shimmerConfig: CommonShimmerConfiguration = CommonShimmerConfiguration()
) {
    if (shimmerConfig.visible) {
        val transition = rememberInfiniteTransition()
        val shimmerTranslateAnim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1000f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = shimmerConfig.shimmerDurationMillis, easing = LinearEasing),
            )
        )

        val brush = Brush.linearGradient(
            colors = listOf(
                shimmerConfig.color,
                shimmerConfig.highlightColor,
                shimmerConfig.color
            ),
            start = Offset.Zero,
            end = Offset(x = shimmerTranslateAnim, y = shimmerTranslateAnim)
        )
        Box(
            modifier = modifier
                .clip(shimmerConfig.shape)
                .background(brush, shimmerConfig.shape)
        )
    }
}


@Composable
fun ShimmerTitle(widthPercentage: Float = 0.5f, isVisible: Boolean) {
    val screenWidth = getScreenWidth().dp
    val shimmerWidth = screenWidth * widthPercentage

    ShimmerPlaceHolder(
        modifier = Modifier
            .padding(start = 16.dp, top = 32.dp, bottom = 8.dp)
            .width(shimmerWidth)
            .height(24.dp),
        shimmerConfig = CommonShimmerConfiguration(
            shape = RoundedCornerShape(8.dp),
            visible = isVisible
        )
    )
}

@Composable
fun ShimmerCarouselCards(isVisible: Boolean) {
    ShimmerPlaceHolder(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 24.dp)
            .aspectRatio(16 / 9f),
        shimmerConfig = CommonShimmerConfiguration(
            shape = RoundedCornerShape(0.dp),
            visible = isVisible
        )
    )

}

data class CommonShimmerConfiguration(
    val visible: Boolean = false,
    val color: Color = parseColor("#262927").copy(alpha = 0.5f),
    val shape: Shape = RoundedCornerShape(8.dp),
    val highlightColor: Color = parseColor("#262927").copy(alpha = 0.8f),
    val shimmerDurationMillis: Int = 2000,
    val placeholderFadeTransitionSpec: @Composable Transition.Segment<Boolean>.() -> FiniteAnimationSpec<Float> =
        { spring() },
    val contentFadeTransitionSpec: @Composable Transition.Segment<Boolean>.() -> FiniteAnimationSpec<Float> =
        { spring() },
)
