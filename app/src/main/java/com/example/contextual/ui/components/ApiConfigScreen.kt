package com.example.contextual.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contextual.data.model.ApiConfig
import com.example.contextual.data.model.ApiProvider
import com.example.contextual.data.model.GeminiChatRequest
import com.example.contextual.data.model.Message
import com.example.contextual.data.remote.GeminiApiClient
import com.example.contextual.util.PreferenceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * API配置界面组件
 * 允许用户输入和管理Gemini API配置
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiConfigScreen(
    modifier: Modifier = Modifier,
    onConfigSaved: () -> Unit = {},
    onConfigCleared: () -> Unit = {}
) {
    var config by remember { mutableStateOf(ApiConfig()) }
    var isLoading by remember { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }
    var isApiKeyVisible by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<String>("") }
    var isValidConfig by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { PreferenceUtils.getInstance(context) }
    val scope = rememberCoroutineScope()

    // 初始化配置
    LaunchedEffect(Unit) {
        // 从偏好存储加载已保存的配置
        config = prefs.getApiConfig()
        isValidConfig = config.apiKey.isNotBlank() && config.baseUrl.isNotBlank()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 标题
        Text(
            text = "Gemini API Configuration",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // API Key输入
        OutlinedTextField(
            value = config.apiKey,
            onValueChange = { config = config.copy(apiKey = it) },
            label = { Text("API Key") },
            placeholder = { Text("Enter your Gemini API key") },
            visualTransformation = if (isApiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { isApiKeyVisible = !isApiKeyVisible }) {
                    Icon(
                        imageVector = if (isApiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (isApiKeyVisible) "Hide API key" else "Show API key"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(Icons.Default.Key, contentDescription = null)
            }
        )

        // 提供商选择
        Text(
            text = "API 提供商",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = config.provider == ApiProvider.GOOGLE,
                onClick = {
                    config = config.copy(
                        provider = ApiProvider.GOOGLE,
                        baseUrl = "https://generativelanguage.googleapis.com/v1beta",
                        model = "gemini-2.5-flash"
                    )
                },
                label = { Text("Google Gemini") },
                leadingIcon = { Icon(Icons.Default.Public, contentDescription = null) }
            )
            FilterChip(
                selected = config.provider == ApiProvider.OPENROUTER,
                onClick = {
                    config = config.copy(
                        provider = ApiProvider.OPENROUTER,
                        baseUrl = "https://openrouter.ai/api/v1",
                        model = "google/gemini-2.5-flash"
                    )
                },
                label = { Text("OpenRouter") },
                leadingIcon = { Icon(Icons.Default.Public, contentDescription = null) }
            )
        }

        // Base URL输入
        OutlinedTextField(
            value = config.baseUrl,
            onValueChange = { config = config.copy(baseUrl = it) },
            label = { Text("Base URL") },
            placeholder = {
                val placeholder = when (config.provider) {
                    ApiProvider.GOOGLE -> "https://generativelanguage.googleapis.com/v1beta"
                    ApiProvider.OPENROUTER -> "https://openrouter.ai/api/v1"
                }
                Text(placeholder)
            },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(Icons.Default.Link, contentDescription = null)
            }
        )

        // 模型选择
        OutlinedTextField(
            value = config.model,
            onValueChange = { config = config.copy(model = it) },
            label = { Text("Model") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(Icons.Default.SmartToy, contentDescription = null)
            }
        )

        // 参数配置
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Max Tokens
            OutlinedTextField(
                value = config.maxTokens.toString(),
                onValueChange = {
                    val value = it.toIntOrNull() ?: 100
                    config = config.copy(maxTokens = value)
                },
                label = { Text("Max Tokens") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                ),
                modifier = Modifier.weight(1f)
            )

            // Temperature
            OutlinedTextField(
                value = config.temperature.toString(),
                onValueChange = {
                    val value = it.toFloatOrNull() ?: 0.3f
                    config = config.copy(temperature = value)
                },
                label = { Text("Temperature") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // 操作按钮
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 保存配置按钮
            Button(
                onClick = {
                    isLoading = true
                    // 保存配置到SharedPreferences
                    prefs.saveApiConfig(config)
                    isValidConfig = config.apiKey.isNotBlank() && config.baseUrl.isNotBlank()
                    testResult = if (isValidConfig) {
                        "Configuration saved successfully."
                    } else {
                        "Configuration saved, but API Key/Base URL is missing."
                    }
                    isLoading = false
                    onConfigSaved()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = config.apiKey.isNotBlank() && config.baseUrl.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Saving...")
                } else {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save Configuration")
                }
            }

            // 测试连接按钮
            OutlinedButton(
                onClick = {
                    // 保存当前表单到客户端配置并测试连接
                    isTesting = true
                    testResult = ""
                    val client = GeminiApiClient(prefs)
                    client.updateConfig(config)
                    scope.launch {
                        try {
                            val req = GeminiChatRequest(
                                model = config.model,
                                messages = listOf(
                                    Message("user", "ping")
                                ),
                                maxTokens = 16,
                                temperature = 0.1f
                            )
                            val resp = withContext(Dispatchers.IO) { client.sendChatRequest(req) }
                            val text = resp.choices.firstOrNull()?.message?.content ?: ""
                            isValidConfig = text.isNotBlank() || resp.choices.isNotEmpty()
                            testResult = if (isValidConfig) {
                                val preview = text.take(120)
                                "Connection OK. Model: ${config.model}. Response: ${preview.ifBlank { "<no text>" }}"
                            } else {
                                "Connected but got empty response from model."
                            }
                        } catch (e: Exception) {
                            isValidConfig = false
                            testResult = "Test failed: ${e.message}"
                        } finally {
                            isTesting = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = config.apiKey.isNotBlank() && !isTesting
            ) {
                if (isTesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Testing...")
                } else {
                    Icon(Icons.Default.NetworkCheck, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Test API Connection")
                }
            }

            // 清除配置按钮
            OutlinedButton(
                onClick = {
                    config = ApiConfig()
                    prefs.saveApiConfig(config)
                    isValidConfig = false
                    testResult = "Configuration cleared."
                    onConfigCleared()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Clear Configuration")
            }
        }

        // 测试结果显示
        if (testResult.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isValidConfig) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    } else {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = if (isValidConfig) "Test Result" else "Test Failed",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isValidConfig) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = testResult,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 提示信息
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "API Key 获取指南:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Google Gemini:\n" +
                            "1. https://makersuite.google.com/\n" +
                            "2. 创建项目或选择已有项目\n" +
                            "3. 前往 API keys\n" +
                            "4. 创建新 API key\n" +
                            "5. 复制 key 并粘贴到上方\n\n" +
                            "OpenRouter:\n" +
                            "1. https://openrouter.ai/\n" +
                            "2. 登录并前往 Dashboard 获取 API Key\n" +
                            "3. 使用 Base URL https://openrouter.ai/api/v1\n" +
                            "4. 模型名使用 openrouter 支持的格式，如 google/gemini-2.5-flash",
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

/**
 * 测试API连接
 */
private fun testApiConnection(config: ApiConfig) {
    // 这里应该实现实际的API测试逻辑
    // 由于我们不能实际调用外部API，这里只是模拟
}