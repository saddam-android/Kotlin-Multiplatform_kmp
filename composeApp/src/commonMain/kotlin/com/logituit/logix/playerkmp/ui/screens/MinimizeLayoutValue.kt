package com.logituit.logix.playerkmp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeProgress
import androidx.compose.material.SwipeableDefaults
import androidx.compose.material.SwipeableState
import androidx.compose.material.swipeable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import co.touchlab.kermit.Logger
import com.logituit.logix.playerkmp.getDeviceConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs
import kotlin.math.max


enum class MinimizeLayoutValue(value: Int) {
    Expanded(1), Minimized(0),
}


@Stable
@OptIn(ExperimentalMaterialApi::class)
class MinimizeLayoutState(
    initialValue: MinimizeLayoutValue,
    animationSpec: AnimationSpec<Float> = SwipeableDefaults.AnimationSpec,
    confirmStateChange: (MinimizeLayoutValue) -> Boolean = { true },
    initialHidden: Boolean = true,
) : SwipeableState<MinimizeLayoutValue>(
    initialValue = initialValue,
    animationSpec = animationSpec,
    confirmStateChange = confirmStateChange,
) {
    internal val hiddenOffset = Animatable(if (initialHidden) 1f else 0f)

    suspend fun expand() {
        hiddenOffset.snapTo(0f)
        animateTo(MinimizeLayoutValue.Expanded)
    }

    suspend fun landscapeMode() {
    }

    suspend fun minimize() {
        hiddenOffset.snapTo(0f)
        animateTo(MinimizeLayoutValue.Minimized)
    }

    suspend fun hide() {
        hiddenOffset.animateTo(1f)
    }

    val swipeProgress: SwipeProgress<MinimizeLayoutValue>
        get() = runCatching { progress }.getOrElse {
            SwipeProgress(
                MinimizeLayoutValue.Expanded,
                MinimizeLayoutValue.Expanded,
                1f,
            )
        }

    companion object {
        fun Saver(
            animationSpec: AnimationSpec<Float>,
            confirmStateChange: (MinimizeLayoutValue) -> Boolean,
        ): Saver<MinimizeLayoutState, *> = Saver(
            save = { it.currentValue },
            restore = {
                MinimizeLayoutState(
                    initialValue = it,
                    animationSpec = animationSpec,
                    confirmStateChange = confirmStateChange,
                )
            },
        )
    }
}

/**
 * Create a [MinimizeLayoutState] and [remember] it.
 *
 * @param initialValue The initial value of the state.
 * @param animationSpec The default animation that will be used to animate to a new state.
 * @param confirmStateChange Optional callback invoked to confirm or veto a pending state change.
 */
@Composable
@ExperimentalMaterialApi
fun rememberMinimizeLayoutState(
    initialValue: MinimizeLayoutValue,
    animationSpec: AnimationSpec<Float> = SwipeableDefaults.AnimationSpec,
    confirmStateChange: (MinimizeLayoutValue) -> Boolean = { true },
): MinimizeLayoutState {
    return rememberSaveable(
        saver = MinimizeLayoutState.Saver(
            animationSpec = animationSpec,
            confirmStateChange = confirmStateChange,
        ),
    ) {
        MinimizeLayoutState(
            initialValue = initialValue,
            animationSpec = animationSpec,
            confirmStateChange = confirmStateChange,
        )
    }
}

