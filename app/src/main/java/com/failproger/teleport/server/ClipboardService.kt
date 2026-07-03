package com.failproger.teleport.server

import android.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.failproger.teleport.data.FileInfo
import com.failproger.teleport.utils.NetworkUtils
import com.failproger.teleport.ui.NotificationReceiverActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class ClipboardService : Service() {

    private val server = ClipboardServer()
    private var serverJob: Job? = null
    private lateinit var clipboard: ClipboardManager
    private var cachedText: String = ""

    private val fileMap = mutableMapOf<String, File>()
    private val fileNames = mutableMapOf<String, String>() // uuid -> original name

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "clipboard_channel"
        private const val PORT = 8443
        const val ACTION_SEND_TEXT = "SEND_TEXT"
        const val EXTRA_TEXT = "extra_text"
        const val ACTION_ADD_FILE = "ADD_FILE"
        const val EXTRA_FILE_PATH = "file_path"
        const val EXTRA_FILE_NAME = "extra_file_name"  // новое
    }

    fun addFile(sourceFile: File, originalName: String? = null): String {
        val uuid = UUID.randomUUID().toString()
        val destFile = File(filesDir, uuid)
        sourceFile.copyTo(destFile, overwrite = true)
        fileMap[uuid] = destFile
        fileNames[uuid] = originalName ?: sourceFile.name
        sourceFile.delete()
        return uuid
    }

    override fun onCreate() {
        super.onCreate()
        clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager

        try {
            val clip = clipboard.primaryClip
            if (clip != null && clip.itemCount > 0) {
                cachedText = clip.getItemAt(0)?.text?.toString() ?: ""
            }
        } catch (_: Exception) { }

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SEND_TEXT -> {
                val text = intent.getStringExtra(EXTRA_TEXT)
                if (!text.isNullOrEmpty()) {
                    cachedText = text
                    updateNotification("Отправлено: $text")
                }
                return START_STICKY
            }
            ACTION_ADD_FILE -> {
                val path = intent.getStringExtra(EXTRA_FILE_PATH)
                val name = intent.getStringExtra(EXTRA_FILE_NAME)   // получаем имя
                if (!path.isNullOrEmpty()) {
                    val file = File(path)
                    if (file.exists()) {
                        val uuid = addFile(file, name)  // передаём имя
                        updateNotification("Файл добавлен: ${name ?: file.name}")
                    }
                }
                return START_STICKY
            }
        }

        // Если сервер уже запущен – ничего не делаем
        if (server.isRunning()) {
            return START_STICKY
        }

        // Если сервер не запущен и нет активной корутины – запускаем
        if (serverJob == null || serverJob?.isActive == false) {
            serverJob = CoroutineScope(Dispatchers.IO).launch {
                val ip = NetworkUtils.getLocalIpAddress()
                if (ip != null) {
                    try {
                        server.start(ip, PORT, clipboard, applicationContext, this@ClipboardService)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        // Если запуск не удался, останавливаем сервис
                        stopSelf()
                    }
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
        if (text.isNotEmpty()) cachedText = text
    }

    fun addFile(sourceFile: File): String {
        val uuid = UUID.randomUUID().toString()
        val destFile = File(filesDir, uuid)
        sourceFile.copyTo(destFile, overwrite = true)
        fileMap[uuid] = destFile
        sourceFile.delete()
        return uuid
    }

    fun getFile(uuid: String): File? = fileMap[uuid]

    fun getFileList(): List<FileInfo> = fileMap.map { (uuid, file) ->
        val originalName = fileNames[uuid] ?: file.name
        FileInfo(uuid, originalName, file.length())
    }

    fun removeFile(uuid: String): Boolean {
        val file = fileMap.remove(uuid)
        fileNames.remove(uuid)
        return file?.delete() ?: false
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Teleport",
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
            .setContentTitle("Teleport активен")
            .setContentText("Сервер на https://$ip:$PORT")
            .setSmallIcon(R.drawable.ic_menu_share)
            .addAction(R.drawable.ic_menu_send, "Отправить текст", pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    private fun updateNotification(message: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Teleport")
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_menu_share)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, notification)
    }
}