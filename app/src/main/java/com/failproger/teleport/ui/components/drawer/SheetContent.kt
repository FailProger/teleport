package com.failproger.teleport.ui.components.drawer

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times

@Composable
fun SheetContent(
    clipboardText: String,
    qrBitmap: Bitmap?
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
                    .clip(RoundedCornerShape(32.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(390.dp)
                    .align(Alignment.CenterHorizontally)
                    .background(Color.DarkGray, RoundedCornerShape(32.dp)),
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
            val scrollState = rememberScrollState()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xAB1C2436))
                    .padding(horizontal = 12.dp)

            ) {
                Text(
                    text = clipboardText,
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(vertical = 12.dp, horizontal = 12.dp)
                )

                // --- Визуальный индикатор прокрутки (ползунок) ---
                val isScrollable = scrollState.maxValue > 0
                if (isScrollable) {
                    // Вычисляем высоту и позицию ползунка
                    val viewportHeight = 152.dp // Высота видимой области
                    val contentHeight = viewportHeight + scrollState.maxValue.dp
                    val thumbHeight = (viewportHeight / contentHeight) * viewportHeight
                    val thumbOffset = (scrollState.value / scrollState.maxValue.toFloat()) * (viewportHeight - thumbHeight)

                    Canvas(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(2.dp)
                            .padding(vertical = 24.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        // Рисуем дорожку (фон)
                        drawRect(
                            color = Color.White.copy(alpha = 0.2f),
                            topLeft = Offset.Zero,
                            size = size,
                        )
                        // Рисуем сам ползунок
                        drawRect(
                            color = Color.White.copy(alpha = 0.6f),
                            topLeft = Offset(x = 0f, y = thumbOffset.toPx()),
                            size = size.copy(height = thumbHeight.toPx())
                        )
                    }
                }
            }
        } else {
            Text(
                text = "Скопируйте текст для передачи",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}