package com.daniebeler.dailytasks.repository

import com.daniebeler.dailytasks.db.Routine
import com.daniebeler.dailytasks.db.RoutineDao
import dev.zacsweers.metro.Inject

@Inject
class RoutineRepository(
    private val dao: RoutineDao
) {
    suspend fun getAll() = dao.getAll()
    suspend fun add(routine: Routine) = dao.insert(routine)
    suspend fun update(id: Long, name: String, intervalDays: Int) =
        dao.update(id, name, intervalDays)

    suspend fun markGenerated(id: Long, day: Long) = dao.markGenerated(id, day)

    /** Marks [day] as generated. False if it already was, maybe by the iOS widget. */
    suspend fun claimDay(id: Long, day: Long): Boolean = dao.claimDay(id, day) > 0

    suspend fun delete(id: Long) = dao.delete(id)
}