package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaintStroke
import com.example.data.PaintTool
import com.example.ui.theme.DeskBorderSubtle
import com.example.ui.theme.DeskObsidian
import com.example.ui.theme.DeskSurfaceElevated
import com.example.ui.theme.DeskTextSecondary
import kotlin.math.abs
import kotlin.math.min

private val PaintPalette = listOf(
    Color(0xFF4CC2FF),
    Color(0xFFFFFFFF),
    Color(0xFF34D399),
    Color(0xFFFBBF24),
    Color(0xFFF472B6),
    Color(0xFFFB7185),
    Color(0xFFA78BFA),
    Color(0xFF0F172A),
)

@Composable
fun PaintApp(
    strokes: List<PaintStroke>,
    canRedo: Boolean,
    selectedColor: Color,
    strokeWidth: Float,
    selectedTool: PaintTool,
    onColorSelect: (Color) -> Unit,
    onWidthChange: (Float) -> Unit,
    onToolSelect: (PaintTool) -> Unit,
    onAddStroke: (PaintStroke) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClear: () -> Unit,
) {
    val activePoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    val canvasBg = Color(0xFF0F1624)
    var currentTool by remember(selectedTool) { mutableStateOf(selectedTool) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskObsidian),
    ) {
        // Tools Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeskSurfaceElevated)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                PaintTool.BRUSH to Icons.Rounded.Brush,
                PaintTool.LINE to Icons.Rounded.ShowChart,
                PaintTool.RECT to Icons.Rounded.CropSquare,
                PaintTool.CIRCLE to Icons.Rounded.Circle,
                PaintTool.ERASER to Icons.Rounded.AutoFixHigh,
            ).forEach { (tool, icon) ->
                val active = selectedTool == tool
                IconButton(onClick = { onToolSelect(tool) }) {
                    Icon(
                        icon,
                        contentDescription = tool.label,
                        tint = if (active) MaterialTheme.colorScheme.primary else DeskTextSecondary,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = onUndo, enabled = strokes.isNotEmpty()) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
            }
            IconButton(onClick = onRedo, enabled = canRedo) {
                Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
            }
            IconButton(onClick = onClear) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear Canvas", tint = Color(0xFFFB7185))
            }
        }

        // Color & Size Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101827))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PaintPalette.forEach { color ->
                    val isSel = selectedColor == color && selectedTool != PaintTool.ERASER
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSel) 2.5.dp else 1.dp,
                                color = if (isSel) MaterialTheme.colorScheme.primary else DeskBorderSubtle,
                                shape = CircleShape,
                            )
                            .clickable { onColorSelect(color) },
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Slider(
                value = strokeWidth,
                onValueChange = onWidthChange,
                valueRange = 3f..28f,
                modifier = Modifier.weight(1f),
            )
            Text("${strokeWidth.toInt()}px", color = DeskTextSecondary, fontSize = 10.sp)
        }

        // Drawing Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, DeskBorderSubtle, RoundedCornerShape(12.dp))
                .background(canvasBg),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedColor, strokeWidth, selectedTool) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                activePoints.clear()
                                activePoints.add(offset.x to offset.y)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                if (currentTool == PaintTool.BRUSH || currentTool == PaintTool.ERASER) {
                                    activePoints.add(pos.x to pos.y)
                                } else if (activePoints.size >= 2) {
                                    activePoints[1] = pos.x to pos.y
                                } else {
                                    activePoints.add(pos.x to pos.y)
                                }
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    onAddStroke(
                                        PaintStroke(
                                            points = activePoints.toList(),
                                            color = if (currentTool == PaintTool.ERASER) canvasBg else selectedColor,
                                            strokeWidth = if (currentTool == PaintTool.ERASER) strokeWidth * 2.2f else strokeWidth,
                                            isEraser = currentTool == PaintTool.ERASER,
                                            tool = currentTool,
                                        ),
                                    )
                                }
                                activePoints.clear()
                            },
                        )
                    },
            ) {
                fun drawStroke(stroke: PaintStroke) {
                    if (stroke.points.isEmpty()) return
                    val paintStyle = Stroke(
                        width = stroke.strokeWidth,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    )
                    when (stroke.tool) {
                        PaintTool.BRUSH, PaintTool.ERASER -> {
                            val path = Path()
                            val first = stroke.points.first()
                            path.moveTo(first.first, first.second)
                            for (i in 1 until stroke.points.size) {
                                val p = stroke.points[i]
                                path.lineTo(p.first, p.second)
                            }
                            drawPath(path, color = stroke.color, style = paintStyle)
                        }
                        PaintTool.LINE -> if (stroke.points.size >= 2) {
                            val a = stroke.points.first()
                            val b = stroke.points.last()
                            drawLine(stroke.color, Offset(a.first, a.second), Offset(b.first, b.second), strokeWidth = stroke.strokeWidth, cap = StrokeCap.Round)
                        }
                        PaintTool.RECT -> if (stroke.points.size >= 2) {
                            val a = stroke.points.first()
                            val b = stroke.points.last()
                            drawRect(
                                color = stroke.color,
                                topLeft = Offset(min(a.first, b.first), min(a.second, b.second)),
                                size = Size(abs(b.first - a.first), abs(b.second - a.second)),
                                style = paintStyle,
                            )
                        }
                        PaintTool.CIRCLE -> if (stroke.points.size >= 2) {
                            val a = stroke.points.first()
                            val b = stroke.points.last()
                            val dx = b.first - a.first
                            val dy = b.second - a.second
                            val radius = kotlin.math.sqrt(dx * dx + dy * dy) / 2f
                            drawCircle(
                                color = stroke.color,
                                radius = radius,
                                center = Offset((a.first + b.first) / 2f, (a.second + b.second) / 2f),
                                style = paintStyle,
                            )
                        }
                    }
                }

                strokes.forEach { drawStroke(it) }
                if (activePoints.isNotEmpty()) {
                    drawStroke(
                        PaintStroke(
                            points = activePoints.toList(),
                            color = if (currentTool == PaintTool.ERASER) canvasBg else selectedColor,
                            strokeWidth = if (currentTool == PaintTool.ERASER) strokeWidth * 2.2f else strokeWidth,
                            isEraser = currentTool == PaintTool.ERASER,
                            tool = currentTool,
                        ),
                    )
                }
            }
        }
    }
}
