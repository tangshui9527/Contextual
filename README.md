# Contextual - 中级英语学习App

一个创新的安卓应用程序，专为中级英语学习者（B1/B2级别）设计，帮助用户通过拍照识别英文文本并提供纯英文的上下文释义。

## 🎯 项目特色

- **纯英文学习**: 避免中文翻译，培养英语思维
- **智能OCR**: 实时识别图片中的英文文本
- **划线选词**: 直观的手指划线选择单词方式
- **上下文理解**: 提供单词在具体语境中的解释
- **AI驱动**: 基于大型语言模型的智能释义

## 📱 核心功能

### 1. 拍照识别
- 使用Google ML Kit进行高精度OCR识别
- 支持实时相机预览和相册图片
- 返回文本及其精确位置信息

### 2. 划线选词
- 手指在图片上划线选择单词
- 智能映射到OCR识别的文本元素
- 支持快速选择多个单词

### 3. 上下文提取
- 自动提取包含选中文本的完整句子
- 智能的句子边界检测算法
- 相关性匹配最合适的上下文

### 4. AI释义
- 调用大型语言模型提供英文解释
- 简洁明了的1-2句释义
- 适合中级学习者的语言难度

## 🛠 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **OCR引擎**: Google ML Kit Text Recognition v2
- **AI集成**: Gemini API / OpenAI GPT-4
- **架构**: MVVM + Repository
- **依赖注入**: Hilt
- **状态管理**: Kotlin Flow + LiveData

## 📁 项目结构

```
app/
├── data/           # 数据层
│   ├── local/      # 本地数据
│   ├── remote/     # 网络数据
│   └── repository/ # 数据仓库
├── domain/         # 业务逻辑层
├── ui/            # UI层
│   ├── components/ # 可复用组件
│   ├── screens/    # 页面
│   └── theme/      # 主题
├── util/          # 工具类
└── di/            # 依赖注入
```

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog | 2023.1.1
- Android SDK 34
- Kotlin 1.9.0
- Gradle 8.2.0

### 构建项目
```bash
# 克隆项目
git clone <repository-url>
cd Contextual

# 构建项目
./gradlew assembleDebug
```

### 运行项目
在Android Studio中打开项目，点击Run按钮或使用以下命令：
```bash
./gradlew installDebug
```

## 📋 开发指南

### 添加新功能
1. 在`domain`层添加业务逻辑
2. 在`data`层添加数据源
3. 在`ui`层添加界面组件
4. 更新`ViewModel`处理状态

### 测试
```bash
# 运行单元测试
./gradlew test

# 运行Android测试
./gradlew connectedAndroidTest
```

## 🤝 贡献

欢迎提交Issue和Pull Request！

## 📄 许可证

本项目采用MIT许可证 - 查看[LICENSE](LICENSE)文件了解详情。

## 📞 联系方式

如有问题或建议，请创建Issue或联系开发团队。