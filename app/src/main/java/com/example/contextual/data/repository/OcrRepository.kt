package com.example.contextual.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.contextual.data.model.OcrResult
import com.example.contextual.data.model.TextBlock
import com.example.contextual.data.model.TextElement
import com.example.contextual.data.model.TextLine
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * OCR识别仓库
 * 负责调用ML Kit进行文本识别
 */
class OcrRepository @Inject constructor() {

    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /**
     * 从Bitmap图像中识别文本
     */
    suspend fun recognizeText(bitmap: Bitmap): OcrResult {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val recognizedText = textRecognizer.process(image).await()

            Log.d("OcrRepository", "成功识别文本: ${recognizedText.text}")

            convertMlKitResult(recognizedText)
        } catch (e: Exception) {
            Log.e("OcrRepository", "OCR识别失败: ${e.message}", e)
            OcrResult()
        }
    }

    /**
     * 将ML Kit的识别结果转换为内部数据模型
     */
    private fun convertMlKitResult(mlKitText: Text): OcrResult {
        val textBlocks = mlKitText.textBlocks.map { block ->
            TextBlock(
                lines = block.lines.map { line ->
                    TextLine(
                        elements = line.elements.map { element ->
                            TextElement(
                                text = element.text,
                                boundingBox = element.boundingBox
                                // recognizedLanguages is not available in the basic OCR, removing for now
                            )
                        },
                        boundingBox = line.boundingBox,
                        text = line.text
                    )
                },
                boundingBox = block.boundingBox,
                text = block.text
            )
        }

        return OcrResult(
            textBlocks = textBlocks,
            fullText = mlKitText.text
        )
    }

    /**
     * 释放资源
     */
    fun close() {
        textRecognizer.close()
    }
}