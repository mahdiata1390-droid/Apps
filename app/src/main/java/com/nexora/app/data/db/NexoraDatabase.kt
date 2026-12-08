package com.nexora.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TaskEntity::class,
        GoalEntity::class,
        GoalMilestoneEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        EventEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        DebtEntity::class,
        NoteEntity::class,
        ProjectEntity::class,
        ProjectMilestoneEntity::class,
        LearningItemEntity::class,
        StudySessionEntity::class,
        LifeItemEntity::class,
        AiMessageEntity::class,
        WorkoutEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class NexoraDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun goalDao(): GoalDao
    abstract fun goalMilestoneDao(): GoalMilestoneDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun eventDao(): EventDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun debtDao(): DebtDao
    abstract fun noteDao(): NoteDao
    abstract fun projectDao(): ProjectDao
    abstract fun projectMilestoneDao(): ProjectMilestoneDao
    abstract fun learningItemDao(): LearningItemDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun lifeItemDao(): LifeItemDao
    abstract fun aiMessageDao(): AiMessageDao
    abstract fun workoutDao(): WorkoutDao

    companion object {
        /** Archive support added in v2 — keeps existing installs' history intact. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE goals ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE tasks ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** Fitness module added in v3. Only creates a new table; no existing data is touched. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `workouts` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`type` TEXT NOT NULL, " +
                        "`minutes` INTEGER NOT NULL, " +
                        "`calories` INTEGER NOT NULL, " +
                        "`date` INTEGER NOT NULL, " +
                        "`note` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workouts_date` ON `workouts` (`date`)")
            }
        }

        @Volatile
        private var instance: NexoraDatabase? = null

        fun get(context: Context): NexoraDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, NexoraDatabase::class.java, "nexora.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
                .also { instance = it }
        }
    }
}
