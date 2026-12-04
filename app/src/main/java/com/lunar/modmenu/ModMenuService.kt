package com.lunar.modmenu

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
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
        startForeground(1, createNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        buildPanel()
    }

    private fun buildPanel() {
        menuView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xE6000000.toInt())
            setPadding(30, 30, 30, 30)
        }

        val title = TextView(this).apply {
            text = "LUNAR ADB"
            setTextColor(0xFFFF6B00.toInt())
            textSize = 18f
            gravity = Gravity.CENTER
        }

        val espSwitch = Switch(this).apply {
            text = "ESP (Requer Offsets)"
            setTextColor(0xFFFF6B00.toInt())
            isEnabled = false
        }

        val aimSwitch = Switch(this).apply {
            text = "Aim Assist"
            setTextColor(0xFFFF6B00.toInt())
            setOnCheckedChangeListener { _, isChecked ->
                AimService.isAimEnabled = isChecked
                val displayMetrics = resources.displayMetrics
                AimService.screenW = displayMetrics.widthPixels
                AimService.screenH = displayMetrics.heightPixels
            }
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
                    WindowManager.LayoutParams.FLAG_SECURE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 200
        }

        windowManager.addView(menuView, params)
    }

    private fun createNotification(): Notification {
        val channelId = "lunar_service"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Lunar Service", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
        return Notification.Builder(this, channelId)
            .setContentTitle("Lunar Mod Menu")
            .setContentText("Painel rodando em segundo plano")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
    }

    override fun onDestroy() {
        if (::menuView.isInitialized) windowManager.removeView(menuView)
        super.onDestroy()
    }
}
