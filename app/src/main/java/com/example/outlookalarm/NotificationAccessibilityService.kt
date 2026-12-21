package com.example.outlookalarm

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent

/**
 * Hears when a notification is posted, including notifications from the work profile.
 * It only uses the app's package name, not the text of the notification or the screen.
 */
class NotificationAccessibilityService : AccessibilityService() {

    private val OUTLOOK_PACKAGE = "com.microsoft.office.outlook"

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return
        if (pkg != OUTLOOK_PACKAGE) return

        Log.d("OutlookAlarm", "Accessibility saw a notification from $pkg")
        AlarmTrigger.fire(this, pkg)
    }

    override fun onInterrupt() {}
}
