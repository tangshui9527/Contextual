#!/bin/bash

# Contextual App 项目验证脚本
# 检查项目结构和基本配置

echo "🔍 Contextual App 项目验证"
echo "=============================="

# 检查基本文件
echo "📁 检查项目文件结构..."

files_to_check=(
    "build.gradle.kts"
    "settings.gradle.kts"
    "gradle.properties"
    "app/build.gradle.kts"
    "app/src/main/AndroidManifest.xml"
    "app/src/main/java/com/example/contextual/MainActivity.kt"
    "app/src/main/java/com/example/contextual/ContextualApp.kt"
)

missing_files=()
for file in "${files_to_check[@]}"; do
    if [ -f "$file" ]; then
        echo "  ✅ $file"
    else
        echo "  ❌ $file (缺失)"
        missing_files+=("$file")
    fi
done

# 检查源代码文件
echo ""
echo "📄 检查源代码文件..."

source_files=(
    "app/src/main/java/com/example/contextual/data/model/"
    "app/src/main/java/com/example/contextual/data/repository/"
    "app/src/main/java/com/example/contextual/ui/screens/"
    "app/src/main/java/com/example/contextual/ui/components/"
    "app/src/main/java/com/example/contextual/util/"
    "app/src/main/java/com/example/contextual/data/remote/"
)

for dir in "${source_files[@]}"; do
    if [ -d "$dir" ]; then
        file_count=$(find "$dir" -name "*.kt" | wc -l)
        echo "  📁 $dir ($file_count 个文件)"
    else
        echo "  ❌ $dir (目录缺失)"
    fi
done

# 检查关键配置
echo ""
echo "⚙️ 检查配置文件..."

# 检查AndroidManifest.xml
if [ -f "app/src/main/AndroidManifest.xml" ]; then
    permissions=$(grep -c "uses-permission" app/src/main/AndroidManifest.xml)
    echo "  ✅ AndroidManifest.xml (包含 $permissions 个权限)"
else
    echo "  ❌ AndroidManifest.xml 缺失"
fi

# 检查build.gradle.kts
if [ -f "app/build.gradle.kts" ]; then
    dependencies_count=$(grep -c "implementation" app/build.gradle.kts)
    echo "  ✅ app/build.gradle.kts (包含 $dependencies_count 个依赖)"
else
    echo "  ❌ app/build.gradle.kts 缺失"
fi

# 检查Gemini API集成
echo ""
echo "🚀 Gemini API 集成检查..."

gemini_files=(
    "app/src/main/java/com/example/contextual/data/model/GeminiModels.kt"
    "app/src/main/java/com/example/contextual/data/remote/GeminiApiService.kt"
    "app/src/main/java/com/example/contextual/data/remote/GeminiApiClient.kt"
    "app/src/main/java/com/example/contextual/ui/components/ApiConfigScreen.kt"
    "app/src/main/java/com/example/contextual/ui/screens/SettingsScreen.kt"
)

gemini_missing=()
for file in "${gemini_files[@]}"; do
    if [ -f "$file" ]; then
        echo "  ✅ $file"
    else
        echo "  ❌ $file (缺失)"
        gemini_missing+=("$file")
    fi
done

# 总结
echo ""
echo "📊 项目状态总结"
echo "=================="

total_files=${#files_to_check[@]}
missing_count=${#missing_files[@]}
found_count=$((total_files - missing_count))

echo "📁 项目文件: $found_count/$total_files 已找到"
echo "🚀 Gemini API: $(( ${#gemini_files[@]} - ${#gemini_missing[@]} ))/${#gemini_files[@]} 已集成"

if [ $missing_count -eq 0 ] && [ ${#gemini_missing[@]} -eq 0 ]; then
    echo "🎉 项目结构完整，可以开始开发！"
    echo ""
    echo "下一步建议："
    echo "1. 在Android Studio中打开项目"
    echo "2. 同步Gradle依赖"
    echo "3. 运行应用测试功能"
    echo "4. 在设置中配置Gemini API Key"
else
    echo "⚠️  发现 $missing_count 个缺失文件，建议修复"
fi

echo ""
echo "📖 开发文档："
echo "- 主要功能：拍照识别 → 划线选词 → AI释义"
echo "- 技术栈：Kotlin + Jetpack Compose + Gemini API"
echo "- 核心特色：纯英文学习，无中文翻译"