package com.example.contextual

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * 主应用程序类
 * 使用Hilt进行依赖注入
 */
@HiltAndroidApp
class ContextualApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // 应用初始化配置
    }
}