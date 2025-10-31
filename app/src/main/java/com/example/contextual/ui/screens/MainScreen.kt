package com.example.contextual.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.contextual.R
import com.example.contextual.data.model.OcrResult
import com.example.contextual.data.model.SelectedTextResult
import com.example.contextual.ui.components.StrokeSelectionCanvas
import com.example.contextual.ui.theme.ContextualTheme
import com.example.contextual.util.ContextExtractionUtils
import com.example.contextual.util.DifficultyUtils
import com.example.contextual.util.UiState

/**
 * 主屏幕 - 拍照和文本识别界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contextual") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is UiState.Loading -> LoadingScreen()
            is UiState.CameraReady -> CameraScreen(
                modifier = modifier.padding(padding),
                onImageCaptured = { bitmap ->
                    viewModel.processImage(bitmap)
                }
            )
            is UiState.ImageLoaded -> ImageScreen(
                modifier = modifier.padding(padding),
                uiState = state,
                onSelectionChanged = { result ->
                    viewModel.updateSelection(result)
                },
                onStrokeCompleted = { result ->
                    viewModel.getDefinitionForSelection(result)
                }
            )
            is UiState.Error -> ErrorScreen(state.message)
            is UiState.DefinitionReady -> { /* handled by MainScreenContent bottom sheet */ }
        }
    }
}

/**
 * 相机预览屏幕
 */
@Composable
fun CameraScreen(
    modifier: Modifier = Modifier,
    onImageCaptured: (android.graphics.Bitmap) -> Unit
) {
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    val context = LocalContext.current
    val lifecycleOwner = (context as? androidx.lifecycle.LifecycleOwner)
        ?: return

    // 相机权限检查和请求
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            setupCamera(previewView, lifecycleOwner)
        }
    }

    LaunchedEffect(previewView) {
        // 只有在PreviewView创建后再处理权限与相机绑定
        val pv = previewView ?: return@LaunchedEffect
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            setupCamera(pv, lifecycleOwner)
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            AndroidView(
                factory = { context ->
                    PreviewView(context).apply {
                        previewView = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // 相机控制按钮
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FloatingActionButton(
                    onClick = {
                        captureImage(previewView, onImageCaptured)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    content = {
                        Icon(Icons.Default.Camera, contentDescription = "Take Photo")
                    }
                )
            }
        }

        // 底部操作栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ElevatedButton(
                onClick = { /* 选择相册图片 */ },
                content = {
                    Icon(Icons.Default.Photo, contentDescription = "Choose from Gallery")
                    Spacer(Modifier.width(8.dp))
                    Text("Gallery")
                }
            )
        }
    }
}

/**
 * 图片显示和文本选择屏幕
 */
@Composable
fun ImageScreen(
    modifier: Modifier = Modifier,
    uiState: UiState.ImageLoaded,
    onSelectionChanged: (SelectedTextResult) -> Unit,
    onStrokeCompleted: (SelectedTextResult) -> Unit
) {
    var aggregatedSelection by remember { mutableStateOf(SelectedTextResult()) }

    Box(modifier = modifier.fillMaxSize()) {
        // 显示图片
        Image(
            bitmap = uiState.imageBitmap.asImageBitmap(),
            contentDescription = "Captured Image",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // 划线选择Canvas
        StrokeSelectionCanvas(
            modifier = Modifier.fillMaxSize(),
            textBlocks = uiState.ocrResult.textBlocks,
            onSelectionChanged = { result ->
                // Canvas返回的是累计选区
                aggregatedSelection = result
                onSelectionChanged(result)
            },
            onStrokeCompleted = { /* 在此不触发AI，改由“完成”按钮提交 */ }
        )

        // 显示处理状态
        if (uiState.isProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text("Processing...")
                }
            }
        }

        // 底部“完成”按钮：始终可见；无选区时自动选择最难词
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    val hasSelection = aggregatedSelection.selectedElements.isNotEmpty()
                    if (hasSelection) {
                        onStrokeCompleted(aggregatedSelection)
                    } else {
                        val difficult = DifficultyUtils.getTopDifficultWords(uiState.ocrResult, topN = 3)
                        val targets = if (difficult.isNotEmpty()) difficult else {
                            // 兜底：若未能识别到难词，选取OCR中最长的词
                            val words = uiState.ocrResult.fullText
                                .split("[^A-Za-z']+".toRegex())
                                .filter { it.isNotBlank() }
                            val longest = words.maxByOrNull { it.length }
                            if (longest != null) listOf(longest) else emptyList()
                        }

                        val contextSentence = DifficultyUtils.pickBestContextSentence(
                            uiState.ocrResult.fullText,
                            targets
                        )

                        val autoResult = SelectedTextResult(
                            selectedText = targets.joinToString(", "),
                            contextSentence = contextSentence
                        )
                        onStrokeCompleted(autoResult)
                    }
                }
            ) {
                Icon(Icons.Default.Done, contentDescription = "完成")
                Spacer(Modifier.width(8.dp))
                Text("完成")
            }
        }
    }
}

/**
 * 加载屏幕
 */
@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

/**
 * 错误屏幕
 */
@Composable
fun ErrorScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Error: $message")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { /* 重试 */ }) {
                Text("Retry")
            }
        }
    }
}

/**
 * 设置相机
 */
private fun setupCamera(
    previewView: PreviewView?,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView?.context ?: return)

    cameraProviderFuture.addListener({
        val cameraProvider = cameraProviderFuture.get()
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView?.surfaceProvider)
        }

        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        val imageCapture = ImageCapture.Builder().build()

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner, cameraSelector, preview, imageCapture
            )
        } catch (e: Exception) {
            // 处理绑定错误
        }
    }, ContextCompat.getMainExecutor(previewView.context))
}

/**
 * 捕获图片
 */
private fun captureImage(
    previewView: PreviewView?,
    onImageCaptured: (android.graphics.Bitmap) -> Unit
) {
    // 使用 PreviewView 的当前帧生成位图作为简化的截图方案
    val bitmap = previewView?.bitmap
    if (bitmap != null) {
        onImageCaptured(bitmap)
    }
}