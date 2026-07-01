package com.failproger.teleport.ui

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.failproger.teleport.qr.QRCodeGenerator
import com.failproger.teleport.ui.components.background.WavesAnimation
import com.failproger.teleport.ui.components.bottom.ModeSelector
import com.failproger.teleport.ui.components.drawer.SheetContent
import kotlin.math.roundToInt

enum class DragState { Collapsed, Expanded }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val serverRunning by viewModel.serverRunning.collectAsState()
    val statusText by viewModel.statusText.collectAsState()
    val ipAddress by viewModel.ipAddress.collectAsState()
    val clipboardText by viewModel.clipboardText.collectAsState()
    val selectedMode by viewModel.selectedMode.collectAsState()

    // Auto generate QR-code from clipboardText
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(clipboardText) {
        qrBitmap = if (clipboardText.isNotEmpty()) {
            QRCodeGenerator.generateQRCode(clipboardText, 1000, 1000)
        } else {
            null
        }
    }

    // Manual update QR-code
    val refreshQR = {
        val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboardManager.primaryClip
        val text = if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0)?.text?.toString() ?: ""
        } else {
            ""
        }
        viewModel.updateClipboardTextDirectly(text)
        Toast.makeText(context, "QR обновлён", Toast.LENGTH_SHORT).show()
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.attachFile(it) }
    }

    BoxWithConstraints {
        val maxHeight = constraints.maxHeight.toFloat()
        val collapsedOffset = maxHeight * 0.85f
        val expandedOffset = maxHeight * 0.15f

        val drawerState = remember {
            AnchoredDraggableState(
                initialValue = DragState.Collapsed,
                anchors = DraggableAnchors {
                    DragState.Collapsed at collapsedOffset
                    DragState.Expanded at expandedOffset
                },
                positionalThreshold = { distance -> distance * 0.5f },
                velocityThreshold = { 100f },
                snapAnimationSpec = SpringSpec(),
                decayAnimationSpec = exponentialDecay()
            )
        }

        // Update QR-code when open drawer
        LaunchedEffect(drawerState.targetValue) {
            if (drawerState.targetValue == DragState.Expanded) {
                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = clipboardManager.primaryClip
                val text = if (clip != null && clip.itemCount > 0) {
                    clip.getItemAt(0)?.text?.toString() ?: ""
                } else {
                    ""
                }
                if (text != clipboardText) {
                    viewModel.updateClipboardTextDirectly(text)
                }
            }
        }

        // Animate drawer background color
        val currentOffset = drawerState.requireOffset()
        val progress = remember(currentOffset) {
            val range = collapsedOffset - expandedOffset
            if (range == 0f) 0f else {
                ((collapsedOffset - currentOffset) / range).coerceIn(0f, 1f)
            }
        }

        val drawerBackgroundColor = remember(progress) {
            val collapsedColor = Color.Black
            val expandedColor = Color.Black
            Color(
                red = collapsedColor.red + (expandedColor.red - collapsedColor.red) * progress,
                green = collapsedColor.green + (expandedColor.green - collapsedColor.green) * progress,
                blue = collapsedColor.blue + (expandedColor.blue - collapsedColor.blue) * progress,
                alpha = 0.4f
            )
        }

        // Animate alpha effect
        val contentAlpha by animateFloatAsState(
            targetValue = if (drawerState.targetValue == DragState.Expanded) 1f else 0f,
            animationSpec = tween(300)
        )

        Box(modifier = Modifier.fillMaxSize()) {
            // Main screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF242A3F),
                                Color.Black
                            )
                        )
                    )
            ) {
                WavesAnimation()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (serverRunning && ipAddress != null) {
                        Text(
                            text = "IP: $ipAddress : 8080",
                            color = Color(0xFF6CFFA0),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { filePickerLauncher.launch("*/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x00000000)),
                            border = BorderStroke(width = 2.dp, color = Color.White)
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "File", color = Color.White)
                        }
                    } else {
                        Text(
                            text = "Сервер не активен",
                            color = Color.Gray,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // Drawer
            val offsetY = drawerState.requireOffset().roundToInt()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, offsetY) }
                    .anchoredDraggable(drawerState, Orientation.Vertical)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp)),
                    color = drawerBackgroundColor,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Mark
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .align(Alignment.TopCenter),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = Color.White.copy(alpha = 0.4f)
                            ) {}
                        }

                        // Drawer items
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(contentAlpha)
                                .padding(top = 32.dp)  // For not hide mark
                        ) {
                            SheetContent(
                                clipboardText = clipboardText,
                                qrBitmap = qrBitmap,
                                onRefreshQR = refreshQR
                            )
                        }
                    }
                }
            }

            // Method menu
            val alpha by animateFloatAsState(
                targetValue = if (drawerState.targetValue == DragState.Collapsed) 1f else 0f,
                animationSpec = tween(300)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth()
                    .alpha(alpha),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ModeSelector(
                    selectedMode = selectedMode,
                    onModeSelected = { viewModel.setMode(it) }
                )
            }
        }
    }
}