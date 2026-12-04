package com.lunar.modmenu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF000000.toInt()) // Fundo Preto
            setPadding(50, 50, 50, 50)
        }

        val title = TextView(this).apply {
            text = "LUNAR MOD MENU"
            setTextColor(0xFFFF6B00.toInt()) // Laranja
            textSize = 24f
        }

        val btnStart = Button(this).apply {
            text = "Ativar Painel via Shizuku"
            setTextColor(0xFF000000.toInt())
            setBackgroundColor(0xFFFF6B00.toInt())
            setOnClickListener {
                if (checkShizuku()) {
                    startService(Intent(this@MainActivity, ModMenuService::class.java))
                    Toast.makeText(this@MainActivity, "Painel Ativado!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    requestShizuku()
                }
            }
        }

        root.addView(title)
        root.addView(btnStart)
        setContentView(root)
    }

    private fun checkShizuku(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    private fun requestShizuku() {
        try {
            if (!Shizuku.isPreV11()) {
                if (Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    Shizuku.requestPermission(REQUEST_CODE)
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Instale o Shizuku primeiro", Toast.LENGTH_LONG).show()
        }
    }
}
