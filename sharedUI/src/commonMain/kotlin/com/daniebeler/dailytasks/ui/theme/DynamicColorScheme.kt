package com.daniebeler.dailytasks.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Colors derived from the user's system theme, or null if the platform doesn't support it. */
@Composable
internal expect fun dynamicColorScheme(darkTheme: Boolean): ColorScheme?
