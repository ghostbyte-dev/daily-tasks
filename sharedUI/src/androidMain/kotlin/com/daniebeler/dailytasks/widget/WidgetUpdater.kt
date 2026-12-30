package com.daniebeler.dailytasks.widget

import android.content.Context
import android.content.SharedPreferences
import androidx.glance.appwidget.updateAll
import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.repository.SettingsRepository
import com.daniebeler.dailytasks.repository.TaskPlanner
import com.daniebeler.dailytasks.repository.TaskRepository
import com.daniebeler.dailytasks.settings.SETTINGS_PREFERENCES
import com.daniebeler.dailytasks.settings.ThemeMode
import com.daniebeler.dailytasks.settings.setDefaultLocales
import com.daniebeler.dailytasks.ui.theme.colorSchemeOf
import com.daniebeler.dailytasks.ui.theme.dynamicColorScheme
import com.daniebeler.dailytasks.utils.TABLE_ROUTINES
import com.daniebeler.dailytasks.utils.TABLE_TASKS
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Loads what the widgets show, and updates them when it changes. */
@Inject
@SingleIn(AppScope::class)
class WidgetUpdater(
    private val context: Context,
    private val database: AppDatabase,
    private val taskRepository: TaskRepository,
    private val taskPlanner: TaskPlanner,
    private val settingsRepository: SettingsRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _version = MutableStateFlow(0)

    /** Changes when a widget that is currently composed has to load its state again. */
    val version: StateFlow<Int> = _version.asStateFlow()

    /** Updates the widgets whenever the tasks or settings change while the app is running. */
    @OptIn(FlowPreview::class)
    fun start() {
        val tables = database.invalidationTracker
            .createFlow(TABLE_TASKS, TABLE_ROUTINES, emitInitialState = false)
            .map {}
        scope.launch {
            // Reordering, for example, writes every task on its own
            merge(tables, settingsChanges()).debounce(100).collect { update() }
        }
    }

    suspend fun update() {
        _version.update { it + 1 }
        TodayWidget().updateAll(context)
    }

    suspend fun setCompleted(taskId: Long, isCompleted: Boolean) {
        taskRepository.updateTask(taskId, isCompleted)
        update()
    }

    internal suspend fun loadState(): WidgetState {
        // Nobody may have opened the app yet today
        taskPlanner.generateDueRoutines()

        val themeMode = settingsRepository.getThemeMode()
        val colors = settingsRepository.getColors()
        val light = colorSchemeOf(colors, false, dynamicColorScheme(context, false))
        val dark = colorSchemeOf(colors, true, dynamicColorScheme(context, true))

        setDefaultLocales(settingsRepository.getLanguage())
        val tasks = taskRepository.getTasksOfToday().sortedBy { it.orderNumber }
        return WidgetState(
            tasks = tasks,
            colors = WidgetColors(
                light = if (themeMode == ThemeMode.DARK) dark else light,
                dark = if (themeMode == ThemeMode.LIGHT) light else dark
            ),
            texts = WidgetTexts.load(tasks, overdueCount = taskPlanner.getOverdueTasks().size)
        )
    }

    private fun settingsChanges(): Flow<Unit> = callbackFlow {
        val preferences =
            context.getSharedPreferences(SETTINGS_PREFERENCES, Context.MODE_PRIVATE)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(Unit) }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
}
