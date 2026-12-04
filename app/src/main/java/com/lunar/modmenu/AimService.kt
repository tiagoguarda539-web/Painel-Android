package com.lunar.modmenu

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class AimService : AccessibilityService() {

    companion object {
        @Volatile var isAimEnabled = false
        @Volatile var swipeSpeed = 150f
        @Volatile var screenW = 0
        @Volatile var screenH = 0
    }

    private val handler = Handler(Looper.getMainLooper())
    private var lastAim = 0L

    override fun onServiceConnected() {
        handler.post(aimLoop)
    }

    private val aimLoop = object : Runnable {
        override fun run() {
            if (isAimEnabled && screenW > 0) {
                val now = System.currentTimeMillis()
                if (now - lastAim > 120L) {
                    val cx = screenW / 2f
                    val cy = screenH / 2f
                    val angle = Random.nextFloat() * 6.28f
                    val step = swipeSpeed

                    val path = Path().apply {
                        moveTo(cx, cy)
                        lineTo(cx + cos(angle) * step, cy + sin(angle) * step)
                    }
                    val g = GestureDescription.Builder()
                        .addStroke(GestureDescription.StrokeDescription(path, 0, 40L)).build()
                    
                    dispatchGesture(g, null, null)
                    lastAim = now
                }
            }
            handler.postDelayed(this, 16L)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
