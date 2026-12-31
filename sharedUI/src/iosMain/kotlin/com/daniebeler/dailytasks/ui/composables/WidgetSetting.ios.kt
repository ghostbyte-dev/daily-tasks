package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.Composable
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.widget_manual_ios
import platform.UIKit.UIDevice

/** iOS doesn't let apps add widgets, so this only explains how to do it. */
@Composable
actual fun WidgetSetting() {
    // Same as the deployment target of the widget
    val systemVersion = UIDevice.currentDevice.systemVersion.substringBefore('.').toInt()
    if (systemVersion >= 17) {
        WidgetSettingContent(onAdd = null, instructions = Res.string.widget_manual_ios)
    }
}
