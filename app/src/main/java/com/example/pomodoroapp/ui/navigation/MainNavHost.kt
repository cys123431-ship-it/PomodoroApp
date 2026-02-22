package com.example.pomodoroapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.pomodoroapp.ui.screen.CalendarScreen
import com.example.pomodoroapp.ui.screen.HomeScreen
import com.example.pomodoroapp.ui.screen.StatsScreen
import com.example.pomodoroapp.ui.screen.TimerScreen
import com.example.pomodoroapp.ui.viewmodel.TaskViewModel
import com.example.pomodoroapp.ui.viewmodel.TimerViewModel

@Composable
fun MainNavHost(
    navController: NavHostController,
    taskViewModel: TaskViewModel,
    timerViewModel: TimerViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppScreen.Home.route,
        modifier = modifier
    ) {
        composable(AppScreen.Home.route) { HomeScreen(taskViewModel) }
        composable(AppScreen.Calendar.route) { CalendarScreen(taskViewModel) }
        composable(AppScreen.Stats.route) { StatsScreen(taskViewModel) }
        composable(AppScreen.Timer.route) { TimerScreen(timerViewModel) }
    }
}
