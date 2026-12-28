package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.daniebeler.dailytasks.repository.SettingsRepository
import com.daniebeler.dailytasks.settings.AppColors
import com.daniebeler.dailytasks.settings.AppLanguage
import com.daniebeler.dailytasks.settings.ThemeMode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    var themeMode by mutableStateOf(settingsRepository.getThemeMode())
        private set

    var colors by mutableStateOf(settingsRepository.getColors())
        private set

    var language by mutableStateOf(settingsRepository.getLanguage())
        private set

    fun selectThemeMode(mode: ThemeMode) {
        themeMode = mode
        settingsRepository.setThemeMode(mode)
    }

    fun selectColors(newColors: AppColors) {
        colors = newColors
        settingsRepository.setColors(newColors)
    }

    fun selectLanguage(newLanguage: AppLanguage) {
        language = newLanguage
        settingsRepository.setLanguage(newLanguage)
    }
}
