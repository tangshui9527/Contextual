package com.example.contextual.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.contextual.util.UiState
import com.example.contextual.ui.screens.MainScreen

/**
 * 主屏幕的完整UI组件
 * 整合所有功能模块
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenContent(
    viewModel: com.example.contextual.ui.screens.MainViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentState = uiState
    var showSettings by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        // 主要内容
        MainScreen(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize(),
            onSettingsClick = { showSettings = true }
        )

        // 底部弹窗 - 只在有定义结果时显示
        if (currentState is UiState.DefinitionReady) {
            DefinitionBottomSheet(
                uiState = currentState,
                onDismiss = { viewModel.reset() }
            )
        }

        // 错误提示
        if (currentState is UiState.Error) {
            ErrorSnackbar(
                message = currentState.message,
                onDismiss = { viewModel.reset() }
            )
        }

        // 设置界面覆盖层
        if (showSettings) {
            com.example.contextual.ui.screens.SettingsScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { showSettings = false },
                onApiConfigSaved = { showSettings = false }
            )
        }
    }
}

/**
 * 错误提示Snackbar
 */
@Composable
fun ErrorSnackbar(
    message: String,
    onDismiss: () -> Unit
) {
    var snackbarVisible by remember { mutableStateOf(true) }

    if (snackbarVisible) {
        Snackbar(
            modifier = Modifier.padding(16.dp),
            action = {
                Button(onClick = onDismiss) {
                    Text("OK")
                }
            }
        ) {
            Text(message)
        }
    }
}