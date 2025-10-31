package com.example.contextual.data.model

/**
 * AI释义请求的数据模型
 */
data class DefinitionRequest(
    val context: String,
    val targetWord: String,
    val language: String = "en"
)

/**
 * AI释义响应的数据模型
 */
data class DefinitionResponse(
    val definition: String,
    val confidence: Float = 0.0f,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * AI释义配置
 */
data class AiDefinitionConfig(
    val apiEndpoint: String = "https://api.gemini.com/v1/chat",
    val apiKey: String = "",
    val model: String = "gemini-2.5-flash",
    val maxTokens: Int = 100,
    val temperature: Float = 0.3f
)