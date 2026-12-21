package com.example.outlookalarm

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

object AppPermissions {
    fun isListenerEnabled(ctx: Context): Boolean {
        val enabled = Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners") ?: return false
        val component = ComponentName(ctx, OutlookAlarmService::class.java).flattenToString()
        return enabled.split(":").any { it == component }
    }

    fun isDndGranted(ctx: Context): Boolean =
        ctx.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted

    fun isAccessibilityEnabled(ctx: Context): Boolean {
        val enabled = Settings.Secure.getString(ctx.contentResolver, "enabled_accessibility_services") ?: return false
        val component = ComponentName(ctx, NotificationAccessibilityService::class.java).flattenToString()
        return enabled.split(":").any { it == component }
    }

    fun isBatteryIgnored(ctx: Context): Boolean =
        ctx.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(ctx.packageName)

    fun canPostNotifications(ctx: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 33) {
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            ctx.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        }

    /** How many of the four permissions are on. */
    fun grantedCount(ctx: Context): Int =
        listOf(canPostNotifications(ctx), isListenerEnabled(ctx), isDndGranted(ctx), isBatteryIgnored(ctx)).count { it }
}
