package com.example.outlookalarm

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri

object AlarmPrefs {
    private const val FILE = "alarm_prefs"
    private const val KEY_SOUND = "sound_uri"
    private const val KEY_MUTE_UNTIL = "mute_until"
    private const val KEY_ALL_APPS = "all_apps"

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

    /** Epoch millis when the mute ends, or 0 if not muted. */
    fun getMuteUntil(ctx: Context): Long =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getLong(KEY_MUTE_UNTIL, 0L)

    fun setMuteUntil(ctx: Context, millis: Long) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_MUTE_UNTIL, millis)
            .apply()
    }

    /** When on, a notification from any personal app rings the alarm. Off by default. */
    fun ringsForAllApps(ctx: Context): Boolean =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY_ALL_APPS, false)

    fun setAllApps(ctx: Context, on: Boolean) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(KEY_ALL_APPS, on).apply()
    }

    fun isMuted(ctx: Context): Boolean = System.currentTimeMillis() < getMuteUntil(ctx)
}
