package com.daniebeler.dailytasks.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): Task?

    @Query("SELECT * FROM tasks WHERE date = :day")
    suspend fun getTasksFromDay(day: Long): List<Task>

    /** Unfinished tasks from [since] until the day before [day], newest first. */
    @Query(
        "SELECT * FROM tasks WHERE isCompleted = 0 AND date >= :since AND date < :day " +
                "ORDER BY date DESC, orderNumber"
    )
    suspend fun getUnfinishedTasksBefore(day: Long, since: Long): List<Task>

    @Query("UPDATE tasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateTask(id: Long, isCompleted: Boolean)

    @Query("UPDATE tasks SET name = :text WHERE id = :id")
    suspend fun updateTaskText(id: Long, text: String)

    @Query("UPDATE tasks SET orderNumber = :orderNumber WHERE id = :id")
    suspend fun updateTaskText(id: Long, orderNumber: Int)

    @Delete()
    suspend fun deleteTask(task: Task)
}