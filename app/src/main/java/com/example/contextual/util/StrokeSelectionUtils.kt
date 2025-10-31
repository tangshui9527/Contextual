package com.example.contextual.util

import android.graphics.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect as ComposeRect
import com.example.contextual.data.model.SelectedTextResult
import com.example.contextual.data.model.TextElement
import com.example.contextual.data.model.TextLine
import com.example.contextual.data.model.TextBlock

/**
 * 划线选词算法工具类
 * 负责将用户触摸动作映射到OCR识别的文本元素
 */
object StrokeSelectionUtils {

    /**
     * 最小划线长度阈值（像素）
     */
    private const val MIN_STROKE_LENGTH = 30f

    /**
     * 边界框扩展像素（用于容错）
     */
    private const val BOUNDING_BOX_PADDING = 10

    /**
     * 从划线路径中选择文本元素（折线命中检测）
     * @param pathPoints 划线路径点序列（按触摸顺序）
     * @param textBlocks OCR识别的所有文本块
     */
    fun selectTextFromPath(
        pathPoints: List<Offset>,
        textBlocks: List<TextBlock>
    ): SelectedTextResult {
        if (pathPoints.size < 2) return SelectedTextResult()

        // 检查整体划线有效性（首尾距离阈值）
        val start = pathPoints.first()
        val end = pathPoints.last()
        if (!TouchUtils.isValidStroke(start, end, MIN_STROKE_LENGTH)) {
            return SelectedTextResult()
        }

        val selectedElements = mutableListOf<TextElement>()
        val selectedLines = mutableSetOf<TextLine>()

        for (textBlock in textBlocks) {
            for (textLine in textBlock.lines) {
                val lineRect = textLine.boundingBox ?: continue
                val paddedLineRect = padRect(lineRect, BOUNDING_BOX_PADDING)
                val composeLineRect = TouchUtils.androidRectToComposeRect(paddedLineRect)

                // 若任一线段与行矩形相交，则选择该行
                if (isPathIntersectingRect(pathPoints, composeLineRect)) {
                    selectedLines.add(textLine)
                }

                // 元素级命中：只选择真正与路径相交的元素
                for (element in textLine.elements) {
                    val eRect = element.boundingBox ?: continue
                    val paddedElementRect = padRect(eRect, BOUNDING_BOX_PADDING)
                    val composeElementRect = TouchUtils.androidRectToComposeRect(paddedElementRect)

                    if (isPathIntersectingRect(pathPoints, composeElementRect)) {
                        selectedElements.add(element)
                    }
                }
            }
        }

        // 如果没有选中任何元素，尝试查找最近的元素（使用起点）
        if (selectedElements.isEmpty()) {
            val nearestElement = findNearestElement(start, textBlocks)
            nearestElement?.let { selectedElements.add(it) }
        }

        return buildSelectionResult(selectedElements, selectedLines)
    }

    /**
     * 兼容旧接口：基于起止点的选择，内部转为折线检测
     */
    fun selectTextFromStroke(
        start: Offset,
        end: Offset,
        textBlocks: List<TextBlock>
    ): SelectedTextResult {
        return selectTextFromPath(listOf(start, end), textBlocks)
    }

    /**
     * 检查文本行是否与划线相交
     */
    private fun isLineIntersectingStroke(
        start: Offset,
        end: Offset,
        textLine: TextLine
    ): Boolean {
        textLine.boundingBox?.let { lineRect ->
            val paddedRect = padRect(lineRect, BOUNDING_BOX_PADDING)
            val composeRect = TouchUtils.androidRectToComposeRect(paddedRect)
            return isPathIntersectingRect(listOf(start, end), composeRect)
        }
        return false
    }

    /**
     * 折线是否与矩形相交：任意线段相交或端点在内
     */
    private fun isPathIntersectingRect(pathPoints: List<Offset>, rect: ComposeRect): Boolean {
        if (pathPoints.isEmpty()) return false

        // 端点在矩形内
        if (TouchUtils.isPointInRect(pathPoints.first(), rect) ||
            TouchUtils.isPointInRect(pathPoints.last(), rect)
        ) return true

        // 与矩形四边任意一条相交
        for (i in 0 until pathPoints.size - 1) {
            val p1 = pathPoints[i]
            val p2 = pathPoints[i + 1]
            if (segmentIntersectsRect(p1, p2, rect)) return true
        }
        return false
    }

    /**
     * 线段与矩形是否相交（端点在内或与边相交）
     */
    private fun segmentIntersectsRect(p1: Offset, p2: Offset, rect: ComposeRect): Boolean {
        // 若任一端点在矩形内
        if (TouchUtils.isPointInRect(p1, rect) || TouchUtils.isPointInRect(p2, rect)) return true

        // 矩形四角
        val tl = Offset(rect.left, rect.top)
        val tr = Offset(rect.right, rect.top)
        val br = Offset(rect.right, rect.bottom)
        val bl = Offset(rect.left, rect.bottom)

        // 与四条边相交
        return segmentsIntersect(p1, p2, tl, tr) ||
                segmentsIntersect(p1, p2, tr, br) ||
                segmentsIntersect(p1, p2, br, bl) ||
                segmentsIntersect(p1, p2, bl, tl)
    }

