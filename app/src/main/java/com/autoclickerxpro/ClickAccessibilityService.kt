package com.autoclickerxpro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class ClickAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    @Volatile private var running = false
    @Volatile private var targetX = 0f
    @Volatile private var targetY = 0f
    @Volatile private var intervalMs = 100L
    private var completed = 0

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { stopClicking() }
    override fun onServiceConnected() { instance = this }

    fun startClicking(x: Float, y: Float, interval: Long) {
        targetX = x
        targetY = y
        intervalMs = interval.coerceIn(50L, 2000L)
        if (running) return
        running = true
        completed = 0
        handler.post(clickTask)
    }

    fun stopClicking() {
        running = false
        handler.removeCallbacks(clickTask)
    }

    private val clickTask = object : Runnable {
        override fun run() {
            if (!running) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val path = Path().apply { moveTo(targetX, targetY) }
                val gesture = GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(path, 0, 40))
                    .build()
                dispatchGesture(gesture, null, null)
            }
            completed++
            handler.postDelayed(this, intervalMs)
        }
    }

    companion object {
        @Volatile var instance: ClickAccessibilityService? = null
            private set
    }
}
