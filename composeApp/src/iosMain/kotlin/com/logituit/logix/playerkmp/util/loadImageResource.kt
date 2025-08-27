package com.logituit.logix.playerkmp.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import io.kamel.core.Resource
import io.kamel.image.asyncPainterResource
import platform.Foundation.NSURL

@Composable // iOS
actual fun loadImageResource(data: String): Resource<Painter> {
    val nsUrl = NSURL.fileURLWithPath(data)
    return asyncPainterResource(data = nsUrl)
}