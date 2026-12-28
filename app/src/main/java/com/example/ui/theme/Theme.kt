package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DeskShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun WinDeskTheme(
    accent: DeskAccent = DeskAccent.WINDOWS_BLUE,
    content: @Composable () -> Unit,
) {
    val colorScheme = darkColorScheme(
        primary = accent.primary,
        onPrimary = DeskMidnight,
        primaryContainer = accent.primaryContainer,
        onPrimaryContainer = DeskTextPrimary,
        secondary = accent.secondary,
        onSecondary = DeskMidnight,
        secondaryContainer = DeskSurfaceVariant,
        onSecondaryContainer = DeskTextPrimary,
        tertiary = DeskSuccess,
        background = DeskMidnight,
        onBackground = DeskTextPrimary,
        surface = DeskSurface,
        onSurface = DeskTextPrimary,
        surfaceVariant = DeskSurfaceVariant,
        onSurfaceVariant = DeskTextSecondary,
        surfaceContainerLowest = DeskMidnight,
        surfaceContainerLow = DeskObsidian,
        surfaceContainer = DeskSurface,
        surfaceContainerHigh = DeskSurfaceElevated,
        surfaceContainerHighest = DeskSurfaceVariant,
        outline = DeskBorderSubtle,
        outlineVariant = DeskBorderSubtle.copy(alpha = 0.55f),
        error = DeskDanger,
        onError = DeskMidnight,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DeskShapes,
        content = content,
    )
}
