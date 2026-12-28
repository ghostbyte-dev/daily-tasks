package com.daniebeler.dailytasks.ui.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

@Composable
fun AppNavigation(settingsViewModel: SettingsViewModel) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    // Keeps the selected day and scroll positions while the settings are open
    val stateHolder = rememberSaveableStateHolder()

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = showSettings,
        onBackCompleted = { showSettings = false }
    )

    AnimatedContent(targetState = showSettings) { settingsVisible ->
        stateHolder.SaveableStateProvider(settingsVisible) {
            if (settingsVisible) {
                SettingsPage(
                    themeMode = settingsViewModel.themeMode,
                    onSelectThemeMode = settingsViewModel::selectThemeMode,
                    colors = settingsViewModel.colors,
                    onSelectColors = settingsViewModel::selectColors,
                    language = settingsViewModel.language,
                    onSelectLanguage = settingsViewModel::selectLanguage,
                    onBack = { showSettings = false }
                )
            } else {
                MyMainScreen(onOpenSettings = { showSettings = true })
            }
        }
    }
}
