package com.nammarailu.buddy.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nammarailu.buddy.ui.screens.alarm.DestinationAlarmScreen
import com.nammarailu.buddy.ui.screens.coach.CoachPositionScreen
import com.nammarailu.buddy.ui.screens.delay.DelayReportScreen
import com.nammarailu.buddy.ui.screens.home.HomeScreen
import com.nammarailu.buddy.ui.screens.ping.PlatformPingScreen
import com.nammarailu.buddy.ui.screens.station.StationDashboardScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { 300 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -300 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -300 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { 300 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onStationSelected = { stationId ->
                    navController.navigate(Screen.StationDashboard.createRoute(stationId))
                },
                onAlarmClick = {
                    navController.navigate(Screen.DestinationAlarm.route)
                }
            )
        }

        composable(
            route = Screen.StationDashboard.route,
            arguments = listOf(navArgument("stationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val stationId = backStackEntry.arguments?.getString("stationId") ?: return@composable
            StationDashboardScreen(
                stationId = stationId,
                onBackClick = { navController.popBackStack() },
                onCoachClick = { trainId ->
                    navController.navigate(Screen.CoachPosition.createRoute(trainId))
                },
                onPlatformPingClick = {
                    navController.navigate(Screen.PlatformPing.createRoute(stationId))
                },
                onAlarmClick = {
                    navController.navigate(Screen.DestinationAlarm.route)
                },
                onDelayReportClick = {
                    navController.navigate(Screen.DelayReport.createRoute(stationId))
                }
            )
        }

        composable(
            route = Screen.CoachPosition.route,
            arguments = listOf(navArgument("trainId") { type = NavType.StringType })
        ) { backStackEntry ->
            val trainId = backStackEntry.arguments?.getString("trainId") ?: return@composable
            CoachPositionScreen(
                trainId = trainId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PlatformPing.route,
            arguments = listOf(navArgument("stationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val stationId = backStackEntry.arguments?.getString("stationId") ?: return@composable
            PlatformPingScreen(
                stationId = stationId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.DelayReport.route,
            arguments = listOf(navArgument("stationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val stationId = backStackEntry.arguments?.getString("stationId") ?: return@composable
            DelayReportScreen(
                stationId = stationId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.DestinationAlarm.route) {
            DestinationAlarmScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
