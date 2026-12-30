package com.daniebeler.dailytasks.ui.composables

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.daniebeler.dailytasks.widget.TodayWidgetReceiver

@Composable
actual fun WidgetSetting() {
    val context = LocalContext.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }
    // Not every launcher lets apps add widgets
    val canPin = remember(manager) { manager.isRequestPinAppWidgetSupported }

    WidgetSettingContent(
        onAdd = if (canPin) {
            {
                val widget = ComponentName(context, TodayWidgetReceiver::class.java)
                manager.requestPinAppWidget(widget, null, null)
            }
        } else null
    )
}
