package com.daniebeler.dailytasks.widget

import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.utils.APP_GROUP
import com.daniebeler.dailytasks.utils.TABLE_ROUTINES
import com.daniebeler.dailytasks.utils.TABLE_TASKS
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import platform.Foundation.NSLocale
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDefaultsDidChangeNotification
import platform.Foundation.preferredLanguages

private const val KEY_SHOWN_LANGUAGE = "shown_language"

/** Tells when the widget has to load the tasks and settings again. */
@Inject
@SingleIn(AppScope::class)
class WidgetUpdater(private val database: AppDatabase) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null

    /** [reload] has to be passed in, as WidgetKit is only available in Swift. */
    @OptIn(FlowPreview::class)
    fun start(reload: () -> Unit) {
        val tables = database.invalidationTracker
            .createFlow(TABLE_TASKS, TABLE_ROUTINES, emitInitialState = false)
            .map {}
        job?.cancel()
        job = scope.launch {
            // Reordering, for example, writes every task on its own
            merge(tables, settingsChanges()).onStart { emit(Unit) }.debounce(100).collect {
                storeLanguage()
                reload()
            }
        }
    }

    /**
     * The language that the app is shown in. The widget can't find out by itself, as iOS keeps
     * launching it with an earlier language after the setting was changed back to the system's.
     */
    private fun storeLanguage() {
        val language = NSLocale.preferredLanguages.firstOrNull() as? String ?: return
        val defaults = NSUserDefaults(suiteName = APP_GROUP)
        // Storing it is a change of the settings again
        if (defaults.stringForKey(KEY_SHOWN_LANGUAGE) != language) {
            defaults.setObject(language, forKey = KEY_SHOWN_LANGUAGE)
        }
    }

    private fun settingsChanges(): Flow<Unit> = callbackFlow {
        val center = NSNotificationCenter.defaultCenter
        val observer = center.addObserverForName(
            name = NSUserDefaultsDidChangeNotification, `object` = null, queue = null
        ) { trySend(Unit) }
        awaitClose { center.removeObserver(observer) }
    }
}
