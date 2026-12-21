package com.example.outlookalarm

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri

object AlarmPrefs {
    const val OUTLOOK_PACKAGE = "com.microsoft.office.outlook"

    private const val FILE = "alarm_prefs"
    private const val KEY_MUTE_UNTIL = "mute_until"
    private const val KEY_APPS = "watched_apps"
    private const val KEY_SOUND_PREFIX = "sound_"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /**
     * The alarm sound for an app. pkg = null means the default alarm sound.
     * Returns null if the app is set to silent.
     */
    fun getSoundUriFor(ctx: Context, pkg: String?): Uri? {
        val default = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        if (pkg == null) return default
        val key = KEY_SOUND_PREFIX + pkg
        if (!prefs(ctx).contains(key)) return default
        val saved = prefs(ctx).getString(key, "") ?: ""
        return if (saved.isEmpty()) null else Uri.parse(saved)
    }

    fun setSoundUriFor(ctx: Context, pkg: String, uri: Uri?) {
        prefs(ctx).edit().putString(KEY_SOUND_PREFIX + pkg, uri?.toString() ?: "").apply()
    }

    /** Apps whose notifications ring the alarm. Defaults to Outlook only. */
    fun getWatchedPackages(ctx: Context): Set<String> {
        if (!prefs(ctx).contains(KEY_APPS)) return setOf(OUTLOOK_PACKAGE)
        return prefs(ctx).getStringSet(KEY_APPS, emptySet())?.toSet() ?: emptySet()
    }

    fun setWatchedPackages(ctx: Context, packages: Set<String>) {
        prefs(ctx).edit().putStringSet(KEY_APPS, packages.toSet()).apply()
    }

    /** Epoch millis when the mute ends, or 0 if not muted. */
    fun getMuteUntil(ctx: Context): Long = prefs(ctx).getLong(KEY_MUTE_UNTIL, 0L)

    fun setMuteUntil(ctx: Context, millis: Long) {
        prefs(ctx).edit().putLong(KEY_MUTE_UNTIL, millis).apply()
    }

    fun isMuted(ctx: Context): Boolean = System.currentTimeMillis() < getMuteUntil(ctx)
}
