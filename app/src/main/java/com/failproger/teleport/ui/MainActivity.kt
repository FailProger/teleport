package com.failproger.teleport.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.failproger.teleport.server.ClipboardService
import com.failproger.teleport.utils.NetworkUtils

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by lazy { MainViewModel(application) }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startClipboardService()
        } else {
            Toast.makeText(this, "Нужно разрешение для уведомлений", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                startClipboardService()
            }
        } else {
            startClipboardService()
        }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF0B132B),
                    surface = Color(0xFF242A3F),
                    primary = Color(0xFF52709D),
                    secondary = Color(0xFF484A9D),
                    tertiary = Color(0xFF6861A1)
                )
            ) {
                MainScreen(viewModel)
            }
        }
    }

    private fun startClipboardService() {
        val intent = Intent(this, ClipboardService::class.java)
        startService(intent)
        viewModel.setServerRunning(true)
        viewModel.setStatus("Сервер запущен")
        viewModel.setIpAddress(NetworkUtils.getLocalIpAddress())
    }
}