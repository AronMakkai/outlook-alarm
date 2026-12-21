package com.example.outlookalarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/** Sends the phone a notification about the holiday mute. */
object MuteNotifier {
    private const val CHANNEL_ID = "alarm_status"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Alarm status", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    /** Returns true if the notification was sent (needs notification permission). */
    fun notifyMuted(ctx: Context, untilText: String): Boolean {
        if (!AppPermissions.canPostNotifications(ctx)) return false
        ensureChannel(ctx)

        val openApp = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Notification alarm muted")
            .setContentText("Alarms are silent until $untilText.")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        ctx.getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
        return true
    }
}
