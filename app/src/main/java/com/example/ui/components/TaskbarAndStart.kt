package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeskAppId
import com.example.data.FsEntryEntity
import com.example.data.OpenWindow
import com.example.data.SystemTelemetry
import com.example.ui.theme.ChromeGlass
import com.example.ui.theme.ChromeGlassStrong
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskTextMuted
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WinDeskTaskbar(
    windows: List<OpenWindow>,
    activeWindowId: String?,
    isStartMenuOpen: Boolean,
    isKeyboardVisible: Boolean,
    use24HourClock: Boolean,
    telemetry: SystemTelemetry,
    onStartClick: () -> Unit,
    onAppClick: (DeskAppId) -> Unit,
    onKeyboardToggle: () -> Unit,
    onShowDesktop: () -> Unit,
    onTrayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    val timePattern = if (use24HourClock) "HH:mm" else "h:mm a"
    val timeStr = remember(now, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(now)
    }
    val dateStr = remember(now) {
        SimpleDateFormat("dd/MM", Locale.getDefault()).format(now)
    }

    val openAppIds = windows.map { it.appId }.toSet()
    val taskbarApps = remember(openAppIds) {
        val pinned = DeskAppId.entries.filter { it.pinnedOnTaskbar }
        val extraOpen = openAppIds.filterNot { it.pinnedOnTaskbar }
        pinned + extraOpen
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ChromeGlass)
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.08f))
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Start Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isStartMenuOpen) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        else Color.Transparent,
                    )
                    .clickable(onClick = onStartClick)
                    .testTag("taskbar_start_button"),
                contentAlignment = Alignment.Center,
            ) {
                WindowsFourPaneLogo(size = 24.dp)
            }

            // Center Pinned/Active App Icons
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                taskbarApps.forEach { appId ->
                    val win = windows.find { it.appId == appId }
                    val isOpen = win != null
                    val isActive = win != null && win.id == activeWindowId && !win.isMinimized && !isStartMenuOpen
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isActive -> Color.White.copy(alpha = 0.14f)
                                    isOpen -> Color.White.copy(alpha = 0.06f)
                                    else -> Color.Transparent
                                },
                            )
                            .clickable { onAppClick(appId) }
                            .testTag("taskbar_app_${appId.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        DeskAppIconBadge(appId = appId, size = 30.dp)
                        if (isOpen) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 3.dp)
                                    .width(if (isActive) 18.dp else 7.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isActive) MaterialTheme.colorScheme.primary
                                        else DeskTextSecondary.copy(alpha = 0.8f),
                                    ),
                            )
                        }
                    }
                }
            }

            // Dedicated PC Keyboard Toggle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isKeyboardVisible) MaterialTheme.colorScheme.primaryContainer
                        else Color.Transparent,
                    )
                    .clickable(onClick = onKeyboardToggle)
                    .testTag("taskbar_keyboard_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Toggle PC Keyboard",
                    tint = if (isKeyboardVisible) MaterialTheme.colorScheme.primary else DeskTextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }

            // System Tray (Real Network + Battery + Clock)
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onTrayClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("taskbar_tray"),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = when {
                            telemetry.isWifi -> Icons.Rounded.Wifi
                            telemetry.isNetworkConnected -> Icons.Rounded.SignalCellularAlt
                            else -> Icons.Rounded.WifiOff
                        },
                        contentDescription = telemetry.networkStatus,
                        tint = if (telemetry.isNetworkConnected) DeskTextPrimary else DeskTextMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Icon(
                        imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull
                        else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery ${telemetry.batteryPercent}%",
                        tint = DeskTextPrimary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        color = DeskTextSecondary,
                        fontSize = 9.sp,
                    )
                }
                Text(
                    text = timeStr,
                    color = DeskTextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = dateStr,
                    color = DeskTextMuted,
                    fontSize = 9.sp,
                    maxLines = 1,
                )
            }

            // Show Desktop edge strip
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(40.dp)
                    .clickable(onClick = onShowDesktop)
                    .border(
                        width = 0.5.dp,
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(2.dp),
                    ),
            )
        }
    }
}

@Composable
fun WinDeskStartMenu(
    searchQuery: String,
    recentFiles: List<FsEntryEntity>,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (DeskAppId) -> Unit,
    onOpenFile: (FsEntryEntity) -> Unit,
    onLockClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredApps = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) DeskAppId.entries
        else DeskAppId.entries.filter {
            it.title.lowercase().contains(q) || it.shortTitle.lowercase().contains(q)
        }
    }
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clip(shape)
            .background(ChromeGlassStrong)
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search apps, files, and commands…", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = DeskBorderSubtle,
                focusedContainerColor = Color(0x990A0F1A),
                unfocusedContainerColor = Color(0x990A0F1A),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start_menu_search"),
        )

        // Pinned Apps Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (searchQuery.isBlank()) "Pinned Apps" else "Search Results",
                style = MaterialTheme.typography.titleSmall,
                color = DeskTextPrimary,
            )
            Text(
                text = "${filteredApps.size} apps",
                style = MaterialTheme.typography.labelMedium,
                color = DeskTextMuted,
            )
        }

        val chunked = filteredApps.chunked(4)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            chunked.forEach { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowApps.forEach { app ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLaunchApp(app) }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .testTag("start_app_${app.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            DeskAppIconBadge(appId = app, size = 40.dp)
                            Text(
                                text = app.shortTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = DeskTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    repeat(4 - rowApps.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Recent Files
        if (recentFiles.isNotEmpty() && searchQuery.isBlank()) {
            Text(
                text = "Recommended Files",
                style = MaterialTheme.typography.titleSmall,
                color = DeskTextPrimary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                recentFiles.take(3).forEach { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenFile(file) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeskTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = file.parentPath,
                                style = MaterialTheme.typography.labelSmall,
                                color = DeskTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        // Bottom User & Power Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "PC",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Desk User", style = MaterialTheme.typography.titleSmall, color = DeskTextPrimary)
                Text("WinDesk 1.0", style = MaterialTheme.typography.labelMedium, color = DeskTextMuted)
            }
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = DeskTextPrimary)
            }
            IconButton(onClick = onLockClick, modifier = Modifier.testTag("start_lock_button")) {
                Icon(Icons.Rounded.Lock, contentDescription = "Lock Desktop", tint = DeskTextPrimary)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close Start Menu", tint = DeskTextSecondary)
            }
        }
    }
}
