package com.failproger.teleport.ui.components.bottom

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.failproger.teleport.models.ConnectionMode

@Composable
fun ModeSelector(
    selectedMode: ConnectionMode,
    onModeSelected: (ConnectionMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ModeButton(
            icon = Icons.Default.Wifi,
            label = "Wi-Fi",
            isActive = selectedMode == ConnectionMode.WIFI,
            onClick = { onModeSelected(ConnectionMode.WIFI) }
        )
        ModeButton(
            icon = Icons.Default.SignalWifi4Bar,
            label = "Hotspot",
            isActive = selectedMode == ConnectionMode.HOTSPOT,
            onClick = { onModeSelected(ConnectionMode.HOTSPOT) }
        )
    }
}

@Composable
private fun ModeButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent
    val contentColor = if (isActive) Color.White else Color.White.copy(alpha = 0.6f)

    Surface(
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp),
        shape = RoundedCornerShape(96.dp),
        color = backgroundColor,
        shadowElevation = if (isActive) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .width(112.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = contentColor)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, color = contentColor, fontWeight = FontWeight.Medium)
        }
    }
}