package com.example.contextual.util

import com.example.contextual.data.model.SelectedTextResult
import com.example.contextual.data.model.TextBlock
import com.example.contextual.data.model.TextLine
import java.util.regex.Pattern

/**
 * 上下文提取工具类
 * 负责从OCR结果中提取包含选中文本的完整句子
 */
object ContextExtractionUtils {

    /**
     * 句子结束标点符号的正则表达式
     */
    private val sentenceEndPattern = Pattern.compile("[.!?]+")

    /**
     * 从选中的文本结果中提取上下文句子
     */
    fun extractContextSentence(
        selectedResult: SelectedTextResult,
        allTextBlocks: List<TextBlock>
    ): String {
        if (selectedResult.selectedElements.isEmpty() || allTextBlocks.isEmpty()) {
            return ""
        }

        // 首先尝试在选中的行中查找完整句子
        val contextFromLines = StrokeSelectionUtils.extractContextFromLines(
            selectedResult.selectedLines,
            flattenAllLines(allTextBlocks)
        )

        if (contextFromLines.isNotBlank()) {
            return findSentenceAroundText(
                selectedResult.selectedText,
                contextFromLines
            )
        }

        return ""
    }

    /**
     * 将所有文本块的行展平为一个列表
     */
    private fun flattenAllLines(textBlocks: List<TextBlock>): List<TextLine> {
        return textBlocks.flatMap { it.lines }
    }

    /**
     * 在上下文中查找包含目标文本的完整句子
     */
    private fun findSentenceAroundText(targetText: String, context: String): String {
        val sentences = splitIntoSentences(context)

        // 查找包含目标文本的句子
        for (sentence in sentences) {
            if (sentence.contains(targetText, ignoreCase = true)) {
                return sentence.trim()
            }
        }

        // 如果没有找到包含目标的句子，返回最相关的句子
        return findMostRelevantSentence(targetText, sentences)
    }

    /**
     * 将文本按句子分割
     */
    private fun splitIntoSentences(text: String): List<String> {
        val sentences = mutableListOf<String>()
        val matcher = sentenceEndPattern.matcher(text)

        var start = 0
        while (matcher.find()) {
            val end = matcher.end()
            val sentence = text.substring(start, end).trim()
            if (sentence.isNotBlank()) {
                sentences.add(sentence)
            }
            start = end
        }

        // 添加最后一个句子（如果没有以标点结尾）
        if (start < text.length) {
            val lastSentence = text.substring(start).trim()
            if (lastSentence.isNotBlank()) {
                sentences.add(lastSentence)
            }
        }

        return sentences
    }

    /**
     * 查找与目标文本最相关的句子
     */
    private fun findMostRelevantSentence(targetText: String, sentences: List<String>): String {
        if (sentences.isEmpty()) return ""

        var bestSentence = sentences.first()
        var bestScore = 0

        for (sentence in sentences) {
            val score = calculateRelevanceScore(targetText, sentence)
            if (score > bestScore) {
                bestScore = score
                bestSentence = sentence
            }
        }

        return bestSentence
    }

    /**
     * 计算文本相关性分数
     */
    private fun calculateRelevanceScore(targetText: String, sentence: String): Int {
        var score = 0

        // 基本包含检查
        if (sentence.contains(targetText, ignoreCase = true)) {
            score += 10
        }

        // 词频检查
        val targetWords = targetText.lowercase().split("\\s+".toRegex())
        val sentenceWords = sentence.lowercase().split("\\s+".toRegex())

        for (word in targetWords) {
            if (sentenceWords.contains(word)) {
                score += 2
            }
        }

        // 长度相关性（避免过短的句子）
        if (sentence.length > 20) {
            score += 1
        }

        return score
    }

    /**
     * 清理和标准化句子
     */
    fun cleanSentence(sentence: String): String {
        return sentence
            .trim()
            .replace("\\s+".toRegex(), " ") // 多个空格替换为单个
            .replace("\\s+([.!?])".toRegex(), "$1") // 标点前的空格处理
    }
}