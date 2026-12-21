package com.example.outlookalarm

import android.app.Notification
import android.app.NotificationManager
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class OutlookAlarmService : NotificationListenerService() {

    private val outlookPackage = "com.microsoft.office.outlook"
    private val handler = Handler(Looper.getMainLooper())
    private var lastAlarmTime = 0L
    private val cooldownMs = 10_000L

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != outlookPackage) return
        if ((sbn.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        // Logged so you can see the channel names in Logcat (filter: "OutlookAlarm")
        Log.d("OutlookAlarm", "Outlook channel: ${sbn.notification.channelId}")

        // Muted (e.g. on holiday): Outlook still notifies normally, the alarm just stays silent
        if (AlarmPrefs.isMuted(this)) return

        val now = System.currentTimeMillis()
        if (now - lastAlarmTime < cooldownMs) return
        lastAlarmTime = now

        allowAlarmThroughSilence()
        AlarmPlayer.play(applicationContext)
    }

    /**
     * If the phone is in total silence (Do Not Disturb), switch to Priority for 15 seconds
     * so the alarm can sound, then switch back. Needs Do Not Disturb access from the user.
     */
    private fun allowAlarmThroughSilence() {
        val nm = getSystemService(NotificationManager::class.java)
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

    override fun onDestroy() {
        AlarmPlayer.stop()
        super.onDestroy()
    }
}
