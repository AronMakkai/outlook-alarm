package com.example.outlookalarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log

object AlarmPlayer {
    const val ACTION_SNOOZE = "com.example.outlookalarm.SNOOZE"
    const val ACTION_STOP = "com.example.outlookalarm.STOP"

    private const val RING_MAX_MS = 120_000L   // stops by itself after 2 minutes if nobody acts
    private const val SNOOZE_MS = 120_000L     // snooze length: 2 minutes
    private const val CHANNEL_ID = "alarm_ringing"
    private const val RING_NOTIFICATION_ID = 1002

    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var appCtx: Context? = null
    private var currentPkg: String? = null
    private val autoStop = Runnable { stop() }
    private val snoozeReplay = Runnable { appCtx?.let { play(it, currentPkg) } }

    fun setMaxVolume(ctx: Context) {
        val am = ctx.getSystemService(AudioManager::class.java)
        am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
    }

    fun isRinging(): Boolean = player != null

    /**
     * Starts the alarm with the sound chosen for [pkg] (null = default sound).
     * It keeps ringing until stopped or snoozed.
     */
    fun play(ctx: Context, pkg: String?) {
        val app = ctx.applicationContext
        appCtx = app
        currentPkg = pkg
        val uri = AlarmPrefs.getSoundUriFor(app, pkg) ?: return
        stop()
        setMaxVolume(app)
        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            mp.setDataSource(app, uri)
            mp.isLooping = true
            mp.setVolume(1f, 1f)
            mp.prepare()
            mp.start()
            player = mp
            showRingingNotification(app)
            handler.postDelayed(autoStop, RING_MAX_MS)
        } catch (e: Exception) {
            Log.e("NotificationAlarm", "Could not play alarm", e)
            halt()
        }
    }

    /** Silences the alarm and replays it after 2 minutes. Returns false if no alarm is ringing. */
    fun snooze(ctx: Context): Boolean {
        if (!isRinging()) return false
        appCtx = ctx.applicationContext
        halt()
        handler.postDelayed(snoozeReplay, SNOOZE_MS)
        return true
    }

    /** Stops the alarm completely, including any snooze. */
    fun stop() {
        handler.removeCallbacks(snoozeReplay)
        halt()
    }

    private fun halt() {
        handler.removeCallbacks(autoStop)
        player?.release()
        player = null
        appCtx?.getSystemService(NotificationManager::class.java)?.cancel(RING_NOTIFICATION_ID)
    }

    private fun showRingingNotification(ctx: Context) {
        if (!AppPermissions.canPostNotifications(ctx)) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Alarm ringing", NotificationManager.IMPORTANCE_HIGH)
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            ctx, 1,
            Intent(ctx, AlarmActionReceiver::class.java).setAction(ACTION_SNOOZE),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getBroadcast(
            ctx, 2,
            Intent(ctx, AlarmActionReceiver::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        val icon = Icon.createWithResource(ctx, android.R.drawable.ic_lock_idle_alarm)
        val notification = Notification.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Notification alarm")
            .setContentText("New notification")
            .setCategory(Notification.CATEGORY_ALARM)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(icon, "Snooze 2 min", snoozeIntent).build())
            .addAction(Notification.Action.Builder(icon, "Stop", stopIntent).build())
            .build()
        nm.notify(RING_NOTIFICATION_ID, notification)
    }
}
