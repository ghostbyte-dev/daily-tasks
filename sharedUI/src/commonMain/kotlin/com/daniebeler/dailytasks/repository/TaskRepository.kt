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

    suspend fun isTomorrowPlanned(): Boolean {
        return getTasksOfTomorrow().isNotEmpty()
    }

    /** Unfinished tasks of earlier days. */
    suspend fun getOverdueTasks(): List<Task> {
        return taskDao.getUnfinishedTasksBefore(today().toEpochDays())
    }

    /** Whether there are tasks of any day. */
    suspend fun hasTasks(): Boolean {
        return taskDao.hasTasks()
    }

    suspend fun storeTask(task: Task): Long {
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(id: Long, isCompleted: Boolean) {
        taskDao.updateTask(id, isCompleted)
    }

    suspend fun updateTaskOrder(id: Long, orderNumber: Int) {
        taskDao.updateTaskOrder(id, orderNumber)
    }

    suspend fun updateTaskText(id: Long, text: String) {
        taskDao.updateTaskText(id, text)
    }

    suspend fun deleteTask(id: Long) {
        taskDao.deleteTask(id)
    }
}
