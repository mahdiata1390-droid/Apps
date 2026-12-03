package com.nexora.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nexora.app.NexoraApp

/** Delivers the notification for one scheduled reminder. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        val channel = intent.getStringExtra(EXTRA_CHANNEL) ?: Notifier.CHANNEL_REMINDERS
        val id = intent.getIntExtra(EXTRA_ID, 0)
        Notifier.show(context, id, title, body, channel)
    }

    companion object {
        const val EXTRA_TITLE = "nexora.extra.title"
        const val EXTRA_BODY = "nexora.extra.body"
        const val EXTRA_CHANNEL = "nexora.extra.channel"
        const val EXTRA_ID = "nexora.extra.id"
    }
}

/** Re-registers every alarm after a reboot or an app update. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val app = context.applicationContext as? NexoraApp ?: return
        app.rescheduleAllReminders()
    }
}
