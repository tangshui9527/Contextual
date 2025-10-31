package com.example.contextual.util

import android.content.Context
import android.content.SharedPreferences
import com.example.contextual.data.model.ApiConfig
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 首选项工具类
 * 用于持久化存储API配置和其他设置
 */
class PreferenceUtils private constructor(context: Context) {

    companion object {
        private const val PREF_NAME = "contextual_preferences"
        private const val KEY_API_CONFIG = "api_config"
        private const val KEY_IS_FIRST_LAUNCH = "is_first_launch"

        @Volatile
        private var instance: PreferenceUtils? = null

        fun getInstance(context: Context): PreferenceUtils {
            return instance ?: synchronized(this) {
                instance ?: PreferenceUtils(context.applicationContext).also { instance = it }
            }
        }
    }

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /**
     * 保存API配置
     */
    fun saveApiConfig(config: ApiConfig) {
        val json = Gson().toJson(config)
        sharedPreferences.edit()
            .putString(KEY_API_CONFIG, json)
            .apply()
    }

    /**
     * 获取API配置
     */
    fun getApiConfig(): ApiConfig {
        val json = sharedPreferences.getString(KEY_API_CONFIG, null)
        return if (json != null) {
            try {
                Gson().fromJson(json, ApiConfig::class.java)
            } catch (e: Exception) {
                // 如果解析失败，返回默认配置
                ApiConfig()
            }
        } else {
            ApiConfig() // 返回默认配置
        }
    }

    /**
     * 清除API配置
     */
    fun clearApiConfig() {
        sharedPreferences.edit()
            .remove(KEY_API_CONFIG)
            .apply()
    }

    /**
     * 检查是否为首次启动
     */
    fun isFirstLaunch(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_FIRST_LAUNCH, true)
    }

    /**
     * 标记为非首次启动
     */
    fun markAsNotFirstLaunch() {
        sharedPreferences.edit()
            .putBoolean(KEY_IS_FIRST_LAUNCH, false)
            .apply()
    }

    /**
     * 保存字符串值
     */
    fun saveString(key: String, value: String) {
        sharedPreferences.edit()
            .putString(key, value)
            .apply()
    }

    /**
     * 获取字符串值
     */
    fun getString(key: String, defaultValue: String = ""): String {
        return sharedPreferences.getString(key, defaultValue) ?: defaultValue
    }

    /**
     * 保存布尔值
     */
    fun saveBoolean(key: String, value: Boolean) {
        sharedPreferences.edit()
            .putBoolean(key, value)
            .apply()
    }

    /**
     * 获取布尔值
     */
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue)
    }

    /**
     * 保存整数值
     */
    fun saveInt(key: String, value: Int) {
        sharedPreferences.edit()
            .putInt(key, value)
            .apply()
    }

    /**
     * 获取整数值
     */
    fun getInt(key: String, defaultValue: Int = 0): Int {
        return sharedPreferences.getInt(key, defaultValue)
    }

    /**
     * 获取API配置状态描述
     */
    fun getApiConfigStatus(): String {
        val config = getApiConfig()
        val isConfigured = config.apiKey.isNotBlank() && config.baseUrl.isNotBlank()
        return if (isConfigured) "Configured" else "Not configured"
    }
}