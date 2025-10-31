package com.example.contextual.util

import com.example.contextual.data.model.OcrResult

/**
 * 词难度评估与上下文选取工具
 */
object DifficultyUtils {

    private val stopwords = setOf(
        "the","be","to","of","and","a","in","that","have","I",
        "it","for","not","on","with","he","as","you","do","at",
        "this","but","his","by","from","they","we","say","her",
        "she","or","an","will","my","one","all","would","there",
        "their","what","so","up","out","if","about","who","get",
        "which","go","me"
    )

    private val commonWords = setOf(
        "time","year","people","way","day","man","thing","woman",
        "life","child","world","school","state","family","student",
        "group","country","problem","hand"
    )

    /**
     * 提取最难的词（按启发式评分）
     */
    fun getTopDifficultWords(ocr: OcrResult, topN: Int = 3): List<String> {
        val text = ocr.fullText.lowercase()
        val tokens = text.split("[^a-zA-Z']+".toRegex())
            .filter { it.isNotBlank() }

        if (tokens.isEmpty()) return emptyList()

        val freq = tokens.groupingBy { it }.eachCount()

        fun score(word: String): Int {
            var s = 0
            val len = word.length
            if (word in stopwords) s -= 5
            if (word in commonWords) s -= 2
            if (len >= 7) s += 2
            if (len >= 10) s += 4
            if ('-' in word || '\'' in word) s += 1
            // 低频词更可能难：频率越低加分越多（最多+3）
            val f = freq[word] ?: 1
            s += when {
                f <= 1 -> 3
                f == 2 -> 2
                f <= 4 -> 1
                else -> 0
            }
            return s
        }

        return freq.keys
            .filter { it.all { ch -> ch.isLetter() || ch == '\'' || ch == '-' } }
            .filter { it !in stopwords }
            .sortedByDescending { score(it) }
            .take(topN)
    }

    /**
     * 选择包含最多目标词的句子作为上下文
     */
    fun pickBestContextSentence(fullText: String, targets: List<String>): String {
        if (fullText.isBlank()) return ""
        val sentences = splitIntoSentences(fullText)
        val lowerTargets = targets.map { it.lowercase() }

        var best = sentences.firstOrNull() ?: ""
        var bestScore = -1
        for (s in sentences) {
            val ls = s.lowercase()
            val score = lowerTargets.count { t -> ls.contains(t) }
            if (score > bestScore) {
                bestScore = score
                best = s
            }
        }
        return best.trim()
    }

    private fun splitIntoSentences(text: String): List<String> {
        val pattern = "[.!?]+".toRegex()
        val sentences = mutableListOf<String>()
        var start = 0
        pattern.findAll(text).forEach { m ->
            val end = m.range.last + 1
            val s = text.substring(start, end).trim()
            if (s.isNotBlank()) sentences.add(s)
            start = end
        }
        if (start < text.length) {
            val last = text.substring(start).trim()
            if (last.isNotBlank()) sentences.add(last)
        }
        return sentences
    }
}