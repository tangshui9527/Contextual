# Contextual - English Learning App for Intermediate Learners

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg)](https://developer.android.com/jetpack/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**Contextual** is an innovative Android application designed for intermediate English learners (B1/B2 level). It helps users learn English through camera-based text recognition, providing English-only contextual definitions.

---

## 🎯 Features

- **English-Only Learning**: Avoid Chinese translations, develop English thinking
- **Smart OCR**: Real-time English text recognition from images
- **Gesture Selection**: Intuitive finger-swipe word selection
- **Context Understanding**: Provides definitions based on specific context
- **AI-Powered**: Intelligent definitions powered by Large Language Models

## 📱 Core Functionality

### 1. Camera Recognition
- High-precision OCR using Google ML Kit
- Real-time camera preview and gallery image support
- Returns text with precise position information

### 2. Swipe Word Selection
- Select words by swiping on the image
- Intelligent mapping to OCR-recognized text elements
- Support for quick selection of multiple words

### 3. Context Extraction
- Automatically extracts complete sentences containing selected words
- Smart sentence boundary detection algorithm
- Matches the most relevant context

### 4. AI Definitions
- English explanations powered by LLM (Gemini/GPT)
- Concise 1-2 sentence definitions
- Language difficulty suitable for intermediate learners

## 🛠 Tech Stack

| Category | Technology |
|----------|------------|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose |
| **OCR Engine** | Google ML Kit Text Recognition v2 |
| **AI Integration** | Gemini API / OpenAI GPT-4 |
| **Architecture** | MVVM + Repository |
| **Dependency Injection** | Hilt |
| **State Management** | Kotlin Flow + LiveData |
| **Build System** | Gradle 8.2.0 |

## 📁 Project Structure

```
app/
├── data/           # Data Layer
│   ├── local/      # Local data sources
│   ├── remote/     # Remote data sources
│   └── repository/ # Repositories
├── domain/         # Business Logic Layer
├── ui/             # UI Layer
│   ├── components/ # Reusable Compose components
│   ├── screens/    # App screens
│   └── theme/      # App theming
├── util/           # Utility classes
└── di/             # Dependency Injection modules
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog | 2023.1.1 or later
- Android SDK 34
- Kotlin 1.9.0
- JDK 17

### Build Instructions

```bash
# Clone the repository
git clone <repository-url>
cd Contextual

# Build debug APK
./gradlew assembleDebug

# Run tests
./gradlew test
```

### Run on Device

1. Open the project in Android Studio
2. Connect an Android device or start an emulator
3. Click the Run button or execute:

```bash
./gradlew installDebug
```

### Configuration

Before running, configure your API key:
1. Open the app and navigate to Settings
2. Enter your Gemini API key
3. The key is saved locally and never committed to Git

## 📋 Development Workflow

### Adding New Features
1. Add business logic in `domain` layer
2. Add data sources in `data` layer
3. Add UI components in `ui` layer
4. Update `ViewModel` for state handling

### Running Tests
```bash
# Unit tests (JVM)
./gradlew test

# Instrumentation tests (requires device)
./gradlew connectedAndroidTest

# Lint check
./gradlew lint
```

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

Please read [AGENTS.md](AGENTS.md) for development guidelines.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Contact

- Create an issue for bugs or feature requests
- Contact the development team for questions

---

## 中文说明

**Contextual** 是一款创新的 Android 应用程序，专为中级英语学习者（B1/B2 级别）设计。它通过拍照识别英文文本，提供纯英文的上下文释义，帮助用户培养英语思维。

### 主要特色
- ✅ 纯英文学习环境，避免中文翻译
- ✅ 智能 OCR 识别图片中的英文
- ✅ 直观的划线选词功能
- ✅ 基于上下文的智能释义
- ✅ AI 驱动的简洁解释

### 快速开始
1. 在 Android Studio 中打开项目
2. 在设置中配置 Gemini API 密钥
3. 运行应用到设备或模拟器

详细文档请查看本 README 的英文部分。
