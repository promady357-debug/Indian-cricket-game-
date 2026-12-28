package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OpenWindow
import com.example.ui.theme.ChromeTitleBar
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskCloseRed
import com.example.ui.theme.DeskSurface
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary

@Composable
fun WinDeskWindowFrame(
    window: OpenWindow,
    isFocused: Boolean,
    isKeyboardVisible: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onToggleKeyboard: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = if (window.isMaximized) RoundedCornerShape(14.dp) else RoundedCornerShape(16.dp)
    val borderColor = if (isFocused) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
        DeskBorderSubtle.copy(alpha = 0.7f)
    }

    Column(
        modifier = modifier
            .shadow(if (isFocused) 18.dp else 8.dp, shape)
            .clip(shape)
            .background(DeskSurface.copy(alpha = 0.96f))
            .border(1.dp, borderColor, shape)
            .clickable(interactionSource = null, indication = null, onClick = onFocus),
    ) {
        // Window Title Bar (draggable when floating)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(if (isFocused) ChromeTitleBar else ChromeTitleBar.copy(alpha = 0.85f))
                .pointerInput(window.id, window.isMaximized) {
                    if (!window.isMaximized) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                }
                .padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DeskAppIconBadge(appId = window.appId, size = 24.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = window.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (isFocused) DeskTextPrimary else DeskTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            // Quick Keyboard button in header
            IconButton(
                onClick = onToggleKeyboard,
                modifier = Modifier.testTag("window_keyboard_${window.appId.name.lowercase()}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Keyboard",
                    tint = if (isKeyboardVisible) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }

            // Minimize
            IconButton(
                onClick = onMinimize,
                modifier = Modifier.testTag("window_min_${window.appId.name.lowercase()}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Minimize",
                    tint = DeskTextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }

            // Maximize / Restore
            IconButton(
                onClick = onToggleMaximize,
                modifier = Modifier.testTag("window_max_${window.appId.name.lowercase()}"),
            ) {
                Icon(
                    imageVector = if (window.isMaximized) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare,
                    contentDescription = if (window.isMaximized) "Restore" else "Maximize",
                    tint = DeskTextPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }

            // Close
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(if (isFocused) DeskCloseRed.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable(onClick = onClose)
                    .testTag("window_close_${window.appId.name.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close Window",
                    tint = DeskTextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Window Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
        ) {
            content()
        }
    }
}
