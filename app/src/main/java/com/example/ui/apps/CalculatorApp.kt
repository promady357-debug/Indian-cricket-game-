package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalcHistoryEntity
import com.example.ui.theme.ChromeKeyCap
import com.example.ui.theme.ChromeKeyCapSpecial
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskDanger
import com.example.ui.theme.DeskObsidian
import com.example.ui.theme.DeskSurfaceElevated
import com.example.ui.theme.DeskTextMuted
import com.example.ui.theme.DeskTextPrimary
import com.example.ui.theme.DeskTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CalculatorApp(
    expression: String,
    display: String,
    error: String?,
    scientific: Boolean,
    degreesMode: Boolean,
    hasMemory: Boolean,
    history: List<CalcHistoryEntity>,
    onToken: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleScientific: () -> Unit,
    onToggleDegrees: () -> Unit,
    onMemoryAction: (String) -> Unit,
    onUseHistory: (CalcHistoryEntity) -> Unit,
    onClearHistory: () -> Unit,
) {
    var showHistory by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskObsidian)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header Mode Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (scientific) "Scientific" else "Standard",
                style = MaterialTheme.typography.titleMedium,
                color = DeskTextPrimary,
            )
            Spacer(Modifier.weight(1f))
            if (scientific) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DeskSurfaceElevated)
                        .clickable(onClick = onToggleDegrees)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        if (degreesMode) "DEG" else "RAD",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            IconButton(onClick = onToggleScientific) {
                Icon(
                    Icons.Rounded.Science,
                    contentDescription = "Toggle Scientific",
                    tint = if (scientific) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                )
            }
            IconButton(onClick = { showHistory = !showHistory }) {
                Icon(
                    Icons.Rounded.History,
                    contentDescription = "History",
                    tint = if (showHistory) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                )
            }
        }

        // Display Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A101D))
                .border(1.dp, DeskBorderSubtle, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = if (hasMemory) "M  $expression" else expression.ifEmpty { " " },
                color = DeskTextMuted,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = error ?: display,
                color = if (error != null) DeskDanger else DeskTextPrimary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = if ((error ?: display).length > 12) 26.sp else 36.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag("calc_display"),
            )
        }

        if (showHistory) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Calculation History", style = MaterialTheme.typography.titleSmall, color = DeskTextSecondary)
                IconButton(onClick = onClearHistory) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear History", tint = DeskTextMuted)
                }
            }
            if (history.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No calculations yet", color = DeskTextMuted)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(history, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DeskSurfaceElevated)
                                .clickable {
                                    onUseHistory(item)
                                    showHistory = false
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End,
                        ) {
                            Text(item.expression, color = DeskTextMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                            Text("= ${item.result}", color = DeskTextPrimary, fontFamily = JetBrainsMonoFontFamily, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            // Memory Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("MC", "MR", "M+", "M-").forEach { mem ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF121B2D))
                            .clickable { onMemoryAction(mem) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(mem, color = DeskTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (scientific) {
                val sciRows = listOf(
                    listOf("sin(", "cos(", "tan(", "√(", "^"),
                    listOf("log(", "ln(", "(", ")", "π"),
                )
                sciRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        row.forEach { label ->
                            CalcBtn(
                                label = label.removeSuffix("("),
                                isSpecial = true,
                                modifier = Modifier.weight(1f).height(42.dp),
                                onClick = { onToken(label) },
                            )
                        }
                    }
                }
            }

            // Keypad Rows
            val rows = listOf(
                listOf("C", "%", "÷", "BKSP"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("00", "0", ".", "="),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        row.forEach { label ->
                            val isAccent = label == "="
                            val isOp = label in listOf("C", "%", "÷", "×", "−", "+", "BKSP")
                            CalcBtn(
                                label = label,
                                isSpecial = isOp,
                                isAccent = isAccent,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .testTag("calc_btn_$label"),
                                onClick = {
                                    when (label) {
                                        "C" -> onClear()
                                        "BKSP" -> onBackspace()
                                        "=" -> onEvaluate()
                                        "÷" -> onToken("/")
                                        "×" -> onToken("*")
                                        "−" -> onToken("-")
                                        else -> onToken(label)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcBtn(
    label: String,
    isSpecial: Boolean = false,
    isAccent: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val bg = when {
        isAccent -> MaterialTheme.colorScheme.primary
        isSpecial -> ChromeKeyCapSpecial
        else -> ChromeKeyCap
    }
    val fg = when {
        isAccent -> MaterialTheme.colorScheme.onPrimary
        isSpecial -> MaterialTheme.colorScheme.primary
        else -> DeskTextPrimary
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(0.75.dp, Color.White.copy(alpha = 0.08f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (label == "BKSP") {
            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace", tint = fg)
        } else {
            Text(
                text = label,
                color = fg,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = if (label.length > 2) 13.sp else 18.sp,
                fontWeight = if (isAccent) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
