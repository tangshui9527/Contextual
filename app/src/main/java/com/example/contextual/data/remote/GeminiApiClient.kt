package com.example.contextual.data.remote

import com.example.contextual.data.model.ApiConfig
import com.example.contextual.data.model.GeminiChatRequest
import com.example.contextual.data.model.GeminiChatResponse
import com.example.contextual.util.PreferenceUtils
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.google.gson.JsonParser
import java.util.concurrent.TimeUnit
import com.example.contextual.data.model.ApiProvider
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gemini API客户端
 * 负责管理API连接和请求
 */
@Singleton
class GeminiApiClient @Inject constructor(
    private val preferenceUtils: PreferenceUtils
) {

    private var apiService: GeminiApiService? = null
    private var currentConfig: ApiConfig? = null

    /**
     * 创建或获取API服务实例
     */
    fun getApiService(): GeminiApiService {
        val config = getCurrentConfig()

        // 如果配置改变或服务不存在，重新创建
        if (apiService == null || currentConfig != config) {
            currentConfig = config
            apiService = createRetrofit(config).create(GeminiApiService::class.java)
        }

        return apiService!!
    }

    /**
     * 获取当前配置
     */
    private fun getCurrentConfig(): ApiConfig {
        return preferenceUtils.getApiConfig()
    }

    /**
     * 创建Retrofit实例
     */
    private fun createRetrofit(config: ApiConfig): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val requestWithApiKey = originalRequest.newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .apply {
                        when (config.provider) {
                            ApiProvider.GOOGLE -> header("x-goog-api-key", config.apiKey)
                            ApiProvider.OPENROUTER -> header("Authorization", "Bearer ${config.apiKey}")
                        }
                    }
                    .build()
                chain.proceed(requestWithApiKey)
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()

        val baseUrl = config.baseUrl.trimEnd('/') + "/"
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * 更新API配置
     */
    fun updateConfig(config: ApiConfig) {
        preferenceUtils.saveApiConfig(config)
        // 清除缓存的服务实例，下次调用时会重新创建
        apiService = null
    }

    /**
     * 检查API配置是否有效
     */
    fun isConfigValid(): Boolean {
        val config = getCurrentConfig()
        return config.apiKey.isNotBlank() && config.baseUrl.isNotBlank()
    }

    /**
     * 发送聊天请求
     */
    suspend fun sendChatRequest(request: GeminiChatRequest): GeminiChatResponse {
        if (!isConfigValid()) {
            throw IllegalStateException("API configuration is not valid. Please set your API key first.")
        }
        val config = getCurrentConfig()

        return if (config.provider == ApiProvider.GOOGLE) {
            // 适配Google Generative Language API
            val fullUrl = buildGenerateContentUrl(config)
            val body = buildGenerateContentBody(request, config)
            val response = getApiService().postJson(fullUrl, body)
            if (!response.isSuccessful) {
                throw Exception("API request failed: ${response.code()}")
            }
            val respText = response.body()?.string() ?: throw Exception("Empty response body")
            transformGoogleResponseToChat(respText)
        } else {
            // 兼容现有Chat Completions风格
            val response = getApiService().chatCompletion("chat/completions", request)
            if (!response.isSuccessful) {
                throw Exception("API request failed: ${response.code()}")
            }
            response.body() ?: throw Exception("Empty response body")
        }
    }

    private fun buildGenerateContentUrl(config: ApiConfig): String {
        val base = config.baseUrl.trimEnd('/')
        return "$base/models/${config.model}:generateContent?key=${config.apiKey}"
    }

    private fun buildGenerateContentBody(
        request: GeminiChatRequest,
        config: ApiConfig
    ): Map<String, Any> {
        val systemText = request.messages.firstOrNull { it.role == "system" }?.content ?: ""
        val userText = request.messages.firstOrNull { it.role == "user" }?.content ?: ""
        val combined = buildString {
            if (systemText.isNotBlank()) {
                append("System Instruction:\n")
                append(systemText)
                append("\n\n")
            }
            append(userText)
        }

        return mapOf(
            "contents" to listOf(
                mapOf(
                    "role" to "user",
                    "parts" to listOf(mapOf("text" to combined))
                )
            ),
            "generationConfig" to mapOf(
                "temperature" to config.temperature,
                "maxOutputTokens" to config.maxTokens
            )
        )
    }

    private fun transformGoogleResponseToChat(respText: String): GeminiChatResponse {
        val json = JsonParser.parseString(respText).asJsonObject
        val candidates = json.getAsJsonArray("candidates")
        val first = candidates?.firstOrNull()?.asJsonObject
        val content = first?.getAsJsonObject("content")
        val parts = content?.getAsJsonArray("parts")
        val text = parts?.firstOrNull()?.asJsonObject?.get("text")?.asString ?: ""

        val message = com.example.contextual.data.model.Message(role = "assistant", content = text)
        val choice = com.example.contextual.data.model.Choice(index = 0, message = message, finishReason = null)
        return com.example.contextual.data.model.GeminiChatResponse(
            choices = listOf(choice)
        )
    }
}