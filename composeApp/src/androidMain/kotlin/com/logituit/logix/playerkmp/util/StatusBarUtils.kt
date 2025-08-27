package com.logituit.logix.playerkmp.util

import android.app.Activity
import android.graphics.Color
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
@Composable
actual fun setStatusBarAndNavigationBarColor(colorHex: String, darkIcons: Boolean) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return
    val window = activity.window ?: return
    window.statusBarColor = Color.TRANSPARENT
    window.navigationBarColor = Color.TRANSPARENT
    WindowCompat.setDecorFitsSystemWindows(window, false)
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.isAppearanceLightStatusBars = darkIcons
}

