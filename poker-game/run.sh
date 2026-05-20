#!/bin/bash
# Texas Hold'em Poker - Build & Run Script
# Requirements: Java 17+, Maven 3.8+

echo "============================================"
echo "  Texas Hold'em Poker - Build & Run"
echo "============================================"

# Check Java version
java_version=$(java -version 2>&1 | head -1)
echo "Java: $java_version"

# Build
echo ""
echo "Building project..."
mvn clean compile -q

if [ $? -ne 0 ]; then
    echo "❌ Build failed. Check errors above."
    exit 1
fi

echo "✅ Build successful!"
echo ""
echo "Starting game..."
mvn javafx:run
