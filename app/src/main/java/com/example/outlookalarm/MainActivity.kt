package com.example.outlookalarm

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var startDateButton: Button
    private lateinit var endDateButton: Button
    private lateinit var muteToggleButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        MuteNotifier.ensureChannel(this)

        statusText = findViewById(R.id.statusText)
        startDateButton = findViewById(R.id.startDateButton)
        endDateButton = findViewById(R.id.endDateButton)
        muteToggleButton = findViewById(R.id.muteToggleButton)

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

        findViewById<Button>(R.id.testButton).setOnClickListener { AlarmPlayer.play(this) }

        findViewById<Button>(R.id.stopAlarmButton).setOnClickListener {
            AlarmPlayer.stop()
            toast("Alarm stopped")
        }

        findViewById<Button>(R.id.snoozeAlarmButton).setOnClickListener {
            toast(if (AlarmPlayer.snooze(this)) "Snoozed for 2 minutes" else "No alarm is ringing")
        }

        startDateButton.setOnClickListener { pickDate(isStart = true) }
        endDateButton.setOnClickListener { pickDate(isStart = false) }
        muteToggleButton.setOnClickListener { toggleMute() }

        findViewById<Button>(R.id.outlookMeetingsButton).setOnClickListener {
            toggleSwitch(AlarmPrefs.SWITCH_OUTLOOK_MEETINGS, "Outlook meeting")
        }
        findViewById<Button>(R.id.outlookEmailButton).setOnClickListener {
            toggleSwitch(AlarmPrefs.SWITCH_OUTLOOK_EMAIL, "Outlook email")
        }
        findViewById<Button>(R.id.slackAlarmButton).setOnClickListener {
            toggleSwitch(AlarmPrefs.SWITCH_SLACK, "Slack")
        }

        // TEMPORARY: simulates an Outlook notification, using the same logic as the real one
        findViewById<Button>(R.id.testNotificationButton).setOnClickListener {
            val played = AlarmTrigger.fire(this, ignoreCooldown = true)
            toast(if (played) "Simulated Outlook notification: alarm played" else "Alarm did not play (muted)")
        }

        findViewById<Button>(R.id.permissionsButton).setOnClickListener {
            startActivity(Intent(this, PermissionsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshAll()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PICK_SOUND && resultCode == RESULT_OK) {
            // Null means the user picked "Silent"
            val uri: Uri? = data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            AlarmPrefs.setSoundUri(this, uri)
            refreshAll()
        }
    }

    /** Picks the first or last day of the holiday. Alarms are silent from the start of the first day to the end of the last. */
    private fun pickDate(isStart: Boolean) {
        val current = Calendar.getInstance()
        val stored = if (isStart) AlarmPrefs.getMuteStart(this) else AlarmPrefs.getMuteEnd(this)
        if (stored != 0L) current.timeInMillis = stored

        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                if (isStart) {
                    val start = dayStart(year, month, day)
                    AlarmPrefs.setMuteStart(this, start)
                    // Keep the end date on or after the start date
                    val end = AlarmPrefs.getMuteEnd(this)
                    if (end != 0L && end < start) AlarmPrefs.setMuteEnd(this, dayEnd(year, month, day))
                } else {
                    val end = dayEnd(year, month, day)
                    val start = AlarmPrefs.getMuteStart(this)
                    if (start != 0L && end < start) {
                        toast("The end date must be on or after the start date")
                    } else {
                        AlarmPrefs.setMuteEnd(this, end)
                    }
                }
                MuteScheduler.reschedule(this)
                refreshAll()
            },
            current.get(Calendar.YEAR),
            current.get(Calendar.MONTH),
            current.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = System.currentTimeMillis()
        dialog.show()
    }

    private fun toggleMute() {
        if (AlarmPrefs.isMuteOn(this)) {
            AlarmPrefs.setMuteOn(this, false)
            MuteScheduler.reschedule(this)
            toast("Holiday mute is off. Alarms will ring.")
        } else {
            val start = AlarmPrefs.getMuteStart(this)
            val end = AlarmPrefs.getMuteEnd(this)
            when {
                start == 0L || end == 0L -> toast("Pick a start and end date first")
                end < System.currentTimeMillis() -> toast("That holiday has already ended. Pick new dates.")
                else -> {
                    AlarmPrefs.setMuteOn(this, true)
                    MuteScheduler.reschedule(this)
                    val sent = MuteNotifier.notifyStarted(this, MuteNotifier.dateText(end))
                    toast(if (sent) "Holiday mute is on. Notification sent." else "Holiday mute is on.")
                }
            }
        }
        refreshAll()
    }

    private fun refreshAll() {
        refreshMuteControls()
        refreshAppAlarmButtons()
        refreshStatus()
    }

    private fun toggleSwitch(key: String, label: String) {
        val on = !AlarmPrefs.isSwitchOn(this, key)
        AlarmPrefs.setSwitchOn(this, key, on)
        toast(if (on) "$label alerts will ring the alarm" else "$label alerts won't ring the alarm")
        refreshAll()
    }

    private fun refreshAppAlarmButtons() {
        styleToggle(
            findViewById(R.id.outlookMeetingsButton),
            "Outlook meetings",
            AlarmPrefs.isSwitchOn(this, AlarmPrefs.SWITCH_OUTLOOK_MEETINGS)
        )
        styleToggle(
            findViewById(R.id.outlookEmailButton),
            "Outlook emails",
            AlarmPrefs.isSwitchOn(this, AlarmPrefs.SWITCH_OUTLOOK_EMAIL)
        )
        styleToggle(
            findViewById(R.id.slackAlarmButton),
            "Slack alarm",
            AlarmPrefs.isSwitchOn(this, AlarmPrefs.SWITCH_SLACK)
        )
    }

    private fun styleToggle(button: Button, label: String, on: Boolean) {
        button.text = "$label: ${if (on) "ON" else "OFF"}"
        button.setBackgroundResource(if (on) R.drawable.btn_red else R.drawable.btn_gold_outline)
        button.setTextColor(getColor(if (on) R.color.white else R.color.brand_gold))
    }

    private fun refreshMuteControls() {
        val start = AlarmPrefs.getMuteStart(this)
        val end = AlarmPrefs.getMuteEnd(this)
        startDateButton.text = if (start == 0L) "Start date" else "From ${MuteNotifier.dateText(start)}"
        endDateButton.text = if (end == 0L) "End date" else "To ${MuteNotifier.dateText(end)}"

        val on = AlarmPrefs.isMuteOn(this)
        muteToggleButton.text = if (on) "Mute: ON" else "Mute: OFF"
        muteToggleButton.setBackgroundResource(if (on) R.drawable.btn_red else R.drawable.btn_gold_outline)
        muteToggleButton.setTextColor(getColor(if (on) R.color.white else R.color.brand_gold))
    }

    private fun refreshStatus() {
        val soundUri = AlarmPrefs.getSoundUri(this)
        val soundName = if (soundUri == null) {
            "Silent"
        } else {
            RingtoneManager.getRingtone(this, soundUri)?.getTitle(this) ?: "Custom sound"
        }
        val muteLine = when {
            AlarmPrefs.isMuted(this) ->
                "Holiday mute on until ${MuteNotifier.dateText(AlarmPrefs.getMuteEnd(this))}"
            AlarmPrefs.isMuteOn(this) && System.currentTimeMillis() > AlarmPrefs.getMuteEnd(this) ->
                "Holiday has finished. Switch Mute to OFF."
            AlarmPrefs.isMuteOn(this) ->
                "Holiday mute starts ${MuteNotifier.dateText(AlarmPrefs.getMuteStart(this))}"
            else -> "Alarms: ON"
        }
        statusText.text = listOf(
            muteLine,
            "Alarm sound: $soundName",
            "Permissions on: ${AppPermissions.grantedCount(this)} of 4"
        ).joinToString("\n")
    }

    /** Start of the given day, 00:00. */
    private fun dayStart(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    /** End of the given day, 23:59:59.999. */
    private fun dayEnd(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply {
            set(year, month, day, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    companion object {
        private const val OUTLOOK_PACKAGE = "com.microsoft.office.outlook"
        private const val REQ_PICK_SOUND = 1
    }
}
