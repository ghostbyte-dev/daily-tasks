package com.daniebeler.dailytasks.ui.composables

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val ROUTE_MAIN = "main"
private const val ROUTE_SETTINGS = "settings"

private val enter = slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300))
private val exit = slideOutHorizontally(tween(300)) { -it / 3 } + fadeOut(tween(300))
private val popEnter = slideInHorizontally(tween(300)) { -it / 3 } + fadeIn(tween(300))
private val popExit = slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(300))

@Composable
fun AppNavigation(settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()

    // Background behind the pages while they slide and fade
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_MAIN,
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit },
            predictivePopEnterTransition = { popEnter },
            predictivePopExitTransition = { popExit }
        ) {
            composable(ROUTE_MAIN) {
                MyMainScreen(
                    onOpenSettings = {
                        navController.navigate(ROUTE_SETTINGS) { launchSingleTop = true }
                    }
                )
            }
            composable(ROUTE_SETTINGS) {
                SettingsPage(
                    themeMode = settingsViewModel.themeMode,
                    onSelectThemeMode = settingsViewModel::selectThemeMode,
                    colors = settingsViewModel.colors,
                    onSelectColors = settingsViewModel::selectColors,
                    language = settingsViewModel.language,
                    onSelectLanguage = settingsViewModel::selectLanguage,
                    // Naming the target keeps a double tap from also closing the main page
                    onBack = { navController.popBackStack(ROUTE_MAIN, inclusive = false) }
                )
            }
        }
    }
}
