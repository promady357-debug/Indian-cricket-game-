package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OpenWindow
import com.example.data.SystemTelemetry
import com.example.data.formatBytes
import com.example.data.formatUptime
import com.example.ui.components.DeskAppIconBadge
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskDanger
import com.example.ui.theme.DeskObsidian
import com.example.ui.theme.DeskSuccess
import com.example.ui.theme.DeskSurfaceElevated
import com.example.ui.theme.DeskTextMuted
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun TaskManagerApp(
    telemetry: SystemTelemetry,
    openWindows: List<OpenWindow>,
    onFocusWindow: (String) -> Unit,
    onEndTask: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskObsidian),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Live RAM Sparkline Card
        item {
            val accent = MaterialTheme.colorScheme.primary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeskSurfaceElevated)
                    .border(1.dp, DeskBorderSubtle, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Memory (RAM)", style = MaterialTheme.typography.titleMedium, color = DeskTextPrimary)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${(telemetry.ramPercent * 100).toInt()}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
                Text(
                    "${formatBytes(telemetry.usedRamBytes)} used of ${formatBytes(telemetry.totalRamBytes)} · Heap ${formatBytes(telemetry.appHeapUsedBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DeskTextSecondary,
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0A101D)),
                ) {
                    val data = telemetry.ramHistory.ifEmpty { listOf(telemetry.ramPercent) }
                    val w = size.width
                    val h = size.height
                    // Grid lines
                    for (i in 1..3) {
                        val y = h * (i / 4f)
                        drawLine(Color.White.copy(alpha = 0.06f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(w, y))
                    }
                    if (data.size >= 2) {
                        val step = w / (data.size - 1).coerceAtLeast(1)
                        val linePath = Path()
                        val fillPath = Path()
                        data.forEachIndexed { idx, value ->
                            val x = idx * step
                            val y = h - (value.coerceIn(0f, 1f) * (h - 8f)) - 4f
                            if (idx == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }
                        fillPath.lineTo(w, h)
                        fillPath.close()
                        drawPath(fillPath, Brush.verticalGradient(listOf(accent.copy(alpha = 0.35f), Color.Transparent)))
                        drawPath(linePath, color = accent, style = Stroke(width = 3f))
                    }
                }
            }
        }

        // Storage & Battery Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryMetricCard(
                    icon = Icons.Rounded.Storage,
                    title = "Disk (C:)",
                    value = "${(telemetry.storagePercent * 100).toInt()}%",
                    subtitle = "${formatBytes(telemetry.freeStorageBytes)} free",
                    progress = telemetry.storagePercent,
                    modifier = Modifier.weight(1f),
                )
                TelemetryMetricCard(
                    icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    title = "Battery",
                    value = "${telemetry.batteryPercent}%",
                    subtitle = "${telemetry.batteryTempC}°C · ${if (telemetry.isCharging) "Charging" else telemetry.batteryHealth}",
                    progress = telemetry.batteryPercent / 100f,
                    accentOverride = if (telemetry.isCharging) DeskSuccess else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Device Specs Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeskSurfaceElevated)
                    .border(1.dp, DeskBorderSubtle, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("System Specifications", style = MaterialTheme.typography.titleSmall, color = DeskTextPrimary)
                }
                SpecRow("Device", "${telemetry.manufacturer} ${telemetry.deviceModel}")
                SpecRow("OS", "Android ${telemetry.androidVersion} (API ${telemetry.sdkInt})")
                SpecRow("Processor", "${telemetry.cpuCores} cores · ${telemetry.cpuAbi}")
                SpecRow("Network", telemetry.networkStatus, icon = Icons.Rounded.Wifi)
                SpecRow("Uptime", formatUptime(telemetry.uptimeMillis))
            }
        }

        // Running Processes Header
        item {
            Text(
                "Active DeskOS Processes (${openWindows.size})",
                style = MaterialTheme.typography.titleSmall,
                color = DeskTextSecondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(openWindows, key = { it.id }) { win ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeskSurfaceElevated.copy(alpha = 0.7f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DeskAppIconBadge(win.appId, size = 30.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(win.title, color = DeskTextPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(
                        if (win.isMinimized) "Minimized · Background" else "Running · Active Window",
                        color = if (win.isMinimized) DeskTextMuted else DeskSuccess,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                IconButton(onClick = { onFocusWindow(win.id) }) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "Switch to window", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onEndTask(win.id) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "End Task", tint = DeskDanger, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TelemetryMetricCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    accentOverride: Color? = null,
    modifier: Modifier = Modifier,
) {
    val accent = accentOverride ?: MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(DeskSurfaceElevated)
            .border(1.dp, DeskBorderSubtle, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = DeskTextSecondary)
        }
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DeskTextPrimary)
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = accent,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
        )
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = DeskTextMuted, maxLines = 1)
    }
}

@Composable
private fun SpecRow(label: String, value: String, icon: ImageVector? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = DeskTextMuted, style = MaterialTheme.typography.labelMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = DeskTextSecondary, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(value, color = DeskTextPrimary, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        }
    }
}
