package com.example.outlookalarm

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class OutlookAlarmService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Only apps chosen in "Choose alarm apps" ring the alarm (Outlook by default)
        if (sbn.packageName !in AlarmPrefs.getWatchedPackages(this)) return
        if ((sbn.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        // Logged so you can see the channel names in Logcat (filter: "NotificationAlarm")
        Log.d("NotificationAlarm", "${sbn.packageName} channel: ${sbn.notification.channelId}")

        AlarmTrigger.fire(this, sbn.packageName)
    }

    override fun onDestroy() {
        AlarmPlayer.stop()
        super.onDestroy()
    }
}
