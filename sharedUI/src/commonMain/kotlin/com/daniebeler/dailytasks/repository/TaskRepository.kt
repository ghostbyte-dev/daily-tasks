package com.daniebeler.dailytasks.repository

import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.db.TaskDao
import com.daniebeler.dailytasks.utils.today
import com.daniebeler.dailytasks.utils.tomorrow
import dev.zacsweers.metro.Inject

@Inject
class TaskRepository(
    private val taskDao: TaskDao
) {
    suspend fun getTasksOfToday(): List<Task> {
        return taskDao.getTasksFromDay(today().toEpochDays())
    }

    suspend fun getTasksOfTomorrow(): List<Task> {
        return taskDao.getTasksFromDay(tomorrow().toEpochDays())
    }

    /** Unfinished tasks of earlier days, but none from before the epoch day [since]. */
    suspend fun getOverdueTasks(since: Long): List<Task> {
        return taskDao.getUnfinishedTasksBefore(day = today().toEpochDays(), since = since)
    }

    suspend fun storeTask(task: Task): Long {
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(id: Long, isCompleted: Boolean) {
        taskDao.updateTask(id, isCompleted)
    }

    suspend fun updateTaskOrder(id: Long, orderNumber: Int) {
        taskDao.updateTaskText(id, orderNumber)
    }

    suspend fun updateTaskText(id: Long, text: String) {
        taskDao.updateTaskText(id, text)
    }

    suspend fun deleteTask(id: Long) {
        val taskToDelete = taskDao.getTaskById(id)
        taskToDelete?.let {
            taskDao.deleteTask(taskToDelete)
        }
    }
}