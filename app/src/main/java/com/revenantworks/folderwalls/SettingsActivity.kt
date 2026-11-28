package com.revenantworks.folderwalls

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Shows the folder, how many pictures it holds, and asks for photo access when it is missing. */
class SettingsActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var grant: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        status = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        grant = Button(this).apply {
            text = getString(R.string.grant_access)
            setOnClickListener { requestPermissions(arrayOf(Walls.readPermission), REQUEST) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(96, 96, 96, 96)
            addView(status, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            addView(grant, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { topMargin = 48 })
        })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        refresh()
    }

    private fun refresh() {
        val access = Walls.hasAccess(this)
        val count = Walls.list(this).size
        status.text = when {
            !access -> getString(R.string.status_no_access, Walls.folder.path)
            count == 0 -> getString(R.string.status_empty, Walls.folder.path)
            else -> getString(R.string.status_ok, count, Walls.folder.path)
        }
        grant.visibility = if (access) Button.GONE else Button.VISIBLE
        if (!access) grant.requestFocus()
    }

    private companion object {
        const val REQUEST = 1
    }
}
