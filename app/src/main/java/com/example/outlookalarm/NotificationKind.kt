package com.example.outlookalarm

import android.app.Notification

/** Works out whether a notification is about a meeting or calendar event. Anything else counts as an email. */
object NotificationKind {
    private val meetingWords = listOf("calendar", "meeting", "event", "reminder")

    fun isMeeting(n: Notification?): Boolean {
        if (n == null) return false
        if (n.category == Notification.CATEGORY_EVENT || n.category == Notification.CATEGORY_REMINDER) return true
        if (n.category == Notification.CATEGORY_EMAIL) return false
        val channel = n.channelId?.lowercase() ?: return false
        return meetingWords.any { channel.contains(it) }
    }
}
