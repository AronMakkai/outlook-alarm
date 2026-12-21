package com.example.outlookalarm

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri

object AlarmPrefs {
    private const val FILE = "alarm_prefs"
    private const val KEY_SOUND = "sound_uri"

    /** Returns the chosen alarm sound, the default alarm if never chosen, or null if set to silent. */
    fun getSoundUri(ctx: Context): Uri? {
        val prefs = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_SOUND)) {
            return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        }
        val saved = prefs.getString(KEY_SOUND, "") ?: ""
        return if (saved.isEmpty()) null else Uri.parse(saved)
    }

    fun setSoundUri(ctx: Context, uri: Uri?) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SOUND, uri?.toString() ?: "")
            .apply()
    }
}
