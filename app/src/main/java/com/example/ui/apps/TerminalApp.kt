package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TermLine
import com.example.data.TermLineType
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TermBg
import com.example.ui.theme.TermError
import com.example.ui.theme.TermInfo
import com.example.ui.theme.TermPrompt
import com.example.ui.theme.TermSuccess
import com.example.ui.theme.TermText

@Composable
fun TerminalApp(
    cwd: String,
    lines: List<TermLine>,
    input: String,
    fontSizeSp: Int,
    onInputChange: (String) -> Unit,
    onSubmit: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TermBg),
    ) {
        // Quick CMD chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101622))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("help", "dir", "systeminfo", "bip", "tree", "whoami", "date", "calc 12*24", "cls").forEach { quick ->
                Text(
                    text = quick,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TermPrompt,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1A2538))
                        .border(0.75.dp, DeskBorderSubtle, RoundedCornerShape(6.dp))
                        .clickable { onSubmit(quick) }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        }

        // Scrollable Console Output
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(lines, key = { it.id }) { line ->
                val color = when (line.type) {
                    TermLineType.PROMPT -> TermPrompt
                    TermLineType.SUCCESS -> TermSuccess
                    TermLineType.ERROR -> TermError
                    TermLineType.INFO -> TermInfo
                    TermLineType.OUTPUT -> TermText
                }
                Text(
                    text = line.text,
                    color = color,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp + 6).sp,
                )
            }
        }

        // Prompt Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111827))
                .border(width = 1.dp, color = DeskBorderSubtle.copy(alpha = 0.6f))
                .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$cwd> ",
                color = TermSuccess,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.SemiBold,
            )
            BasicTextField(
                value = input,
                onValueChange = onInputChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = fontSizeSp.sp,
                    color = TermText,
                ),
                cursorBrush = SolidColor(TermPrompt),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmit(input) }),
                decorationBox = { inner ->
                    if (input.isEmpty()) {
                        Text(
                            "type command…",
                            color = DeskTextSecondary.copy(alpha = 0.5f),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = fontSizeSp.sp,
                        )
                    }
                    inner()
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .testTag("terminal_input"),
            )
            IconButton(
                onClick = { onSubmit(input) },
                modifier = Modifier.testTag("terminal_send"),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Run command",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(1.dp))
    }
}
