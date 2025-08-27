package com.logituit.logix.playerkmp.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import io.kamel.core.Resource
import io.kamel.core.utils.File
import io.kamel.image.asyncPainterResource

@Composable // Android
actual fun loadImageResource(data: String): Resource<Painter> {
    return asyncPainterResource(data = File(data))
}