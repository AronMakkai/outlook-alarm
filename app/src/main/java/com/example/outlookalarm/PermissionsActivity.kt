package com.example.outlookalarm

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView

class PermissionsActivity : Activity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permissions)
        statusText = findViewById(R.id.permStatusText)

        findViewById<Button>(R.id.notificationButton).setOnClickListener {
            if (Build.VERSION.SDK_INT >= 33 && !AppPermissions.canPostNotifications(this)) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
            } else {
                startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                })
            }
        }
        findViewById<Button>(R.id.listenerButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        findViewById<Button>(R.id.dndButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
        findViewById<Button>(R.id.batteryButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = android.net.Uri.parse("package:$packageName")
            })
        }
        findViewById<Button>(R.id.accessibilityButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<Button>(R.id.backButton).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refreshStatus()
    }

    private fun refreshStatus() {
        statusText.text = listOf(
            "Notifications (holiday reminders): ${onOff(AppPermissions.canPostNotifications(this))}",
            "Outlook notification access: ${onOff(AppPermissions.isListenerEnabled(this))}",
            "Do Not Disturb access: ${onOff(AppPermissions.isDndGranted(this))}",
            "Battery restrictions removed: ${onOff(AppPermissions.isBatteryIgnored(this))}",
            "Accessibility access: ${onOff(AppPermissions.isAccessibilityEnabled(this))}"
        ).joinToString("\n")
    }

    private fun onOff(on: Boolean) = if (on) "ON" else "OFF"

    companion object {
        private const val REQ_NOTIFICATIONS = 2
    }
}
