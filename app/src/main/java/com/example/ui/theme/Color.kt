package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core WinDesk Dark Glass Palette
val DeskMidnight = Color(0xFF0A0F1A)
val DeskObsidian = Color(0xFF0E1523)
val DeskSurface = Color(0xFF141D2F)
val DeskSurfaceElevated = Color(0xFF1B263B)
val DeskSurfaceVariant = Color(0xFF22304A)
val DeskBorderSubtle = Color(0xFF2C3E5C)
val DeskTextPrimary = Color(0xFFF1F5FA)
val DeskTextSecondary = Color(0xFF9FB0C8)
val DeskTextMuted = Color(0xFF6B7F9E)

// Taskbar & Window Chrome
val ChromeGlass = Color(0xD9101827)
val ChromeGlassStrong = Color(0xEC111A2B)
val ChromeTitleBar = Color(0xFF162033)
val ChromeKeyCap = Color(0xFF1E293D)
val ChromeKeyCapSpecial = Color(0xFF151E2E)
val ChromeKeyCapPressed = Color(0xFF2D405F)

// Semantic Status
val DeskSuccess = Color(0xFF34D399)
val DeskWarning = Color(0xFFFBBF24)
val DeskDanger = Color(0xFFF87171)
val DeskCloseRed = Color(0xFFE81123)

// Terminal Palette
val TermBg = Color(0xFF0A0D14)
val TermText = Color(0xFFE2E8F0)
val TermPrompt = Color(0xFF38BDF8)
val TermSuccess = Color(0xFF4ADE80)
val TermError = Color(0xFFFB7185)
val TermInfo = Color(0xFFA78BFA)

// Selectable Accent Themes
enum class DeskAccent(
    val id: String,
    val label: String,
    val primary: Color,
    val primaryContainer: Color,
    val secondary: Color,
) {
    WINDOWS_BLUE(
        id = "blue",
        label = "Fluent Blue",
        primary = Color(0xFF4CC2FF),
        primaryContainer = Color(0xFF123B58),
        secondary = Color(0xFF60A5FA),
    ),
    ARCTIC_CYAN(
        id = "cyan",
        label = "Arctic Cyan",
        primary = Color(0xFF22D3EE),
        primaryContainer = Color(0xFF0E3F4B),
        secondary = Color(0xFF5EEAD4),
    ),
    EMERALD_MINT(
        id = "emerald",
        label = "Emerald Mint",
        primary = Color(0xFF34D399),
        primaryContainer = Color(0xFF114234),
        secondary = Color(0xFF6EE7B7),
    ),
    AMETHYST(
        id = "amethyst",
        label = "Amethyst",
        primary = Color(0xFFA78BFA),
        primaryContainer = Color(0xFF2D2258),
        secondary = Color(0xFFC4B5FD),
    ),
    SOLAR_AMBER(
        id = "amber",
        label = "Solar Amber",
        primary = Color(0xFFFBBF24),
        primaryContainer = Color(0xFF4A340E),
        secondary = Color(0xFFFCD34D),
    );

    companion object {
        fun fromId(id: String): DeskAccent = entries.find { it.id == id } ?: WINDOWS_BLUE
    }
}
