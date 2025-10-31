package com.example.contextual.util

import android.graphics.Rect
import android.view.MotionEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect as ComposeRect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * 触摸事件处理工具类
 * 用于将用户划线动作映射到OCR文本区域
 */
object TouchUtils {

    /**
     * 将MotionEvent转换为屏幕坐标点
     */
    fun motionEventToOffset(event: MotionEvent): Offset {
        return Offset(event.x, event.y)
    }

    /**
     * 将Android Rect转换为Compose Rect
     */
    fun androidRectToComposeRect(androidRect: Rect): ComposeRect {
        return ComposeRect(
            left = androidRect.left.toFloat(),
            top = androidRect.top.toFloat(),
            right = androidRect.right.toFloat(),
            bottom = androidRect.bottom.toFloat()
        )
    }

    /**
     * 将Compose Rect转换为Android Rect
     */
    fun composeRectToAndroidRect(composeRect: ComposeRect): Rect {
        return Rect(
            composeRect.left.toInt(),
            composeRect.top.toInt(),
            composeRect.right.toInt(),
            composeRect.bottom.toInt()
        )
    }

    /**
     * 检查点是否在矩形区域内
     */
    fun isPointInRect(point: Offset, rect: ComposeRect): Boolean {
        return point.x >= rect.left &&
                point.x <= rect.right &&
                point.y >= rect.top &&
                point.y <= rect.bottom
    }

    /**
     * 检查线段是否与矩形相交
     * 使用简单的边界框检测
     */
    fun isLineIntersectingRect(
        start: Offset,
        end: Offset,
        rect: ComposeRect
    ): Boolean {
        // 获取线段的边界框
        val lineLeft = minOf(start.x, end.x)
        val lineRight = maxOf(start.x, end.x)
        val lineTop = minOf(start.y, end.y)
        val lineBottom = maxOf(start.y, end.y)

        // 检查边界框是否相交
        return lineRight >= rect.left &&
                lineLeft <= rect.right &&
                lineBottom >= rect.top &&
                lineTop <= rect.bottom
    }

    /**
     * 计算两点之间的距离
     */
    fun calculateDistance(point1: Offset, point2: Offset): Float {
        val dx = (point2.x - point1.x)
        val dy = (point2.y - point1.y)
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    /**
     * 判断划线是否有效（长度超过最小阈值）
     */
    fun isValidStroke(start: Offset, end: Offset, minStrokeLength: Float = 20f): Boolean {
        return calculateDistance(start, end) >= minStrokeLength
    }
}