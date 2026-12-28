package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DeskSettings
import com.example.data.WallpaperOption
import com.example.data.bundledGalleryPhotos
import com.example.ui.theme.DeskAccent
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskDanger
import com.example.ui.theme.DeskObsidian
import com.example.ui.theme.DeskSurfaceElevated
import com.example.ui.theme.DeskTextMuted
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary

@Composable
fun SettingsApp(
    settings: DeskSettings,
    onUpdateSettings: ((DeskSettings) -> DeskSettings) -> Unit,
    onTestBip: () -> Unit,
    onResetWorkspace: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskObsidian),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Wallpaper Section
        item {
            SettingsCard(title = "Desktop Wallpaper") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WallpaperOption.entries.forEach { option ->
                        val selected = settings.wallpaperId == option.id
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else DeskBorderSubtle,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onUpdateSettings { it.copy(wallpaperId = option.id) } }
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            ) {
                                if (option.drawableRes != null) {
                                    val preview = if (LocalInspectionMode.current) painterResource(option.drawableRes) else null
                                    AsyncImage(
                                        model = option.drawableRes,
                                        contentDescription = option.label,
                                        placeholder = preview,
                                        error = preview,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF090D16)))),
                                    )
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                            Text(option.label, fontSize = 11.sp, color = DeskTextPrimary, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Accent Color Section
        item {
            SettingsCard(title = "Accent Color") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DeskAccent.entries.forEach { accent ->
                        val selected = settings.accentId == accent.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { onUpdateSettings { it.copy(accentId = accent.id) } },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(accent.primary)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) Color.White else Color.Transparent,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = accent.label, tint = Color.Black, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(accent.label.substringBefore(" "), fontSize = 10.sp, color = DeskTextSecondary)
                        }
                    }
                }
            }
        }

        // Keyboard & Sound Settings
        item {
            SettingsCard(title = "PC Keyboard & Sound") {
                SettingsToggleRow("Keyboard Beep / Bip Sound", "Play subtle PC tone on key presses & CMD bip", settings.keyboardBeepSound) { checked ->
                    onUpdateSettings { it.copy(keyboardBeepSound = checked) }
                }
                SettingsToggleRow("Keyboard Haptic Feedback", "Vibrate lightly on virtual key tap", settings.keyboardHaptics) { checked ->
                    onUpdateSettings { it.copy(keyboardHaptics = checked) }
                }
                SettingsToggleRow("Compact Keyboard Layout", "Shorter keys to leave more window room", settings.keyboardCompact) { checked ->
                    onUpdateSettings { it.copy(keyboardCompact = checked) }
                }
                Button(
                    onClick = onTestBip,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Test System Bip Sound")
                }
            }
        }

        // Desktop & Clock
        item {
            SettingsCard(title = "Desktop & Terminal") {
                SettingsToggleRow("Show Desktop Icons", "Display app shortcut grid on wallpaper", settings.showDesktopIcons) { checked ->
                    onUpdateSettings { it.copy(showDesktopIcons = checked) }
                }
                SettingsToggleRow("Show System Widget", "Display live RAM, Storage & Clock card", settings.showSystemWidget) { checked ->
                    onUpdateSettings { it.copy(showSystemWidget = checked) }
                }
                SettingsToggleRow("24-Hour Taskbar Clock", "Format time as HH:mm", settings.use24HourClock) { checked ->
                    onUpdateSettings { it.copy(use24HourClock = checked) }
                }
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Terminal Font Size", style = MaterialTheme.typography.bodyMedium, color = DeskTextPrimary)
                        Text("${settings.terminalFontSizeSp} sp", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                    Slider(
                        value = settings.terminalFontSizeSp.toFloat(),
                        onValueChange = { value -> onUpdateSettings { it.copy(terminalFontSizeSp = value.toInt()) } },
                        valueRange = 10f..18f,
                    )
                }
            }
        }

        // Reset
        item {
            SettingsCard(title = "Workspace Maintenance") {
                Button(
                    onClick = onResetWorkspace,
                    colors = ButtonDefaults.buttonColors(containerColor = DeskDanger.copy(alpha = 0.2f), contentColor = DeskDanger),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Reset Virtual Disk (C:) to Defaults")
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DeskSurfaceElevated)
            .border(1.dp, DeskBorderSubtle, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = DeskTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = DeskTextMuted)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun PhotosApp(
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onSetWallpaper: (String) -> Unit,
) {
    val photo = bundledGalleryPhotos.getOrElse(selectedIndex) { bundledGalleryPhotos.first() }
    val preview = if (LocalInspectionMode.current) painterResource(photo.drawableRes) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskObsidian)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0F1A))
                .border(1.dp, DeskBorderSubtle, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = photo.drawableRes,
                contentDescription = photo.title,
                placeholder = preview,
                error = preview,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(photo.title, style = MaterialTheme.typography.titleSmall, color = DeskTextPrimary)
                Text(photo.resolution, style = MaterialTheme.typography.labelSmall, color = DeskTextMuted)
            }
            if (photo.id == "bloom" || photo.id == "aurora") {
                Button(onClick = { onSetWallpaper(photo.id) }) {
                    Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Set Wallpaper")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            bundledGalleryPhotos.forEachIndexed { idx, item ->
                val active = idx == selectedIndex
                val thumbPreview = if (LocalInspectionMode.current) painterResource(item.drawableRes) else null
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            width = if (active) 2.5.dp else 1.dp,
                            color = if (active) MaterialTheme.colorScheme.primary else DeskBorderSubtle,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelectIndex(idx) },
                ) {
                    AsyncImage(
                        model = item.drawableRes,
                        contentDescription = item.title,
                        placeholder = thumbPreview,
                        error = thumbPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}
