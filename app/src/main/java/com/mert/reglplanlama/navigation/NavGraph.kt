package com.mert.reglplanlama.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mert.reglplanlama.AppViewModelFactory
import com.mert.reglplanlama.ui.calendar.CalendarScreen
import com.mert.reglplanlama.ui.calendar.CalendarViewModel
import com.mert.reglplanlama.ui.home.HomeScreen
import com.mert.reglplanlama.ui.home.HomeViewModel
import com.mert.reglplanlama.ui.onboarding.OnboardingScreen
import com.mert.reglplanlama.ui.onboarding.OnboardingViewModel
import com.mert.reglplanlama.ui.settings.SettingsScreen
import com.mert.reglplanlama.ui.settings.SettingsViewModel
import com.mert.reglplanlama.ui.settings.TechnicalLogScreen
import com.mert.reglplanlama.ui.settings.UserLogScreen
import com.mert.reglplanlama.ui.settings.UserLogViewModel

object Routes {
    const val HOME = "home"
    const val ONBOARDING = "onboarding"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
    const val USER_LOG = "user_log"
    const val TECHNICAL_LOG = "technical_log"
}

@Composable
fun NavGraph(factory: AppViewModelFactory) {
    val navController: NavHostController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel(factory = factory) as HomeViewModel,
                onNavigateToCalendar = { navController.navigate(Routes.CALENDAR) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                viewModel = viewModel(factory = factory) as OnboardingViewModel,
                onFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.CALENDAR) {
            CalendarScreen(
                viewModel = viewModel(factory = factory) as CalendarViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel(factory = factory) as SettingsViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToUserLog = { navController.navigate(Routes.USER_LOG) },
                onNavigateToTechnicalLog = { navController.navigate(Routes.TECHNICAL_LOG) }
            )
        }
        composable(Routes.USER_LOG) {
            UserLogScreen(
                viewModel = viewModel(factory = factory) as UserLogViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.TECHNICAL_LOG) {
            TechnicalLogScreen(onBack = { navController.popBackStack() })
        }
    }
}
