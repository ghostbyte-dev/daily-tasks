package com.daniebeler.dailytasks.repository

import com.daniebeler.dailytasks.settings.AppColors
import com.daniebeler.dailytasks.settings.AppLanguage
import com.daniebeler.dailytasks.settings.SettingsStore
import com.daniebeler.dailytasks.settings.ThemeMode
import dev.zacsweers.metro.Inject

private const val KEY_THEME_MODE = "theme_mode"
private const val KEY_COLORS = "colors"
private const val KEY_LANGUAGE = "language"
private const val KEY_OVERDUE_SINCE = "overdue_since"

private const val INITIAL_OVERDUE_DAYS = 7

@Inject
class SettingsRepository(
    private val store: SettingsStore
) {
    fun getThemeMode(): ThemeMode {
        val stored = store.getString(KEY_THEME_MODE)
        return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
    }

    fun setThemeMode(mode: ThemeMode) {
        store.putString(KEY_THEME_MODE, mode.name)
    }

    fun getColors(): AppColors {
        val stored = store.getString(KEY_COLORS)
        return AppColors.entries.firstOrNull { it.name == stored } ?: AppColors.MATERIAL
    }

    fun setColors(colors: AppColors) {
        store.putString(KEY_COLORS, colors.name)
    }

    fun getLanguage(): AppLanguage {
        val stored = store.getString(KEY_LANGUAGE)
        return AppLanguage.entries.firstOrNull { it.name == stored } ?: AppLanguage.SYSTEM
    }

    fun setLanguage(language: AppLanguage) {
        store.putString(KEY_LANGUAGE, language.name)
    }

    /**
     * Epoch day from which on unfinished tasks count as overdue. Set once, on the first call, so
     * that an update of the app doesn't bring back everything that was ever left unfinished.
     */
    fun getOverdueSince(today: Long): Long =
        store.getString(KEY_OVERDUE_SINCE)?.toLongOrNull()
            ?: (today - INITIAL_OVERDUE_DAYS).also {
                store.putString(KEY_OVERDUE_SINCE, it.toString())
            }
}
