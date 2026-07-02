package com.failproger.teleport.ui.components.drawer

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SheetContent(
    clipboardText: String,
    qrBitmap: Bitmap?,
    onRefreshQR: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        // QR-код
        if (qrBitmap != null) {
            Image(
                bitmap = qrBitmap.asImageBitmap(),
                contentDescription = "QR Code",
                modifier = Modifier
                    .size(390.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(16.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(390.dp)
                    .align(Alignment.CenterHorizontally)
                    .background(Color.DarkGray, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Буфер пуст",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        // Текстовое представление
        if (clipboardText.isNotEmpty()) {
            Text(
                text = clipboardText,
                color = Color.White,
                fontSize = 14.sp,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xAB1C2436), RoundedCornerShape(32.dp))
                    .padding(vertical = 12.dp)
                    .padding(start = 24.dp)
            )
        } else {
            Text(
                text = "Скопируйте текст для передачи",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопка обновления QR
        Button(
            onClick = onRefreshQR,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0x00000000)),
            border = BorderStroke(2.dp, color = Color.White)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Обновить QR", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Обновить QR",
                color = Color.White
            )
        }
    }
}