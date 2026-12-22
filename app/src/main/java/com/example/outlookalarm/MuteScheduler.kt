package com.example.outlookalarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/** Schedules the 08:00 holiday notification while the holiday mute is on. */
object MuteScheduler {
    const val ACTION_MORNING = "com.example.outlookalarm.MORNING_REMINDER"
    private const val REQUEST_CODE = 10
    private const val HOUR = 8

    private fun pendingIntent(ctx: Context): PendingIntent = PendingIntent.getBroadcast(
        ctx,
        REQUEST_CODE,
        Intent(ctx, MuteReceiver::class.java).setAction(ACTION_MORNING),
        PendingIntent.FLAG_IMMUTABLE
    )

    /** Cancels any scheduled reminder, then schedules the next 08:00 if the holiday mute is on. */
    fun reschedule(ctx: Context) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        am.cancel(pendingIntent(ctx))

        if (!AlarmPrefs.isMuteOn(ctx)) return
        val start = AlarmPrefs.getMuteStart(ctx)
        val end = AlarmPrefs.getMuteEnd(ctx)
        if (start == 0L || end == 0L) return

        val next = nextMorning(System.currentTimeMillis(), start, end) ?: return
        val pi = pendingIntent(ctx)
        // Exact timing if the user has allowed alarms; otherwise close to 08:00
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
        }
    }

    /** The next 08:00 that is after now and inside the holiday, or null if none is left. */
    fun nextMorning(now: Long, start: Long, end: Long): Long? {
        val cal = Calendar.getInstance().apply {
            timeInMillis = maxOf(now, start)
            set(Calendar.HOUR_OF_DAY, HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= now) cal.add(Calendar.DAY_OF_MONTH, 1)
        return if (cal.timeInMillis <= end) cal.timeInMillis else null
    }
}
