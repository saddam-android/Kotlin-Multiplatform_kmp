package com.logituit.logix.playerkmp.ui.drawerNavigation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

@Composable
actual fun BackHandler(navController: NavController, function: () -> Unit) {
    val isGraphInitialized = remember(navController) {
        try {
            navController.graph
            true
        } catch (e: IllegalStateException) {
            false
        }
    }

    if (!isGraphInitialized) {
        function()
        return
    }

    val homeRoute = remember {
        try {
            navController.graph.startDestinationRoute ?: "home"
        } catch (e: IllegalStateException) {
            "home"
        }
    }

    try {
        val currentDestination = navController.currentBackStackEntry?.destination?.route
        
        if (currentDestination != null && currentDestination != homeRoute) {
            // Navigate back to Home screen
            navController.navigate(homeRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = false // Keep Home in backstack
                }
                launchSingleTop = true
                restoreState = true
            }
        }
        
        function.invoke()
    } catch (e: Exception) {
        function.invoke()
    }
}