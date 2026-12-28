package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class DeskAppId(
    val title: String,
    val shortTitle: String,
    val pinnedOnTaskbar: Boolean,
    val showOnDesktop: Boolean,
) {
    EXPLORER("File Explorer", "This PC", true, true),
    NOTEPAD("Notepad", "Notepad", true, true),
    TERMINAL("Command Prompt", "CMD", true, true),
    CALCULATOR("Calculator", "Calc", true, true),
    PAINT("Paint Studio", "Paint", false, true),
    MONITOR("Task Manager", "Monitor", true, true),
    SETTINGS("Settings", "Settings", false, true),
    GALLERY("Photos", "Photos", false, true),
}

enum class WallpaperOption(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int?,
) {
    BLOOM_DARK("bloom", "Glass Bloom", R.drawable.img_win_bloom_dark),
    AURORA("aurora", "Aurora Night", R.drawable.img_win_aurora),
    SLATE_GRADIENT("slate", "Obsidian Grid", null);

    companion object {
        fun fromId(id: String): WallpaperOption = entries.find { it.id == id } ?: BLOOM_DARK
    }
}

data class DeskSettings(
    val wallpaperId: String = WallpaperOption.BLOOM_DARK.id,
    val accentId: String = "blue",
    val use24HourClock: Boolean = false,
    val showDesktopIcons: Boolean = true,
    val keyboardHaptics: Boolean = true,
    val keyboardBeepSound: Boolean = true,
    val keyboardCompact: Boolean = false,
    val terminalFontSizeSp: Int = 13,
    val calculatorDegreesMode: Boolean = true,
    val showSystemWidget: Boolean = true,
)

data class OpenWindow(
    val id: String,
    val appId: DeskAppId,
    val title: String,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = true,
    val zIndex: Int = 0,
    val offsetX: Float = 24f,
    val offsetY: Float = 24f,
    val widthDp: Float = 420f,
    val heightDp: Float = 520f,
)

sealed interface PcKeyEvent {
    data class CharKey(val text: String, val ctrl: Boolean = false, val alt: Boolean = false) : PcKeyEvent
    data object Backspace : PcKeyEvent
    data object Delete : PcKeyEvent
    data object Enter : PcKeyEvent
    data object Tab : PcKeyEvent
    data object Escape : PcKeyEvent
    data object ArrowUp : PcKeyEvent
    data object ArrowDown : PcKeyEvent
    data object ArrowLeft : PcKeyEvent
    data object ArrowRight : PcKeyEvent
    data object Home : PcKeyEvent
    data object End : PcKeyEvent
    data class FunctionKey(val number: Int) : PcKeyEvent
}

enum class TermLineType {
    PROMPT,
    OUTPUT,
    SUCCESS,
    ERROR,
    INFO,
}

data class TermLine(
    val id: Long,
    val text: String,
    val type: TermLineType = TermLineType.OUTPUT,
)

data class NotepadState(
    val fileId: Long? = null,
    val filePath: String = "C:\\Users\\Desk\\Documents\\untitled.txt",
    val fileName: String = "untitled.txt",
    val content: String = "",
    val isModified: Boolean = false,
    val wordWrap: Boolean = true,
    val statusNote: String = "Ready",
    val undoStack: List<String> = emptyList(),
    val redoStack: List<String> = emptyList(),
)

data class SystemTelemetry(
    val totalRamBytes: Long = 0L,
    val availableRamBytes: Long = 0L,
    val appHeapUsedBytes: Long = 0L,
    val appHeapMaxBytes: Long = 1L,
    val totalStorageBytes: Long = 0L,
    val freeStorageBytes: Long = 0L,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val isCharging: Boolean = false,
    val batteryHealth: String = "Unknown",
    val networkStatus: String = "Offline",
    val isNetworkConnected: Boolean = false,
    val isWifi: Boolean = false,
    val deviceModel: String = "",
    val manufacturer: String = "",
    val androidVersion: String = "",
    val sdkInt: Int = 0,
    val cpuAbi: String = "",
    val cpuCores: Int = 1,
    val uptimeMillis: Long = 0L,
    val ramHistory: List<Float> = emptyList(),
) {
    val usedRamBytes: Long get() = (totalRamBytes - availableRamBytes).coerceAtLeast(0L)
    val ramPercent: Float get() = if (totalRamBytes > 0L) (usedRamBytes.toFloat() / totalRamBytes.toFloat()) else 0f
    val usedStorageBytes: Long get() = (totalStorageBytes - freeStorageBytes).coerceAtLeast(0L)
    val storagePercent: Float get() = if (totalStorageBytes > 0L) (usedStorageBytes.toFloat() / totalStorageBytes.toFloat()) else 0f
}

data class GalleryPhoto(
    val id: String,
    val title: String,
    val resolution: String,
    @DrawableRes val drawableRes: Int,
)

val bundledGalleryPhotos = listOf(
    GalleryPhoto("desk", "Workstation_Setup.jpg", "4:3 Studio", R.drawable.img_gallery_desk),
    GalleryPhoto("bloom", "Glass_Bloom_Wallpaper.jpg", "9:16 4K", R.drawable.img_win_bloom_dark),
    GalleryPhoto("aurora", "Aurora_Night_Wallpaper.jpg", "9:16 4K", R.drawable.img_win_aurora),
)

data class PaintStroke(
    val points: List<Pair<Float, Float>>,
    val color: Color,
    val strokeWidth: Float,
    val isEraser: Boolean = false,
    val tool: PaintTool = PaintTool.BRUSH,
)

enum class PaintTool(val label: String) {
    BRUSH("Brush"),
    LINE("Line"),
    RECT("Rect"),
    CIRCLE("Circle"),
    ERASER("Eraser"),
}
