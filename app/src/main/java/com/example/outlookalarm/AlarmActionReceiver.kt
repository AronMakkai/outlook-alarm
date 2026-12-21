package com.example.outlookalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Handles the Snooze and Stop buttons on the ringing alarm notification. */
class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            AlarmPlayer.ACTION_SNOOZE -> AlarmPlayer.snooze(context)
            AlarmPlayer.ACTION_STOP -> AlarmPlayer.stop()
        }
    }
}
