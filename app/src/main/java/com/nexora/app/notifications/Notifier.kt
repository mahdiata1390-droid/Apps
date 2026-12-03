package com.nexora.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.nexora.app.MainActivity
import com.nexora.app.R

object Notifier {
    const val CHANNEL_REMINDERS = "nexora_reminders"
    const val CHANNEL_DAILY = "nexora_daily"
    const val CHANNEL_BUDGET = "nexora_budget"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val reminders = NotificationChannel(
            CHANNEL_REMINDERS,
            "Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Task, event, habit and goal reminders"
            enableVibration(true)
        }
        val daily = NotificationChannel(
            CHANNEL_DAILY,
            "Daily planning",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Morning plan and daily summary" }
        val budget = NotificationChannel(
            CHANNEL_BUDGET,
            "Budget alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Budget warning notifications" }
        manager.createNotificationChannels(listOf(reminders, daily, budget))
    }

    fun show(context: Context, id: Int, title: String, body: String, channel: String = CHANNEL_REMINDERS) {
        ensureChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked between check and notify — nothing else to do.
        }
    }

    fun remind(context: Context, id: Int, title: String, body: String, channel: String = CHANNEL_REMINDERS) {
        show(context, id, title, body, channel)
    }
}
