package com.nexora.app.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Workout types are stored by name so the schema stays stable across versions. */
enum class WorkoutType { CARDIO, STRENGTH, WALK, YOGA, SPORT, OTHER }

@Entity(tableName = "workouts", indices = [Index("date")])
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String = WorkoutType.CARDIO.name,
    val minutes: Int,
    val calories: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<WorkoutEntity>>

    @Insert
    suspend fun insert(workout: WorkoutEntity): Long

    @Update
    suspend fun update(workout: WorkoutEntity)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM workouts")
    suspend fun deleteAll()
}

/** Rough MET-based calorie estimate for a 70 kg adult. Labelled as an estimate in the UI. */
object WorkoutMath {
    fun estimateCalories(type: String, minutes: Int): Int {
        val met = when (type) {
            WorkoutType.CARDIO.name -> 8.0
            WorkoutType.STRENGTH.name -> 5.0
            WorkoutType.WALK.name -> 3.5
            WorkoutType.YOGA.name -> 2.5
            WorkoutType.SPORT.name -> 7.0
            else -> 4.0
        }
        return (met * 3.5 * 70.0 / 200.0 * minutes.coerceAtLeast(0)).toInt()
    }
}
