package com.example.outlookalarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log

object AlarmPlayer {
    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private val stopRunnable = Runnable { stop() }

    fun setMaxVolume(ctx: Context) {
        val am = ctx.getSystemService(AudioManager::class.java)
        am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
    }

    /** Plays the chosen alarm sound on the alarm channel at maximum alarm volume for 10 seconds. */
    fun play(ctx: Context) {
        val app = ctx.applicationContext
        val uri = AlarmPrefs.getSoundUri(app) ?: return
        setMaxVolume(app)
        stop()
        try {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsageType(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(app, uri)
                setVolume(1f, 1f)
                prepare()
                start()
            }
            handler.postDelayed(stopRunnable, 10_000)
        } catch (e: Exception) {
            Log.e("OutlookAlarm", "Could not play alarm", e)
            stop()
        }
    }

    fun stop() {
        handler.removeCallbacks(stopRunnable)
        player?.release()
        player = null
    }
}
