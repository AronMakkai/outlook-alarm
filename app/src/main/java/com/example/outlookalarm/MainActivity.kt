package com.example.outlookalarm

import android.app.Activity
import android.content.ComponentName
import android.app.NotificationManager
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast


class MainActivity : Activity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        statusText = findViewById(R.id.statusText)

        findViewById<Button>(R.id.openOutlookButton).setOnClickListener {
            val intent = packageManager.getLaunchIntentForPackage(OUTLOOK_PACKAGE)
            if (intent != null) startActivity(intent) else toast("Outlook is not installed")
        }

        findViewById<Button>(R.id.chooseSoundButton).setOnClickListener {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose alarm sound")
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, AlarmPrefs.getSoundUri(this@MainActivity))
            }
            startActivityForResult(intent, REQ_PICK_SOUND)
        }

        findViewById<Button>(R.id.volumeButton).setOnClickListener {
            AlarmPlayer.setMaxVolume(this)
            toast("Alarm volume set to maximum")
        }

        findViewById<Button>(R.id.testButton).setOnClickListener {
            AlarmPlayer.play(this)
        }

        findViewById<Button>(R.id.listenerButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<Button>(R.id.dndButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }

        findViewById<Button>(R.id.batteryButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:$packageName")
            })
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PICK_SOUND && resultCode == RESULT_OK) {
            // Null means the user picked "Silent"
            val uri: Uri? = data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            AlarmPrefs.setSoundUri(this, uri)
            refreshStatus()
        }
    }

    private fun refreshStatus() {
        val nm = getSystemService(NotificationManager::class.java)
        val pm = getSystemService(PowerManager::class.java)
        val soundUri = AlarmPrefs.getSoundUri(this)
        val soundName = if (soundUri == null) {
            "Silent"
        } else {
            RingtoneManager.getRingtone(this, soundUri)?.getTitle(this) ?: "Custom sound"
        }
        statusText.text = listOf(
            "Outlook notifications access: ${onOff(isListenerEnabled())}",
            "Do Not Disturb access: ${onOff(nm.isNotificationPolicyAccessGranted)}",
            "Battery restrictions removed: ${onOff(pm.isIgnoringBatteryOptimizations(packageName))}",
            "Alarm sound: $soundName"
        ).joinToString("\n")
    }

    private fun isListenerEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        val component = ComponentName(this, OutlookAlarmService::class.java).flattenToString()
        return enabled.split(":").any { it == component }
    }

    private fun onOff(on: Boolean) = if (on) "ON" else "OFF"

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    companion object {
        private const val OUTLOOK_PACKAGE = "com.microsoft.office.outlook"
        private const val REQ_PICK_SOUND = 1
    }
}
