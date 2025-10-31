package com.example.contextual.data.model

import com.google.gson.annotations.SerializedName

/**
 * Gemini API请求数据模型
 */
data class GeminiChatRequest(
    @SerializedName("model") val model: String = "gemini-2.5-flash",
    @SerializedName("messages") val messages: List<Message>,
    @SerializedName("max_tokens") val maxTokens: Int = 100,
    @SerializedName("temperature") val temperature: Float = 0.3f,
    @SerializedName("top_p") val topP: Float = 1.0f,
    @SerializedName("stream") val stream: Boolean = false
)

/**
 * Gemini API消息模型
 */
data class Message(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

/**
 * Gemini API响应数据模型
 */
data class GeminiChatResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("object") val `object`: String? = null,
    @SerializedName("created") val created: Long? = null,
    @SerializedName("model") val model: String? = null,
    @SerializedName("choices") val choices: List<Choice> = emptyList(),
    @SerializedName("usage") val usage: Usage? = null,
    @SerializedName("error") val error: ApiError? = null
)

/**
 * Gemini API响应选择
 */
data class Choice(
    @SerializedName("index") val index: Int = 0,
    @SerializedName("message") val message: Message,
    @SerializedName("finish_reason") val finishReason: String? = null
)

/**
 * API使用量统计
 */
data class Usage(
    @SerializedName("prompt_tokens") val promptTokens: Int = 0,
    @SerializedName("completion_tokens") val completionTokens: Int = 0,
    @SerializedName("total_tokens") val totalTokens: Int = 0
)

/**
 * API错误信息
 */
data class ApiError(
    @SerializedName("message") val message: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("param") val param: String? = null,
    @SerializedName("code") val code: Int? = null
)

/**
 * API配置模型
 */
enum class ApiProvider {
    GOOGLE,
    OPENROUTER
}

data class ApiConfig(
    var apiKey: String = "",
    var baseUrl: String = "https://generativelanguage.googleapis.com/v1beta",
    var model: String = "gemini-2.5-flash",
    var maxTokens: Int = 100,
    var temperature: Float = 0.3f,
    var provider: ApiProvider = ApiProvider.GOOGLE
)