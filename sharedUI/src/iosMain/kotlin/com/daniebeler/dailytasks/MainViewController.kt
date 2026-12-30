package com.daniebeler.dailytasks

import androidx.compose.ui.window.ComposeUIViewController
import com.daniebeler.dailytasks.di.IosAppGraph
import dev.zacsweers.metro.createGraph
import platform.UIKit.UIViewController
import platform.UserNotifications.UNUserNotificationCenter

// One graph per process, so there is only ever one database instance
private val appGraph: IosAppGraph by lazy { createGraph<IosAppGraph>() }

/** Call before the app has finished launching, or iOS doesn't report the tap that opened it. */
fun startReminders() {
    UNUserNotificationCenter.currentNotificationCenter().delegate = appGraph.reminderDelegate
    appGraph.reminderScheduler.start()
}

/** [reloadWidgets] is called whenever something changes that the widget shows. */
fun MainViewController(reloadWidgets: () -> Unit): UIViewController {
    appGraph.widgetUpdater.start(reloadWidgets)
    return ComposeUIViewController {
        App(appGraph.metroViewModelFactory, appGraph.reminderTaps)
    }
}
