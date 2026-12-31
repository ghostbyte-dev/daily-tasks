package com.daniebeler.dailytasks.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.daniebeler.dailytasks.settings.AppColors
import com.daniebeler.dailytasks.settings.ThemeMode

/** [dynamic] are the system's dynamic colors, or null if the platform has none. */
internal fun colorSchemeOf(
    colors: AppColors,
    darkTheme: Boolean,
    dynamic: ColorScheme?
): ColorScheme {
    val neutral = if (darkTheme) DarkColorScheme else LightColorScheme
    return when (colors) {
        AppColors.MATERIAL -> dynamic ?: neutral
        AppColors.NEUTRAL -> neutral
        AppColors.PINK -> if (darkTheme) PinkDarkColorScheme else PinkColorScheme
    }
}

@Composable
fun DailyTasksTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    colors: AppColors = AppColors.MATERIAL,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    SystemAppearance(themeMode, darkTheme)

    MaterialTheme(
        colorScheme = colorSchemeOf(colors, darkTheme, dynamicColorScheme(darkTheme)),
        typography = appTypography(),
        shapes = AppShapes,
        content = content
    )
}