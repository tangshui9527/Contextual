package com.example.contextual.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.contextual.data.model.SelectedTextResult
import com.example.contextual.data.model.TextBlock
import com.example.contextual.util.StrokeSelectionUtils
import com.example.contextual.util.TouchUtils
import kotlinx.coroutines.coroutineScope

/**
 * 划线选词的Canvas组件
 * 用户可以在图片上划线选择单词
 */
@Composable
fun StrokeSelectionCanvas(
    modifier: Modifier = Modifier,
    textBlocks: List<TextBlock> = emptyList(),
    onSelectionChanged: (SelectedTextResult) -> Unit = {},
    onStrokeCompleted: (SelectedTextResult) -> Unit = {}
) {
    var startOffset by remember { mutableStateOf(Offset.Zero) }
    var currentOffset by remember { mutableStateOf(Offset.Zero) }
    var isDrawing by remember { mutableStateOf(false) }
    var selectedResult by remember { mutableStateOf(SelectedTextResult()) }
    val strokePoints = remember { mutableStateListOf<Offset>() }
    // 累计的笔划路径与选区（支持多次划线）
    val completedPaths = remember { mutableStateListOf<List<Offset>>() }
    val accumulatedElements = remember { mutableStateListOf<com.example.contextual.data.model.TextElement>() }
    val accumulatedLines = remember { mutableStateListOf<com.example.contextual.data.model.TextLine>() }

    // 手势检测
    val canvasModifier = modifier
        .fillMaxSize()
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    // 等待用户按下
                    val downEvent = awaitFirstDown()
                    startOffset = downEvent.position
                    currentOffset = startOffset
                    strokePoints.clear()
                    strokePoints.add(startOffset)
                    isDrawing = true

                    // 持续跟踪移动，增量更新选择
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        currentOffset = change.position
                        strokePoints.add(currentOffset)

                        val result = StrokeSelectionUtils.selectTextFromPath(
                            strokePoints.toList(),
                            textBlocks
                        )
                        selectedResult = result
                        onSelectionChanged(result)

                        if (!change.pressed) {
                            break
                        }
                    }

                    isDrawing = false

                    // 划线完成：记录路径并累计元素/行，然后推送合并后的选区
                    if (TouchUtils.isValidStroke(startOffset, currentOffset)) {
                        // 保存本次路径
                        completedPaths.add(strokePoints.toList())

                        // 累计选区元素与行（简单去重）
                        selectedResult.selectedElements.forEach { el ->
                            if (!accumulatedElements.contains(el)) accumulatedElements.add(el)
                        }
                        selectedResult.selectedLines.forEach { ln ->
                            if (!accumulatedLines.contains(ln)) accumulatedLines.add(ln)
                        }

                        // 生成累计选区结果并反馈
                        val aggregated = StrokeSelectionUtils.buildSelectionFromElements(
                            elements = accumulatedElements.toList(),
                            lines = accumulatedLines.toList()
                        )
                        selectedResult = aggregated
                        onSelectionChanged(aggregated)
                    }
                }
            }
        }

    Canvas(modifier = canvasModifier) {
        // 绘制历史完成的笔划路径
        completedPaths.forEach { pts ->
            if (pts.size >= 2) {
                val path = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    for (p in pts.drop(1)) {
                        lineTo(p.x, p.y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color(0xFF009688),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // 绘制当前划线中的路径
        if (strokePoints.size >= 2) {
            val path = Path().apply {
                moveTo(strokePoints.first().x, strokePoints.first().y)
                for (p in strokePoints.drop(1)) {
                    lineTo(p.x, p.y)
                }
            }
            drawPath(
                path = path,
                color = Color(0xFF009688),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // 绘制累计选区的高亮区域
        selectedResult.boundingBox?.let { rect ->
            drawRect(
                color = Color(0x40009688), // 半透明青色
                topLeft = Offset(rect.left.toFloat(), rect.top.toFloat()),
                size = Size(rect.width().toFloat(), rect.height().toFloat())
            )
        }
    }
}