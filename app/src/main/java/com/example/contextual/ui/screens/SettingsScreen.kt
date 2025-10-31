package com.example.contextual.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contextual.ui.components.ApiConfigScreen
import com.example.contextual.util.PreferenceUtils

/**
 * 设置屏幕
 * 用户可以在这里配置API设置和其他选项
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onApiConfigSaved: () -> Unit = {}
) {
    var currentScreen by remember { mutableStateOf<SettingsScreenType>(SettingsScreenType.MAIN) }
    val preferenceUtils = PreferenceUtils.getInstance(
        androidx.compose.ui.platform.LocalContext.current
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (currentScreen) {
                            SettingsScreenType.MAIN -> "Settings"
                            SettingsScreenType.API_CONFIG -> "API Configuration"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentScreen == SettingsScreenType.MAIN) {
                            onBack()
                        } else {
                            currentScreen = SettingsScreenType.MAIN
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (currentScreen) {
            SettingsScreenType.MAIN -> {
                MainSettingsScreen(
                    modifier = modifier.padding(padding),
                    onApiConfigClick = { currentScreen = SettingsScreenType.API_CONFIG },
                    onApiConfigStatus = preferenceUtils.getApiConfigStatus()
                )
            }
            SettingsScreenType.API_CONFIG -> {
                ApiConfigScreen(
                    modifier = modifier.padding(padding),
                    onConfigSaved = {
                        onApiConfigSaved()
                        currentScreen = SettingsScreenType.MAIN
                    },
                    onConfigCleared = {
                        onApiConfigSaved()
                    }
                )
            }
        }
    }
}

/**
 * 主设置屏幕
 */
@Composable
fun MainSettingsScreen(
    modifier: Modifier = Modifier,
    onApiConfigClick: () -> Unit = {},
    onApiConfigStatus: String = ""
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 应用信息卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Contextual",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Version 1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // API配置设置
        SettingsItem(
            icon = Icons.Default.Api,
            title = "Gemini API Configuration",
            description = onApiConfigStatus,
            onClick = onApiConfigClick
        )

        // 关于应用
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
                    text = "About Contextual",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Contextual is an innovative English learning app designed for intermediate learners (B1/B2 level).\n\n" +
                            "Key Features:\n" +
                            "• Photo-based text recognition\n" +
                            "• Intuitive word selection\n" +
                            "• Contextual English explanations\n" +
                            "• AI-powered definitions\n\n" +
                            "This app helps you learn English by understanding words in their natural context, without relying on Chinese translations.",
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp
                )
            }
        }

        // 使用指南
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "How to Use",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "1. Take a photo of English text\n" +
                            "2. Draw a line over the words you want to learn\n" +
                            "3. Get instant English explanations\n" +
                            "4. Repeat and improve your vocabulary!",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/**
 * 设置项组件
 */
@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String = "",
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * 设置屏幕类型枚举
 */
enum class SettingsScreenType {
    MAIN,
    API_CONFIG
}