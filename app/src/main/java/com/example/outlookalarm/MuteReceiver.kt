package com.example.outlookalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Sends the 08:00 holiday notification, and reschedules it after a restart. */
class MuteReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            MuteScheduler.ACTION_MORNING -> {
                if (AlarmPrefs.isMuted(context)) {
                    MuteNotifier.notifyMorning(context, MuteNotifier.dateText(AlarmPrefs.getMuteEnd(context)))
                }
                MuteScheduler.reschedule(context)
            }
            Intent.ACTION_BOOT_COMPLETED -> MuteScheduler.reschedule(context)
        }
    }
}
