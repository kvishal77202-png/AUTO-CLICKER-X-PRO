package com.autoclickerxpro

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        startNotice()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createBubble()
    }

    private fun startNotice() {
        val channel = "acx_controls"
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel(channel, "Clicker controls", NotificationManager.IMPORTANCE_LOW))
        val notification: Notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, channel).setContentTitle("AUTO CLICKER X PRO").setContentText("Floating controls are active").setSmallIcon(android.R.drawable.ic_media_play).build()
        else Notification.Builder(this).setContentTitle("AUTO CLICKER X PRO").setContentText("Floating controls are active").setSmallIcon(android.R.drawable.ic_media_play).build()
        startForeground(7, notification)
    }

    private fun layoutParams(w: Int, h: Int): WindowManager.LayoutParams =
        WindowManager.LayoutParams(w, h, if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START }

    private fun createBubble() {
        val b = TextView(this).apply {
            text = "+"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(190, 0, 35))
            elevation = 12f
        }
        val p = layoutParams(58, 58).apply { x = 60; y = 240 }
        bubbleParams = p
        b.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f; var sy = 0f; var ox = 0; var oy = 0; var moved = false
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; ox=p.x; oy=p.y; moved=false; return true }
                    MotionEvent.ACTION_MOVE -> { val dx=(e.rawX-sx).toInt(); val dy=(e.rawY-sy).toInt(); if (kotlin.math.abs(dx)+kotlin.math.abs(dy)>8) moved=true; p.x=ox+dx; p.y=oy+dy; wm.updateViewLayout(b,p); return true }
                    MotionEvent.ACTION_UP -> { if (!moved) togglePanel(); return true }
                }
                return true
            }
        })
        bubble = b
        wm.addView(b, p)
    }

    private fun togglePanel() {
        if (panel != null) { wm.removeView(panel); panel = null; return }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(28, 28, 32))
        }
        val title = TextView(this).apply { text="AUTO CLICKER X PRO"; setTextColor(Color.WHITE); textSize=16f }
        val status = TextView(this).apply { text=if (isRunning) "Running" else "Stopped"; setTextColor(Color.LTGRAY); setPadding(0,8,0,8) }
        val toggle = Button(this).apply { text=if (isRunning) "STOP" else "START"; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(190,0,35)) }
        val close = Button(this).apply { text="CLOSE PANEL" }
        toggle.setOnClickListener {
            if (isRunning) stopClicks() else startClicks()
            isRunning = !isRunning
            status.text = if (isRunning) "Running • 100 ms interval" else "Stopped"
            toggle.text = if (isRunning) "STOP" else "START"
        }
        close.setOnClickListener { panel?.let { wm.removeView(it) }; panel=null }
        box.addView(title); box.addView(status); box.addView(toggle); box.addView(close)
        panel = box
        val pp = layoutParams(230, WindowManager.LayoutParams.WRAP_CONTENT).apply {
            x = (bubbleParams?.x ?: 60) + 65
            y = bubbleParams?.y ?: 240
        }
        wm.addView(box, pp)
    }

    private fun startClicks() {
        val service = ClickAccessibilityService.instance
        if (service == null) { Toast.makeText(this, "Enable Auto Clicker accessibility service first", Toast.LENGTH_LONG).show(); return }
        val p = bubbleParams ?: return
        val density = resources.displayMetrics.density
        service.startClicking((p.x + 29) * density, (p.y + 29) * density, 100L)
    }
    private fun stopClicks() { ClickAccessibilityService.instance?.stopClicking() }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onDestroy() {
        stopClicks()
        bubble?.let { wm.removeView(it) }
        panel?.let { wm.removeView(it) }
        bubble=null; panel=null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