    /**
     * 两条线段是否相交
     */
    private fun segmentsIntersect(a1: Offset, a2: Offset, b1: Offset, b2: Offset): Boolean {
        fun orientation(p: Offset, q: Offset, r: Offset): Int {
            val value = (q.y - p.y) * (r.x - q.x) - (q.x - p.x) * (r.y - q.y)
            return when {
                value > 0 -> 1 // 顺时针
                value < 0 -> 2 // 逆时针
                else -> 0 // 共线
            }
        }

        fun onSegment(p: Offset, q: Offset, r: Offset): Boolean {
            return q.x <= maxOf(p.x, r.x) && q.x >= minOf(p.x, r.x) &&
                    q.y <= maxOf(p.y, r.y) && q.y >= minOf(p.y, r.y)
        }

        val o1 = orientation(a1, a2, b1)
        val o2 = orientation(a1, a2, b2)
        val o3 = orientation(b1, b2, a1)
        val o4 = orientation(b1, b2, a2)

        if (o1 != o2 && o3 != o4) return true

        // 处理共线情况
        if (o1 == 0f.toInt() && onSegment(a1, b1, a2)) return true
        if (o2 == 0f.toInt() && onSegment(a1, b2, a2)) return true
        if (o3 == 0f.toInt() && onSegment(b1, a1, b2)) return true
        if (o4 == 0f.toInt() && onSegment(b1, a2, b2)) return true

        return false
    }

    /**
     * 为矩形添加填充
     */
    private fun padRect(rect: Rect, padding: Int): Rect {
        return Rect(
            rect.left - padding,
            rect.top - padding,
            rect.right + padding,
            rect.bottom + padding
        )
    }

    /**
     * 查找距离起始点最近的文本元素
     */
    private fun findNearestElement(
        point: Offset,
        textBlocks: List<TextBlock>
    ): TextElement? {
        var nearestElement: TextElement? = null
        var minDistance = Float.MAX_VALUE

        for (textBlock in textBlocks) {
            for (textLine in textBlock.lines) {
                for (element in textLine.elements) {
                    element.boundingBox?.let { elementRect ->
                        val elementCenter = Offset(
                            elementRect.centerX().toFloat(),
                            elementRect.centerY().toFloat()
                        )
                        val distance = TouchUtils.calculateDistance(point, elementCenter)

                        if (distance < minDistance) {
                            minDistance = distance
                            nearestElement = element
                        }
                    }
                }
            }
        }

        // 只有当距离在合理范围内时才返回结果
        return if (minDistance < 100) nearestElement else null
    }

    /**
     * 构建选中结果
     */
    private fun buildSelectionResult(
        selectedElements: List<TextElement>,
        selectedLines: Set<TextLine>
    ): SelectedTextResult {
        // 按位置排序元素
        val sortedElements = selectedElements.sortedBy { it.boundingBox?.left ?: 0 }

        // 构建连续的文本
        val selectedText = sortedElements.joinToString(" ") { it.text }

        // 合并边界框
        val boundingBox = mergeBoundingBoxes(sortedElements.mapNotNull { it.boundingBox })

        return SelectedTextResult(
            selectedElements = sortedElements,
            selectedLines = selectedLines.toList(),
            selectedText = selectedText,
            contextSentence = "", // 上下文将在后续步骤中提取
            boundingBox = boundingBox
        )
    }

    /**
     * 公共方法：根据已累计的元素和行构建选区结果
     * 便于多笔划场景将多次选择合并为一个SelectedTextResult
     */
    fun buildSelectionFromElements(
        elements: List<TextElement>,
        lines: List<TextLine>
    ): SelectedTextResult {
        // 排序并去重（按位置排序；数据类equals可用于简单去重）
        val uniqueElements = elements.distinct()
        val sortedElements = uniqueElements.sortedBy { it.boundingBox?.left ?: 0 }

        val selectedText = sortedElements.joinToString(" ") { it.text }
        val boundingBox = mergeBoundingBoxes(sortedElements.mapNotNull { it.boundingBox })

        return SelectedTextResult(
            selectedElements = sortedElements,
            selectedLines = lines.distinct(),
            selectedText = selectedText,
            contextSentence = "",
            boundingBox = boundingBox
        )
    }

    /**
     * 合并多个边界框为一个大边界框
     */
    private fun mergeBoundingBoxes(rects: List<Rect>): Rect? {
        if (rects.isEmpty()) return null

        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = Int.MIN_VALUE
        var bottom = Int.MIN_VALUE

        for (rect in rects) {
            left = minOf(left, rect.left)
            top = minOf(top, rect.top)
            right = maxOf(right, rect.right)
            bottom = maxOf(bottom, rect.bottom)
        }

        return Rect(left, top, right, bottom)
    }

    /**
     * 从多个选中的行中提取连续的上下文
     */
    fun extractContextFromLines(
        selectedLines: List<TextLine>,
        allLines: List<TextLine>
    ): String {
        if (selectedLines.isEmpty() || allLines.isEmpty()) return ""

        // 找到选中行在所有行中的位置
        val selectedIndices = selectedLines.map { line ->
            allLines.indexOfFirst { it === line }
        }.filter { it != -1 }

        if (selectedIndices.isEmpty()) return ""

        // 获取连续的上下文范围
        val minIndex = selectedIndices.minOrNull() ?: 0
        val maxIndex = selectedIndices.maxOrNull() ?: 0

        // 向前向后扩展以获取完整的句子上下文
        val contextStart = maxOf(0, minIndex - 2) // 向前扩展2行
        val contextEnd = minOf(allLines.size - 1, maxIndex + 2) // 向后扩展2行

        // 构建上下文文本
        val contextLines = allLines.subList(contextStart, contextEnd + 1)
        return contextLines.joinToString(" ") { it.text }
    }
}