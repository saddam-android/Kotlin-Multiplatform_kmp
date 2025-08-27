package com.logituit.logix.playerkmp.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import io.kamel.core.Resource

@Composable
expect fun loadImageResource(data: String): Resource<Painter>