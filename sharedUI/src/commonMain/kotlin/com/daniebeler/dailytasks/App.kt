package com.daniebeler.dailytasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.daniebeler.dailytasks.reminder.ReminderTaps
import com.daniebeler.dailytasks.settings.AppLocale
import com.daniebeler.dailytasks.ui.composables.AppNavigation
import com.daniebeler.dailytasks.ui.composables.SettingsViewModel
import com.daniebeler.dailytasks.ui.theme.DailyTasksTheme
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.metroViewModel

@Composable
fun App(viewModelFactory: MetroViewModelFactory, reminderTaps: ReminderTaps) {
    CompositionLocalProvider(LocalMetroViewModelFactory provides viewModelFactory) {
        val settingsViewModel: SettingsViewModel = metroViewModel()

        AppLocale(language = settingsViewModel.language) {
            DailyTasksTheme(
                themeMode = settingsViewModel.themeMode,
                colors = settingsViewModel.colors
            ) {
                AppNavigation(settingsViewModel, reminderTaps)
            }
        }
    }
}
