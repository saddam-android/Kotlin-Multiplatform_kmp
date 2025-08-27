package com.logituit.logix.playerkmp.util

import androidx.compose.runtime.Composable
import platform.UIKit.UIApplication
@Composable
actual fun setStatusBarAndNavigationBarColor(colorHex: String, darkIcons: Boolean) {
    val viewController = UIApplication.sharedApplication.keyWindow?.rootViewController
    viewController?.setNeedsStatusBarAppearanceUpdate()
}
