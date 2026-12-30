package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.Composable

class NotificationPermission(
    /** Null as long as it isn't known. */
    val isGranted: Boolean?,
    /** Asks the user. Does nothing if the system doesn't let the app ask again. */
    val request: () -> Unit,
    /** Opens the system settings, where the user can allow notifications at any time. */
    val openSettings: () -> Unit
)

@Composable
expect fun rememberNotificationPermission(): NotificationPermission
