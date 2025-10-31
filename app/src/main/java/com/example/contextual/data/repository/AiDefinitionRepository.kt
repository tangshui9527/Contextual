package com.example.contextual.data.repository

import com.example.contextual.data.model.DefinitionRequest
import com.example.contextual.data.model.DefinitionResponse
import com.example.contextual.data.model.GeminiChatRequest
import com.example.contextual.data.model.GeminiChatResponse
import com.example.contextual.data.model.Message
import com.example.contextual.data.remote.GeminiApiClient
import com.example.contextual.util.PreferenceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.example.contextual.data.prompt.PromptConfig

/**
 * AI释义仓库
 * 负责调用Gemini API获取英文释义
 */
class AiDefinitionRepository @Inject constructor(
    private val geminiApiClient: GeminiApiClient,
    private val preferenceUtils: PreferenceUtils
) {

    // 系统提示词集中在 PromptConfig

    /**
     * 获取单词的英文释义
     */
    suspend fun getDefinition(request: DefinitionRequest): DefinitionResponse {
        return withContext(Dispatchers.IO) {
            try {
                // 检查是否有有效的API配置
                if (!geminiApiClient.isConfigValid()) {
                    return@withContext DefinitionResponse(
                        definition = "Please configure your Gemini API key first in Settings.",
                        confidence = 0.0f
                    )
                }

                // 构建Gemini API请求
                val geminiRequest = buildGeminiRequest(request)

                // 调用Gemini API
                val response = geminiApiClient.sendChatRequest(geminiRequest)

                // 解析响应
                parseGeminiResponse(response)

            } catch (e: Exception) {
                // 错误处理
                DefinitionResponse(
                    definition = "Unable to get definition. Error: ${e.message}",
                    confidence = 0.0f
                )
            }
        }
    }

    /**
     * 构建Gemini API请求
     */
    private fun buildGeminiRequest(request: DefinitionRequest): GeminiChatRequest {
        val messages = listOf(
            Message("system", PromptConfig.SYSTEM_PROMPT),
            Message("user", """
                Context: ${request.context}
                Target Word/Phrase: ${request.targetWord}
            """.trimIndent())
        )

        val config = preferenceUtils.getApiConfig()

        return GeminiChatRequest(
            model = config.model,
            messages = messages,
            maxTokens = config.maxTokens,
            temperature = config.temperature
        )
    }

    /**
     * 解析Gemini API响应
     */
    private fun parseGeminiResponse(response: GeminiChatResponse): DefinitionResponse {
        return try {
            // 检查是否有错误
            response.error?.let { error ->
                return DefinitionResponse(
                    definition = "API Error: ${error.message ?: "Unknown error"}",
                    confidence = 0.0f
                )
            }

            // 获取第一个选择的响应
            val choice = response.choices.firstOrNull()
                ?: throw Exception("No response choices received")

            val definition = choice.message.content.trim()

            // 计算置信度（这里可以基于usage信息或其他指标）
            val confidence = calculateConfidence(response)

            DefinitionResponse(
                definition = definition,
                confidence = confidence
            )
        } catch (e: Exception) {
            DefinitionResponse(
                definition = "Failed to parse response: ${e.message}",
                confidence = 0.0f
            )
        }
    }

    /**
     * 计算响应置信度
     * 可以基于usage、模型输出质量等指标
     */
    private fun calculateConfidence(response: GeminiChatResponse): Float {
        return try {
            // 基于usage信息计算置信度
            val usage = response.usage ?: return 0.8f

            // 如果使用了合理的token数量，给予较高置信度
            when {
                usage.totalTokens < 50 -> 0.9f
                usage.totalTokens < 100 -> 0.8f
                usage.totalTokens < 200 -> 0.7f
                else -> 0.6f
            }
        } catch (e: Exception) {
            0.8f // 默认置信度
        }
    }

    /**
     * 测试API连接
     */
    suspend fun testApiConnection(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (!geminiApiClient.isConfigValid()) {
                    return@withContext false
                }

                val testRequest = DefinitionRequest(
                    context = "This is a test sentence for API connection.",
                    targetWord = "test"
                )

                val response = getDefinition(testRequest)
                response.definition.isNotBlank() && !response.definition.contains("Error")
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * 获取API配置状态
     */
    fun getApiConfigStatus(): String {
        val config = preferenceUtils.getApiConfig()
        return when {
            config.apiKey.isBlank() -> "No API key configured"
            config.baseUrl.isBlank() -> "No base URL configured"
            else -> "API configured successfully"
        }
    }
}