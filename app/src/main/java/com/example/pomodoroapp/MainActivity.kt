package com.example.pomodoroapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pomodoroapp.ui.navigation.AppScreen
import com.example.pomodoroapp.ui.navigation.MainNavHost
import com.example.pomodoroapp.ui.viewmodel.TaskViewModel
import com.example.pomodoroapp.ui.viewmodel.TimerViewModel

class MainActivity : ComponentActivity() {
    private val taskViewModel by viewModels<TaskViewModel> {
        TaskViewModel.Factory((application as PomodoroApplication).repository)
    }
    private val timerViewModel by viewModels<TimerViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val emerald = androidx.compose.ui.graphics.Color(0xFF0FA958)
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = emerald,
                    background = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                    onBackground = androidx.compose.ui.graphics.Color(0xFF111111),
                    onSurface = androidx.compose.ui.graphics.Color(0xFF111111)
                )
            ) {
                val navController = rememberNavController()
                val tabs = listOf(AppScreen.Home, AppScreen.Calendar, AppScreen.Stats, AppScreen.Timer)
                val backStack by navController.currentBackStackEntryAsState()
                val currentRoute = backStack?.destination?.route

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            tabs.forEach { screen ->
                                NavigationBarItem(
                                    selected = currentRoute == screen.route,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(screen.icon, contentDescription = screen.label) },
                                    label = { Text(screen.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    MainNavHost(
                        navController = navController,
                        taskViewModel = taskViewModel,
                        timerViewModel = timerViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
