package com.daniebeler.dailytasks.ui.theme

import androidx.compose.runtime.Composable
import com.daniebeler.dailytasks.settings.ThemeMode

/** Makes system UI, such as the status bar icons, match the app theme instead of the system theme. */
@Composable
internal expect fun SystemAppearance(themeMode: ThemeMode, darkTheme: Boolean)
