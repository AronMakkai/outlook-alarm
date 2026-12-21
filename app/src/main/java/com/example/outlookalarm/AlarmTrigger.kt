package com.example.outlookalarm

import android.app.NotificationManager
import android.content.Context
import android.os.Handler
import android.os.Looper

/** Shared alarm logic, used by real Outlook notifications and the temporary test button. */
object AlarmTrigger {
    private val handler = Handler(Looper.getMainLooper())
    private var lastAlarmTime = 0L
    private const val COOLDOWN_MS = 10_000L

    /** Returns true if the alarm was played. */
    fun fire(ctx: Context, ignoreCooldown: Boolean = false): Boolean {
        val app = ctx.applicationContext

        // Muted (e.g. on holiday): the alarm stays silent
        if (AlarmPrefs.isMuted(app)) return false

        val now = System.currentTimeMillis()
        if (!ignoreCooldown && now - lastAlarmTime < COOLDOWN_MS) return false
        lastAlarmTime = now

        allowAlarmThroughSilence(app)
        AlarmPlayer.play(app)
        return true
    }

    /**
     * If the phone is in total silence (Do Not Disturb), switch to Priority for 15 seconds
     * so the alarm can sound, then switch back. Needs Do Not Disturb access from the user.
     */
    private fun allowAlarmThroughSilence(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        if (!nm.isNotificationPolicyAccessGranted) return
        if (nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_NONE) return

        nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        handler.postDelayed({
            // Only switch back if we're still in the mode we set, so we don't undo a user change
            if (nm.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_PRIORITY) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE)
            }
        }, 15_000)
    }
}
