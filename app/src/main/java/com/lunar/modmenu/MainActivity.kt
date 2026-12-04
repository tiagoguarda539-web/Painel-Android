package com.lunar.modmenu

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val SHIZUKU_CODE = 100
    private lateinit var btnMain: Button
    private lateinit var statusText: TextView

    private val notifPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { 
        checkAllPermissions() 
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF000000.toInt())
            setPadding(50, 50, 50, 50)
        }

        val title = TextView(this).apply {
            text = "LUNAR MOD MENU"
            setTextColor(0xFFFF6B00.toInt())
            textSize = 24f
            setPadding(0, 0, 0, 20)
        }

        statusText = TextView(this).apply {
            text = "Verificando permissões..."
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            setPadding(0, 0, 0, 40)
        }

        btnMain = Button(this).apply {
            text = "INICIAR PAINEL"
            setTextColor(0xFF000000.toInt())
            setBackgroundColor(0xFFFF6B00.toInt())
            setOnClickListener {
                runSetupFlow()
            }
        }

        root.addView(title)
        root.addView(statusText)
        root.addView(btnMain)
        
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        checkAllPermissions()
    }

    // Mudei a checagem aqui para aceitar o formato do seu aparelho
    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabledServices.contains(packageName, ignoreCase = true)
    }

    private fun checkAllPermissions() {
        val missing = mutableListOf<String>()

        if (!Settings.canDrawOverlays(this)) missing.add("Overlay")
        
        if (!isAccessibilityEnabled()) missing.add("Acessibilidade")

        if (!checkShizuku()) missing.add("Shizuku")

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            missing.add("Notificação")
        }

        if (missing.isEmpty()) {
            statusText.text = "Tudo pronto! O painel está liberado."
            statusText.setTextColor(0xFF00FF00.toInt())
            btnMain.text = "ABRIR PAINEL"
        } else {
            statusText.text = "Faltando: ${missing.joinToString(", ")}"
            statusText.setTextColor(0xFFFF6B00.toInt())
            btnMain.text = "RESOLVER PENDÊNCIAS"
        }
    }

    private fun runSetupFlow() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Permita o Overlay", Toast.LENGTH_SHORT).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }

        if (!isAccessibilityEnabled()) {
            Toast.makeText(this, "Ative o Lunar Menu na lista", Toast.LENGTH_SHORT).show()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            return
        }

        if (!checkShizuku()) {
            if (!Shizuku.pingBinder()) {
                Toast.makeText(this, "Abra o app Shizuku e inicie o serviço", Toast.LENGTH_LONG).show()
                try {
                    val intent = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Shizuku não instalado", Toast.LENGTH_SHORT).show()
                }
            } else {
                Shizuku.requestPermission(SHIZUKU_CODE)
            }
            return
        }

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }

        startService(Intent(this, ModMenuService::class.java))
        Toast.makeText(this, "Painel Ativado!", Toast.LENGTH_SHORT).show()
        
        val ffIntent = packageManager.getLaunchIntentForPackage("com.dts.freefireth")
            ?: packageManager.getLaunchIntentForPackage("com.dts.freefiremax")
        if (ffIntent != null) {
            startActivity(ffIntent)
        } else {
            finish()
        }
    }

    private fun checkShizuku(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) { false }
    }
}
