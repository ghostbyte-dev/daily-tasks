package com.daniebeler.dailytasks.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.daniebeler.dailytasks.MyApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduler = (context.applicationContext as MyApplication).reminderScheduler
        when (intent.action) {
            ACTION_SHOW -> {
                scheduler.update()
                val result = goAsync()
                CoroutineScope(Dispatchers.Default).launch {
                    try {
                        scheduler.show(day = intent.getLongExtra(EXTRA_DAY, 0))
                    } finally {
                        result.finish()
                    }
                }
            }

            // The alarm is gone, or the time of the reminder is at another moment now
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> scheduler.update()
        }
    }

    companion object {
        const val ACTION_SHOW = "com.daniebeler.dailytasks.SHOW_REMINDER"
        const val EXTRA_DAY = "day"
    }
}
