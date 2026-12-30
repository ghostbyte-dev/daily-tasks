package com.daniebeler.dailytasks.repository

import com.daniebeler.dailytasks.db.Routine
import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.db.isDueOn
import com.daniebeler.dailytasks.utils.tomorrow
import dev.zacsweers.metro.Inject

/**
 * Changes routines, and the tasks that were already created for tomorrow along with them. Tasks of
 * today and earlier days stay as they are.
 *
 * New tasks for tomorrow are only created by the next [TaskPlanner.generateDueRoutines].
 */
@Inject
class RoutineEditor(
    private val taskRepository: TaskRepository,
    private val routineRepository: RoutineRepository
) {
    /** The routine is due tomorrow for the first time. */
    suspend fun add(name: String, intervalDays: Int) {
        routineRepository.add(
            Routine(
                name = name,
                intervalDays = intervalDays,
                startDate = tomorrow().toEpochDays()
            )
        )
    }

    suspend fun update(id: Long, name: String, intervalDays: Int) {
        val previous = find(id) ?: return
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
    }

    suspend fun delete(id: Long) {
        val routine = find(id) ?: return
        tomorrowsTaskOf(routine)?.let { taskRepository.deleteTask(it.id) }
        routineRepository.delete(id)
    }

    private suspend fun find(id: Long): Routine? =
        routineRepository.getAll().firstOrNull { it.id == id }

    /** The unfinished task that was already created for tomorrow, if it still exists. */
    private suspend fun tomorrowsTaskOf(routine: Routine): Task? =
        if (routine.lastGeneratedDate < tomorrow().toEpochDays()) null
        else taskRepository.getTasksOfTomorrow()
            .filter { it.routineId == routine.id && !it.isCompleted }
            // Today's task may have been moved to tomorrow as well, but it is older
            .maxByOrNull { it.id }
}
