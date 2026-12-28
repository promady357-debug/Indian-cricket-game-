package com.example.ui.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.DeskViewModel
import com.example.data.DeskAppId
import com.example.data.DeskSettings
import com.example.data.SystemTelemetry
import com.example.data.WallpaperOption
import com.example.data.formatBytes
import com.example.ui.components.DeskAppIconBadge
import com.example.ui.components.VirtualPcKeyboard
import com.example.ui.components.WinDeskStartMenu
import com.example.ui.components.WinDeskTaskbar
import com.example.ui.components.WinDeskWindowFrame
import com.example.ui.components.WindowsFourPaneLogo
import com.example.ui.theme.ChromeGlass
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WinDeskShell(
    viewModel: DeskViewModel,
    settings: DeskSettings,
    isLocked: Boolean,
    isStartMenuOpen: Boolean,
    startSearchQuery: String,
    isKeyboardVisible: Boolean,
    windows: List<com.example.data.OpenWindow>,
    activeWindowId: String?,
    telemetry: SystemTelemetry,
    toastMessage: String?,
    explorerPath: String,
    explorerEntries: List<com.example.data.FsEntryEntity>,
    explorerSearchQuery: String,
    explorerSearchResults: List<com.example.data.FsEntryEntity>,
    explorerCanBack: Boolean,
    explorerCanForward: Boolean,
    explorerGridMode: Boolean,
    allFsEntries: List<com.example.data.FsEntryEntity>,
    notepad: com.example.data.NotepadState,
    terminalCwd: String,
    terminalLines: List<com.example.data.TermLine>,
    terminalInput: String,
    calcExpression: String,
    calcDisplay: String,
    calcError: String?,
    calcScientific: Boolean,
    calcHasMemory: Boolean,
    calcHistory: List<com.example.data.CalcHistoryEntity>,
    paintStrokes: List<com.example.data.PaintStroke>,
    paintCanRedo: Boolean,
    paintColor: Color,
    paintWidth: Float,
    paintTool: com.example.data.PaintTool,
    selectedPhotoIndex: Int,
) {
    val wallpaper = WallpaperOption.fromId(settings.wallpaperId)

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper Layer
        DesktopWallpaper(wallpaper = wallpaper)

        if (isLocked) {
            LockScreenOverlay(
                use24HourClock = settings.use24HourClock,
                onUnlock = { viewModel.unlockDesktop() },
            )
            return@Box
        }

        // Main OS Column: Workspace + Optional PC Keyboard + Taskbar
        Column(modifier = Modifier.fillMaxSize()) {
            // Desktop Workspace + Windows Layer
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                val isWide = maxWidth >= 600.dp

                // Desktop Icons + Live System Widget
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(interactionSource = null, indication = null) {
                            if (isStartMenuOpen) viewModel.closeStartMenu()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (settings.showSystemWidget) {
                        DesktopHeroWidget(
                            telemetry = telemetry,
                            use24HourClock = settings.use24HourClock,
                            onOpenMonitor = { viewModel.openApp(DeskAppId.MONITOR) },
                            onOpenKeyboard = { viewModel.toggleKeyboard() },
                        )
                    }

                    if (settings.showDesktopIcons) {
                        val desktopApps = remember { DeskAppId.entries.filter { it.showOnDesktop } }
                        LazyVerticalGrid(
                            columns = if (isWide) GridCells.Adaptive(minSize = 104.dp) else GridCells.Fixed(4),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(desktopApps, key = { it.name }) { app ->
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { viewModel.openApp(app, forceFloating = isWide) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                        .testTag("desktop_icon_${app.name.lowercase()}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    DeskAppIconBadge(appId = app, size = 50.dp)
                                    Text(
                                        text = app.shortTitle,
                                        color = DeskTextPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Windows Layer sorted by zIndex
                val visibleWindows = remember(windows) {
                    windows.filter { !it.isMinimized }.sortedBy { it.zIndex }
                }
                visibleWindows.forEach { win ->
                    val isFocused = win.id == activeWindowId
                    val windowMod = if (win.isMaximized || !isWide) {
                        Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = if (win.isMaximized) 4.dp else 14.dp,
                                vertical = if (win.isMaximized) 4.dp else 22.dp,
                            )
                    } else {
                        Modifier
                            .offset { IntOffset(win.offsetX.roundToInt(), win.offsetY.roundToInt()) }
                            .width(win.widthDp.dp)
                            .height(win.heightDp.dp)
                    }

                    WinDeskWindowFrame(
                        window = win,
                        isFocused = isFocused,
                        isKeyboardVisible = isKeyboardVisible,
                        onFocus = { viewModel.focusWindow(win.id) },
                        onMinimize = { viewModel.minimizeWindow(win.id) },
                        onToggleMaximize = { viewModel.toggleMaximizeWindow(win.id) },
                        onClose = { viewModel.closeWindow(win.id) },
                        onToggleKeyboard = { viewModel.toggleKeyboard() },
                        onDrag = { dx, dy -> viewModel.moveWindow(win.id, dx, dy) },
                        modifier = windowMod,
                    ) {
                        when (win.appId) {
                            DeskAppId.EXPLORER -> FileExplorerApp(
                                currentPath = explorerPath,
                                entries = explorerEntries,
                                searchQuery = explorerSearchQuery,
                                searchResults = explorerSearchResults,
                                canGoBack = explorerCanBack,
                                canGoForward = explorerCanForward,
                                gridMode = explorerGridMode,
                                telemetry = telemetry,
                                onNavigate = { viewModel.navigateExplorer(it) },
                                onBack = { viewModel.navigateExplorerBack() },
                                onForward = { viewModel.navigateExplorerForward() },
                                onUp = { viewModel.navigateExplorerUp() },
                                onSearchChange = { viewModel.updateExplorerSearch(it) },
                                onToggleGrid = { viewModel.toggleExplorerGridMode() },
                                onOpenEntry = { viewModel.openFsEntry(it) },
                                onCreateFolder = { viewModel.createFolder(it) },
                                onCreateFile = { viewModel.createFile(it) },
                                onRenameEntry = { e, n -> viewModel.renameFsEntry(e, n) },
                                onDeleteEntry = { viewModel.deleteFsEntry(it) },
                                onOpenInTerminal = { viewModel.openCurrentFolderInTerminal() },
                            )

                            DeskAppId.NOTEPAD -> NotepadApp(
                                state = notepad,
                                onContentChange = { viewModel.updateNotepadContent(it) },
                                onNewFile = { viewModel.newNotepadFile() },
                                onSave = { viewModel.saveNotepadFile(it) },
                                onUndo = { viewModel.undoNotepad() },
                                onRedo = { viewModel.redoNotepad() },
                                onToggleWrap = { viewModel.toggleNotepadWordWrap() },
                            )

                            DeskAppId.TERMINAL -> TerminalApp(
                                cwd = terminalCwd,
                                lines = terminalLines,
                                input = terminalInput,
                                fontSizeSp = settings.terminalFontSizeSp,
                                onInputChange = { viewModel.updateTerminalInput(it) },
                                onSubmit = { viewModel.executeTerminalCommand(it) },
                            )

                            DeskAppId.CALCULATOR -> CalculatorApp(
                                expression = calcExpression,
                                display = calcDisplay,
                                error = calcError,
                                scientific = calcScientific,
                                degreesMode = settings.calculatorDegreesMode,
                                hasMemory = calcHasMemory,
                                history = calcHistory,
                                onToken = { viewModel.appendCalcToken(it) },
                                onClear = { viewModel.clearCalc() },
                                onBackspace = { viewModel.backspaceCalc() },
                                onEvaluate = { viewModel.evaluateCalc() },
                                onToggleScientific = { viewModel.toggleCalcScientific() },
                                onToggleDegrees = { viewModel.updateSettings { s -> s.copy(calculatorDegreesMode = !s.calculatorDegreesMode) } },
                                onMemoryAction = { viewModel.memoryAction(it) },
                                onUseHistory = { viewModel.useCalcHistory(it) },
                                onClearHistory = { viewModel.clearCalcHistory() },
                            )

                            DeskAppId.PAINT -> PaintApp(
                                strokes = paintStrokes,
                                canRedo = paintCanRedo,
                                selectedColor = paintColor,
                                strokeWidth = paintWidth,
                                selectedTool = paintTool,
                                onColorSelect = { viewModel.setPaintColor(it) },
                                onWidthChange = { viewModel.setPaintStrokeWidth(it) },
                                onToolSelect = { viewModel.setPaintTool(it) },
                                onAddStroke = { viewModel.addPaintStroke(it) },
                                onUndo = { viewModel.undoPaint() },
                                onRedo = { viewModel.redoPaint() },
                                onClear = { viewModel.clearPaint() },
                            )

                            DeskAppId.MONITOR -> TaskManagerApp(
                                telemetry = telemetry,
                                openWindows = windows,
                                onFocusWindow = { viewModel.focusWindow(it) },
                                onEndTask = { viewModel.closeWindow(it) },
                            )

                            DeskAppId.SETTINGS -> SettingsApp(
                                settings = settings,
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onTestBip = { viewModel.soundPlayer.playBip() },
                                onResetWorkspace = { viewModel.resetWorkspace() },
                            )

                            DeskAppId.GALLERY -> PhotosApp(
                                selectedIndex = selectedPhotoIndex,
                                onSelectIndex = { viewModel.selectPhoto(it) },
                                onSetWallpaper = { wpId ->
                                    viewModel.updateSettings { it.copy(wallpaperId = wpId) }
                                    viewModel.showToast("Wallpaper updated")
                                },
                            )
                        }
                    }
                }

                // Start Menu Floating Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = isStartMenuOpen,
                    enter = fadeIn() + slideInVertically { it / 4 } + scaleIn(initialScale = 0.94f),
                    exit = fadeOut() + slideOutVertically { it / 4 } + scaleOut(targetScale = 0.94f),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    val recentFiles = remember(allFsEntries) {
                        allFsEntries.filter { !it.isDirectory }.sortedByDescending { it.modifiedAt }
                    }
                    WinDeskStartMenu(
                        searchQuery = startSearchQuery,
                        recentFiles = recentFiles,
                        onSearchChange = { viewModel.updateStartSearch(it) },
                        onLaunchApp = { viewModel.openApp(it) },
                        onOpenFile = { viewModel.openFsEntry(it) },
                        onLockClick = { viewModel.lockDesktop() },
                        onSettingsClick = { viewModel.openApp(DeskAppId.SETTINGS) },
                        onClose = { viewModel.closeStartMenu() },
                    )
                }

                // Toast Notification Pill
                androidx.compose.animation.AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = fadeIn() + slideInVertically { -it },
                    exit = fadeOut() + slideOutVertically { -it },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xE6111B2E))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = toastMessage.orEmpty(),
                            color = DeskTextPrimary,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Full Built-In Virtual PC Keyboard
            AnimatedVisibility(
                visible = isKeyboardVisible,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                VirtualPcKeyboard(
                    hapticsEnabled = settings.keyboardHaptics,
                    compact = settings.keyboardCompact,
                    onKeyEvent = { viewModel.handlePcKey(it) },
                    onPlayBip = { viewModel.soundPlayer.playBip() },
                    onHide = { viewModel.setKeyboardVisible(false) },
                )
            }

            // Iconic Windows-Style Taskbar
            WinDeskTaskbar(
                windows = windows,
                activeWindowId = activeWindowId,
                isStartMenuOpen = isStartMenuOpen,
                isKeyboardVisible = isKeyboardVisible,
                use24HourClock = settings.use24HourClock,
                telemetry = telemetry,
                onStartClick = { viewModel.toggleStartMenu() },
                onAppClick = { viewModel.onTaskbarIconClick(it) },
                onKeyboardToggle = { viewModel.toggleKeyboard() },
                onShowDesktop = { viewModel.showDesktop() },
                onTrayClick = { viewModel.openApp(DeskAppId.MONITOR) },
            )
        }
    }
}

@Composable
private fun DesktopWallpaper(wallpaper: WallpaperOption) {
    if (wallpaper.drawableRes != null) {
        val preview = if (LocalInspectionMode.current) painterResource(wallpaper.drawableRes) else null
        AsyncImage(
            model = wallpaper.drawableRes,
            contentDescription = null,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x45060A14), Color(0x28060A14), Color(0x66060A14)),
                    ),
                ),
        )
    } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                Brush.linearGradient(
                    listOf(Color(0xFF0A0F1D), Color(0xFF131D33), Color(0xFF080C16)),
                ),
            )
            val step = 64f
            var x = 0f
            while (x < size.width) {
                drawLine(Color.White.copy(alpha = 0.04f), Offset(x, 0f), Offset(x, size.height))
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, y), Offset(size.width, y))
                y += step
            }
        }
    }
}

