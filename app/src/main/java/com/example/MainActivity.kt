package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.apps.WinDeskShell
import com.example.ui.theme.DeskAccent
import com.example.ui.theme.WinDeskTheme

class MainActivity : ComponentActivity() {

    private val viewModel: DeskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
            val isStartMenuOpen by viewModel.isStartMenuOpen.collectAsStateWithLifecycle()
            val startSearchQuery by viewModel.startSearchQuery.collectAsStateWithLifecycle()
            val isKeyboardVisible by viewModel.isKeyboardVisible.collectAsStateWithLifecycle()
            val windows by viewModel.windows.collectAsStateWithLifecycle()
            val activeWindowId by viewModel.activeWindowId.collectAsStateWithLifecycle()
            val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

            val explorerPath by viewModel.explorerPath.collectAsStateWithLifecycle()
            val explorerEntries by viewModel.explorerEntries.collectAsStateWithLifecycle()
            val explorerSearchQuery by viewModel.explorerSearchQuery.collectAsStateWithLifecycle()
            val explorerSearchResults by viewModel.explorerSearchResults.collectAsStateWithLifecycle()
            val explorerBackStack by viewModel.explorerBackStack.collectAsStateWithLifecycle()
            val explorerForwardStack by viewModel.explorerForwardStack.collectAsStateWithLifecycle()
            val explorerGridMode by viewModel.explorerGridMode.collectAsStateWithLifecycle()
            val allFsEntries by viewModel.allFsEntries.collectAsStateWithLifecycle()

            val notepad by viewModel.notepad.collectAsStateWithLifecycle()
            val terminalCwd by viewModel.terminalCwd.collectAsStateWithLifecycle()
            val terminalLines by viewModel.terminalLines.collectAsStateWithLifecycle()
            val terminalInput by viewModel.terminalInput.collectAsStateWithLifecycle()

            val calcExpression by viewModel.calcExpression.collectAsStateWithLifecycle()
            val calcDisplay by viewModel.calcDisplay.collectAsStateWithLifecycle()
            val calcError by viewModel.calcError.collectAsStateWithLifecycle()
            val calcScientific by viewModel.calcScientific.collectAsStateWithLifecycle()
            val calcMemory by viewModel.calcMemory.collectAsStateWithLifecycle()
            val calcHistory by viewModel.calcHistory.collectAsStateWithLifecycle()

            val paintStrokes by viewModel.paintStrokes.collectAsStateWithLifecycle()
            val paintRedoStack by viewModel.paintRedoStack.collectAsStateWithLifecycle()
            val paintColor by viewModel.paintColor.collectAsStateWithLifecycle()
            val paintWidth by viewModel.paintStrokeWidth.collectAsStateWithLifecycle()
            val paintTool by viewModel.paintTool.collectAsStateWithLifecycle()
            val selectedPhotoIndex by viewModel.selectedPhotoIndex.collectAsStateWithLifecycle()

            // Graceful desktop back navigation before exiting activity
            BackHandler(enabled = isStartMenuOpen || isKeyboardVisible || activeWindowId != null) {
                when {
                    isStartMenuOpen -> viewModel.closeStartMenu()
                    isKeyboardVisible -> viewModel.setKeyboardVisible(false)
                    activeWindowId != null -> viewModel.minimizeWindow(activeWindowId!!)
                }
            }

            WinDeskTheme(accent = DeskAccent.fromId(settings.accentId)) {
                WinDeskShell(
                    viewModel = viewModel,
                    settings = settings,
                    isLocked = isLocked,
                    isStartMenuOpen = isStartMenuOpen,
                    startSearchQuery = startSearchQuery,
                    isKeyboardVisible = isKeyboardVisible,
                    windows = windows,
                    activeWindowId = activeWindowId,
                    telemetry = telemetry,
                    toastMessage = toastMessage,
                    explorerPath = explorerPath,
                    explorerEntries = explorerEntries,
                    explorerSearchQuery = explorerSearchQuery,
                    explorerSearchResults = explorerSearchResults,
                    explorerCanBack = explorerBackStack.isNotEmpty(),
                    explorerCanForward = explorerForwardStack.isNotEmpty(),
                    explorerGridMode = explorerGridMode,
                    allFsEntries = allFsEntries,
                    notepad = notepad,
                    terminalCwd = terminalCwd,
                    terminalLines = terminalLines,
                    terminalInput = terminalInput,
                    calcExpression = calcExpression,
                    calcDisplay = calcDisplay,
                    calcError = calcError,
                    calcScientific = calcScientific,
                    calcHasMemory = calcMemory != 0.0,
                    calcHistory = calcHistory,
                    paintStrokes = paintStrokes,
                    paintCanRedo = paintRedoStack.isNotEmpty(),
                    paintColor = paintColor,
                    paintWidth = paintWidth,
                    paintTool = paintTool,
                    selectedPhotoIndex = selectedPhotoIndex,
                )
            }
        }
    }
}
