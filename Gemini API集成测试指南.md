# Gemini API集成测试指南

## 概述

本文档说明如何测试Contextual App中Gemini API的集成。包括单元测试、集成测试和手动测试的步骤。

## 测试环境设置

### 1. 获取Gemini API Key

1. 访问 [Google AI Studio](https://makersuite.google.com/)
2. 创建新项目或选择现有项目
3. 导航到 "API keys" 部分
4. 创建新的API Key
5. 复制API Key用于测试

### 2. 配置测试环境

在应用设置中输入你的API Key：

1. 运行应用
2. 点击右上角的设置按钮
3. 进入 "Gemini API Configuration"
4. 输入你的API Key和相关配置
5. 保存配置

## 测试用例

### 1. API配置测试

**测试目标**: 验证API配置界面和持久化功能

**测试步骤**:
1. 进入设置界面
2. 点击 "Gemini API Configuration"
3. 输入有效的API Key
4. 保存配置
5. 退出应用并重新打开
6. 验证配置是否被正确保存

**预期结果**:
- 配置成功保存
- 重新打开应用后配置仍然存在
- 设置界面显示 "API configured successfully"

### 2. API连接测试

**测试目标**: 验证与Gemini API的连接是否正常

**测试步骤**:
1. 在API配置界面点击 "Test API Connection"
2. 等待测试结果

**预期结果**:
- 显示测试成功或失败信息
- 成功时应显示正向响应
- 失败时应显示具体的错误信息

### 3. 单词释义功能测试

**测试目标**: 验证从拍照到获取单词释义的完整流程

**测试步骤**:
1. 拍照或选择包含英文文本的图片
2. 等待OCR识别完成
3. 用手指划线选择一个单词
4. 等待AI释义生成
5. 验证释义的准确性和语言质量

**测试用例**:

| 上下文句子 | 目标单词 | 预期释义类型 |
|-----------|----------|-------------|
| "The dilapidated building was an eyesore." | dilapidated | 老旧破损的状态描述 |
| "He was ambivalent about the job offer." | ambivalent | 矛盾心理的描述 |
| "The contextual meaning is important." | contextual | 与上下文相关的描述 |

**预期结果**:
- 释义为纯英文，无中文翻译
- 释义简洁明了（1-2句话）
- 使用中级英语水平的词汇
- 与上下文相关

### 4. 错误处理测试

**测试目标**: 验证各种错误场景的处理

**测试场景**:

1. **无API Key**
   - 不配置API Key
   - 尝试获取单词释义
   - 预期：显示配置提示

2. **无效API Key**
   - 输入错误的API Key
   - 尝试获取释义
   - 预期：显示API错误信息

3. **网络连接失败**
   - 断开网络连接
   - 尝试获取释义
   - 预期：显示网络错误信息

### 5. 性能测试

**测试目标**: 验证API响应时间和应用性能

**测试指标**:
- OCR识别时间：< 3秒
- API响应时间：< 5秒
- 释义显示时间：< 8秒

## 单元测试

### 运行单元测试

```bash
./gradlew test
```

### 测试覆盖范围

1. **AiDefinitionRepositoryTest**
   - API配置状态检查
   - 请求构建逻辑
   - 响应解析逻辑
   - 错误处理机制

2. **GeminiApiClientTest**
   - API配置验证
   - 客户端创建
   - 请求拦截器

### 测试报告

运行测试后查看报告：
```bash
# 生成测试报告
./gradlew test --info

# 查看报告位置
open app/build/reports/tests/test/index.html
```

## 集成测试

### 运行Android测试

```bash
# 连接设备或启动模拟器
./gradlew connectedAndroidTest
```

### 测试场景

1. **端到端流程测试**
   - 相机权限处理
   - 图片拍摄和处理
   - OCR识别
   - 单词选择
   - API调用
   - 结果显示

2. **UI测试**
   - 设置界面导航
   - API配置表单
   - 错误提示显示
   - 加载状态显示

## 调试技巧

### 1. 启用网络日志

在开发版本中，网络请求日志会自动启用，可以在Logcat中查看：

```
OkHttp: --> POST https://api.gemini.com/v1/chat
OkHttp: Content-Type: application/json
OkHttp: Authorization: Bearer YOUR_API_KEY
```

### 2. 检查API响应

在调试模式下，完整的API响应会显示在日志中，包括：
- 响应状态码
- 返回的文本内容
- Token使用情况
- 响应时间

### 3. 配置验证

使用以下代码检查当前配置：

```kotlin
val config = preferenceUtils.getApiConfig()
Log.d("API_CONFIG", "API Key: ${config.apiKey.take(5)}...")
Log.d("API_CONFIG", "Base URL: ${config.baseUrl}")
Log.d("API_CONFIG", "Model: ${config.model}")
```

## 常见问题排查

### 1. API Key无效

**症状**: 401错误，"Invalid API key"

**解决**:
- 检查API Key是否正确复制
- 确认API Key未过期
- 重新生成API Key

### 2. 配额超限

**症状**: 429错误，"Rate limit exceeded"

**解决**:
- 检查Google AI Studio中的使用配额
- 等待配额重置
- 考虑升级配额

### 3. 网络连接问题

**症状**: 网络超时或连接失败

**解决**:
- 检查设备网络连接
- 确认防火墙未阻止请求
- 尝试切换网络

### 4. 解析错误

**症状**: "Failed to parse response"

**解决**:
- 检查API响应格式
- 确认返回的是有效JSON
- 查看具体的错误信息

## 测试清单

- [ ] API配置界面功能正常
- [ ] API Key持久化存储正确
- [ ] API连接测试通过
- [ ] OCR识别功能正常
- [ ] 单词选择功能正常
- [ ] 释义生成功能正常
- [ ] 错误处理机制完善
- [ ] 用户界面响应良好
- [ ] 网络请求正常
- [ ] 单元测试通过率 > 80%
- [ ] 集成测试通过

## 性能优化建议

1. **缓存机制**: 考虑缓存常见单词的释义
2. **请求优化**: 合并多个单词的请求
3. **错误重试**: 实现智能的错误重试机制
4. **离线支持**: 提供离线词典作为备选

## 安全注意事项

1. **API Key保护**: 确保API Key不被硬编码在代码中
2. **数据加密**: 敏感数据的加密存储
3. **网络安全**: 使用HTTPS连接
4. **权限最小化**: 只请求必要的权限

通过以上测试，确保Gemini API集成的稳定性和可靠性，为用户提供优质的英语学习体验。