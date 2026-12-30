package com.daniebeler.dailytasks.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Query("SELECT * FROM tasks WHERE date = :day")
    suspend fun getTasksFromDay(day: Long): List<Task>

    /** Unfinished tasks from before [day], newest first. */
    @Query(
        "SELECT * FROM tasks WHERE isCompleted = 0 AND date < :day " +
                "ORDER BY date DESC, orderNumber"
    )
    suspend fun getUnfinishedTasksBefore(day: Long): List<Task>

    @Query("SELECT EXISTS(SELECT 1 FROM tasks)")
    suspend fun hasTasks(): Boolean

    @Query("UPDATE tasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateTask(id: Long, isCompleted: Boolean)

    @Query("UPDATE tasks SET name = :text WHERE id = :id")
    suspend fun updateTaskText(id: Long, text: String)

    @Query("UPDATE tasks SET orderNumber = :orderNumber WHERE id = :id")
    suspend fun updateTaskOrder(id: Long, orderNumber: Int)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)
}
