package com.example.contextual.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SpeakerPhone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contextual.data.model.DefinitionResponse
import com.example.contextual.data.model.OcrResult
import com.example.contextual.data.model.SelectedTextResult
import com.example.contextual.data.repository.AiDefinitionRepository
import com.example.contextual.data.repository.OcrRepository
import com.example.contextual.util.ContextExtractionUtils
import com.example.contextual.util.DifficultyUtils
import com.example.contextual.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 主屏幕的ViewModel
 * 管理应用的状态和业务逻辑
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val ocrRepository: OcrRepository,
    private val aiDefinitionRepository: AiDefinitionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.CameraReady)
    val uiState: StateFlow<UiState> = _uiState

    private var currentSelectedResult: SelectedTextResult = SelectedTextResult()

    /**
     * 处理图片 - 执行OCR识别
     */
    fun processImage(bitmap: Bitmap) {
        _uiState.value = UiState.ImageLoaded(
            imageBitmap = bitmap,
            ocrResult = OcrResult(),
            isProcessing = true
        )

        viewModelScope.launch {
            try {
                val ocrResult = ocrRepository.recognizeText(bitmap)
                _uiState.value = UiState.ImageLoaded(
                    imageBitmap = bitmap,
                    ocrResult = ocrResult,
                    isProcessing = false
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error("OCR processing failed: ${e.message}")
            }
        }
    }

    /**
     * 更新选中结果
     */
    fun updateSelection(selectedResult: SelectedTextResult) {
        this.currentSelectedResult = selectedResult
    }

    /**
     * 为选中的文本获取AI释义
     */
    fun getDefinitionForSelection(selectedResult: SelectedTextResult) {
        if (selectedResult.selectedText.isBlank()) return

        viewModelScope.launch {
            try {
                // 提取上下文
                var context = ContextExtractionUtils.extractContextSentence(
                    selectedResult,
                    (uiState.value as? UiState.ImageLoaded)?.ocrResult?.textBlocks ?: emptyList()
                )

                // 兜底：若算法未能提取上下文，则使用来稿或OCR全文择句
                if (context.isBlank()) {
                    if (selectedResult.contextSentence.isNotBlank()) {
                        context = selectedResult.contextSentence
                    } else {
                        val fullText = (uiState.value as? UiState.ImageLoaded)?.ocrResult?.fullText.orEmpty()
                        if (fullText.isNotBlank()) {
                            val targets = selectedResult.selectedText
                                .split(',', ';')
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                            context = DifficultyUtils.pickBestContextSentence(fullText, targets)
                        }
                    }
                }

                // 更新选中结果的上下文
                val updatedResult = selectedResult.copy(contextSentence = context)
                this@MainViewModel.currentSelectedResult = updatedResult

                // 调用AI获取释义
                val definitionRequest = com.example.contextual.data.model.DefinitionRequest(
                    context = context,
                    targetWord = selectedResult.selectedText
                )

                val response = aiDefinitionRepository.getDefinition(definitionRequest)

                // 显示释义结果
                _uiState.value = UiState.DefinitionReady(
                    selectedResult = updatedResult,
                    definitionResponse = response
                )

            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to get definition: ${e.message}")
            }
        }
    }

    /**
     * 重置状态
     */
    fun reset() {
        _uiState.value = UiState.CameraReady
        currentSelectedResult = SelectedTextResult()
    }
}

/**
 * UI状态定义
 */
