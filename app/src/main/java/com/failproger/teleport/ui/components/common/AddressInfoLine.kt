package com.failproger.teleport.ui.components.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.failproger.teleport.qr.QRCodeGenerator

@Composable
fun AddressInfoLine(
    ip: String?,
    domain: String = "my-phone.local",
    onQrClick: (String) -> Unit
) {
    // Состояние: 0 – домен, 1 – IP
    var showDomain by remember { mutableStateOf(true) }
    val currentAddress = if (showDomain) domain else (ip ?: domain)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Строка с адресом и кнопкой QR
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount < -20f) { // свайп влево – показываем IP
                            showDomain = false
                        } else if (dragAmount > 20f) { // свайп вправо – домен
                            showDomain = true
                        }
                    }
                }
        ) {
            Text(
                text = "$currentAddress : 8443",
                color = Color(0xFF6CFFA0),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            IconButton(
                onClick = {
                    val url = "https://$ip:8443"
                    onQrClick(url)
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Filled.QrCode,
                    contentDescription = "QR-код",
                    tint = Color(0xFF6CFFA0)
                )
            }
        }

        // Индикаторы (точки)
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            val dotColor = if (showDomain) Color(0xFF6CFFA0) else Color.Gray
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            val dotColor2 = if (!showDomain) Color(0xFF6CFFA0) else Color.Gray
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor2)
            )
        }
    }
}

@Composable
fun QrDialog(
    url: String,
    onDismiss: () -> Unit
) {
    val bitmap = remember(url) { QRCodeGenerator.generateQRCode(url, 1000, 1000) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("QR для подключения", color = Color.Black) },
        text = {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "QR-код",
                    modifier = Modifier.size(300.dp)
                )
            } else {
                Text("Не удалось сгенерировать QR-код", color = Color.Black)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.padding(end = 95.dp)
                ) {
                Text("Закрыть", color = Color.Black)
            }
        },
        containerColor = Color.White
    )
}