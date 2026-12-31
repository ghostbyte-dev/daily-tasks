package com.daniebeler.dailytasks.ui.composables

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
actual fun rememberNotificationPermission(): NotificationPermission {
    val context = LocalContext.current
    var isGranted by remember(context) { mutableStateOf(context.areNotificationsEnabled()) }
    val launcher = rememberLauncherForActivityResult(RequestPermission()) {
        isGranted = context.areNotificationsEnabled()
    }
    // It may have been changed in the system settings meanwhile
    LifecycleResumeEffect(context) {
        isGranted = context.areNotificationsEnabled()
        onPauseOrDispose {}
    }

    return NotificationPermission(
        isGranted = isGranted,
        request = {
            // Earlier versions allow notifications by default
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        openSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            )
        }
    )
}

private fun Context.areNotificationsEnabled(): Boolean =
    getSystemService(NotificationManager::class.java).areNotificationsEnabled()
