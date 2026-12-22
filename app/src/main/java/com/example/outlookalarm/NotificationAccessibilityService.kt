package com.example.outlookalarm

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.util.Log
import android.view.accessibility.AccessibilityEvent

/**
 * Hears when a notification is posted, including notifications from the work profile.
 * It only uses the app's package name and the notification's label, not the text or the screen.
 */
class NotificationAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return

        val notification = event.parcelableData as? Notification
        if (!AlarmPrefs.shouldRing(this, pkg, notification)) return

        Log.d("OutlookAlarm", "Accessibility saw a notification from $pkg, meeting=${NotificationKind.isMeeting(notification)}")
        AlarmTrigger.fire(this)
    }

    override fun onInterrupt() {}
}
