package com.logituit.logix.playerkmp.manager

import androidx.navigation.NavHostController
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.MenuResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class  NavigationManager {

    // initialing navHostController here because it accessible from composable only .
    // only one time initialization is required
    var navHostController: NavHostController? = null
    fun setNavController(navHostController: NavHostController) {
        this.navHostController = navHostController
    }

    private val _menuItemResponse: MutableStateFlow<MenuResponse?> = MutableStateFlow(null)
    val menuItemResponse = _menuItemResponse.asStateFlow()

    /**
     * navigate to different routes and popBackstack if required
     * route Navigate based on route
     * popUpToRoute : popUpTo Route required if want to navigate to a specific route and clearing all backstack entries
     * isInclusive : inclusive is for handling popUpTo route itself if we want to clear it self from back stack
     * inclusive true means it will clear the back stack till popUpTo route including popUpTo route also
     * inclusive false means it will clear the back stack till popUpTo route excluding popUpTo route
     * saveState : is for saving the state of popUpTo route
     * launchSingleTop : Avoid multiple copies of the same destination when reSelecting the same item
     * restoreState : Restore state when re Selecting a previously selected item
     * */
    fun navigate(
        route: String,
        popUpToRoute: String? = null,
        isInclusive: Boolean = false,
        saveState: Boolean = false,
        restoreState: Boolean = false,
        launchSingleTop: Boolean = false
    ) {
        try {
            navHostController?.navigate(route) {
                if (popUpToRoute != null) {
                    popUpTo(popUpToRoute) {
                        this.inclusive = isInclusive
                        this.saveState = saveState
                    }
                }
                this.launchSingleTop = launchSingleTop
                this.restoreState = restoreState
            }
        } catch (e: IllegalArgumentException) {
            LogixLogger.d("LogixLog","NavigationManager: Illegal route $route")
        }
    }

    /**
     * popBackStack to previous route or any particular route if route is provided and also clearing backstack
     * including the current route
     */
    fun popBackStack(
        toRoute: String? = null,
        inclusive: Boolean = false
    ): Boolean? {
        return if (toRoute != null) {
            navHostController?.popBackStack(toRoute, inclusive)
        } else {
            navHostController?.popBackStack()
        }
    }

    fun updateMenuList(menuResponse: MenuResponse) {
        _menuItemResponse.update { menuResponse }
    }


}
