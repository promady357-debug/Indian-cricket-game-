package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.KeyboardHide
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PcKeyEvent
import com.example.ui.theme.ChromeKeyCap
import com.example.ui.theme.ChromeKeyCapPressed
import com.example.ui.theme.ChromeKeyCapSpecial
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun VirtualPcKeyboard(
    hapticsEnabled: Boolean,
    compact: Boolean,
    onKeyEvent: (PcKeyEvent) -> Unit,
    onPlayBip: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var shiftActive by remember { mutableStateOf(false) }
    var capsLock by remember { mutableStateOf(false) }
    var ctrlActive by remember { mutableStateOf(false) }
    var altActive by remember { mutableStateOf(false) }
    var symbolsMode by remember { mutableStateOf(false) }

    val isUpper = shiftActive || capsLock
    val keyHeight = if (compact) 36.dp else 42.dp

    fun emit(event: PcKeyEvent, consumeModifiers: Boolean = true) {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onKeyEvent(event)
        if (consumeModifiers) {
            shiftActive = false
            ctrlActive = false
            altActive = false
        }
    }

    fun emitChar(ch: String) {
        val output = if (!symbolsMode && ch.length == 1 && ch[0].isLetter()) {
            if (isUpper) ch.uppercase() else ch.lowercase()
        } else {
            ch
        }
        emit(PcKeyEvent.CharKey(text = output, ctrl = ctrlActive, alt = altActive))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xF00B111E))
            .border(width = 1.dp, color = DeskBorderSubtle.copy(alpha = 0.7f))
            .padding(horizontal = 4.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Function & PC Shortcut Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallFnKey("Esc", height = 30.dp) { emit(PcKeyEvent.Escape) }
            SmallFnKey("Tab", height = 30.dp) { emit(PcKeyEvent.Tab) }
            SmallFnKey("Ctrl+S", accent = true, height = 30.dp) {
                emit(PcKeyEvent.CharKey("s", ctrl = true), consumeModifiers = true)
            }
            SmallFnKey("Ctrl+C", height = 30.dp) {
                emit(PcKeyEvent.CharKey("c", ctrl = true), consumeModifiers = true)
            }
            SmallFnKey("Ctrl+V", height = 30.dp) {
                emit(PcKeyEvent.CharKey("v", ctrl = true), consumeModifiers = true)
            }
            SmallFnKey("Ctrl+Z", height = 30.dp) {
                emit(PcKeyEvent.CharKey("z", ctrl = true), consumeModifiers = true)
            }
            SmallFnKey("Ctrl+L", height = 30.dp) {
                emit(PcKeyEvent.CharKey("l", ctrl = true), consumeModifiers = true)
            }
            SmallFnKey("Alt+Tab", height = 30.dp) {
                emit(PcKeyEvent.CharKey("t", alt = true), consumeModifiers = true)
            }
            SmallFnKey("Bip", icon = Icons.Rounded.VolumeUp, accent = true, height = 30.dp) {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onPlayBip()
            }
            SmallFnKey("F1", height = 30.dp) { emit(PcKeyEvent.FunctionKey(1)) }
            SmallFnKey("F2", height = 30.dp) { emit(PcKeyEvent.FunctionKey(2)) }
            SmallFnKey("F3", height = 30.dp) { emit(PcKeyEvent.FunctionKey(3)) }
            SmallFnKey("F5", height = 30.dp) { emit(PcKeyEvent.FunctionKey(5)) }
        }

        // Number Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            val numbers = if (symbolsMode) {
                listOf("!", "@", "#", "$", "%", "^", "&", "*", "(", ")")
            } else {
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
            }
            numbers.forEach { key ->
                KeyCap(
                    label = key,
                    modifier = Modifier.weight(1f),
                    height = if (compact) 31.dp else 34.dp,
                    onClick = { emitChar(key) },
                )
            }
            KeyCap(
                label = if (symbolsMode) "~" else "-",
                modifier = Modifier.weight(0.9f),
                height = if (compact) 31.dp else 34.dp,
                isSpecial = true,
                onClick = { emitChar(if (symbolsMode) "~" else "-") },
            )
            KeyCap(
                label = if (symbolsMode) "=" else "/",
                modifier = Modifier.weight(0.9f),
                height = if (compact) 31.dp else 34.dp,
                isSpecial = true,
                onClick = { emitChar(if (symbolsMode) "=" else "/") },
            )
        }

        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            val row1 = if (symbolsMode) {
                listOf("[", "]", "{", "}", "\\", "|", ";", ":", "'", "\"")
            } else {
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
            }
            row1.forEach { key ->
                KeyCap(
                    label = if (!symbolsMode && isUpper) key.uppercase() else key,
                    modifier = Modifier.weight(1f),
                    height = keyHeight,
                    onClick = { emitChar(key) },
                )
            }
        }

        // Row 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            KeyCap(
                label = if (capsLock) "CAPS" else "Caps",
                icon = Icons.Rounded.KeyboardCapslock,
                modifier = Modifier.weight(1.2f),
                height = keyHeight,
                isSpecial = true,
                isActive = capsLock,
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    capsLock = !capsLock
                },
            )
            val row2 = if (symbolsMode) {
                listOf("_", "+", "<", ">", "?", ",", ".", "`", "~")
            } else {
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
            }
            row2.forEach { key ->
                KeyCap(
                    label = if (!symbolsMode && isUpper) key.uppercase() else key,
                    modifier = Modifier.weight(1f),
                    height = keyHeight,
                    onClick = { emitChar(key) },
                )
            }
        }

        // Row 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            KeyCap(
                label = "Shift",
                modifier = Modifier.weight(1.45f),
                height = keyHeight,
                isSpecial = true,
                isActive = shiftActive,
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    shiftActive = !shiftActive
                },
            )
            val row3 = if (symbolsMode) {
                listOf("=", "^", "%", "√", "π", "(", ")")
            } else {
                listOf("z", "x", "c", "v", "b", "n", "m")
            }
            row3.forEach { key ->
                KeyCap(
                    label = if (!symbolsMode && isUpper) key.uppercase() else key,
                    modifier = Modifier.weight(1f),
                    height = keyHeight,
                    onClick = { emitChar(key) },
                )
            }
            KeyCap(
                label = "Bksp",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                modifier = Modifier.weight(1.45f).testTag("kb_backspace"),
                height = keyHeight,
                isSpecial = true,
                onClick = { emit(PcKeyEvent.Backspace, consumeModifiers = false) },
            )
        }

        // Bottom Row: Modifiers, Space, Arrows, Enter, Hide
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KeyCap(
                label = if (symbolsMode) "ABC" else "?123",
                modifier = Modifier.weight(1.2f),
                height = keyHeight,
                isSpecial = true,
                isActive = symbolsMode,
                onClick = { symbolsMode = !symbolsMode },
            )
            KeyCap(
                label = "Ctrl",
                modifier = Modifier.weight(1.05f),
                height = keyHeight,
                isSpecial = true,
                isActive = ctrlActive,
                onClick = { ctrlActive = !ctrlActive },
            )
            KeyCap(
                label = "Alt",
                modifier = Modifier.weight(0.95f),
                height = keyHeight,
                isSpecial = true,
                isActive = altActive,
                onClick = { altActive = !altActive },
            )
            KeyCap(
                label = "Space",
                modifier = Modifier.weight(2.6f).testTag("kb_space"),
                height = keyHeight,
                onClick = { emitChar(" ") },
            )
            KeyCap(
                label = ".",
                modifier = Modifier.weight(0.75f),
                height = keyHeight,
                onClick = { emitChar(".") },
            )
            // Compact Arrow Cluster
            KeyCap(
                label = "←",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                modifier = Modifier.weight(0.8f),
                height = keyHeight,
                isSpecial = true,
                onClick = { emit(PcKeyEvent.ArrowLeft, consumeModifiers = false) },
            )
            Column(
                modifier = Modifier.weight(0.85f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((keyHeight - 2.dp) / 2)
                        .clip(RoundedCornerShape(5.dp))
                        .background(ChromeKeyCapSpecial)
                        .border(0.75.dp, DeskBorderSubtle.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
                        .clickable { emit(PcKeyEvent.ArrowUp, consumeModifiers = false) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Arrow Up",
                        tint = DeskTextPrimary,
                        modifier = Modifier.height(14.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((keyHeight - 2.dp) / 2)
                        .clip(RoundedCornerShape(5.dp))
                        .background(ChromeKeyCapSpecial)
                        .border(0.75.dp, DeskBorderSubtle.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
                        .clickable { emit(PcKeyEvent.ArrowDown, consumeModifiers = false) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Arrow Down",
                        tint = DeskTextPrimary,
                        modifier = Modifier.height(14.dp),
                    )
                }
            }
            KeyCap(
                label = "→",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                modifier = Modifier.weight(0.8f),
                height = keyHeight,
                isSpecial = true,
                onClick = { emit(PcKeyEvent.ArrowRight, consumeModifiers = false) },
            )
            KeyCap(
                label = "Enter",
                icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
                modifier = Modifier.weight(1.35f).testTag("kb_enter"),
                height = keyHeight,
                isAccent = true,
                onClick = { emit(PcKeyEvent.Enter) },
            )
            KeyCap(
                label = "Hide",
                icon = Icons.Rounded.KeyboardHide,
                modifier = Modifier.weight(0.9f).testTag("kb_hide"),
                height = keyHeight,
                isSpecial = true,
                onClick = onHide,
            )
        }
    }
}

@Composable
private fun SmallFnKey(
    label: String,
    icon: ImageVector? = null,
    accent: Boolean = false,
    height: Dp = 30.dp,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    val bg = if (accent) MaterialTheme.colorScheme.primaryContainer else ChromeKeyCapSpecial
    val border = if (accent) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else DeskBorderSubtle.copy(alpha = 0.7f)
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(height)
            .clip(shape)
            .background(bg)
            .border(0.75.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (accent) MaterialTheme.colorScheme.primary else DeskTextPrimary,
                    modifier = Modifier.height(14.dp),
                )
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = label,
                color = if (accent) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun KeyCap(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 42.dp,
    isSpecial: Boolean = false,
    isActive: Boolean = false,
    isAccent: Boolean = false,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(7.dp)
    val bg = when {
        pressed -> ChromeKeyCapPressed
        isAccent -> MaterialTheme.colorScheme.primary
        isActive -> MaterialTheme.colorScheme.primaryContainer
        isSpecial -> ChromeKeyCapSpecial
        else -> ChromeKeyCap
    }
    val borderColor = when {
        isActive || pressed -> MaterialTheme.colorScheme.primary
        isAccent -> MaterialTheme.colorScheme.primary
        else -> Color.White.copy(alpha = 0.12f)
    }
    val contentColor = when {
        isAccent -> MaterialTheme.colorScheme.onPrimary
        isActive -> MaterialTheme.colorScheme.primary
        isSpecial -> DeskTextSecondary
        else -> DeskTextPrimary
    }

    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(bg)
            .border(0.75.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MaterialTheme.colorScheme.primary),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.height(17.dp),
            )
        } else {
            Text(
                text = label,
                color = contentColor,
                fontFamily = if (isSpecial) MaterialTheme.typography.labelMedium.fontFamily else JetBrainsMonoFontFamily,
                fontSize = if (isSpecial) 10.sp else 14.sp,
                fontWeight = if (isSpecial) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}
