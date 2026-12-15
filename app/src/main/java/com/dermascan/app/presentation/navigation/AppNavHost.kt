package com.dermascan.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dermascan.app.presentation.home.HomeScreen

sealed interface AppRoute {
    data object Home : AppRoute
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = AppRoute.Home) {
        composable<AppRoute.Home> {
            HomeScreen()
        }
    }
}
