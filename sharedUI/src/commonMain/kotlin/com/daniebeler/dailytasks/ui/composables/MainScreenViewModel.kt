package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daniebeler.dailytasks.db.Routine
import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.db.isDueOn
import com.daniebeler.dailytasks.db.lastDueDay
import com.daniebeler.dailytasks.repository.RoutineRepository
import com.daniebeler.dailytasks.repository.SettingsRepository
import com.daniebeler.dailytasks.repository.TaskRepository
import com.daniebeler.dailytasks.utils.today
import com.daniebeler.dailytasks.utils.tomorrow
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MainScreenViewModel(
    private val taskRepository: TaskRepository,
    private val routineRepository: RoutineRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    var listToday = mutableStateOf<List<Task>>(emptyList())
        private set
    var listTomorrow = mutableStateOf<List<Task>>(emptyList())
        private set

    /** Unfinished tasks of earlier days. Those checked off stay until the next reload. */
    var listOverdue = mutableStateOf<List<Task>>(emptyList())
        private set

    var routines = mutableStateOf<List<Routine>>(emptyList())
        private set

    private val generateMutex = Mutex()

    /** The day the lists were loaded for. */
    var currentDay = mutableStateOf(today())
        private set

    init {
        loadData()
    }

    fun loadData() {
        currentDay.value = today()
        viewModelScope.launch {
            generateDueRoutines()
            val allRoutines = routineRepository.getAll()
            val overdue = loadOverdueTasks(allRoutines)
            listToday.value = taskRepository.getTasksOfToday().sortedBy { it.orderNumber }
            listTomorrow.value = taskRepository.getTasksOfTomorrow().sortedBy { it.orderNumber }
            listOverdue.value = overdue
            routines.value = allRoutines
        }
    }

    /** Yesterday's lists are outdated when the app stays in memory overnight. */
    fun reloadOnNewDay() {
        if (today() != currentDay.value) loadData()
    }

    /**
     * Unfinished tasks of earlier days. A missed routine only counts until it is due again, so
     * that a daily routine doesn't pile up.
     */
    private suspend fun loadOverdueTasks(routines: List<Routine>): List<Task> {
        val today = today().toEpochDays()
        val routinesById = routines.associateBy { it.id }
        return taskRepository.getOverdueTasks(settingsRepository.getOverdueSince(today))
            .filter { task ->
                if (task.routineId == null) return@filter true
                val routine = routinesById[task.routineId] ?: return@filter false
                task.date >= (routine.lastDueDay(today) ?: 0L)
            }
    }

    /**
     * Creates the latest task of every routine that hasn't been generated yet, and the one for
     * tomorrow, so that it can be planned like any other task. If the app wasn't opened on the
     * day a routine was due, its task has that earlier date and is overdue.
     */
    private suspend fun generateDueRoutines() = generateMutex.withLock {
        val today = today().toEpochDays()
        val tomorrow = today + 1
        var nextOrderToday = taskRepository.getTasksOfToday().size
        var nextOrderTomorrow = taskRepository.getTasksOfTomorrow().size
        routineRepository.getAll().forEach { routine ->
            val dueDays = listOfNotNull(
                routine.lastDueDay(today),
                tomorrow.takeIf { routine.isDueOn(it) }
            )
            dueDays.filter { it > routine.lastGeneratedDate }.forEach { day ->
                routineRepository.markGenerated(routine.id, day)
                taskRepository.storeTask(
                    Task(
                        id = 0,
                        date = day,
                        name = routine.name,
                        isCompleted = false,
                        orderNumber = when (day) {
                            today -> nextOrderToday++
                            tomorrow -> nextOrderTomorrow++
                            else -> 0
                        },
                        routineId = routine.id
                    )
                )
            }
        }
    }

    /** The unfinished task that was already created for tomorrow, if it still exists. */
    private suspend fun tomorrowsTaskOf(routine: Routine): Task? =
        if (routine.lastGeneratedDate < tomorrow().toEpochDays()) null
        else taskRepository.getTasksOfTomorrow()
            .filter { it.routineId == routine.id && !it.isCompleted }
            // Today's task may have been moved to tomorrow as well, but it is older
            .maxByOrNull { it.id }

    /** Shows changed routines, and what they changed about tomorrow. */
    private suspend fun reloadRoutines() {
        generateDueRoutines()
        listTomorrow.value = taskRepository.getTasksOfTomorrow().sortedBy { it.orderNumber }
            // Close gaps in the order numbers
            .mapIndexed { i, t -> t.copy(orderNumber = i) }
        saveOrder(isForToday = false)
        routines.value = routineRepository.getAll()
    }

    /** Whether [task] comes from a routine that still exists. */
    fun isRoutine(task: Task): Boolean =
        task.routineId != null && routines.value.any { it.id == task.routineId }

    private fun listFor(isForToday: Boolean): MutableState<List<Task>> =
        if (isForToday) listToday else listTomorrow

    fun addTask(text: String, isForToday: Boolean) {
        val date = if (isForToday) today() else tomorrow()
        val list = if (isForToday) listToday else listTomorrow
        viewModelScope.launch {
            val epochDay = date.toEpochDays()
            val task = Task(
                id = 0,
                date = epochDay,
                name = text,
                isCompleted = false,
                orderNumber = list.value.size
            )
            val id = taskRepository.storeTask(task)
            list.value += task.copy(id = id)
        }
    }

    /** Applies [transform] to the task with [id] in whichever list contains it. */
    private fun modifyTask(id: Long, transform: (Task) -> Task) {
        listOf(listToday, listTomorrow, listOverdue).forEach { list ->
            list.value = list.value.map { if (it.id == id) transform(it) else it }
        }
    }

    fun updateTask(id: Long, isCompleted: Boolean) {
        modifyTask(id) { it.copy(isCompleted = isCompleted) }
        viewModelScope.launch {
            taskRepository.updateTask(id, isCompleted)
        }
    }

    fun updateTaskName(id: Long, newName: String) {
        modifyTask(id) { it.copy(name = newName) }
        viewModelScope.launch {
            taskRepository.updateTaskText(id, newName)
        }
    }

    /** Moves a task of today to the end of tomorrow's list and names it [name]. */
    fun moveToTomorrow(id: Long, name: String) {
        val task = listToday.value.firstOrNull { it.id == id } ?: return
        val moved = task.copy(
            name = name,
            date = tomorrow().toEpochDays(),
            orderNumber = listTomorrow.value.size
        )
        // Close the gap in the order numbers
        listToday.value = listToday.value.filter { it.id != id }
            .mapIndexed { i, t -> t.copy(orderNumber = i) }
        listTomorrow.value += moved
        viewModelScope.launch {
            taskRepository.storeTask(moved) // Replaces the stored task, as it has the same id
        }
        saveOrder(isForToday = true)
    }

    /** Moves an overdue task to the end of today's list and names it [name]. */
    fun moveToToday(id: Long, name: String) {
        val task = listOverdue.value.firstOrNull { it.id == id } ?: return
        moveToToday(listOf(task.copy(name = name)))
    }

    /** Moves all overdue tasks that aren't checked off to the end of today's list. */
    fun moveAllToToday() =
        // Oldest day first, as those tasks have been waiting the longest
        moveToToday(listOverdue.value.filter { !it.isCompleted }.sortedBy { it.date })

    private fun moveToToday(tasks: List<Task>) {
        val today = today().toEpochDays()
        val firstOrder = listToday.value.size
        val moved = tasks.mapIndexed { i, t -> t.copy(date = today, orderNumber = firstOrder + i) }
        val ids = moved.map { it.id }.toSet()
        listOverdue.value = listOverdue.value.filter { it.id !in ids }
        listToday.value += moved
        viewModelScope.launch {
            moved.forEach { taskRepository.storeTask(it) } // Replaces the stored tasks
        }
    }

    fun deleteTask(id: Long) {
        listOverdue.value = listOverdue.value.filter { it.id != id }
        listOf(listToday, listTomorrow).forEach { list ->
            val remaining = list.value.filter { it.id != id }
            if (remaining.size != list.value.size) {
                // Close the gap in the order numbers
                list.value = remaining.mapIndexed { i, t -> t.copy(orderNumber = i) }
                saveOrder(list.value)
            }
        }
        viewModelScope.launch {
            taskRepository.deleteTask(id)
        }
    }

    /**
     * In-memory only. Call from the reorder callback on every move.
     *
     * Moves a task to the position of another one. Takes the keys of the list items, as their
     * indices also count items that aren't tasks. Does nothing if one of them isn't a task.
     */
    fun moveTask(fromKey: Any, toKey: Any, isForToday: Boolean) {
        val list = listFor(isForToday)
        val current = list.value.toMutableList()
        val from = current.indexOfFirst { it.id == fromKey }
        val to = current.indexOfFirst { it.id == toKey }
        if (from == -1 || to == -1) return
        current.add(to, current.removeAt(from))
        list.value = current.mapIndexed { i, t -> t.copy(orderNumber = i) }
    }

    /** Persists the current order. Call once when the drag ends. */
    fun saveOrder(isForToday: Boolean) = saveOrder(listFor(isForToday).value)

    private fun saveOrder(tasks: List<Task>) {
        viewModelScope.launch {
            tasks.forEach { taskRepository.updateTaskOrder(it.id, it.orderNumber) }
        }
    }

    fun addRoutine(name: String, intervalDays: Int) {
        viewModelScope.launch {
            val tomorrow = tomorrow().toEpochDays()
            routineRepository.add(
                Routine(name = name, intervalDays = intervalDays, startDate = tomorrow)
            )
            reloadRoutines()
        }
    }

    /** Applies from tomorrow on. Tasks of today and earlier days stay as they are. */
    fun updateRoutine(id: Long, name: String, intervalDays: Int) {
        viewModelScope.launch {
            val previous = routineRepository.getAll().firstOrNull { it.id == id } ?: return@launch
            val tomorrow = tomorrow().toEpochDays()
            val dueTomorrow = previous.copy(intervalDays = intervalDays).isDueOn(tomorrow)
            val tomorrowsTask = tomorrowsTaskOf(previous)

            routineRepository.update(id, name, intervalDays)
            if (previous.intervalDays != intervalDays &&
                !(dueTomorrow && previous.lastGeneratedDate == tomorrow)
            ) {
                // The new interval must not make the routine due today or earlier in hindsight
                routineRepository.markGenerated(id, tomorrow - 1)
            }
            if (tomorrowsTask != null) {
                if (!dueTomorrow) {
                    taskRepository.deleteTask(tomorrowsTask.id)
                } else if (tomorrowsTask.name == previous.name) {
                    // Keeps a name that was changed just for tomorrow
                    taskRepository.updateTaskText(tomorrowsTask.id, name)
                }
            }
            reloadRoutines()
        }
    }

    /** Also deletes the task for tomorrow, but not those of today and earlier days. */
    fun deleteRoutine(id: Long) {
        viewModelScope.launch {
            val routine = routineRepository.getAll().firstOrNull { it.id == id } ?: return@launch
            tomorrowsTaskOf(routine)?.let { taskRepository.deleteTask(it.id) }
            routineRepository.delete(id)
            reloadRoutines()
        }
    }
}
