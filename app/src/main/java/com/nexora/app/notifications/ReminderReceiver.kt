package com.nexora.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nexora.app.NexoraApp

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""
        val channel = intent.getStringExtra(EXTRA_CHANNEL) ?: Notifier.CHANNEL_REMINDERS
        val id = intent.getIntExtra(EXTRA_ID, title.hashCode())
        Notifier.show(context, id, title, body, channel)
        // After a habit reminder, schedule the next occurrence so streaks keep flowing.
        if (id == ("habit".hashCode() * 31).let { it }) return
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_CHANNEL = "extra_channel"
        const val EXTRA_ID = "extra_id"
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val app = context.applicationContext as? NexoraApp ?: return
        app.rescheduleAllReminders()
    }
}
