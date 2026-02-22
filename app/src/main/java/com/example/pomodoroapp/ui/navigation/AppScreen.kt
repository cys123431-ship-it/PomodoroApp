package com.example.pomodoroapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppScreen(val route: String, val label: String, val icon: ImageVector) {
    data object Home : AppScreen("home", "홈", Icons.Outlined.Home)
    data object Calendar : AppScreen("calendar", "캘린더", Icons.Outlined.CalendarMonth)
    data object Stats : AppScreen("stats", "통계", Icons.Outlined.Analytics)
    data object Timer : AppScreen("timer", "타이머", Icons.Outlined.Timer)
}
