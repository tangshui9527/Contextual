package com.example.contextual.data.remote

import com.example.contextual.data.model.ApiConfig
import com.example.contextual.data.model.GeminiChatRequest
import com.example.contextual.data.model.GeminiChatResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * Gemini API接口定义
 */
interface GeminiApiService {

    @POST
    suspend fun chatCompletion(
        @Url url: String = "chat",
        @Body request: GeminiChatRequest
    ): Response<GeminiChatResponse>

    // 通用POST方法，用于Google Generative Language API的动态URL与Map载荷
    @POST
    suspend fun postJson(
        @Url url: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<okhttp3.ResponseBody>

    companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/"
    }
}

/**
 * API配置管理器
 */
object ApiConfigManager {
    private var config: ApiConfig = ApiConfig()

    fun setConfig(apiConfig: ApiConfig) {
        config = apiConfig
    }

    fun getConfig(): ApiConfig = config

    fun getApiKey(): String = config.apiKey

    fun isApiKeyValid(): Boolean = config.apiKey.isNotBlank()

    fun getBaseUrl(): String = config.baseUrl
}