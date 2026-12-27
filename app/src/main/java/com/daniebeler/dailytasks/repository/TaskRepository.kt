package com.daniebeler.dailytasks.repository

import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.db.TaskDao
import java.time.LocalDate
import dev.zacsweers.metro.Inject

@Inject
class TaskRepository(
    private val taskDao: TaskDao
) {
    suspend fun getTasksOfToday(): List<Task> {
        return taskDao.getTasksFromDay(LocalDate.now().toEpochDay())
    }

    suspend fun getTasksOfTomorrow(): List<Task> {
        return taskDao.getTasksFromDay(LocalDate.now().toEpochDay().plus(1))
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