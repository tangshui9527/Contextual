package com.example.contextual.di

import android.content.Context
import com.example.contextual.data.remote.GeminiApiClient
import com.example.contextual.data.repository.AiDefinitionRepository
import com.example.contextual.data.repository.OcrRepository
import com.example.contextual.util.PreferenceUtils
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 数据层依赖注入模块
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideOcrRepository(): OcrRepository {
        return OcrRepository()
    }

    @Provides
    @Singleton
    fun providePreferenceUtils(@ApplicationContext context: Context): PreferenceUtils {
        return PreferenceUtils.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideAiDefinitionRepository(
        geminiApiClient: GeminiApiClient,
        preferenceUtils: PreferenceUtils
    ): AiDefinitionRepository {
        return AiDefinitionRepository(geminiApiClient, preferenceUtils)
    }

    @Provides
    @Singleton
    fun provideGeminiApiClient(preferenceUtils: PreferenceUtils): GeminiApiClient {
        return GeminiApiClient(preferenceUtils)
    }
}

/**
 * 网络配置模块
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): com.google.gson.Gson {
        return com.google.gson.GsonBuilder().create()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): okhttp3.OkHttpClient {
        return okhttp3.OkHttpClient.Builder()
            .addInterceptor(okhttp3.logging.HttpLoggingInterceptor().apply {
                level = okhttp3.logging.HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }
}