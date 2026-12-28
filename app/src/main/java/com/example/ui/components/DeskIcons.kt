package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DeskAppId

@Composable
fun WindowsFourPaneLogo(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val gap = this.size.minDimension * 0.11f
        val tileW = (this.size.width - gap) / 2f
        val tileH = (this.size.height - gap) / 2f
        val corner = CornerRadius(this.size.minDimension * 0.08f)

        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF67E8F9), Color(0xFF38BDF8))),
            topLeft = Offset(0f, 0f),
            size = Size(tileW, tileH),
            cornerRadius = corner,
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF3B82F6))),
            topLeft = Offset(tileW + gap, 0f),
            size = Size(tileW, tileH),
            cornerRadius = corner,
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF6366F1))),
            topLeft = Offset(0f, tileH + gap),
            size = Size(tileW, tileH),
            cornerRadius = corner,
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF2563EB))),
            topLeft = Offset(tileW + gap, tileH + gap),
            size = Size(tileW, tileH),
            cornerRadius = corner,
        )
    }
}

fun appIconVector(appId: DeskAppId): ImageVector = when (appId) {
    DeskAppId.EXPLORER -> Icons.Rounded.Folder
    DeskAppId.NOTEPAD -> Icons.Rounded.Description
    DeskAppId.TERMINAL -> Icons.Rounded.Terminal
    DeskAppId.CALCULATOR -> Icons.Rounded.Calculate
    DeskAppId.PAINT -> Icons.Rounded.Brush
    DeskAppId.MONITOR -> Icons.Rounded.MonitorHeart
    DeskAppId.SETTINGS -> Icons.Rounded.Settings
    DeskAppId.GALLERY -> Icons.Rounded.PhotoLibrary
}

fun appIconGradient(appId: DeskAppId): List<Color> = when (appId) {
    DeskAppId.EXPLORER -> listOf(Color(0xFFFBBF24), Color(0xFFD97706))
    DeskAppId.NOTEPAD -> listOf(Color(0xFF60A5FA), Color(0xFF2563EB))
    DeskAppId.TERMINAL -> listOf(Color(0xFF334155), Color(0xFF0F172A))
    DeskAppId.CALCULATOR -> listOf(Color(0xFF22D3EE), Color(0xFF0284C7))
    DeskAppId.PAINT -> listOf(Color(0xFFF472B6), Color(0xFFDB2777))
    DeskAppId.MONITOR -> listOf(Color(0xFF34D399), Color(0xFF059669))
    DeskAppId.SETTINGS -> listOf(Color(0xFF94A3B8), Color(0xFF475569))
    DeskAppId.GALLERY -> listOf(Color(0xFFA78BFA), Color(0xFF7C3AED))
}

@Composable
fun DeskAppIconBadge(
    appId: DeskAppId,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(size * 0.27f)
    val colors = appIconGradient(appId)
    val borderColor = if (appId == DeskAppId.TERMINAL) Color(0xFF38BDF8).copy(alpha = 0.6f)
    else Color.White.copy(alpha = 0.24f)
    val tint = if (appId == DeskAppId.TERMINAL) Color(0xFF38BDF8) else Color.White

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .border(1.dp, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = appIconVector(appId),
            contentDescription = appId.title,
            tint = tint,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}
