package com.failproger.teleport

import android.app.*
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class ClipboardService : Service() {

    private val server = ClipboardServer()
    private var serverJob: Job? = null
    private lateinit var clipboard: ClipboardManager
    private var cachedText: String = ""

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "clipboard_channel"
        private const val PORT = 8080
        const val ACTION_SEND_TEXT = "SEND_TEXT"
        const val EXTRA_TEXT = "extra_text"
    }

    override fun onCreate() {
        super.onCreate()
        clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        try {
            val clip = clipboard.primaryClip
            if (clip != null && clip.itemCount > 0) {
                cachedText = clip.getItemAt(0)?.text?.toString() ?: ""
            }
        } catch (_: Exception) { /* игнорируем */ }

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SEND_TEXT) {
            val text = intent.getStringExtra(EXTRA_TEXT)
            if (!text.isNullOrEmpty()) {
                cachedText = text
                updateNotification("Отправлено: $text")
            }
            return START_STICKY
        }

        if (serverJob == null || serverJob?.isActive == false) {
            serverJob = CoroutineScope(Dispatchers.IO).launch {
                val ip = NetworkUtils.getLocalIpAddress()
                if (ip != null) {
                    server.start(ip, PORT, clipboard, applicationContext, this@ClipboardService)
                } else {
                    stopSelf()
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serverJob?.cancel()
        server.stop()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    fun getCachedText(): String = cachedText

    fun updateCachedText(text: String) {
        if (text.isNotEmpty()) {
            cachedText = text
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Clipboard Bridge",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val ip = NetworkUtils.getLocalIpAddress() ?: "неизвестен"
        val sendIntent = Intent(this, NotificationReceiverActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            sendIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Clipboard Bridge активен")
            .setContentText("Сервер на http://$ip:$PORT")
            .setSmallIcon(android.R.drawable.ic_menu_share)
            .addAction(android.R.drawable.ic_menu_send, "Отправить текст", pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    private fun updateNotification(message: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Clipboard Bridge")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_share)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, notification)
    }
}