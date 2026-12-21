package com.example.outlookalarm

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri

object AlarmPrefs {
    const val OUTLOOK_PACKAGE = "com.microsoft.office.outlook"

    private const val FILE = "alarm_prefs"
    private const val KEY_SOUND = "sound_uri"
    private const val KEY_MUTE_UNTIL = "mute_until"
    private const val KEY_APPS = "watched_apps"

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

    /** Apps whose notifications ring the alarm. Defaults to Outlook only. */
    fun getWatchedPackages(ctx: Context): Set<String> {
        val prefs = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_APPS)) return setOf(OUTLOOK_PACKAGE)
        return prefs.getStringSet(KEY_APPS, emptySet())?.toSet() ?: emptySet()
    }

    fun setWatchedPackages(ctx: Context, packages: Set<String>) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_APPS, packages.toSet())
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

    fun isMuted(ctx: Context): Boolean = System.currentTimeMillis() < getMuteUntil(ctx)
}
