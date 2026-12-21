package com.example.outlookalarm

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private enum class Style { RED, GOLD_OUTLINE, GOLD_FILLED }

    private lateinit var muteStatusText: TextView
    private lateinit var openAppsContainer: LinearLayout
    private lateinit var soundSummaryContainer: LinearLayout
    private var pendingSoundPkg: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        MuteNotifier.ensureChannel(this)

        muteStatusText = findViewById(R.id.muteStatusText)
        openAppsContainer = findViewById(R.id.openAppsContainer)
        soundSummaryContainer = findViewById(R.id.soundSummaryContainer)

        findViewById<Button>(R.id.stopAlarmButton).setOnClickListener {
            AlarmPlayer.stop()
            toast("Alarm stopped")
        }
        findViewById<Button>(R.id.snoozeAlarmButton).setOnClickListener {
            toast(if (AlarmPlayer.snooze(this)) "Snoozed for 2 minutes" else "No alarm is ringing")
        }

        findViewById<Button>(R.id.muteButton).setOnClickListener { pickMuteDate() }
        findViewById<Button>(R.id.clearMuteButton).setOnClickListener {
            AlarmPrefs.setMuteUntil(this, 0L)
            refreshAll()
            toast("Alarms are back on")
        }

        findViewById<Button>(R.id.appsButton).setOnClickListener {
            startActivity(Intent(this, AppListActivity::class.java))
        }

        findViewById<Button>(R.id.testButton).setOnClickListener { AlarmPlayer.play(this, null) }
        findViewById<Button>(R.id.volumeButton).setOnClickListener {
            AlarmPlayer.setMaxVolume(this)
            toast("Alarm volume set to maximum")
        }
        findViewById<Button>(R.id.permissionsButton).setOnClickListener {
            startActivity(Intent(this, PermissionsActivity::class.java))
        }

        // TEMPORARY: simulates a notification, using the same logic as the real one
        findViewById<Button>(R.id.testNotificationButton).setOnClickListener {
            val played = AlarmTrigger.fire(this, null, ignoreCooldown = true)
            toast(if (played) "Simulated notification: alarm played" else "Alarm did not play (muted)")
        }
    }

    override fun onResume() {
        super.onResume()
        refreshAll()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PICK_SOUND) {
            val pkg = pendingSoundPkg
            pendingSoundPkg = null
            if (pkg != null && resultCode == RESULT_OK) {
                // Null means the user picked "Silent"
                val uri: Uri? = data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                AlarmPrefs.setSoundUriFor(this, pkg, uri)
            }
            refreshAll()
        }
    }

    private fun refreshAll() {
        refreshMuteStatus()
        refreshOpenButtons()
        refreshSoundSummary()
    }

    private fun refreshMuteStatus() {
        muteStatusText.text = if (AlarmPrefs.isMuted(this)) {
            "Muted until ${formatDate(AlarmPrefs.getMuteUntil(this))}"
        } else {
            "Alarms are on"
        }
    }

    /** One Open button per app that rings the alarm. */
    private fun refreshOpenButtons() {
        openAppsContainer.removeAllViews()
        val watched = watchedSorted()
        if (watched.isEmpty()) {
            openAppsContainer.addView(hintText("No apps selected yet. Tap Choose alarm apps below."))
            return
        }
        var added = 0
        for (pkg in watched) {
            val launch = packageManager.getLaunchIntentForPackage(pkg) ?: continue
            openAppsContainer.addView(
                styledButton("Open ${AppUtil.label(this, pkg)}", Style.RED) { startActivity(launch) }
            )
            added++
        }
        if (added == 0) openAppsContainer.addView(hintText("The selected apps are not installed on this phone."))
    }

    /** Every watched app with the sound it uses. Tap a row to change the sound. */
    private fun refreshSoundSummary() {
        soundSummaryContainer.removeAllViews()
        val watched = watchedSorted()
        if (watched.isEmpty()) {
            soundSummaryContainer.addView(hintText("No apps selected yet."))
            return
        }
        for (pkg in watched) {
            val text = "${AppUtil.label(this, pkg)}  ·  ${soundName(AlarmPrefs.getSoundUriFor(this, pkg))}"
            soundSummaryContainer.addView(summaryRow(text) { pickSoundFor(pkg) })
        }
    }

    private fun pickSoundFor(pkg: String) {
        pendingSoundPkg = pkg
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Sound for ${AppUtil.label(this@MainActivity, pkg)}")
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, AlarmPrefs.getSoundUriFor(this@MainActivity, pkg))
        }
        startActivityForResult(intent, REQ_PICK_SOUND)
    }

    /** Lets the user pick a date; alarms stay silent until the end of that day. */
    private fun pickMuteDate() {
        val today = Calendar.getInstance()
        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                // End of the chosen day, so the alarm comes back on the morning after
                val end = Calendar.getInstance().apply {
                    set(year, month, day, 23, 59, 59)
                    set(Calendar.MILLISECOND, 999)
                }
                AlarmPrefs.setMuteUntil(this, end.timeInMillis)
                refreshAll()

                val dateText = formatDate(end.timeInMillis)
                val notified = MuteNotifier.notifyMuted(this, dateText)
                toast(
                    if (notified) "Alarms muted until $dateText. Notification sent."
                    else "Alarms muted until $dateText. Turn on notifications in Permissions to get a reminder."
                )
            },
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = System.currentTimeMillis()
        dialog.show()
    }

    private fun watchedSorted(): List<String> =
        AlarmPrefs.getWatchedPackages(this).sortedBy { AppUtil.label(this, it).lowercase() }

    private fun soundName(uri: Uri?): String = if (uri == null) {
        "Silent"
    } else {
        RingtoneManager.getRingtone(this, uri)?.getTitle(this) ?: "Custom sound"
    }

    private fun styledButton(label: String, style: Style, onClick: () -> Unit): Button {
        val button = Button(this)
        button.text = label
        button.isAllCaps = false
        button.minHeight = dp(52)
        when (style) {
            Style.RED -> {
                button.setBackgroundResource(R.drawable.btn_red)
                button.setTextColor(getColor(R.color.white))
            }
            Style.GOLD_OUTLINE -> {
                button.setBackgroundResource(R.drawable.btn_gold_outline)
                button.setTextColor(getColor(R.color.brand_gold))
            }
            Style.GOLD_FILLED -> {
                button.setBackgroundResource(R.drawable.btn_gold_filled)
                button.setTextColor(getColor(R.color.black))
            }
        }
        button.setOnClickListener { onClick() }
        button.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(10) }
        return button
    }

    private fun summaryRow(text: String, onClick: () -> Unit): TextView {
        val row = TextView(this)
        row.text = text
        row.setBackgroundResource(R.drawable.card_bg)
        row.setTextColor(getColor(R.color.white))
        row.textSize = 15f
        row.setPadding(dp(14), dp(14), dp(14), dp(14))
        row.setOnClickListener { onClick() }
        row.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(8) }
        return row
    }

    private fun hintText(text: String): TextView {
        val view = TextView(this)
        view.text = text
        view.setTextColor(getColor(R.color.brand_grey))
        view.textSize = 14f
        view.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(8) }
        return view
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun formatDate(millis: Long): String =
        SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault()).format(millis)

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    companion object {
        private const val REQ_PICK_SOUND = 1
    }
}
