package com.example.epcalendar.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.epcalendar.ui.screens.CalendarScreen
import com.example.epcalendar.ui.screens.HomeScreen
import com.example.epcalendar.ui.screens.LearningDetailScreen
import com.example.epcalendar.ui.screens.SettingsScreen
import com.example.epcalendar.ui.screens.StatsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Calendar : Screen("calendar")
    object Settings : Screen("settings")
    object Stats : Screen("stats")
    object LearningDetail : Screen("learning_detail/{entryId}") {
        fun createRoute(entryId: Long) = "learning_detail/$entryId"
    }
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Calendar.route) {
            CalendarScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Stats.route) {
            StatsScreen(navController = navController)
        }
        composable(
            route = Screen.LearningDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId")
            LearningDetailScreen(entryId = entryId, navController = navController)
        }
    }
}
