package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daniebeler.dailytasks.db.Routine
import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.repository.RoutineEditor
import com.daniebeler.dailytasks.repository.RoutineRepository
import com.daniebeler.dailytasks.repository.TaskPlanner
import com.daniebeler.dailytasks.repository.TaskRepository
import com.daniebeler.dailytasks.utils.today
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
    private val routineEditor: RoutineEditor,
    private val taskPlanner: TaskPlanner
) : ViewModel() {

    var listToday by mutableStateOf<List<Task>>(emptyList())
        private set
    var listTomorrow by mutableStateOf<List<Task>>(emptyList())
        private set

    /** Unfinished tasks of earlier days. Those checked off stay until the next reload. */
    var listOverdue by mutableStateOf<List<Task>>(emptyList())
        private set

    var routines by mutableStateOf<List<Routine>>(emptyList())
        private set

    /** Whether there are no tasks of any day yet. False until that is known. */
    var isNewUser by mutableStateOf(false)
        private set

    private val loadMutex = Mutex()

    /** The day the lists were loaded for. Changes to them have to use it instead of today(). */
    var currentDay by mutableStateOf(today())
        private set

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            loadMutex.withLock {
                val day = today()
                taskPlanner.generateDueRoutines()
                val hasTasks = taskRepository.hasTasks()
                val allRoutines = routineRepository.getAll()
                val overdue = taskPlanner.getOverdueTasks()
                val tasksToday = taskRepository.getTasksOfToday().sortedBy { it.orderNumber }
                val tasksTomorrow =
                    taskRepository.getTasksOfTomorrow().sortedBy { it.orderNumber }
                // All at once, so that the lists always belong to the current day
                currentDay = day
                listToday = tasksToday
                listTomorrow = tasksTomorrow
                listOverdue = overdue
                routines = allRoutines
                isNewUser = !hasTasks
            }
        }
    }

    /**
     * Call when the app comes back to the foreground. Meanwhile a new day may have started, or
     * tasks of today may have been checked off in the widget.
     */
    fun refresh() {
        if (today() != currentDay) {
            loadData()
            return
        }
        viewModelScope.launch {
            loadMutex.withLock {
                listToday = taskRepository.getTasksOfToday().sortedBy { it.orderNumber }
            }
        }
    }

    /** Call regularly while the app is open. Does nothing if it is still the same day. */
    fun loadNewDay() {
        if (today() != currentDay) loadData()
    }

    /** Shows changed routines, and what they changed about tomorrow. */
    private suspend fun reloadRoutines() {
        taskPlanner.generateDueRoutines()
        listTomorrow = taskRepository.getTasksOfTomorrow().sortedBy { it.orderNumber }
            // Close gaps in the order numbers
            .mapIndexed { i, t -> t.copy(orderNumber = i) }
        saveOrder(isForToday = false)
        routines = routineRepository.getAll()
    }

    /** Whether [task] comes from a routine that still exists. */
    fun isRoutine(task: Task): Boolean =
        task.routineId != null && routines.any { it.id == task.routineId }

    private fun tasksFor(isForToday: Boolean): List<Task> =
        if (isForToday) listToday else listTomorrow

    private fun setTasksFor(isForToday: Boolean, tasks: List<Task>) {
        if (isForToday) listToday = tasks else listTomorrow = tasks
    }

    /** Adds a task to the epoch day [day], or to today if that day is already over. */
    fun addTask(text: String, day: Long) {
        viewModelScope.launch {
            // Otherwise a reload could already contain the task, and it would be added twice
            loadMutex.withLock {
                val today = currentDay.toEpochDays()
                val isForToday = day <= today
                val task = Task(
                    id = 0,
                    date = if (isForToday) today else day,
                    name = text,
                    isCompleted = false,
                    orderNumber = tasksFor(isForToday).size
                )
                val id = taskRepository.storeTask(task)
                isNewUser = false
                setTasksFor(isForToday, tasksFor(isForToday) + task.copy(id = id))
            }
        }
    }

    /** Applies [transform] to the task with [id] in whichever list contains it. */
    private fun modifyTask(id: Long, transform: (Task) -> Task) {
        fun List<Task>.modified() = map { if (it.id == id) transform(it) else it }
        listToday = listToday.modified()
        listTomorrow = listTomorrow.modified()
        listOverdue = listOverdue.modified()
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

    /**
     * Moves a task of today to the end of tomorrow's list and names it [name]. A finished task is
     * open again, as tasks of tomorrow can't be checked off.
     */
    fun moveToTomorrow(id: Long, name: String) {
        val task = listToday.firstOrNull { it.id == id } ?: return
        val moved = task.copy(
            name = name,
            date = currentDay.toEpochDays() + 1,
            isCompleted = false,
            orderNumber = listTomorrow.size
        )
        // Close the gap in the order numbers
        listToday = listToday.filter { it.id != id }
            .mapIndexed { i, t -> t.copy(orderNumber = i) }
        listTomorrow += moved
        viewModelScope.launch {
            taskRepository.storeTask(moved) // Replaces the stored task, as it has the same id
        }
        saveOrder(isForToday = true)
    }

    /** Moves an overdue task to the end of today's list and names it [name]. */
    fun moveToToday(id: Long, name: String) {
        val task = listOverdue.firstOrNull { it.id == id } ?: return
        moveToToday(listOf(task.copy(name = name)))
    }

    /** Moves all overdue tasks that aren't checked off to the end of today's list. */
    fun moveAllToToday() =
        // Oldest day first, as those tasks have been waiting the longest
        moveToToday(listOverdue.filter { !it.isCompleted }.sortedBy { it.date })

    private fun moveToToday(tasks: List<Task>) {
        val today = currentDay.toEpochDays()
        val firstOrder = listToday.size
        val moved = tasks.mapIndexed { i, t -> t.copy(date = today, orderNumber = firstOrder + i) }
        val ids = moved.map { it.id }.toSet()
        listOverdue = listOverdue.filter { it.id !in ids }
        listToday += moved
        viewModelScope.launch {
            moved.forEach { taskRepository.storeTask(it) } // Replaces the stored tasks
        }
    }

    fun deleteTask(id: Long) {
        listOverdue = listOverdue.filter { it.id != id }
        listOf(true, false).forEach { isForToday ->
            val tasks = tasksFor(isForToday)
            val remaining = tasks.filter { it.id != id }
            if (remaining.size != tasks.size) {
                // Close the gap in the order numbers
                setTasksFor(isForToday, remaining.mapIndexed { i, t -> t.copy(orderNumber = i) })
                saveOrder(isForToday)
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
        val current = tasksFor(isForToday).toMutableList()
        val from = current.indexOfFirst { it.id == fromKey }
        val to = current.indexOfFirst { it.id == toKey }
        if (from == -1 || to == -1) return
        current.add(to, current.removeAt(from))
        setTasksFor(isForToday, current.mapIndexed { i, t -> t.copy(orderNumber = i) })
    }

    /** Persists the current order. Call once when the drag ends. */
    fun saveOrder(isForToday: Boolean) = saveOrder(tasksFor(isForToday))

    private fun saveOrder(tasks: List<Task>) {
        viewModelScope.launch {
            tasks.forEach { taskRepository.updateTaskOrder(it.id, it.orderNumber) }
        }
    }

    fun addRoutine(name: String, intervalDays: Int) {
        viewModelScope.launch {
            routineEditor.add(name, intervalDays)
            reloadRoutines()
        }
    }

    /** Applies from tomorrow on. Tasks of today and earlier days stay as they are. */
    fun updateRoutine(id: Long, name: String, intervalDays: Int) {
        viewModelScope.launch {
            routineEditor.update(id, name, intervalDays)
            reloadRoutines()
        }
    }

    /** Also deletes the task for tomorrow, but not those of today and earlier days. */
    fun deleteRoutine(id: Long) {
        viewModelScope.launch {
            routineEditor.delete(id)
            reloadRoutines()
        }
    }
}
