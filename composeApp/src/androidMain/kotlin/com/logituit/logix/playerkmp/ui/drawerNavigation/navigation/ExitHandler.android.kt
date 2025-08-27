package com.logituit.logix.playerkmp.ui.drawerNavigation.navigation

import androidx.activity.ComponentActivity


actual fun exitApp(context: Any?) {
    (context as? ComponentActivity)?.finish()
}