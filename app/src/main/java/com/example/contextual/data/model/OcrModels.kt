package com.example.contextual.data.model

import android.graphics.Rect

/**
 * OCR识别结果的数据模型
 */
data class OcrResult(
    val textBlocks: List<TextBlock> = emptyList(),
    val fullText: String = ""
)

/**
 * 文本块模型（对应ML Kit的TextBlock）
 */
data class TextBlock(
    val lines: List<TextLine> = emptyList(),
    val boundingBox: Rect? = null,
    val text: String = ""
)

/**
 * 文本行模型（对应ML Kit的Text.Line）
 */
data class TextLine(
    val elements: List<TextElement> = emptyList(),
    val boundingBox: Rect? = null,
    val text: String = ""
) {
    /**
     * 获取行中所有单词的文本
     */
    fun getWords(): List<String> {
        return elements.map { it.text }
    }
}

/**
 * 文本元素模型（对应ML Kit的Text.Element，通常是单词）
 */
data class TextElement(
    val text: String = "",
    val boundingBox: Rect? = null,
    val recognizedLanguages: List<String> = emptyList()
) {
    /**
     * 检查坐标点是否在元素的边界框内
     */
    fun containsPoint(x: Float, y: Float): Boolean {
        boundingBox?.let {
            return x >= it.left && x <= it.right && y >= it.top && y <= it.bottom
        }
        return false
    }
}

/**
 * 选中文本的结果模型
 */
data class SelectedTextResult(
    val selectedElements: List<TextElement> = emptyList(),
    val selectedLines: List<TextLine> = emptyList(),
    val selectedText: String = "",
    val contextSentence: String = "",
    val boundingBox: Rect? = null
)