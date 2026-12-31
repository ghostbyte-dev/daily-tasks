package com.daniebeler.dailytasks.reminder

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.daniebeler.dailytasks.MainActivity
import com.daniebeler.dailytasks.repository.SettingsRepository
import com.daniebeler.dailytasks.repository.TaskRepository
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.plan_tomorrow
import com.daniebeler.dailytasks.resources.reminder
import com.daniebeler.dailytasks.resources.reminder_text
import com.daniebeler.dailytasks.settings.setDefaultLocales
import com.daniebeler.dailytasks.shared.R
import com.daniebeler.dailytasks.utils.today
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import org.jetbrains.compose.resources.getString
import java.time.LocalTime
import java.time.ZonedDateTime

private const val CHANNEL_ID = "reminder"
private const val NOTIFICATION_ID = 1

/** How late the reminder may be. The system doesn't accept less than 10 minutes. */
private const val WINDOW_MILLIS = 10 * 60 * 1000L

/** Sets an alarm for the next reminder. [ReminderReceiver] shows it and sets the next alarm. */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class AndroidReminderScheduler(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val taskRepository: TaskRepository
) : ReminderScheduler {

    override fun update() {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        if (!settingsRepository.isReminderEnabled()) {
            alarmIntent(PendingIntent.FLAG_NO_CREATE)?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
            return
        }
        val time = settingsRepository.getReminderTime()
        val now = ZonedDateTime.now()
        val today = now.with(LocalTime.of(time.hour, time.minute))
        val next = if (today.isAfter(now)) today else today.plusDays(1)

        // Exact alarms need a permission that the user has to grant in the system settings
        alarmManager.setWindow(
            AlarmManager.RTC_WAKEUP,
            next.toInstant().toEpochMilli(),
            WINDOW_MILLIS,
            requireNotNull(
                alarmIntent(PendingIntent.FLAG_UPDATE_CURRENT, next.toLocalDate().toEpochDay())
            )
        )
    }

    /** The system drops the alarm when the app is force-stopped. */
    fun scheduleIfMissing() {
        if (alarmIntent(PendingIntent.FLAG_NO_CREATE) == null) update()
    }

    /** Shows the reminder that was set for the epoch day [day], unless it isn't needed. */
    suspend fun show(day: Long) {
        // An alarm that comes after midnight would be about the wrong day
        if (!settingsRepository.isReminderEnabled() || day != today().toEpochDays()) return
        if (taskRepository.isTomorrowPlanned()) return

        setDefaultLocales(settingsRepository.getLanguage())
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(Res.string.reminder),
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
        val text = getString(Res.string.reminder_text)
        manager.notify(
            NOTIFICATION_ID,
            Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(getString(Res.string.plan_tomorrow))
                .setContentText(text)
                .setStyle(Notification.BigTextStyle().bigText(text))
                .setCategory(Notification.CATEGORY_REMINDER)
                .setContentIntent(
                    PendingIntent.getActivity(
                        context, 0, MainActivity.planTomorrowIntent(context),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                .setAutoCancel(true)
                .build()
        )
    }

    private fun alarmIntent(flag: Int, day: Long = 0): PendingIntent? =
        PendingIntent.getBroadcast(
            context, 0,
            Intent(context, ReminderReceiver::class.java)
                .setAction(ReminderReceiver.ACTION_SHOW)
                .putExtra(ReminderReceiver.EXTRA_DAY, day),
            flag or PendingIntent.FLAG_IMMUTABLE
        )
}
