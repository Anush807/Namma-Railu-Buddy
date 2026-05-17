package com.nammarailu.buddy.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : Screen(
        route = "home",
        title = "Stations",
        selectedIcon = Icons.Filled.Train,
        unselectedIcon = Icons.Outlined.Train
    )

    data object StationDashboard : Screen(
        route = "station/{stationId}",
        title = "Dashboard",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ) {
        fun createRoute(stationId: String) = "station/$stationId"
    }

    data object CoachPosition : Screen(
        route = "coach/{trainId}",
        title = "Coach Position",
        selectedIcon = Icons.Filled.ViewColumn,
        unselectedIcon = Icons.Outlined.ViewColumn
    ) {
        fun createRoute(trainId: String) = "coach/$trainId"
    }

    data object PlatformPing : Screen(
        route = "ping/{stationId}",
        title = "Platform Ping",
        selectedIcon = Icons.Filled.Campaign,
        unselectedIcon = Icons.Outlined.Campaign
    ) {
        fun createRoute(stationId: String) = "ping/$stationId"
    }

    data object DestinationAlarm : Screen(
        route = "alarm",
        title = "Alarm",
        selectedIcon = Icons.Filled.Alarm,
        unselectedIcon = Icons.Outlined.Alarm
    )

    data object DelayReport : Screen(
        route = "delay/{stationId}",
        title = "Delay Updates",
        selectedIcon = Icons.Filled.Schedule,
        unselectedIcon = Icons.Outlined.Schedule
    ) {
        fun createRoute(stationId: String) = "delay/$stationId"
    }
}
