package com.example.outlookalarm

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView

class AppListActivity : Activity() {

    private data class AppEntry(val label: String, val pkg: String)

    private lateinit var searchBox: EditText
    private lateinit var countText: TextView
    private lateinit var listView: ListView

    private var allApps: List<AppEntry> = emptyList()
    private var shown: List<AppEntry> = emptyList()
    private val selected = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_list)

        searchBox = findViewById(R.id.searchBox)
        countText = findViewById(R.id.countText)
        listView = findViewById(R.id.appList)

        selected.addAll(AlarmPrefs.getWatchedPackages(this))
        allApps = loadApps()

        listView.choiceMode = ListView.CHOICE_MODE_MULTIPLE
        listView.setOnItemClickListener { _, _, position, _ ->
            val pkg = shown[position].pkg
            if (selected.contains(pkg)) selected.remove(pkg) else selected.add(pkg)
            listView.setItemChecked(position, selected.contains(pkg))
            updateCount()
        }

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = applyFilter()
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<Button>(R.id.resetButton).setOnClickListener {
            selected.clear()
            selected.add(AlarmPrefs.OUTLOOK_PACKAGE)
            applyFilter()
        }

        findViewById<Button>(R.id.doneButton).setOnClickListener { finish() }

        applyFilter()
    }

    override fun onPause() {
        super.onPause()
        AlarmPrefs.setWatchedPackages(this, selected.toSet())
    }

    /** Every app that can be opened from the launcher, sorted by name, without this app. */
    private fun loadApps(): List<AppEntry> {
        val pm = packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(launcherIntent, 0)
            .map { AppEntry(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.pkg != packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }

    private fun applyFilter() {
        val query = searchBox.text.toString().trim().lowercase()
        shown = allApps.filter {
            query.isEmpty() || it.label.lowercase().contains(query) || it.pkg.contains(query)
        }
        listView.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_multiple_choice,
            shown.map { it.label }
        )
        shown.forEachIndexed { index, app ->
            listView.setItemChecked(index, selected.contains(app.pkg))
        }
        updateCount()
    }

    private fun updateCount() {
        countText.text = "${selected.size} app(s) will ring the alarm"
    }
}
