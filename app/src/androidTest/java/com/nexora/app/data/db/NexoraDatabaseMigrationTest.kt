package com.nexora.app.data.db

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NexoraDatabaseMigrationTest {
    private val dbName = "migration-test"
    @get:Rule val helper = MigrationTestHelper(
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation(),
        NexoraDatabase::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test fun migrate1To3_keepsExistingRowsAndAddsFitness() {
        helper.createDatabase(dbName, 1).apply {
            execSQL("INSERT INTO tasks (id,title,description,dueAt,remindAt,completed,priority,listName,recurrence,createdAt,updatedAt) VALUES (1,'legacy task','',0,NULL,0,1,'Inbox','NONE',1,1)")
            close()
        }
        helper.runMigrationsAndValidate(dbName, 3, true, NexoraDatabase.MIGRATION_1_2, NexoraDatabase.MIGRATION_2_3).use { db ->
            db.query("SELECT title, archived FROM tasks WHERE id=1").use { cursor ->
                check(cursor.moveToFirst())
                assertEquals("legacy task", cursor.getString(0))
                assertEquals(0, cursor.getInt(1))
            }
            db.query("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='workouts'").use { cursor ->
                check(cursor.moveToFirst())
                assertEquals(1, cursor.getInt(0))
            }
        }
    }
}
