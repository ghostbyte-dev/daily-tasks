package com.daniebeler.dailytasks.repository

import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.db.isDueOn
import com.daniebeler.dailytasks.db.lastDueDay
import com.daniebeler.dailytasks.utils.today
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Works out which tasks there are on a new day. Used by the app and the Android widget, so there
 * must only be one instance, or both could create the same tasks.
 *
 * The iOS widget runs in its own process without this code. Its TaskStore.swift follows the same
 * rules, so change them there as well.
 */
@Inject
@SingleIn(AppScope::class)
class TaskPlanner(
    private val taskRepository: TaskRepository,
    private val routineRepository: RoutineRepository
) {
    private val generateMutex = Mutex()

    /**
     * Creates the latest task of every routine that hasn't been generated yet, and the one for
     * tomorrow, so that it can be planned like any other task. If the app wasn't opened on the
     * day a routine was due, its task has that earlier date and is overdue.
     */
    suspend fun generateDueRoutines() = generateMutex.withLock {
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
                if (!routineRepository.claimDay(routine.id, day)) return@forEach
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

    /** Whether there are tasks for tomorrow, apart from routines, which are created by themselves. */
    suspend fun isTomorrowPlanned(): Boolean =
        taskRepository.getTasksOfTomorrow().any { it.routineId == null }

    /**
     * Unfinished tasks of earlier days. A missed routine only counts until it is due again, so
     * that a daily routine doesn't pile up.
     */
    suspend fun getOverdueTasks(): List<Task> {
        val today = today().toEpochDays()
        val routinesById = routineRepository.getAll().associateBy { it.id }
        return taskRepository.getOverdueTasks()
            .filter { task ->
                if (task.routineId == null) return@filter true
                val routine = routinesById[task.routineId] ?: return@filter false
                task.date >= (routine.lastDueDay(today) ?: 0L)
            }
    }
}
