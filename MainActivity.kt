package com.example.smsforwarder

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private val perms = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_SMS
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("cfg", Context.MODE_PRIVATE)
        val pad = (20 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        val info = TextView(this).apply {
            text = "Enter the number that should receive forwarded SMS (with country code, e.g. +919876543210)."
        }
        val number = EditText(this).apply {
            hint = "+91XXXXXXXXXX"
            inputType = InputType.TYPE_CLASS_PHONE
            setText(prefs.getString("target", ""))
        }
        val toggle = Switch(this).apply {
            text = "Forwarding enabled  "
            isChecked = prefs.getBoolean("enabled", false)
        }
        val save = Button(this).apply { text = "Save" }
        val status = TextView(this)

        save.setOnClickListener {
            val n = number.text.toString().trim()
            if (n.length < 6) {
                Toast.makeText(this, "Enter a valid number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putString("target", n).putBoolean("enabled", toggle.isChecked).apply()
            if (!hasPerms()) requestPermissions(perms, 1)
            status.text = if (toggle.isChecked) "Active: forwarding to $n" else "Saved (forwarding is off)"
        }

        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = pad / 2 }
        listOf(info, number, toggle, save, status).forEach { root.addView(it, lp) }
        setContentView(root)

        if (!hasPerms()) requestPermissions(perms, 1)
    }

    private fun hasPerms() = perms.all {
        checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
    }
}
