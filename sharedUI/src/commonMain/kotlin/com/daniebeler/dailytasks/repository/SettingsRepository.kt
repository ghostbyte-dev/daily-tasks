package com.daniebeler.dailytasks.repository

import com.daniebeler.dailytasks.settings.AppColors
import com.daniebeler.dailytasks.settings.AppLanguage
import com.daniebeler.dailytasks.settings.SettingsStore
import com.daniebeler.dailytasks.settings.ThemeMode
import dev.zacsweers.metro.Inject
import kotlinx.datetime.LocalTime

private const val KEY_THEME_MODE = "theme_mode"
private const val KEY_COLORS = "colors"
private const val KEY_LANGUAGE = "language"
private const val KEY_REMINDER_ENABLED = "reminder_enabled"
private const val KEY_REMINDER_TIME = "reminder_time"

private val DEFAULT_REMINDER_TIME = LocalTime(20, 0)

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

    fun isReminderEnabled(): Boolean = store.getString(KEY_REMINDER_ENABLED).toBoolean()

    fun setReminderEnabled(enabled: Boolean) {
        store.putString(KEY_REMINDER_ENABLED, enabled.toString())
    }

    fun getReminderTime(): LocalTime =
        store.getString(KEY_REMINDER_TIME)?.let { LocalTime.parse(it) } ?: DEFAULT_REMINDER_TIME

    fun setReminderTime(time: LocalTime) {
        store.putString(KEY_REMINDER_TIME, time.toString())
    }
}
