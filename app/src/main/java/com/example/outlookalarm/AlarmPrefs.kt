package com.example.outlookalarm

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri

object AlarmPrefs {
    const val OUTLOOK_PACKAGE = "com.microsoft.office.outlook"
    const val SLACK_PACKAGE = "com.Slack"

    private const val FILE = "alarm_prefs"
    private const val KEY_ALARM_OUTLOOK = "alarm_outlook"
    private const val KEY_ALARM_SLACK = "alarm_slack"
    private const val KEY_SOUND = "sound_uri"
    private const val KEY_MUTE_ON = "mute_on"
    private const val KEY_MUTE_START = "mute_start"
    private const val KEY_MUTE_END = "mute_end"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Returns the chosen alarm sound, the default alarm if never chosen, or null if set to silent. */
    fun getSoundUri(ctx: Context): Uri? {
        if (!prefs(ctx).contains(KEY_SOUND)) {
            return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        }
        val saved = prefs(ctx).getString(KEY_SOUND, "") ?: ""
        return if (saved.isEmpty()) null else Uri.parse(saved)
    }

    fun setSoundUri(ctx: Context, uri: Uri?) {
        prefs(ctx).edit().putString(KEY_SOUND, uri?.toString() ?: "").apply()
    }

    /** Whether notifications from this app ring the alarm. Outlook is on by default, Slack off. */
    fun isAlarmOn(ctx: Context, pkg: String): Boolean = when (pkg) {
        OUTLOOK_PACKAGE -> prefs(ctx).getBoolean(KEY_ALARM_OUTLOOK, true)
        SLACK_PACKAGE -> prefs(ctx).getBoolean(KEY_ALARM_SLACK, false)
        else -> false
    }

    fun setAlarmOn(ctx: Context, pkg: String, on: Boolean) {
        val key = when (pkg) {
            OUTLOOK_PACKAGE -> KEY_ALARM_OUTLOOK
            SLACK_PACKAGE -> KEY_ALARM_SLACK
            else -> return
        }
        prefs(ctx).edit().putBoolean(key, on).apply()
    }

    /** Whether the holiday mute switch is on. */
    fun isMuteOn(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_MUTE_ON, false)

    fun setMuteOn(ctx: Context, on: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_MUTE_ON, on).apply()
    }

    /** Start of the first day of the holiday, or 0 if not set. */
    fun getMuteStart(ctx: Context): Long = prefs(ctx).getLong(KEY_MUTE_START, 0L)

    fun setMuteStart(ctx: Context, millis: Long) {
        prefs(ctx).edit().putLong(KEY_MUTE_START, millis).apply()
    }

    /** End of the last day of the holiday, or 0 if not set. */
    fun getMuteEnd(ctx: Context): Long = prefs(ctx).getLong(KEY_MUTE_END, 0L)

    fun setMuteEnd(ctx: Context, millis: Long) {
        prefs(ctx).edit().putLong(KEY_MUTE_END, millis).apply()
    }

    /** True only when the switch is on and now is between the start and end dates. */
    fun isMuted(ctx: Context): Boolean {
        if (!isMuteOn(ctx)) return false
        val start = getMuteStart(ctx)
        val end = getMuteEnd(ctx)
        val now = System.currentTimeMillis()
        return start != 0L && end != 0L && now >= start && now <= end
    }
}
