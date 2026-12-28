package com.example

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalcHistoryEntity
import com.example.data.DeskAppId
import com.example.data.DeskDatabase
import com.example.data.DeskPaths
import com.example.data.DeskSettings
import com.example.data.DeskSoundPlayer
import com.example.data.ExpressionEvaluator
import com.example.data.FsEntryEntity
import com.example.data.NotepadState
import com.example.data.OpenWindow
import com.example.data.PaintStroke
import com.example.data.PaintTool
import com.example.data.PcKeyEvent
import com.example.data.SystemTelemetry
import com.example.data.SystemTelemetryReader
import com.example.data.TermLine
import com.example.data.TermLineType
import com.example.data.formatBytes
import com.example.data.formatUptime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeskViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DeskDatabase.getInstance(application)
    private val fsDao = db.fsDao()
    private val calcDao = db.calcHistoryDao()
    private val telemetryReader = SystemTelemetryReader(application)
    val soundPlayer = DeskSoundPlayer()
    private val prefs = application.getSharedPreferences("windesk_prefs", Context.MODE_PRIVATE)

    // Settings
    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<DeskSettings> = _settings.asStateFlow()

    // Lock screen & overlays
    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _isStartMenuOpen = MutableStateFlow(false)
    val isStartMenuOpen: StateFlow<Boolean> = _isStartMenuOpen.asStateFlow()

    private val _startSearchQuery = MutableStateFlow("")
    val startSearchQuery: StateFlow<String> = _startSearchQuery.asStateFlow()

    private val _isKeyboardVisible = MutableStateFlow(false)
    val isKeyboardVisible: StateFlow<Boolean> = _isKeyboardVisible.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Windows
    private var nextZ = 10
    private val _windows = MutableStateFlow<List<OpenWindow>>(emptyList())
    val windows: StateFlow<List<OpenWindow>> = _windows.asStateFlow()

    private val _activeWindowId = MutableStateFlow<String?>(null)
    val activeWindowId: StateFlow<String?> = _activeWindowId.asStateFlow()

    // System Telemetry
    private val _telemetry = MutableStateFlow(telemetryReader.readSnapshot())
    val telemetry: StateFlow<SystemTelemetry> = _telemetry.asStateFlow()

    // File Explorer
    private val _explorerPath = MutableStateFlow(DeskPaths.USER_HOME)
    val explorerPath: StateFlow<String> = _explorerPath.asStateFlow()

    private val _explorerBackStack = MutableStateFlow<List<String>>(emptyList())
    val explorerBackStack: StateFlow<List<String>> = _explorerBackStack.asStateFlow()

    private val _explorerForwardStack = MutableStateFlow<List<String>>(emptyList())
    val explorerForwardStack: StateFlow<List<String>> = _explorerForwardStack.asStateFlow()

    private val _explorerSearchQuery = MutableStateFlow("")
    val explorerSearchQuery: StateFlow<String> = _explorerSearchQuery.asStateFlow()

    private val _explorerSearchResults = MutableStateFlow<List<FsEntryEntity>>(emptyList())
    val explorerSearchResults: StateFlow<List<FsEntryEntity>> = _explorerSearchResults.asStateFlow()

    private val _explorerGridMode = MutableStateFlow(false)
    val explorerGridMode: StateFlow<Boolean> = _explorerGridMode.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val explorerEntries: StateFlow<List<FsEntryEntity>> = _explorerPath
        .flatMapLatest { path -> fsDao.observeChildren(path) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFsEntries: StateFlow<List<FsEntryEntity>> = fsDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notepad
    private val _notepad = MutableStateFlow(NotepadState())
    val notepad: StateFlow<NotepadState> = _notepad.asStateFlow()

    // Terminal
    private var nextLineId = 1L
    private val _terminalCwd = MutableStateFlow(DeskPaths.USER_HOME)
    val terminalCwd: StateFlow<String> = _terminalCwd.asStateFlow()

    private val _terminalInput = MutableStateFlow("")
    val terminalInput: StateFlow<String> = _terminalInput.asStateFlow()

    private val _terminalLines = MutableStateFlow<List<TermLine>>(
        listOf(
            TermLine(nextLineId++, "WinDesk Command Prompt [Version 1.0.2026]", TermLineType.INFO),
            TermLine(nextLineId++, "(c) WinDesk Pocket PC Environment. Type 'help' for commands.", TermLineType.OUTPUT),
            TermLine(nextLineId++, "Try 'beep' / 'bip' for system sound, 'systeminfo', or 'dir'.", TermLineType.OUTPUT),
        ),
    )
    val terminalLines: StateFlow<List<TermLine>> = _terminalLines.asStateFlow()

    private val commandHistory = mutableListOf<String>()
    private var historyCursor = -1

    // Calculator
    private val _calcExpression = MutableStateFlow("")
    val calcExpression: StateFlow<String> = _calcExpression.asStateFlow()

    private val _calcDisplay = MutableStateFlow("0")
    val calcDisplay: StateFlow<String> = _calcDisplay.asStateFlow()

    private val _calcError = MutableStateFlow<String?>(null)
    val calcError: StateFlow<String?> = _calcError.asStateFlow()

    private val _calcMemory = MutableStateFlow(0.0)
    val calcMemory: StateFlow<Double> = _calcMemory.asStateFlow()

    private val _calcScientific = MutableStateFlow(false)
    val calcScientific: StateFlow<Boolean> = _calcScientific.asStateFlow()

    val calcHistory: StateFlow<List<CalcHistoryEntity>> = calcDao.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Paint
    private val _paintStrokes = MutableStateFlow<List<PaintStroke>>(emptyList())
    val paintStrokes: StateFlow<List<PaintStroke>> = _paintStrokes.asStateFlow()

    private val _paintRedoStack = MutableStateFlow<List<PaintStroke>>(emptyList())
    val paintRedoStack: StateFlow<List<PaintStroke>> = _paintRedoStack.asStateFlow()

    private val _paintColor = MutableStateFlow(Color(0xFF4CC2FF))
    val paintColor: StateFlow<Color> = _paintColor.asStateFlow()

    private val _paintStrokeWidth = MutableStateFlow(8f)
    val paintStrokeWidth: StateFlow<Float> = _paintStrokeWidth.asStateFlow()

    private val _paintTool = MutableStateFlow(PaintTool.BRUSH)
    val paintTool: StateFlow<PaintTool> = _paintTool.asStateFlow()

    // Photos viewer selected index
    private val _selectedPhotoIndex = MutableStateFlow(0)
    val selectedPhotoIndex: StateFlow<Int> = _selectedPhotoIndex.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            if (fsDao.count() == 0) {
                fsDao.insertAll(DeskPaths.seedEntries())
            }
            // Load welcome.txt into Notepad as initial friendly file
            fsDao.findByPath(DeskPaths.join(DeskPaths.DOCUMENTS, "welcome.txt"))?.let { welcome ->
                _notepad.value = NotepadState(
                    fileId = welcome.id,
                    filePath = welcome.fullPath,
                    fileName = welcome.name,
                    content = welcome.content,
                    isModified = false,
                    statusNote = "Loaded",
                )
            }
        }
        viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                _telemetry.value = telemetryReader.readSnapshot()
                delay(2000L)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }

    private fun loadSettings(): DeskSettings {
        return DeskSettings(
            wallpaperId = prefs.getString("wallpaperId", "bloom") ?: "bloom",
            accentId = prefs.getString("accentId", "blue") ?: "blue",
            use24HourClock = prefs.getBoolean("use24HourClock", false),
            showDesktopIcons = prefs.getBoolean("showDesktopIcons", true),
            keyboardHaptics = prefs.getBoolean("keyboardHaptics", true),
            keyboardBeepSound = prefs.getBoolean("keyboardBeepSound", true),
            keyboardCompact = prefs.getBoolean("keyboardCompact", false),
            terminalFontSizeSp = prefs.getInt("terminalFontSizeSp", 13),
            calculatorDegreesMode = prefs.getBoolean("calculatorDegreesMode", true),
            showSystemWidget = prefs.getBoolean("showSystemWidget", true),
        )
    }

    fun updateSettings(transform: (DeskSettings) -> DeskSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit()
            .putString("wallpaperId", next.wallpaperId)
            .putString("accentId", next.accentId)
            .putBoolean("use24HourClock", next.use24HourClock)
            .putBoolean("showDesktopIcons", next.showDesktopIcons)
            .putBoolean("keyboardHaptics", next.keyboardHaptics)
            .putBoolean("keyboardBeepSound", next.keyboardBeepSound)
            .putBoolean("keyboardCompact", next.keyboardCompact)
            .putInt("terminalFontSizeSp", next.terminalFontSizeSp)
            .putBoolean("calculatorDegreesMode", next.calculatorDegreesMode)
            .putBoolean("showSystemWidget", next.showSystemWidget)
            .apply()
    }

    fun showToast(message: String) {
        _toastMessage.value = message
        viewModelScope.launch {
            delay(2200L)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    // Lock / Unlock
    fun lockDesktop() {
        _isStartMenuOpen.value = false
        _isKeyboardVisible.value = false
        _isLocked.value = true
    }

    fun unlockDesktop() {
        _isLocked.value = false
        if (_settings.value.keyboardBeepSound) soundPlayer.playChime()
    }

    // Start Menu
    fun toggleStartMenu() {
        _isStartMenuOpen.update { !it }
        if (!_isStartMenuOpen.value) {
            _startSearchQuery.value = ""
        }
    }

    fun closeStartMenu() {
        _isStartMenuOpen.value = false
        _startSearchQuery.value = ""
    }

    fun updateStartSearch(query: String) {
        _startSearchQuery.value = query
    }

    // Virtual Keyboard
    fun toggleKeyboard() {
        _isKeyboardVisible.update { !it }
    }

    fun setKeyboardVisible(visible: Boolean) {
        _isKeyboardVisible.value = visible
    }

    // Window Management
    fun openApp(appId: DeskAppId, forceFloating: Boolean = false) {
        _isStartMenuOpen.value = false
        _startSearchQuery.value = ""
        val existing = _windows.value.find { it.appId == appId }
        if (existing != null) {
            nextZ++
            _windows.update { list ->
                list.map {
                    if (it.id == existing.id) it.copy(isMinimized = false, zIndex = nextZ) else it
                }
            }
            _activeWindowId.value = existing.id
            return
        }
        nextZ++
        val offsetIndex = _windows.value.size % 5
        val newWindow = OpenWindow(
            id = "${appId.name}_${System.currentTimeMillis()}",
            appId = appId,
            title = appId.title,
            isMinimized = false,
            isMaximized = !forceFloating,
            zIndex = nextZ,
            offsetX = 16f + offsetIndex * 24f,
            offsetY = 16f + offsetIndex * 28f,
        )
        _windows.update { it + newWindow }
        _activeWindowId.value = newWindow.id
        if (appId == DeskAppId.TERMINAL || appId == DeskAppId.NOTEPAD) {
            // Friendly touch: auto-offer keyboard only if user explicitly toggles it, or keep clear view
        }
    }

    fun onTaskbarIconClick(appId: DeskAppId) {
        val existing = _windows.value.find { it.appId == appId }
        when {
            existing == null -> openApp(appId)
            existing.id == _activeWindowId.value && !existing.isMinimized && !_isStartMenuOpen.value -> minimizeWindow(existing.id)
            else -> focusWindow(existing.id)
        }
    }

    fun focusWindow(windowId: String) {
        _isStartMenuOpen.value = false
        nextZ++
        _windows.update { list ->
            list.map {
                if (it.id == windowId) it.copy(isMinimized = false, zIndex = nextZ) else it
            }
        }
        _activeWindowId.value = windowId
    }

    fun minimizeWindow(windowId: String) {
        _windows.update { list ->
            list.map { if (it.id == windowId) it.copy(isMinimized = true) else it }
        }
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized && it.id != windowId }
                .maxByOrNull { it.zIndex }?.id
        }
    }

    fun toggleMaximizeWindow(windowId: String) {
        nextZ++
        _windows.update { list ->
            list.map {
                if (it.id == windowId) it.copy(isMaximized = !it.isMaximized, isMinimized = false, zIndex = nextZ) else it
            }
        }
        _activeWindowId.value = windowId
    }

    fun moveWindow(windowId: String, deltaX: Float, deltaY: Float) {
        _windows.update { list ->
            list.map {
                if (it.id == windowId && !it.isMaximized) {
                    it.copy(
                        offsetX = (it.offsetX + deltaX).coerceAtLeast(-120f),
                        offsetY = (it.offsetY + deltaY).coerceAtLeast(0f),
                    )
                } else it
            }
        }
    }

    fun closeWindow(windowId: String) {
        _windows.update { list -> list.filterNot { it.id == windowId } }
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized }
                .maxByOrNull { it.zIndex }?.id
        }
    }

    fun showDesktop() {
        _isStartMenuOpen.value = false
        _windows.update { list -> list.map { it.copy(isMinimized = true) } }
        _activeWindowId.value = null
    }

    fun cycleActiveWindow() {
        val list = _windows.value
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == _activeWindowId.value }
        val next = list[(currentIdx + 1) % list.size]
        focusWindow(next.id)
    }

    // Dispatch from built-in Virtual PC Keyboard
    fun handlePcKey(event: PcKeyEvent) {
        if (_settings.value.keyboardBeepSound) {
            when (event) {
                is PcKeyEvent.Enter -> soundPlayer.playBip()
                else -> soundPlayer.playKeyTick()
            }
        }

        // Global shortcuts
        if (event is PcKeyEvent.CharKey && event.alt && event.text.equals("t", ignoreCase = true)) {
            cycleActiveWindow()
            return
        }
        if (event is PcKeyEvent.CharKey && event.ctrl && event.text.equals("l", ignoreCase = true)) {
            if (_isStartMenuOpen.value) {
                lockDesktop()
                return
            }
        }

        // Route to Start Menu search if open
        if (_isStartMenuOpen.value) {
            when (event) {
                is PcKeyEvent.CharKey -> if (!event.ctrl && !event.alt) {
                    _startSearchQuery.update { it + event.text }
                }
                PcKeyEvent.Backspace -> _startSearchQuery.update { it.dropLast(1) }
                PcKeyEvent.Escape -> closeStartMenu()
                PcKeyEvent.Enter -> {
                    val q = _startSearchQuery.value.trim().lowercase()
                    val match = DeskAppId.entries.firstOrNull {
                        it.title.lowercase().contains(q) || it.shortTitle.lowercase().contains(q)
                    }
                    if (match != null) openApp(match)
                }
                else -> Unit
            }
            return
        }

        val activeApp = _windows.value.find { it.id == _activeWindowId.value && !it.isMinimized }?.appId
        when (activeApp) {
            DeskAppId.TERMINAL -> handleTerminalKey(event)
            DeskAppId.NOTEPAD -> handleNotepadKey(event)
            DeskAppId.CALCULATOR -> handleCalculatorKey(event)
            DeskAppId.EXPLORER -> handleExplorerKey(event)
            else -> {
                if (event is PcKeyEvent.FunctionKey) {
                    when (event.number) {
                        1 -> openApp(DeskAppId.EXPLORER)
                        2 -> openApp(DeskAppId.NOTEPAD)
                        3 -> openApp(DeskAppId.TERMINAL)
                        4 -> openApp(DeskAppId.CALCULATOR)
                        5 -> _telemetry.value = telemetryReader.readSnapshot()
                        10 -> openApp(DeskAppId.SETTINGS)
                    }
                } else if (event is PcKeyEvent.Escape) {
                    _isKeyboardVisible.value = false
                }
            }
        }
    }

    private fun handleExplorerKey(event: PcKeyEvent) {
        when (event) {
            is PcKeyEvent.CharKey -> if (!event.ctrl && !event.alt) {
                updateExplorerSearch(_explorerSearchQuery.value + event.text)
            }
            PcKeyEvent.Backspace -> {
                if (_explorerSearchQuery.value.isNotEmpty()) {
                    updateExplorerSearch(_explorerSearchQuery.value.dropLast(1))
                } else {
                    navigateExplorerUp()
                }
            }
            PcKeyEvent.Escape -> updateExplorerSearch("")
            else -> Unit
        }
    }

    private fun handleNotepadKey(event: PcKeyEvent) {
        when (event) {
            is PcKeyEvent.CharKey -> {
                if (event.ctrl) {
                    when (event.text.lowercase()) {
                        "s" -> saveNotepadFile()
                        "z" -> undoNotepad()
                        "y" -> redoNotepad()
                        "c" -> copyToClipboard(_notepad.value.content, "Copied note to clipboard")
                        "v" -> pasteFromClipboard()?.let { paste ->
                            updateNotepadContent(_notepad.value.content + paste)
                        }
                        "n" -> newNotepadFile()
                        "b" -> soundPlayer.playBip()
                    }
                } else if (!event.alt) {
                    updateNotepadContent(_notepad.value.content + event.text)
                }
            }
            PcKeyEvent.Enter -> updateNotepadContent(_notepad.value.content + "\n")
            PcKeyEvent.Tab -> updateNotepadContent(_notepad.value.content + "    ")
            PcKeyEvent.Backspace -> {
                val cur = _notepad.value.content
                if (cur.isNotEmpty()) updateNotepadContent(cur.dropLast(1))
            }
            PcKeyEvent.Delete -> {
                val cur = _notepad.value.content
                if (cur.isNotEmpty()) updateNotepadContent(cur.dropLast(1))
            }
            else -> Unit
        }
    }

    private fun handleTerminalKey(event: PcKeyEvent) {
        when (event) {
            is PcKeyEvent.CharKey -> {
                if (event.ctrl) {
                    when (event.text.lowercase()) {
                        "l" -> clearTerminal()
                        "c" -> {
                            appendTermLine("${_terminalCwd.value}> ${_terminalInput.value}^C", TermLineType.PROMPT)
                            _terminalInput.value = ""
                        }
                        "v" -> pasteFromClipboard()?.let { paste ->
                            _terminalInput.update { it + paste.replace("\n", " ") }
                        }
                        "b" -> soundPlayer.playBip()
                    }
                } else if (!event.alt) {
                    _terminalInput.update { it + event.text }
                }
            }
            PcKeyEvent.Enter -> executeTerminalCommand(_terminalInput.value)
            PcKeyEvent.Backspace -> _terminalInput.update { it.dropLast(1) }
            PcKeyEvent.Escape -> _terminalInput.value = ""
            PcKeyEvent.ArrowUp -> {
                if (commandHistory.isNotEmpty()) {
                    historyCursor = if (historyCursor < 0) commandHistory.lastIndex else (historyCursor - 1).coerceAtLeast(0)
                    _terminalInput.value = commandHistory[historyCursor]
                }
            }
            PcKeyEvent.ArrowDown -> {
                if (commandHistory.isNotEmpty() && historyCursor >= 0) {
                    historyCursor++
                    if (historyCursor > commandHistory.lastIndex) {
                        historyCursor = -1
                        _terminalInput.value = ""
                    } else {
                        _terminalInput.value = commandHistory[historyCursor]
                    }
                }
            }
            PcKeyEvent.Tab -> autocompleteTerminalInput()
            else -> Unit
        }
    }

    private fun handleCalculatorKey(event: PcKeyEvent) {
        when (event) {
            is PcKeyEvent.CharKey -> if (!event.ctrl && !event.alt) {
                val allowed = "0123456789+-*/.^()%"
                if (event.text.length == 1 && allowed.contains(event.text[0])) {
                    appendCalcToken(event.text)
                }
            }
            PcKeyEvent.Backspace -> backspaceCalc()
            PcKeyEvent.Enter -> evaluateCalc()
            PcKeyEvent.Escape -> clearCalc()
            else -> Unit
        }
    }

    // Clipboard
    private fun copyToClipboard(text: String, message: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("WinDesk", text))
        showToast(message)
    }

    private fun pasteFromClipboard(): String? {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = cm?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            return clip.getItemAt(0).coerceToText(getApplication()).toString()
        }
        return null
    }

    // Explorer Actions
    fun navigateExplorer(path: String) {
        val target = DeskPaths.normalize(path)
        if (target == _explorerPath.value) return
        _explorerBackStack.update { it + _explorerPath.value }
        _explorerForwardStack.value = emptyList()
        _explorerPath.value = target
        _explorerSearchQuery.value = ""
        _explorerSearchResults.value = emptyList()
    }

    fun navigateExplorerBack() {
        val stack = _explorerBackStack.value
        if (stack.isEmpty()) return
        val prev = stack.last()
        _explorerBackStack.value = stack.dropLast(1)
        _explorerForwardStack.update { it + _explorerPath.value }
        _explorerPath.value = prev
    }

    fun navigateExplorerForward() {
        val stack = _explorerForwardStack.value
        if (stack.isEmpty()) return
        val next = stack.last()
        _explorerForwardStack.value = stack.dropLast(1)
        _explorerBackStack.update { it + _explorerPath.value }
        _explorerPath.value = next
    }

    fun navigateExplorerUp() {
        val parent = DeskPaths.parentOf(_explorerPath.value)
        if (parent != _explorerPath.value) {
            navigateExplorer(parent)
        }
    }

    fun toggleExplorerGridMode() {
        _explorerGridMode.update { !it }
    }

    fun updateExplorerSearch(query: String) {
        _explorerSearchQuery.value = query
        if (query.isBlank()) {
            _explorerSearchResults.value = emptyList()
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _explorerSearchResults.value = fsDao.search(query.trim())
        }
    }

    fun openFsEntry(entry: FsEntryEntity) {
        if (entry.isDirectory) {
            navigateExplorer(entry.fullPath)
        } else if (entry.mimeTag == "image") {
            val idx = when {
                entry.name.contains("Bloom", ignoreCase = true) -> 1
                entry.name.contains("Aurora", ignoreCase = true) -> 2
                else -> 0
            }
            _selectedPhotoIndex.value = idx
            openApp(DeskAppId.GALLERY)
        } else {
            _notepad.value = NotepadState(
                fileId = entry.id,
                filePath = entry.fullPath,
                fileName = entry.name,
                content = entry.content,
                isModified = false,
                statusNote = "Opened ${entry.name}",
            )
            openApp(DeskAppId.NOTEPAD)
        }
    }

    fun createFolder(name: String) {
        val trimmed = name.trim().replace("\\", "").replace("/", "")
        if (trimmed.isEmpty()) return
        val parent = _explorerPath.value
        val full = DeskPaths.join(parent, trimmed)
        viewModelScope.launch(Dispatchers.IO) {
            if (fsDao.findByPath(full) == null) {
                fsDao.insert(
                    FsEntryEntity(
                        parentPath = parent,
                        name = trimmed,
                        fullPath = full,
                        isDirectory = true,
                        mimeTag = "folder",
                    ),
                )
                withContext(Dispatchers.Main) { showToast("Folder '$trimmed' created") }
            } else {
                withContext(Dispatchers.Main) { showToast("Already exists: $trimmed") }
            }
        }
    }

    fun createFile(name: String, initialContent: String = "") {
        val trimmed = name.trim().replace("\\", "").replace("/", "")
        if (trimmed.isEmpty()) return
        val fileName = if (trimmed.contains('.')) trimmed else "$trimmed.txt"
        val parent = _explorerPath.value
        val full = DeskPaths.join(parent, fileName)
        viewModelScope.launch(Dispatchers.IO) {
            val existing = fsDao.findByPath(full)
            if (existing == null) {
                val id = fsDao.insert(
                    FsEntryEntity(
                        parentPath = parent,
                        name = fileName,
                        fullPath = full,
                        isDirectory = false,
                        content = initialContent,
                        sizeBytes = initialContent.toByteArray(Charsets.UTF_8).size.toLong(),
                        mimeTag = DeskPaths.inferMimeTag(fileName, false),
                    ),
                )
                withContext(Dispatchers.Main) {
                    showToast("Created $fileName")
                    _notepad.value = NotepadState(
                        fileId = id,
                        filePath = full,
                        fileName = fileName,
                        content = initialContent,
                        isModified = false,
                        statusNote = "New file",
                    )
                    openApp(DeskAppId.NOTEPAD)
                }
            } else {
                withContext(Dispatchers.Main) { showToast("File already exists: $fileName") }
            }
        }
    }

    fun deleteFsEntry(entry: FsEntryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (entry.isDirectory) {
                fsDao.deleteTree(entry.fullPath)
            } else {
                fsDao.delete(entry)
            }
            withContext(Dispatchers.Main) { showToast("Deleted ${entry.name}") }
        }
    }

    fun renameFsEntry(entry: FsEntryEntity, newName: String) {
        val trimmed = newName.trim().replace("\\", "").replace("/", "")
        if (trimmed.isEmpty() || trimmed == entry.name) return
        viewModelScope.launch(Dispatchers.IO) {
            val newFull = DeskPaths.join(entry.parentPath, trimmed)
            fsDao.update(
                entry.copy(
                    name = trimmed,
                    fullPath = newFull,
                    modifiedAt = System.currentTimeMillis(),
                    mimeTag = DeskPaths.inferMimeTag(trimmed, entry.isDirectory),
                ),
            )
            withContext(Dispatchers.Main) { showToast("Renamed to $trimmed") }
        }
    }

    fun openCurrentFolderInTerminal() {
        _terminalCwd.value = _explorerPath.value
        appendTermLine("Switched directory to ${_explorerPath.value}", TermLineType.INFO)
        openApp(DeskAppId.TERMINAL)
    }

    // Notepad Actions
    fun updateNotepadContent(newText: String) {
        _notepad.update { cur ->
            if (cur.content == newText) cur
            else cur.copy(
                content = newText,
                isModified = true,
                statusNote = "Editing…",
                undoStack = (cur.undoStack + cur.content).takeLast(30),
                redoStack = emptyList(),
            )
        }
    }

    fun undoNotepad() {
        _notepad.update { cur ->
            if (cur.undoStack.isEmpty()) cur
            else cur.copy(
                content = cur.undoStack.last(),
                undoStack = cur.undoStack.dropLast(1),
                redoStack = cur.redoStack + cur.content,
                isModified = true,
                statusNote = "Undid change",
            )
        }
    }

    fun redoNotepad() {
        _notepad.update { cur ->
            if (cur.redoStack.isEmpty()) cur
            else cur.copy(
                content = cur.redoStack.last(),
                redoStack = cur.redoStack.dropLast(1),
                undoStack = cur.undoStack + cur.content,
                isModified = true,
                statusNote = "Redid change",
            )
        }
    }

    fun toggleNotepadWordWrap() {
        _notepad.update { it.copy(wordWrap = !it.wordWrap) }
    }

    fun newNotepadFile() {
        val stamp = SimpleDateFormat("HHmmss", Locale.US).format(Date())
        val name = "note_$stamp.txt"
        val path = DeskPaths.join(DeskPaths.DOCUMENTS, name)
        _notepad.value = NotepadState(
            fileId = null,
            filePath = path,
            fileName = name,
            content = "",
            isModified = false,
            statusNote = "New buffer",
        )
    }

    fun saveNotepadFile(customName: String? = null) {
        val cur = _notepad.value
        val targetName = customName?.trim()?.ifEmpty { cur.fileName } ?: cur.fileName
        val parent = DeskPaths.parentOf(cur.filePath)
        val targetPath = DeskPaths.join(parent, targetName)
        val bytes = cur.content.toByteArray(Charsets.UTF_8).size.toLong()
        viewModelScope.launch(Dispatchers.IO) {
            val existing = cur.fileId?.let { fsDao.findById(it) } ?: fsDao.findByPath(targetPath)
            val savedId = if (existing != null) {
                fsDao.update(
                    existing.copy(
                        name = targetName,
                        fullPath = targetPath,
                        content = cur.content,
                        sizeBytes = bytes,
                        modifiedAt = System.currentTimeMillis(),
                        mimeTag = DeskPaths.inferMimeTag(targetName, false),
                    ),
                )
                existing.id
            } else {
                fsDao.insert(
                    FsEntryEntity(
                        parentPath = parent,
                        name = targetName,
                        fullPath = targetPath,
                        isDirectory = false,
                        content = cur.content,
                        sizeBytes = bytes,
                        modifiedAt = System.currentTimeMillis(),
                        mimeTag = DeskPaths.inferMimeTag(targetName, false),
                    ),
                )
            }
            _notepad.update {
                it.copy(
                    fileId = savedId,
                    fileName = targetName,
                    filePath = targetPath,
                    isModified = false,
                    statusNote = "Saved ($bytes B)",
                )
            }
            withContext(Dispatchers.Main) {
                if (_settings.value.keyboardBeepSound) soundPlayer.playBip()
                showToast("Saved $targetName")
            }
        }
    }

    // Terminal Actions
    fun updateTerminalInput(text: String) {
        _terminalInput.value = text
    }

    fun clearTerminal() {
        _terminalLines.value = emptyList()
    }

    private fun appendTermLine(text: String, type: TermLineType = TermLineType.OUTPUT) {
        _terminalLines.update { list -> (list + TermLine(nextLineId++, text, type)).takeLast(180) }
    }

    private fun autocompleteTerminalInput() {
        val current = _terminalInput.value.trim()
        val commands = listOf("help", "dir", "ls", "cd", "pwd", "mkdir", "type", "cat", "echo", "del", "cls", "clear", "ver", "whoami", "date", "time", "calc", "systeminfo", "tree", "history", "beep", "bip", "start", "lock")
        if (!current.contains(' ')) {
            val match = commands.firstOrNull { it.startsWith(current.lowercase()) && it != current.lowercase() }
            if (match != null) {
                _terminalInput.value = match
                return
            }
        } else {
            val prefix = current.substringBeforeLast(' ')
            val arg = current.substringAfterLast(' ').lowercase()
            viewModelScope.launch(Dispatchers.IO) {
                val children = fsDao.getChildren(_terminalCwd.value)
                val found = children.firstOrNull { it.name.lowercase().startsWith(arg) }
                if (found != null) {
                    _terminalInput.value = "$prefix ${found.name}"
                }
            }
        }
    }

    fun executeTerminalCommand(raw: String) {
        val cmdLine = raw.trim()
        appendTermLine("${_terminalCwd.value}> $cmdLine", TermLineType.PROMPT)
        _terminalInput.value = ""
        historyCursor = -1
        if (cmdLine.isEmpty()) return
        commandHistory.add(cmdLine)
        if (commandHistory.size > 50) commandHistory.removeAt(0)

        val parts = cmdLine.split(Regex("\\s+"), limit = 2)
        val cmd = parts[0].lowercase()
        val arg = parts.getOrElse(1) { "" }.trim()

        viewModelScope.launch(Dispatchers.IO) {
            when (cmd) {
                "help" -> {
                    appendTermLine("Available Commands:", TermLineType.INFO)
                    appendTermLine("  dir / ls          List files in current directory")
                    appendTermLine("  cd <folder|..>    Change directory")
                    appendTermLine("  pwd               Print working directory")
                    appendTermLine("  mkdir <name>      Create a new folder")
                    appendTermLine("  touch <file>      Create an empty file")
                    appendTermLine("  type / cat <file> Display text file contents")
                    appendTermLine("  echo <text>       Print text (supports > file.txt)")
                    appendTermLine("  del / rm <name>   Delete file or folder")
                    appendTermLine("  tree              Show workspace directory tree")
                    appendTermLine("  calc <expr>       Evaluate math expression")
                    appendTermLine("  systeminfo        Live Android PC hardware stats")
                    appendTermLine("  beep / bip        Play classic PC speaker beep")
                    appendTermLine("  date / time       Show current date or time")
                    appendTermLine("  whoami / ver      Show user & WinDesk version")
                    appendTermLine("  history           Show command history")
                    appendTermLine("  start <app>       Launch explorer|notepad|calc|paint|monitor|settings")
                    appendTermLine("  cls / clear       Clear terminal screen")
                    appendTermLine("  lock              Lock desktop")
                }

                "cls", "clear" -> _terminalLines.value = emptyList()

                "pwd" -> appendTermLine(_terminalCwd.value, TermLineType.SUCCESS)

                "ver" -> appendTermLine("WinDesk OS [Version 1.0.2026 — Android ${_telemetry.value.androidVersion} API ${_telemetry.value.sdkInt}]", TermLineType.INFO)

                "whoami" -> appendTermLine("WINDESK\\Desk (${_telemetry.value.manufacturer} ${_telemetry.value.deviceModel})", TermLineType.OUTPUT)

                "date" -> appendTermLine(SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date()), TermLineType.OUTPUT)

                "time" -> appendTermLine(SimpleDateFormat("HH:mm:ss z", Locale.getDefault()).format(Date()), TermLineType.OUTPUT)

                "beep", "bip" -> {
                    soundPlayer.playBip()
                    appendTermLine("*BIP!* Classic PC speaker tone played.", TermLineType.SUCCESS)
                }

                "history" -> {
                    commandHistory.forEachIndexed { idx, line ->
                        appendTermLine("  ${idx + 1}  $line", TermLineType.OUTPUT)
                    }
                }

                "dir", "ls" -> {
                    val cwd = _terminalCwd.value
                    val items = fsDao.getChildren(cwd)
                    appendTermLine(" Directory of $cwd", TermLineType.INFO)
                    if (items.isEmpty()) {
                        appendTermLine("   (empty folder)", TermLineType.OUTPUT)
                    } else {
                        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                        var fileCount = 0
                        var dirCount = 0
                        items.forEach { e ->
                            val dateStr = fmt.format(Date(e.modifiedAt))
                            val tag = if (e.isDirectory) {
                                dirCount++
                                "<DIR>    "
                            } else {
                                fileCount++
                                formatBytes(e.sizeBytes).padStart(9)
                            }
                            appendTermLine("$dateStr  $tag  ${e.name}", TermLineType.OUTPUT)
                        }
                        appendTermLine("   $fileCount File(s), $dirCount Dir(s)", TermLineType.SUCCESS)
                    }
                }

                "cd" -> {
                    when {
                        arg.isEmpty() -> appendTermLine(_terminalCwd.value, TermLineType.OUTPUT)
                        arg == ".." -> _terminalCwd.value = DeskPaths.parentOf(_terminalCwd.value)
                        arg == "\\" || arg == "/" || arg.equals("C:\\", true) || arg.equals("C:", true) -> {
                            _terminalCwd.value = DeskPaths.ROOT
                        }
                        arg == "~" -> _terminalCwd.value = DeskPaths.USER_HOME
                        else -> {
                            val candidate = if (arg.contains(':')) DeskPaths.normalize(arg) else DeskPaths.join(_terminalCwd.value, arg)
                            val found = fsDao.findByPath(candidate)
                            if (found != null && found.isDirectory) {
                                _terminalCwd.value = found.fullPath
                            } else {
                                appendTermLine("The system cannot find the path specified: $arg", TermLineType.ERROR)
                                if (_settings.value.keyboardBeepSound) soundPlayer.playErrorBeep()
                            }
                        }
                    }
                }

                "mkdir", "md" -> {
                    if (arg.isBlank()) {
                        appendTermLine("Usage: mkdir <folder_name>", TermLineType.ERROR)
                    } else {
                        val clean = arg.replace("\\", "").replace("/", "")
                        val full = DeskPaths.join(_terminalCwd.value, clean)
                        if (fsDao.findByPath(full) != null) {
                            appendTermLine("A directory named '$clean' already exists.", TermLineType.ERROR)
                        } else {
                            fsDao.insert(FsEntryEntity(parentPath = _terminalCwd.value, name = clean, fullPath = full, isDirectory = true))
                            appendTermLine("Created directory: $full", TermLineType.SUCCESS)
                        }
                    }
                }

                "touch", "new" -> {
                    if (arg.isBlank()) {
                        appendTermLine("Usage: touch <filename>", TermLineType.ERROR)
                    } else {
                        val clean = arg.replace("\\", "").replace("/", "")
                        val full = DeskPaths.join(_terminalCwd.value, clean)
                        if (fsDao.findByPath(full) != null) {
                            appendTermLine("File already exists: $clean", TermLineType.ERROR)
                        } else {
                            fsDao.insert(
                                FsEntryEntity(
                                    parentPath = _terminalCwd.value,
                                    name = clean,
                                    fullPath = full,
                                    isDirectory = false,
                                    mimeTag = DeskPaths.inferMimeTag(clean, false),
                                ),
                            )
                            appendTermLine("Created file: $full", TermLineType.SUCCESS)
                        }
                    }
                }

                "type", "cat" -> {
                    if (arg.isBlank()) {
                        appendTermLine("Usage: type <filename>", TermLineType.ERROR)
                    } else {
                        val target = if (arg.contains(':')) DeskPaths.normalize(arg) else DeskPaths.join(_terminalCwd.value, arg)
                        val entry = fsDao.findByPath(target)
                        when {
                            entry == null -> appendTermLine("File not found: $arg", TermLineType.ERROR)
                            entry.isDirectory -> appendTermLine("Access denied: $arg is a directory.", TermLineType.ERROR)
                            else -> entry.content.lines().forEach { appendTermLine(it, TermLineType.OUTPUT) }
                        }
                    }
                }

                "echo" -> {
                    if (arg.contains('>')) {
                        val textPart = arg.substringBefore('>').trim()
                        val fileName = arg.substringAfter('>').trim().replace("\\", "").replace("/", "")
                        if (fileName.isNotEmpty()) {
                            val full = DeskPaths.join(_terminalCwd.value, fileName)
                            val existing = fsDao.findByPath(full)
                            val bytes = textPart.toByteArray(Charsets.UTF_8).size.toLong()
                            if (existing != null && !existing.isDirectory) {
                                fsDao.update(existing.copy(content = textPart, sizeBytes = bytes, modifiedAt = System.currentTimeMillis()))
                            } else {
                                fsDao.insert(
                                    FsEntryEntity(
                                        parentPath = _terminalCwd.value,
                                        name = fileName,
                                        fullPath = full,
                                        isDirectory = false,
                                        content = textPart,
                                        sizeBytes = bytes,
                                        mimeTag = DeskPaths.inferMimeTag(fileName, false),
                                    ),
                                )
                            }
                            appendTermLine("Wrote $bytes bytes to $fileName", TermLineType.SUCCESS)
                        } else {
                            appendTermLine(textPart, TermLineType.OUTPUT)
                        }
                    } else {
                        appendTermLine(arg, TermLineType.OUTPUT)
                    }
                }

                "del", "rm" -> {
                    if (arg.isBlank()) {
                        appendTermLine("Usage: del <name>", TermLineType.ERROR)
                    } else {
                        val target = if (arg.contains(':')) DeskPaths.normalize(arg) else DeskPaths.join(_terminalCwd.value, arg)
                        val entry = fsDao.findByPath(target)
                        if (entry == null) {
                            appendTermLine("Not found: $arg", TermLineType.ERROR)
                        } else {
                            if (entry.isDirectory) fsDao.deleteTree(entry.fullPath) else fsDao.delete(entry)
                            appendTermLine("Deleted ${entry.name}", TermLineType.SUCCESS)
                        }
                    }
                }

                "tree" -> {
                    val all = fsDao.getChildren(DeskPaths.USER_HOME)
                    appendTermLine("C:\\Users\\Desk", TermLineType.INFO)
                    for (item in all) {
                        appendTermLine(" ├── ${item.name}${if (item.isDirectory) "\\" else ""}", TermLineType.OUTPUT)
                        if (item.isDirectory) {
                            val sub = fsDao.getChildren(item.fullPath)
                            sub.forEachIndexed { idx, child ->
                                val branch = if (idx == sub.lastIndex) " └── " else " ├── "
                                appendTermLine(" │   $branch${child.name}", TermLineType.OUTPUT)
                            }
                        }
                    }
                }

                "calc" -> {
                    if (arg.isBlank()) {
                        appendTermLine("Usage: calc <expression>, e.g. calc (12+8)*3", TermLineType.ERROR)
                    } else {
                        try {
                            val value = ExpressionEvaluator.evaluate(arg, _settings.value.calculatorDegreesMode)
                            appendTermLine("= ${ExpressionEvaluator.formatResult(value)}", TermLineType.SUCCESS)
                        } catch (e: Exception) {
                            appendTermLine("Error: ${e.message}", TermLineType.ERROR)
                        }
                    }
                }

                "systeminfo" -> {
                    val t = telemetryReader.readSnapshot()
                    _telemetry.value = t
                    appendTermLine("OS Name:       WinDesk 1.0 (Android ${t.androidVersion} API ${t.sdkInt})", TermLineType.INFO)
                    appendTermLine("Hardware:      ${t.manufacturer} ${t.deviceModel}", TermLineType.OUTPUT)
                    appendTermLine("CPU / ABI:     ${t.cpuCores} Cores · ${t.cpuAbi}", TermLineType.OUTPUT)
                    appendTermLine("Memory (RAM):  ${formatBytes(t.usedRamBytes)} / ${formatBytes(t.totalRamBytes)} (${(t.ramPercent * 100).toInt()}%)", TermLineType.OUTPUT)
                    appendTermLine("Storage (C:):  ${formatBytes(t.usedStorageBytes)} / ${formatBytes(t.totalStorageBytes)}", TermLineType.OUTPUT)
                    appendTermLine("Battery:       ${t.batteryPercent}% (${if (t.isCharging) "Charging" else "On Battery"}, ${t.batteryTempC}°C)", TermLineType.OUTPUT)
                    appendTermLine("Network:       ${t.networkStatus}", TermLineType.OUTPUT)
                    appendTermLine("Uptime:        ${formatUptime(t.uptimeMillis)}", TermLineType.SUCCESS)
                }

                "start" -> {
                    val app = when (arg.lowercase()) {
                        "explorer", "files", "thispc" -> DeskAppId.EXPLORER
                        "notepad", "edit", "notes" -> DeskAppId.NOTEPAD
                        "calc", "calculator" -> DeskAppId.CALCULATOR
                        "paint", "draw" -> DeskAppId.PAINT
                        "monitor", "taskmgr", "tasks" -> DeskAppId.MONITOR
                        "settings", "config" -> DeskAppId.SETTINGS
                        "photos", "gallery" -> DeskAppId.GALLERY
                        "cmd", "terminal" -> DeskAppId.TERMINAL
                        else -> null
                    }
                    if (app != null) {
                        withContext(Dispatchers.Main) { openApp(app) }
                        appendTermLine("Launching ${app.title}...", TermLineType.SUCCESS)
                    } else {
                        appendTermLine("Unknown app '$arg'. Try: explorer, notepad, calc, paint, monitor, photos, settings", TermLineType.ERROR)
                    }
                }

                "lock" -> withContext(Dispatchers.Main) { lockDesktop() }

                else -> {
                    appendTermLine("'$cmd' is not recognized as a command. Type 'help'.", TermLineType.ERROR)
                    if (_settings.value.keyboardBeepSound) soundPlayer.playErrorBeep()
                }
            }
        }
    }

    // Calculator Actions
    fun toggleCalcScientific() {
        _calcScientific.update { !it }
    }

    fun appendCalcToken(token: String) {
        _calcError.value = null
        _calcExpression.update { it + token }
        val preview = try {
            ExpressionEvaluator.formatResult(
                ExpressionEvaluator.evaluate(_calcExpression.value, _settings.value.calculatorDegreesMode),
            )
        } catch (_: Exception) {
            null
        }
        _calcDisplay.value = preview ?: _calcExpression.value.ifEmpty { "0" }
    }

    fun clearCalc() {
        _calcExpression.value = ""
        _calcDisplay.value = "0"
        _calcError.value = null
    }

    fun backspaceCalc() {
        _calcError.value = null
        _calcExpression.update { it.dropLast(1) }
        _calcDisplay.value = _calcExpression.value.ifEmpty { "0" }
    }

    fun evaluateCalc() {
        val expr = _calcExpression.value.trim()
        if (expr.isEmpty()) return
        try {
            val resultVal = ExpressionEvaluator.evaluate(expr, _settings.value.calculatorDegreesMode)
            val formatted = ExpressionEvaluator.formatResult(resultVal)
            _calcDisplay.value = formatted
            _calcExpression.value = formatted
            _calcError.value = null
            viewModelScope.launch(Dispatchers.IO) {
                calcDao.insert(CalcHistoryEntity(expression = expr, result = formatted))
            }
        } catch (e: Exception) {
            _calcError.value = e.message ?: "Error"
            if (_settings.value.keyboardBeepSound) soundPlayer.playErrorBeep()
        }
    }

    fun memoryAction(action: String) {
        val currentVal = try {
            ExpressionEvaluator.evaluate(_calcDisplay.value, _settings.value.calculatorDegreesMode)
        } catch (_: Exception) {
            0.0
        }
        when (action) {
            "MC" -> { _calcMemory.value = 0.0; showToast("Memory cleared") }
            "MR" -> {
                val str = ExpressionEvaluator.formatResult(_calcMemory.value)
                _calcExpression.value = str
                _calcDisplay.value = str
            }
            "M+" -> { _calcMemory.update { it + currentVal }; showToast("Added to memory") }
            "M-" -> { _calcMemory.update { it - currentVal }; showToast("Subtracted from memory") }
        }
    }

    fun useCalcHistory(item: CalcHistoryEntity) {
        _calcExpression.value = item.result
        _calcDisplay.value = item.result
        _calcError.value = null
    }

    fun clearCalcHistory() {
        viewModelScope.launch(Dispatchers.IO) { calcDao.clear() }
    }

    // Paint Actions
    fun setPaintColor(color: Color) {
        _paintColor.value = color
        if (_paintTool.value == PaintTool.ERASER) _paintTool.value = PaintTool.BRUSH
    }

    fun setPaintStrokeWidth(width: Float) {
        _paintStrokeWidth.value = width
    }

    fun setPaintTool(tool: PaintTool) {
        _paintTool.value = tool
    }

    fun addPaintStroke(stroke: PaintStroke) {
        _paintStrokes.update { it + stroke }
        _paintRedoStack.value = emptyList()
    }

    fun undoPaint() {
        val list = _paintStrokes.value
        if (list.isEmpty()) return
        _paintStrokes.value = list.dropLast(1)
        _paintRedoStack.update { it + list.last() }
    }

    fun redoPaint() {
        val redo = _paintRedoStack.value
        if (redo.isEmpty()) return
        _paintRedoStack.value = redo.dropLast(1)
        _paintStrokes.update { it + redo.last() }
    }

    fun clearPaint() {
        _paintStrokes.value = emptyList()
        _paintRedoStack.value = emptyList()
    }

    // Photos
    fun selectPhoto(index: Int) {
        _selectedPhotoIndex.value = index
    }

    // Reset workspace
    fun resetWorkspace() {
        viewModelScope.launch(Dispatchers.IO) {
            fsDao.clearAll()
            fsDao.insertAll(DeskPaths.seedEntries())
            calcDao.clear()
            _explorerPath.value = DeskPaths.USER_HOME
            _terminalCwd.value = DeskPaths.USER_HOME
            _explorerBackStack.value = emptyList()
            _explorerForwardStack.value = emptyList()
            withContext(Dispatchers.Main) {
                clearPaint()
                showToast("Workspace reset to defaults")
            }
        }
    }
}
