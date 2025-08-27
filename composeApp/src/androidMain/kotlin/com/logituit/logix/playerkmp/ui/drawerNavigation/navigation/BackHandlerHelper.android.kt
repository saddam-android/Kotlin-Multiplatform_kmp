package com.logituit.logix.playerkmp.ui.drawerNavigation.navigation

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.util.Constants
import org.koin.compose.koinInject
import kotlin.system.exitProcess


@Composable
actual fun BackHandler(navController: NavController, function: () -> Unit) {
    val context = LocalContext.current
    var backPressTime by remember { mutableStateOf(0L) }
    val playerDetailsViewModel = koinInject<PlayerDetailsViewModel>()

    BackHandler {
        val currentDestination = navController.currentBackStackEntry?.destination?.route
        val homeRoute = navController.graph.startDestinationRoute ?: "home"
        if (Constants.IS_MINI_PLAYER_ENABLED && playerDetailsViewModel.homeToolBarVisibility.value.not()) {
            playerDetailsViewModel.isPlayerMinimize.value = true
        } else if (currentDestination != homeRoute) {
            navController.popBackStack()
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - backPressTime < 2000) {
                (context as? Activity)?.apply {
                    finishAffinity()
                    exitProcess(0)
                }
            } else {
                Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                backPressTime = currentTime
            }
        }

        function()
    }
}



