package com.example.outlookalarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Notifications about the holiday mute, shown on the phone. */
object MuteNotifier {
    private const val CHANNEL_ID = "alarm_status"
    private const val STATUS_ID = 1001
    private const val MORNING_ID = 1003

    private val morningPhrases = listOf(
        "Enjoy your holiday! Your alarms are resting until %s.",
        "Time to relax. Put your feet up, alarms are off until %s.",
        "Have a wonderful day off. Outlook alarms stay quiet until %s.",
        "Holiday mode is on until %s. Enjoy the sunshine and the time away.",
        "Enjoy every moment away. Your alarms return on %s."
    )

    fun ensureChannel(ctx: Context) {
        ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Alarm status", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    fun dateText(millis: Long): String =
        SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault()).format(millis)

    /** Sent when the holiday mute is switched on. Returns true if it was sent. */
    fun notifyStarted(ctx: Context, untilText: String): Boolean =
        post(ctx, STATUS_ID, "Holiday mute is on", "Alarms are silent until $untilText.")

    /** Sent every morning at 08:00 while the holiday mute is on. */
    fun notifyMorning(ctx: Context, untilText: String): Boolean {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val phrase = morningPhrases[day % morningPhrases.size].format(untilText)
        return post(ctx, MORNING_ID, "Enjoy your holiday!", phrase)
    }

    private fun post(ctx: Context, id: Int, title: String, text: String): Boolean {
        if (!AppPermissions.canPostNotifications(ctx)) return false
        ensureChannel(ctx)
        val openApp = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        ctx.getSystemService(NotificationManager::class.java).notify(id, notification)
        return true
    }
}
