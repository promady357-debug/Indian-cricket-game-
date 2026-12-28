package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.WrapText
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NotepadState
import com.example.ui.theme.DeskObsidian
import com.example.ui.theme.DeskSurfaceElevated
import com.example.ui.theme.DeskTextMuted
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun NotepadApp(
    state: NotepadState,
    onContentChange: (String) -> Unit,
    onNewFile: () -> Unit,
    onSave: (String?) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleWrap: () -> Unit,
) {
    var showSaveAs by remember { mutableStateOf(false) }
    var saveAsName by remember { mutableStateOf(state.fileName) }

    val lineCount = remember(state.content) { state.content.count { it == '\n' } + 1 }
    val wordCount = remember(state.content) {
        if (state.content.isBlank()) 0
        else state.content.trim().split(Regex("\\s+")).size
    }
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskObsidian),
    ) {
        // Editor Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeskSurfaceElevated)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onNewFile, modifier = Modifier.testTag("notepad_new")) {
                Icon(Icons.Rounded.NoteAdd, contentDescription = "New File")
            }
            IconButton(onClick = { onSave(null) }, modifier = Modifier.testTag("notepad_save")) {
                Icon(
                    Icons.Rounded.Save,
                    contentDescription = "Save",
                    tint = if (state.isModified) MaterialTheme.colorScheme.primary else DeskTextPrimary,
                )
            }
            IconButton(onClick = { saveAsName = state.fileName; showSaveAs = true }) {
                Icon(Icons.Rounded.SaveAs, contentDescription = "Save As")
            }
            IconButton(onClick = onUndo, enabled = state.undoStack.isNotEmpty()) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
            }
            IconButton(onClick = onRedo, enabled = state.redoStack.isNotEmpty()) {
                Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
            }
            IconButton(onClick = onToggleWrap) {
                Icon(
                    Icons.AutoMirrored.Rounded.WrapText,
                    contentDescription = "Word Wrap",
                    tint = if (state.wordWrap) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = (if (state.isModified) "● " else "") + state.fileName,
                color = if (state.isModified) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 10.dp),
            )
        }

        // Editable Document Area
        val editorModifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(verticalScroll)
            .then(if (!state.wordWrap) Modifier.horizontalScroll(horizontalScroll) else Modifier)
            .padding(14.dp)

        Box(modifier = editorModifier) {
            if (state.content.isEmpty()) {
                Text(
                    text = "Start typing using the PC Keyboard or touch keyboard… (Ctrl+S to save)",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    color = DeskTextMuted,
                )
            }
            BasicTextField(
                value = state.content,
                onValueChange = onContentChange,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp,
                    color = DeskTextPrimary,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notepad_editor"),
            )
        }

        // Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101827))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Ln $lineCount · $wordCount words · ${state.content.length} chars",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = DeskTextSecondary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = state.statusNote,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "UTF-8",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = DeskTextMuted,
                )
            }
        }
    }

    if (showSaveAs) {
        AlertDialog(
            onDismissRequest = { showSaveAs = false },
            title = { Text("Save As") },
            text = {
                OutlinedTextField(
                    value = saveAsName,
                    onValueChange = { saveAsName = it },
                    label = { Text("File name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSave(saveAsName)
                    showSaveAs = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAs = false }) { Text("Cancel") }
            },
        )
    }
}
