package com.example.outlookalarm

import android.app.Notification
import android.content.Context
import android.media.RingtoneManager
import android.net.Uri

object AlarmPrefs {
    const val OUTLOOK_PACKAGE = "com.microsoft.office.outlook"
    const val SLACK_PACKAGE = "com.Slack"

    // Settings switches
    const val SWITCH_OUTLOOK_MEETINGS = "outlook_meetings"  // on by default
    const val SWITCH_OUTLOOK_EMAIL = "outlook_email"        // off by default
    const val SWITCH_SLACK = "slack"                        // off by default

    private const val FILE = "alarm_prefs"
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

    fun isSwitchOn(ctx: Context, key: String): Boolean =
        prefs(ctx).getBoolean("alarm_$key", key == SWITCH_OUTLOOK_MEETINGS)

    fun setSwitchOn(ctx: Context, key: String, on: Boolean) {
        prefs(ctx).edit().putBoolean("alarm_$key", on).apply()
    }

    /**
     * Whether a notification from this app should ring the alarm.
     * Outlook notifications are split into meetings and emails. notification may be null if it isn't known.
     */
    fun shouldRing(ctx: Context, pkg: String, notification: Notification?): Boolean = when (pkg) {
        OUTLOOK_PACKAGE ->
            if (NotificationKind.isMeeting(notification)) isSwitchOn(ctx, SWITCH_OUTLOOK_MEETINGS)
            else isSwitchOn(ctx, SWITCH_OUTLOOK_EMAIL)
        SLACK_PACKAGE -> isSwitchOn(ctx, SWITCH_SLACK)
        else -> false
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
