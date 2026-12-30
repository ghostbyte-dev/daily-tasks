package com.daniebeler.dailytasks.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.daniebeler.dailytasks.utils.TABLE_ROUTINES

@Entity(tableName = TABLE_ROUTINES)
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val intervalDays: Int,          // 1 = every day, 7 = weekly, ...
    val startDate: Long,            // epoch day of the first occurrence
    val lastGeneratedDate: Long = 0 // epoch day a task was last created for
)

/** The last day up to and including [day] on which the routine was due, or null if there is none. */
fun Routine.lastDueDay(day: Long): Long? =
    if (day < startDate) null else day - (day - startDate) % intervalDays

fun Routine.isDueOn(day: Long): Boolean = lastDueDay(day) == day

@Dao
interface RoutineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routine: Routine): Long

    @Query("SELECT * FROM $TABLE_ROUTINES")
    suspend fun getAll(): List<Routine>

    @Query("UPDATE $TABLE_ROUTINES SET name = :name, intervalDays = :intervalDays WHERE id = :id")
    suspend fun update(id: Long, name: String, intervalDays: Int)

    @Query("UPDATE $TABLE_ROUTINES SET lastGeneratedDate = :day WHERE id = :id")
    suspend fun markGenerated(id: Long, day: Long)

    /** Returns 0 if the task for [day] was already created. */
    @Query(
        "UPDATE $TABLE_ROUTINES SET lastGeneratedDate = :day " +
                "WHERE id = :id AND lastGeneratedDate < :day"
    )
    suspend fun claimDay(id: Long, day: Long): Int

    @Query("DELETE FROM $TABLE_ROUTINES WHERE id = :id")
    suspend fun delete(id: Long)
}