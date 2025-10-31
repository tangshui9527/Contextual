#!/bin/sh

# Gradle Wrapper Script
# This script will download and setup Gradle if needed

# Check if gradle wrapper exists
if [ ! -f "gradle/wrapper/gradle-wrapper.jar" ]; then
    echo "Downloading Gradle Wrapper..."
    mkdir -p gradle/wrapper

    # Download Gradle Wrapper
    if command -v curl >/dev/null 2>&1; then
        curl -L -o gradle/wrapper/gradle-wrapper.jar "https://services.gradle.org/distributions/gradle-8.2.0-bin.zip"
    elif command -v wget >/dev/null 2>&1; then
        wget -O gradle/wrapper/gradle-wrapper.jar "https://services.gradle.org/distributions/gradle-8.2.0-bin.zip"
    else
        echo "Error: Cannot download Gradle. Please install curl or wget."
        exit 1
    fi
fi

# Execute Gradle
java -jar gradle/wrapper/gradle-wrapper.jar "$@"