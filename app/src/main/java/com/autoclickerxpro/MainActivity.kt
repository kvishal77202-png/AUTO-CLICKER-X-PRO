package com.autoclickerxpro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(android.graphics.Color.rgb(16,16,19))
        }
        val title = TextView(this).apply {
            text = "AUTO CLICKER X PRO"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.rgb(255,45,70))
        }
        val info = TextView(this).apply {
            text = "Floating tap controls\nDefault interval: 100 ms\nMinimum interval: 50 ms"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0,24,0,24)
        }
        fun button(label: String, action: () -> Unit) = Button(this).apply { text=label; setOnClickListener { action() } }
        root.addView(title); root.addView(info)
        root.addView(button("1. ENABLE ACCESSIBILITY SERVICE") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(button("2. ALLOW DISPLAY OVER OTHER APPS") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else Toast.makeText(this, "Overlay permission already allowed", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("3. START FLOATING CLICKER") {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Allow overlay permission first", Toast.LENGTH_LONG).show()
            } else {
                val intent = Intent(this, OverlayService::class.java)
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
            }
        })
        root.addView(button("STOP FLOATING CLICKER") { stopService(Intent(this, OverlayService::class.java)) })
        setContentView(root)
    }
}
