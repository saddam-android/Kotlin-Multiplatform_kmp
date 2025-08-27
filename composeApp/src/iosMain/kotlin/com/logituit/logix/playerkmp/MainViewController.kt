package com.logituit.logix.playerkmp

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    LogixPlayerApp.initialize()
    return ComposeUIViewController {
        SplashScreen()
    }
}
