package com.example.outlookalarm

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class OutlookAlarmService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return  // ignore our own notifications
        if (!AlarmPrefs.shouldRing(this, sbn.packageName, sbn.notification)) return
        if ((sbn.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        // Logged so you can see how Outlook labels meetings and emails (filter: "OutlookAlarm")
        Log.d(
            "OutlookAlarm",
            "${sbn.packageName} channel=${sbn.notification.channelId} " +
                "category=${sbn.notification.category} meeting=${NotificationKind.isMeeting(sbn.notification)}"
        )

        AlarmTrigger.fire(this)
    }

    override fun onDestroy() {
        AlarmPlayer.stop()
        super.onDestroy()
    }
}
