package com.mercadoapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mercadoapp.ui.camera.CameraScreen
import com.mercadoapp.ui.history.HistoryDetailScreen
import com.mercadoapp.ui.history.HistoryScreen
import com.mercadoapp.ui.home.HomeScreen
import com.mercadoapp.ui.shopping.ShoppingScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Shopping : Screen("shopping")
    object ShoppingWithId : Screen("shopping/{sessionId}") {
        fun createRoute(sessionId: Long) = "shopping/$sessionId"
    }
    object Camera : Screen("camera")
    object History : Screen("history")
    object HistoryDetail : Screen("history_detail/{sessionId}") {
        fun createRoute(sessionId: Long) = "history_detail/$sessionId"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // Tela inicial: Menu
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        // Shopping sem sessionId (usa sessão atual)
        composable(Screen.Shopping.route) {
            ShoppingScreen(navController = navController, sessionId = null)
        }

        // Shopping com sessionId específico
        composable(
            route = Screen.ShoppingWithId.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId")
            ShoppingScreen(navController = navController, sessionId = sessionId)
        }

        composable(Screen.Camera.route) {
            CameraScreen(navController = navController)
        }

        composable(Screen.History.route) {
            HistoryScreen(navController = navController)
        }

        composable(
            route = Screen.HistoryDetail.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
        ) {
            HistoryDetailScreen()
        }
    }
}