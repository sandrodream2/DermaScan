package com.dermascan.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dermascan.app.presentation.camera.CameraScreen
import com.dermascan.app.presentation.home.HomeScreen

object AppRoutes {
    const val HOME = "home"
    const val CAMERA = "camera"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = AppRoutes.HOME) {
        composable(AppRoutes.HOME) {
            HomeScreen(onNewAnalysis = { navController.navigate(AppRoutes.CAMERA) })
        }
        composable(AppRoutes.CAMERA) {
            CameraScreen(onPhotoSaved = { navController.popBackStack() })
        }
    }
}
