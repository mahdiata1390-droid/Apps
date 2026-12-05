package com.nexora.app

import android.app.Application
import com.nexora.app.core.Dates
import com.nexora.app.data.db.NexoraDatabase
import com.nexora.app.data.prefs.SettingsRepository
import com.nexora.app.notifications.Notifier
import com.nexora.app.notifications.ReminderScheduler
import com.nexora.app.ui.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NexoraApp : Application() {
    val database: NexoraDatabase by lazy { NexoraDatabase.get(this) }
    val settings: SettingsRepository by lazy { SettingsRepository(this) }
    val reminders: ReminderScheduler by lazy { ReminderScheduler(this) }
    val container: AppContainer by lazy { AppContainer(this) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        Notifier.ensureChannels(this)
    }

    /** Android drops pending alarms on reboot and on app updates, so they are registered again here. */
    fun rescheduleAllReminders() {
        appScope.launch {
            val current = settings.current()
            reminders.scheduleAll(
                tasks = database.taskDao().getWithReminders(),
                events = database.eventDao().getUpcomingWithReminders(Dates.now()),
                habits = database.habitDao().getWithReminders(),
                persistDailyHour = if (current.notificationsDailyPlan) current.dailyPlanHour else null,
                persian = current.persian,
            )
        }
    }
}
