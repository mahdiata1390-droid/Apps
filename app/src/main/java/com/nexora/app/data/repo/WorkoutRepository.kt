package com.nexora.app.data.repo

import com.nexora.app.data.db.WorkoutDao
import com.nexora.app.data.db.WorkoutEntity
import com.nexora.app.data.db.WorkoutMath
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val dao: WorkoutDao) {
    val workouts: Flow<List<WorkoutEntity>> = dao.observeAll()

    suspend fun save(workout: WorkoutEntity): Long {
        require(workout.title.isNotBlank())
        require(workout.minutes in 1..1440)
        val normalized = workout.copy(
            title = workout.title.trim(),
            note = workout.note.trim(),
            calories = if (workout.calories > 0) workout.calories else
                WorkoutMath.estimateCalories(workout.type, workout.minutes),
        )
        return if (normalized.id == 0L) dao.insert(normalized) else {
            dao.update(normalized)
            normalized.id
        }
    }

    suspend fun delete(id: Long) = dao.deleteById(id)
}
