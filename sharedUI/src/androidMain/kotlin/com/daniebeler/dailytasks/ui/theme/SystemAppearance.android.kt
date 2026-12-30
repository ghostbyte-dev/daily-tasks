package com.daniebeler.dailytasks.ui.theme

import android.content.res.Resources
import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.daniebeler.dailytasks.settings.ThemeMode
import com.daniebeler.dailytasks.shared.R

// Same as the defaults of enableEdgeToEdge()
private val lightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val darkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

@Composable
internal actual fun SystemAppearance(themeMode: ThemeMode, darkTheme: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    DisposableEffect(activity, darkTheme) {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(lightScrim, darkScrim) { darkTheme }
        )
        onDispose {}
    }
    LaunchedEffect(activity, themeMode) {
        // The system remembers it for the next start. Older versions always follow the system.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.splashScreen.setSplashScreenTheme(
                when (themeMode) {
                    ThemeMode.SYSTEM -> Resources.ID_NULL // The theme of the manifest
                    ThemeMode.LIGHT -> R.style.Theme_Splash_Light
                    ThemeMode.DARK -> R.style.Theme_Splash_Dark
                }
            )
        }
    }
}
