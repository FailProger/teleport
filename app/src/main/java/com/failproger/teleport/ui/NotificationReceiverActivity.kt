package com.failproger.teleport.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.failproger.teleport.server.ClipboardService

class NotificationReceiverActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val editText = EditText(this)
        editText.hint = "Введите текст для ПК"

        AlertDialog.Builder(this)
            .setTitle("Отправить текст на ПК")
            .setView(editText)
            .setPositiveButton("Отправить") { _, _ ->
                val text = editText.text.toString()
                if (text.isNotEmpty()) {
                    val intent = Intent(this, ClipboardService::class.java).apply {
                        action = ClipboardService.ACTION_SEND_TEXT
                        putExtra(ClipboardService.EXTRA_TEXT, text)
                    }
                    startService(intent)
                    Toast.makeText(this, "Текст отправлен", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Введите текст", Toast.LENGTH_SHORT).show()
                }
                finish()
            }
            .setNegativeButton("Отмена") { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .show()
    }
}