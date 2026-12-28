package com.daniebeler.dailytasks.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.daniebeler.dailytasks.settings.AppColors
import com.daniebeler.dailytasks.settings.ThemeMode

/** Whether the app is shown dark, which can differ from the system theme. */
val LocalDarkTheme = staticCompositionLocalOf { false }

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

    val neutral = if (darkTheme) DarkColorScheme else LightColorScheme
    val colorScheme = when (colors) {
        AppColors.MATERIAL -> dynamicColorScheme(darkTheme) ?: neutral
        AppColors.NEUTRAL -> neutral
        AppColors.PINK -> if (darkTheme) PinkDarkColorScheme else PinkColorScheme
    }

    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(),
            shapes = AppShapes,
            content = content
        )
    }
}