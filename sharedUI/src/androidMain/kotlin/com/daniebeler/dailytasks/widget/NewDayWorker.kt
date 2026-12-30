package com.daniebeler.dailytasks.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.Duration
import java.time.ZonedDateTime

private const val WORK_NAME = "widget_new_day"

/** Shows the tasks of the new day in the widgets, and schedules itself for the next midnight. */
class NewDayWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!hasWidgets(applicationContext)) return Result.success()
        try {
            applicationContext.widgetUpdater.update()
        } finally {
            // Replacing the work would cancel this worker
            enqueue(applicationContext, ExistingWorkPolicy.APPEND_OR_REPLACE, atMidnight())
        }
        return Result.success()
    }

    companion object {
        fun scheduleIfMissing(context: Context) =
            enqueue(context, ExistingWorkPolicy.KEEP, atMidnight())

        fun runNow(context: Context) {
            if (!hasWidgets(context)) return
            enqueue(
                context, ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<NewDayWorker>().build()
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        private fun hasWidgets(context: Context): Boolean =
            AppWidgetManager.getInstance(context)
                .getAppWidgetIds(ComponentName(context, TodayWidgetReceiver::class.java))
                .isNotEmpty()

        private fun atMidnight(): OneTimeWorkRequest {
            val now = ZonedDateTime.now()
            val midnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
            return OneTimeWorkRequestBuilder<NewDayWorker>()
                // A few seconds later, so that it is the new day for sure
                .setInitialDelay(Duration.between(now, midnight).plusSeconds(5))
                .build()
        }

        private fun enqueue(
            context: Context,
            policy: ExistingWorkPolicy,
            request: OneTimeWorkRequest
        ) {
            WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, policy, request)
        }
    }
}
