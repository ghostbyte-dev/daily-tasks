package com.daniebeler.dailytasks.reminder

import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.repository.SettingsRepository
import com.daniebeler.dailytasks.repository.TaskRepository
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.plan_tomorrow
import com.daniebeler.dailytasks.resources.reminder_text
import com.daniebeler.dailytasks.utils.TABLE_TASKS
import com.daniebeler.dailytasks.utils.today
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.number
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSDateComponents
import platform.Foundation.NSNotificationCenter
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

internal val REMINDER_OPTIONS = UNAuthorizationOptionAlert or UNAuthorizationOptionSound

/** iOS keeps at most 64 of them. */
private const val SCHEDULED_DAYS = 30

/**
 * iOS can't check at the time of the reminder whether it is needed. So there is one notification
 * for each of the next days, and today's is left out once tomorrow is planned.
 */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class IosReminderScheduler(
    private val database: AppDatabase,
    private val settingsRepository: SettingsRepository,
    private val taskRepository: TaskRepository
) : ReminderScheduler {

    private val center = UNUserNotificationCenter.currentNotificationCenter()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val updates = Channel<Unit>(Channel.CONFLATED)

    /** Keeps the notifications up to date while the app is running. */
    @OptIn(FlowPreview::class)
    fun start() {
        val tasks = database.invalidationTracker
            .createFlow(TABLE_TASKS, emitInitialState = false)
            .map {}
        scope.launch {
            merge(tasks, appOpened(), updates.receiveAsFlow()).debounce(100).collect { schedule() }
        }
    }

    override fun update() {
        updates.trySend(Unit)
    }

    private suspend fun schedule() {
        if (!settingsRepository.isReminderEnabled()) {
            center.removeAllPendingNotificationRequests()
            return
        }
        val time = settingsRepository.getReminderTime()
        val today = today()
        val firstDay = if (taskRepository.isTomorrowPlanned()) 1 else 0
        val content = UNMutableNotificationContent().apply {
            setTitle(getString(Res.string.plan_tomorrow))
            setBody(getString(Res.string.reminder_text))
            setSound(UNNotificationSound.defaultSound)
        }

        center.removeAllPendingNotificationRequests()
        for (i in firstDay until SCHEDULED_DAYS) {
            val date = today.plus(i, DateTimeUnit.DAY)
            val components = NSDateComponents().apply {
                year = date.year.toLong()
                month = date.month.number.toLong()
                day = date.day.toLong()
                hour = time.hour.toLong()
                minute = time.minute.toLong()
            }
            // Never fires if the time is already over today
            val trigger = UNCalendarNotificationTrigger
                .triggerWithDateMatchingComponents(components, repeats = false)
            center.addNotificationRequest(
                UNNotificationRequest.requestWithIdentifier("reminder-$date", content, trigger),
                withCompletionHandler = null
            )
        }
    }

    /** Also after the user has allowed notifications, as that dialog covers the app. */
    private fun appOpened(): Flow<Unit> = callbackFlow {
        val notifications = NSNotificationCenter.defaultCenter
        val observer = notifications.addObserverForName(
            name = UIApplicationDidBecomeActiveNotification, `object` = null, queue = null
        ) { trySend(Unit) }
        awaitClose { notifications.removeObserver(observer) }
    }
}
