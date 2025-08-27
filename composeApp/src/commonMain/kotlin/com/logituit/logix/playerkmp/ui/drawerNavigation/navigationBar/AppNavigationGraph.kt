package com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar

import SearchScreen
import UserLogin
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.savedstate.read
import com.logituit.logix.playerkmp.data.model.MenuItem
import com.logituit.logix.playerkmp.data.model.RailType
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.SETTINGS
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.USER_LOGIN
import com.logituit.logix.playerkmp.ui.screen.MobileHomeScreen
import com.logituit.logix.playerkmp.ui.screen.SettingsUiScreen
import com.logituit.logix.playerkmp.ui.screen.ViewMoreScreen
import com.logituit.logix.playerkmp.ui.screens.player.PlayerDetailsPage
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.NavArgs
import org.koin.compose.koinInject


@Composable
fun AppNavigationGraph(
    startDestination: String,
    screenList: List<MenuItem>
) {
   val navigationManager = koinInject<NavigationManager> ()
    navigationManager.navHostController?.let {
        NavHost(it, startDestination = startDestination) {
            // Add all screens dynamically, including home
            screenList.forEach { screen ->
                composable(screen.details.name) {
                    MobileHomeScreen(screen.details)
                }
            }

            // Always include details screen
            composable(
                route = Screen.DetailsScreen.route,
                arguments = Screen.DetailsScreen.navArguments
            ) { backStackEntry ->
                val trayTypeArg =
                    backStackEntry.arguments?.read { getStringOrNull(NavArgs.TRAY_TYPE) } ?: RailType.PORTRAIT_3_4
                val trayNameArg =
                    backStackEntry.arguments?.read { getStringOrNull(NavArgs.TRAY_NAME) } ?: Constants.Sections.BOLLYWOOD_MOVIES
                val apiPathArg =
                    backStackEntry.arguments?.read { getStringOrNull(NavArgs.CONTENT_TYPE) } ?: ""
                ViewMoreScreen(
                    trayType = trayTypeArg,
                    trayName = trayNameArg,
                    apiPath = apiPathArg
                )
            }

            composable(
                route = Screen.PlayerDetailsScreen.route,
                arguments = Screen.PlayerDetailsScreen.navArguments
            ) { backStackEntry ->
                PlayerDetailsPage(
                    contentId = backStackEntry.arguments?.read {getStringOrNull(NavArgs.CONTENT_ID)}
                        ?: Constants.DUMMY_CONTENT_ID,
                )
            }

            composable(
                route = Screen.SearchScreen.route
            ) {
                SearchScreen()
            }

            composable(USER_LOGIN) {
                UserLogin()
            }

            composable(SETTINGS){
                SettingsUiScreen()
            }
        }

    }
}


sealed class Screen(
    val route: String = "", val navArguments: List<NamedNavArgument> = emptyList()
) {
    data object DetailsScreen : Screen(route = NavRoutes.DETAILS)
    data object PlayerDetailsScreen : Screen(route = NavRoutes.PLAYER_DETAILS)
    data object SearchScreen : Screen(route = NavRoutes.SEARCH)
    data object UserLogin : Screen(route = NavRoutes.USER_LOGIN)
}

object NavRoutes {
    const val DETAILS = "details/{trayType}/{trayName}/{contentType}"
    const val PLAYER_DETAILS = "playerDetails/{contentId}/{trayName}/{contentTitle}"
    const val SEARCH = "search"
    const val USER_LOGIN = "userLogin"
    const val SETTINGS = "settings"
}