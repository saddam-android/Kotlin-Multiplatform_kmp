package com.logituit.logix.playerkmp.ui.drawerNavigation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController


@Composable
expect fun BackHandler(navController: NavController, function: () -> Unit)