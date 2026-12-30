package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.daniebeler.dailytasks.reminder.REMINDER_OPTIONS
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberNotificationPermission(): NotificationPermission {
    val center = remember { UNUserNotificationCenter.currentNotificationCenter() }
    var isGranted by remember { mutableStateOf<Boolean?>(null) }

    fun load() = center.getNotificationSettingsWithCompletionHandler { settings ->
        val status = settings?.authorizationStatus
        dispatch_async(dispatch_get_main_queue()) {
            isGranted = status == UNAuthorizationStatusAuthorized
        }
    }

    // It may have been changed in the system settings meanwhile
    LifecycleResumeEffect(center) {
        load()
        onPauseOrDispose {}
    }

    return NotificationPermission(
        isGranted = isGranted,
        request = {
            center.requestAuthorizationWithOptions(REMINDER_OPTIONS) { _, _ -> load() }
        },
        openSettings = {
            NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let {
                UIApplication.sharedApplication.openURL(
                    it, options = emptyMap<Any?, Any>(), completionHandler = null
                )
            }
        }
    )
}
