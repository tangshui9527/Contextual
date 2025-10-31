package com.example.contextual.util

import android.graphics.Bitmap

/** UI状态定义 */
sealed class UiState {
    object Loading : UiState()
    object CameraReady : UiState()
    data class ImageLoaded(
        val imageBitmap: Bitmap,
        val ocrResult: com.example.contextual.data.model.OcrResult,
        val isProcessing: Boolean
    ) : UiState()
    data class DefinitionReady(
        val selectedResult: com.example.contextual.data.model.SelectedTextResult,
        val definitionResponse: com.example.contextual.data.model.DefinitionResponse
    ) : UiState()
    data class Error(val message: String) : UiState()
}