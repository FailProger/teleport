package com.failproger.teleport.ui

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import com.failproger.teleport.server.ClipboardService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.InputStream
import kotlin.io.copyTo
import android.provider.OpenableColumns

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _serverRunning = MutableStateFlow(false)
    val serverRunning: StateFlow<Boolean> = _serverRunning.asStateFlow()

    private val _statusText = MutableStateFlow("Ожидание подключения")
    val statusText: StateFlow<String> = _statusText.asStateFlow()

    private val _ipAddress = MutableStateFlow<String?>(null)
    val ipAddress: StateFlow<String?> = _ipAddress.asStateFlow()

    private val _clipboardText = MutableStateFlow("")
    val clipboardText: StateFlow<String> = _clipboardText.asStateFlow()

    private val clipboardManager = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private var clipboardListener: ClipboardManager.OnPrimaryClipChangedListener? = null

    init {
        clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
            updateClipboardText()
        }
        clipboardManager.addPrimaryClipChangedListener(clipboardListener)
        updateClipboardText()
    }

    private fun updateClipboardText() {
        try {
            val clip = clipboardManager.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val text = clip.getItemAt(0)?.text?.toString() ?: ""
                _clipboardText.value = text
            } else {
                _clipboardText.value = ""
            }
        } catch (_: SecurityException) {
            _clipboardText.value = ""
        }
    }

    fun setServerRunning(running: Boolean) {
        _serverRunning.value = running
    }

    fun setStatus(status: String) {
        _statusText.value = status
    }

    fun setIpAddress(ip: String?) {
        _ipAddress.value = ip
    }

    fun updateClipboardTextDirectly(text: String) {
        _clipboardText.value = text
    }

    fun attachFile(uri: Uri) {
        val context = getApplication<Application>()
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            if (inputStream != null) {
                val tempFile = File(context.cacheDir, "temp_${System.currentTimeMillis()}")
                inputStream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                val originalName = getFileNameFromUri(context, uri) ?: tempFile.name
                val intent = Intent(context, ClipboardService::class.java).apply {
                    action = ClipboardService.ACTION_ADD_FILE
                    putExtra(ClipboardService.EXTRA_FILE_PATH, tempFile.absolutePath)
                    putExtra(ClipboardService.EXTRA_FILE_NAME, originalName)   // передаём имя
                }
                context.startService(intent)
                Toast.makeText(context, "Файл отправлен на ПК", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var fileName: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
            }
        }
        if (fileName == null) {
            fileName = uri.path?.let { File(it).name }
        }
        return fileName
    }

    override fun onCleared() {
        super.onCleared()
        clipboardListener?.let {
            clipboardManager.removePrimaryClipChangedListener(it)
        }
    }
}