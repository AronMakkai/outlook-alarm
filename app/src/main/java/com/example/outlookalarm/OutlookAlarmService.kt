package com.example.outlookalarm

import android.app.Notification
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class OutlookAlarmService : NotificationListenerService() {

    private val outlookPackage = "com.microsoft.office.outlook"
    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var lastAlarmTime = 0L
    private val cooldownMs = 10_000L

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != outlookPackage) return
        if ((sbn.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        // Logged so you can see the channel names in Logcat (filter: "OutlookAlarm")
        Log.d("OutlookAlarm", "Outlook channel: ${sbn.notification.channelId}")

        val now = System.currentTimeMillis()
        if (now - lastAlarmTime < cooldownMs) return
        lastAlarmTime = now
        playAlarm()
    }

    private fun playAlarm() {
        player?.release()
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsageType(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            setDataSource(applicationContext, uri)
            prepare()
            start()
        }
        handler.postDelayed({ player?.release(); player = null }, 5000)
    }

    override fun onDestroy() {
        player?.release()
        super.onDestroy()
    }
}