@Composable
@ExperimentalMaterialApi
fun MinimizeLayout(
    coroutineScope: CoroutineScope,
    minimizableContent: @Composable (swappableModifier: Modifier) -> Unit,
    modifier: Modifier = Modifier,
    minimumHeight: Float = 120f,
    minimizeLayoutState: MinimizeLayoutState = rememberMinimizeLayoutState(MinimizeLayoutValue.Minimized),
    minimizedContentHeight: Density.(Dp) -> Dp = { it / 10 },
    content: @Composable (PaddingValues) -> Unit,
) {

    val lifecycleState = LocalLifecycleOwner.current.lifecycle.observeAsState()
    when (val event = lifecycleState.value) {
        Lifecycle.Event.ON_RESUME -> {
            Logger.d("MinimizeLayout: event resume = $event")
        }

        Lifecycle.Event.ON_PAUSE -> {
            Logger.d("MinimizeLayout: event pause = $event")
        }

        else -> {
            Logger.d("MinimizeLayout: event resume = $event")
        }
    }

    val deviceConfiguration = getDeviceConfiguration()
    var orientation by remember { mutableStateOf(com.logituit.logix.playerkmp.Orientation.PORTRAIT) }

    LaunchedEffect(deviceConfiguration.orientation) {
        snapshotFlow { deviceConfiguration.orientation }.collect { orientation = it }
    }

    val minimizedContentHeightState by rememberUpdatedState(minimizedContentHeight)
    val density = LocalDensity.current

    MinimizeStack(
        modifier = modifier,
        hideOffsetFraction = minimizeLayoutState.hiddenOffset.value,
        minimizableContent = { constraints ->

            val fullHeight = constraints.maxHeight.toFloat().coerceAtLeast(0f)
            Logger.d("fullHeight :$fullHeight ")

            val targetMinimizedHeight = with(density) {
                minimizedContentHeightState(fullHeight.toDp()).toPx()
            }
            val safeMinimizedHeight = targetMinimizedHeight.coerceIn(0f, fullHeight)

            val minimizedHeight by animateFloatAsState(
                targetValue = safeMinimizedHeight,
                label = "",
            )

            Logger.d("MinimizeLayout minimizedHeight :$minimizedHeight ")
            Logger.d("MinimizeLayout fullHeight - minimizedHeight :${fullHeight - minimizedHeight} ")
            var minimizeHeight = fullHeight - minimizedHeight
            LaunchedEffect(deviceConfiguration) {
                snapshotFlow { deviceConfiguration.orientation }.collect { orientation ->
                    minimizeHeight = fullHeight - minimizedHeight
                }
            }
            val anchors = mapOf(
                minimizeHeight to MinimizeLayoutValue.Minimized,
                0f to MinimizeLayoutValue.Expanded,
            )

            var swipeable = Modifier.layoutId("swipeable")
            val swipeOffset = minimizeLayoutState.offset.value
            Logger.d("MinimizeLayout swipeOffset :$swipeOffset ")

            val currentHeight = if (swipeOffset.isNaN()) {
                0f
            } else {
                val safeMaxValue = max(minimizedHeight, fullHeight)
                (fullHeight - swipeOffset).coerceIn(
                    minimizedHeight, safeMaxValue
                )
            }
            Logger.d("MinimizeLayout currentHeight $currentHeight")

            var playerModifier = Modifier.layoutId("Player")



            when (orientation) {
                com.logituit.logix.playerkmp.Orientation.LANDSCAPE -> {
                    playerModifier = playerModifier.then(Modifier.fillMaxSize())
                    swipeable = swipeable.then(Modifier.fillMaxWidth())
                }

                else -> {
                    if (currentHeight == minimizedHeight && minimizeLayoutState.currentValue == MinimizeLayoutValue.Minimized) {
                        val width = with(density) { abs(currentHeight).toDp() * (1.77f) }
                        val height = with(density) { abs(currentHeight).toDp() }
                        playerModifier = playerModifier.then(
                            Modifier.width(width.coerceAtLeast(0.dp))
                                .height(height.coerceAtLeast(0.dp))
                                .padding(start = 8.dp),
                        )
                    } else {
                        playerModifier = playerModifier.then(
                            Modifier.width(with(density) { abs(currentHeight).toDp() * (1.77f) })
                                .height(with(density) { abs(currentHeight).toDp() }),
                        )
                    }
                    swipeable = swipeable.then(
                        Modifier.fillMaxWidth().swipeable(
                            state = minimizeLayoutState,
                            anchors = anchors,
                            orientation = Orientation.Vertical,
                        ),
                    )
                }
            }

            Box(
                modifier = playerModifier,
                contentAlignment = Alignment.Center,
            ) {
                minimizableContent(swipeable)
            }
        },
        content = { bottomPadding ->
            Box(Modifier.fillMaxSize()) {
                content(PaddingValues(bottom = bottomPadding))
            }
        },
    )
}

@Composable
private fun MinimizeStack(
    modifier: Modifier,
    hideOffsetFraction: Float,
    minimizableContent: @Composable (constraints: Constraints) -> Unit,
    content: @Composable (bottomPadding: Dp) -> Unit,
) {
    val density = LocalDensity.current
    SubcomposeLayout(modifier) { constraints ->
        val minimizablePlaceable = subcompose(MinimizeStackSlot.Minimizable) {
            minimizableContent(constraints.copy(minWidth = 0, minHeight = 0))
        }.first().measure(constraints.copy(minWidth = 0, minHeight = 0))

        val animatedHideOffset = (minimizablePlaceable.height * hideOffsetFraction).toInt()

        val mainContentPlaceable = subcompose(MinimizeStackSlot.Main) {
            content(
                with(density) {
                    (minimizablePlaceable.height - animatedHideOffset).coerceAtLeast(0).toDp()
                },
            )
        }.first().measure(constraints.copy(minWidth = 0, minHeight = 0))

        val bottomX = abs(mainContentPlaceable.width - minimizablePlaceable.width)
        val bottomY =
            abs(mainContentPlaceable.height - minimizablePlaceable.height) + animatedHideOffset
        Logger.d(
            "MinimizeLayout mainContentPlaceable >> ${mainContentPlaceable.width} ${mainContentPlaceable.height}"
        )
        Logger.d(
            "MinimizeLayout minimizablePlaceable >> ${minimizablePlaceable.width} ${minimizablePlaceable.height}"
        )
        Logger.d("MinimizeLayout bottom >> $bottomX $bottomY $animatedHideOffset")
        layout(mainContentPlaceable.width, mainContentPlaceable.height) {
            mainContentPlaceable.placeRelative(0, 0)
            minimizablePlaceable.placeRelative(bottomX, bottomY)
        }
    }
}

private enum class MinimizeStackSlot { Minimizable, Main }

@Composable
fun Lifecycle.observeAsState(): State<Lifecycle.Event> {
    val state = remember { mutableStateOf(Lifecycle.Event.ON_ANY) }
    DisposableEffect(this) {
        val observer = LifecycleEventObserver { _, event ->
            state.value = event
        }
        this@observeAsState.addObserver(observer)
        onDispose {
            this@observeAsState.removeObserver(observer)
        }
    }
    return state
}