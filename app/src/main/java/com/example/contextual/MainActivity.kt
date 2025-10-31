package com.example.contextual

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.contextual.ui.components.MainScreenContent
import com.example.contextual.ui.screens.MainViewModel
import com.example.contextual.ui.theme.ContextualTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 主Activity
 * 应用程序的入口点
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ContextualTheme {
                val viewModel: MainViewModel = hiltViewModel()
                MainScreenContent(viewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // 清理资源
    }
}

/**
 * 预览组件
 */
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    ContextualTheme {
        // 预览用的占位内容
        androidx.compose.material3.Surface(
            modifier = androidx.compose.ui.Modifier.fillMaxSize(),
            color = androidx.compose.material3.MaterialTheme.colorScheme.background
        ) {
            androidx.compose.material3.Text("Contextual App Preview")
        }
    }
}