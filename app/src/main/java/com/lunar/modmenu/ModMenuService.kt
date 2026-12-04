package com.lunar.modmenu

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class ModMenuService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var menuView: LinearLayout

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        buildPanel()
    }

    private fun buildPanel() {
        menuView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xE6000000.toInt()) // Preto translúcido
            setPadding(30, 30, 30, 30)
        }

        val title = TextView(this).apply {
            text = "LUNAR ADB"
            setTextColor(0xFFFF6B00.toInt()) // Laranja
            textSize = 18f
            gravity = Gravity.CENTER
        }

        val espSwitch = Switch(this).apply {
            text = "ESP (Cano / Vida)"
            setTextColor(0xFFFF6B00.toInt())
            setOnCheckedChangeListener { _, isChecked -> }
        }

        val aimSwitch = Switch(this).apply {
            text = "Aim Assist"
            setTextColor(0xFFFF6B00.toInt())
            setOnCheckedChangeListener { _, isChecked -> }
        }

        val hideSwitch = Switch(this).apply {
            text = "Anti-Ban (Ocultar)"
            setTextColor(0xFFFF6B00.toInt())
            isChecked = true
        }

        menuView.addView(title)
        menuView.addView(espSwitch)
        menuView.addView(aimSwitch)
        menuView.addView(hideSwitch)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_SECURE, // Anti-Ban
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 200
        }

        windowManager.addView(menuView, params)
    }

    override fun onDestroy() {
        if (::menuView.isInitialized) {
            windowManager.removeView(menuView)
        }
        super.onDestroy()
    }
}