@Composable
private fun DesktopHeroWidget(
    telemetry: SystemTelemetry,
    use24HourClock: Boolean,
    onOpenMonitor: () -> Unit,
    onOpenKeyboard: () -> Unit,
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    val timeStr = remember(now, use24HourClock) {
        SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm", Locale.getDefault()).format(now)
    }
    val dateStr = remember(now) {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now)
    }

    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(ChromeGlass)
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onOpenMonitor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WindowsFourPaneLogo(size = 18.dp)
                Text("WinDesk PC", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = timeStr,
                style = MaterialTheme.typography.displaySmall,
                color = DeskTextPrimary,
            )
            Text(
                text = dateStr,
                style = MaterialTheme.typography.bodyMedium,
                color = DeskTextSecondary,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WidgetStatBar(Icons.Rounded.Memory, "RAM", "${(telemetry.ramPercent * 100).toInt()}%", telemetry.ramPercent)
            WidgetStatBar(Icons.Rounded.Storage, "C:", "${formatBytes(telemetry.freeStorageBytes)} free", telemetry.storagePercent)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                    .clickable(onClick = onOpenKeyboard)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.Keyboard, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("PC Keyboard", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun WidgetStatBar(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    progress: Float,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = DeskTextSecondary, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(label, fontSize = 10.sp, color = DeskTextSecondary)
            }
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = DeskTextPrimary)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50)),
        )
    }
}

@Composable
private fun LockScreenOverlay(
    use24HourClock: Boolean,
    onUnlock: () -> Unit,
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(10_000L)
        }
    }
    val timeStr = remember(now, use24HourClock) {
        SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm", Locale.getDefault()).format(now)
    }
    val dateStr = remember(now) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88060A14))
            .clickable(onClick = onUnlock),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            WindowsFourPaneLogo(size = 38.dp)
            Text(timeStr, style = MaterialTheme.typography.displayLarge, color = DeskTextPrimary)
            Text(dateStr, style = MaterialTheme.typography.titleMedium, color = DeskTextSecondary)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onUnlock,
                modifier = Modifier.testTag("lock_unlock_button"),
            ) {
                Icon(Icons.Rounded.LockOpen, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign In to WinDesk")
            }
        }
    }
}
