package com.example.outlookalarm

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class OutlookAlarmService : NotificationListenerService() {

    private val outlookPackage = "com.microsoft.office.outlook"

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return  // ignore our own notifications
        if (!AlarmPrefs.ringsForAllApps(this) && sbn.packageName != outlookPackage) return
        if ((sbn.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        // Logged so you can see the channel names in Logcat (filter: "OutlookAlarm")
        Log.d("OutlookAlarm", "Outlook channel: ${sbn.notification.channelId}")

        AlarmTrigger.fire(this)
    }

    override fun onDestroy() {
        AlarmPlayer.stop()
        super.onDestroy()
    }
}
