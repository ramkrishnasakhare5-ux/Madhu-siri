package com.madhusiri.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.madhusiri.ui.screens.*

@Composable
fun MadhuSiriNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }

        composable(Screen.Login.route) {
            LoginScreen(navController)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }

        composable(Screen.Home.route) {
            HomeScreen(navController)
        }

        composable(Screen.HiveMap.route) {
            HiveMapScreen(navController)
        }

        composable(Screen.AddHive.route) {
            AddHiveScreen(navController)
        }

        composable(
            route = Screen.EditHive.route,
            arguments = listOf(navArgument("hiveId") { type = NavType.StringType })
        ) { backStackEntry ->
            EditHiveScreen(
                navController = navController,
                hiveId = backStackEntry.arguments?.getString("hiveId") ?: ""
            )
        }

        composable(
            route = Screen.HiveDetail.route,
            arguments = listOf(navArgument("hiveId") { type = NavType.StringType })
        ) { backStackEntry ->
            HiveDetailScreen(
                navController = navController,
                hiveId = backStackEntry.arguments?.getString("hiveId") ?: ""
            )
        }

        composable(Screen.SprayAlert.route) {
            SprayAlertScreen(navController)
        }

        composable(Screen.AlertHistory.route) {
            AlertHistoryScreen(navController)
        }

        composable(Screen.HiveHealth.route) {
            HiveHealthScreen(navController)
        }

        composable(
            route = Screen.AddHealthLog.route,
            arguments = listOf(navArgument("hiveId") { type = NavType.StringType })
        ) { backStackEntry ->
            AddHealthLogScreen(
                navController = navController,
                hiveId = backStackEntry.arguments?.getString("hiveId") ?: ""
            )
        }

        composable(Screen.BeeTips.route) {
            BeeTipsScreen(navController)
        }

        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
    }
}
