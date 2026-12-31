package com.daniebeler.dailytasks.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun dynamicColorScheme(darkTheme: Boolean): ColorScheme? =
    dynamicColorScheme(LocalContext.current, darkTheme)

internal fun dynamicColorScheme(context: Context, darkTheme: Boolean): ColorScheme? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}
