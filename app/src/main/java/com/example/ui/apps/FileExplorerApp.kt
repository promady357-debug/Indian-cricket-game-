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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.DeskPaths
import com.example.data.FsEntryEntity
import com.example.data.SystemTelemetry
import com.example.data.formatBytes
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskDanger
import com.example.ui.theme.DeskObsidian
import com.example.ui.theme.DeskSurfaceElevated
import com.example.ui.theme.DeskTextMuted
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FileExplorerApp(
    currentPath: String,
    entries: List<FsEntryEntity>,
    searchQuery: String,
    searchResults: List<FsEntryEntity>,
    canGoBack: Boolean,
    canGoForward: Boolean,
    gridMode: Boolean,
    telemetry: SystemTelemetry,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onUp: () -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleGrid: () -> Unit,
    onOpenEntry: (FsEntryEntity) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateFile: (String) -> Unit,
    onRenameEntry: (FsEntryEntity, String) -> Unit,
    onDeleteEntry: (FsEntryEntity) -> Unit,
    onOpenInTerminal: () -> Unit,
) {
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<FsEntryEntity?>(null) }
    var inputText by remember { mutableStateOf("") }

    val displayedItems = if (searchQuery.isNotBlank()) searchResults else entries
    val breadcrumbs = remember(currentPath) { DeskPaths.breadcrumbs(currentPath) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskObsidian),
    ) {
        // Explorer Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeskSurfaceElevated)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, enabled = canGoBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            IconButton(onClick = onForward, enabled = canGoForward) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward")
            }
            IconButton(onClick = onUp, enabled = currentPath != DeskPaths.ROOT) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up Folder")
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { inputText = ""; showNewFolderDialog = true }, modifier = Modifier.testTag("explorer_new_folder")) {
                Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New Folder", tint = Color(0xFFFBBF24))
            }
            IconButton(onClick = { inputText = ""; showNewFileDialog = true }, modifier = Modifier.testTag("explorer_new_file")) {
                Icon(Icons.Rounded.NoteAdd, contentDescription = "New File", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onOpenInTerminal) {
                Icon(Icons.Rounded.Terminal, contentDescription = "Open in Terminal")
            }
            IconButton(onClick = onToggleGrid) {
                Icon(
                    if (gridMode) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                    contentDescription = "Toggle View",
                )
            }
        }

        // Breadcrumb Path Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101827))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            breadcrumbs.forEachIndexed { idx, (label, path) ->
                if (idx > 0) {
                    Text(">", color = DeskTextMuted, fontSize = 12.sp)
                }
                Text(
                    text = label,
                    color = if (idx == breadcrumbs.lastIndex) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (idx == breadcrumbs.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onNavigate(path) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        }

        // Search Row & Quick Folders
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search files…", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("explorer_search"),
            )
        }

        // Quick Drive Banner on Root
        if (currentPath == DeskPaths.ROOT && searchQuery.isBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeskSurfaceElevated)
                    .border(1.dp, DeskBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    Icons.Rounded.Storage,
                    contentDescription = "Local Disk",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Local Disk (C:)", style = MaterialTheme.typography.titleSmall, color = DeskTextPrimary)
                    LinearProgressIndicator(
                        progress = { telemetry.storagePercent.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        text = "${formatBytes(telemetry.freeStorageBytes)} free of ${formatBytes(telemetry.totalStorageBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeskTextSecondary,
                    )
                }
            }
        }

        // Quick Shortcut Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "C:\\" to DeskPaths.ROOT,
                "Home" to DeskPaths.USER_HOME,
                "Desktop" to DeskPaths.DESKTOP,
                "Documents" to DeskPaths.DOCUMENTS,
                "Projects" to DeskPaths.PROJECTS,
                "Downloads" to DeskPaths.DOWNLOADS,
                "Pictures" to DeskPaths.PICTURES,
            ).forEach { (label, path) ->
                val selected = currentPath.equals(path, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer else DeskSurfaceElevated,
                        )
                        .border(
                            0.75.dp,
                            if (selected) MaterialTheme.colorScheme.primary else DeskBorderSubtle,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable { onNavigate(path) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        label,
                        color = if (selected) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        // Content List / Grid
        if (displayedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = DeskTextMuted, modifier = Modifier.size(40.dp))
                    Text(
                        if (searchQuery.isNotBlank()) "No matching files found" else "This folder is empty",
                        color = DeskTextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        } else if (gridMode) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 108.dp),
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(displayedItems, key = { it.id }) { entry ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeskSurfaceElevated.copy(alpha = 0.7f))
                            .border(0.75.dp, DeskBorderSubtle.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .clickable { onOpenEntry(entry) }
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FsEntryIcon(entry, size = 34.dp)
                        Text(
                            entry.name,
                            color = DeskTextPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(displayedItems, key = { it.id }) { entry ->
                    val dateLabel = remember(entry.modifiedAt) {
                        SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(entry.modifiedAt))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DeskSurfaceElevated.copy(alpha = 0.55f))
                            .clickable { onOpenEntry(entry) }
                            .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FsEntryIcon(entry, size = 26.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                entry.name,
                                color = DeskTextPrimary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                if (entry.isDirectory) "Folder · $dateLabel"
                                else "${formatBytes(entry.sizeBytes)} · $dateLabel",
                                color = DeskTextMuted,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                        }
                        IconButton(onClick = { inputText = entry.name; renameTarget = entry }) {
                            Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = "Rename", tint = DeskTextSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteEntry(entry) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DeskDanger.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Status bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101827))
                .padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "${displayedItems.size} item(s)",
                fontFamily = JetBrainsMonoFontFamily,
                color = DeskTextSecondary,
                fontSize = 10.sp,
            )
            Text(
                currentPath,
                fontFamily = JetBrainsMonoFontFamily,
                color = DeskTextMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("New Folder") },
            text = {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Folder name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCreateFolder(inputText)
                    showNewFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showNewFileDialog) {
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text("New Text File") },
            text = {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("notes.txt") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCreateFile(inputText)
                    showNewFileDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) { Text("Cancel") }
            },
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename") },
            text = {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRenameEntry(target, inputText)
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun FsEntryIcon(entry: FsEntryEntity, size: androidx.compose.ui.unit.Dp) {
    val (icon, tint) = when {
        entry.isDirectory -> Icons.Rounded.Folder to Color(0xFFFBBF24)
        entry.mimeTag == "code" -> Icons.Rounded.Code to Color(0xFF34D399)
        entry.mimeTag == "image" -> Icons.Rounded.Image to Color(0xFFA78BFA)
        else -> Icons.Rounded.Description to Color(0xFF60A5FA)
    }
    Icon(icon, contentDescription = entry.mimeTag, tint = tint, modifier = Modifier.size(size))
}
