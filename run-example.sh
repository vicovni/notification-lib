#!/bin/bash

echo "============================================================"
echo "  Notification Library - Running Quick Start Example"
echo "============================================================"
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven first."
    exit 1
fi

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17+ first."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java 17+ is required. Current version: $JAVA_VERSION"
    exit 1
fi

echo "✅ Maven found: $(mvn -version | head -1)"
echo "✅ Java found: $(java -version 2>&1 | head -1)"
echo ""

# Build the project
echo "📦 Building the project..."
mvn clean package -DskipTests -q

if [ $? -ne 0 ]; then
    echo "❌ Build failed. Please check the error messages above."
    exit 1
fi

echo "✅ Build successful"
echo ""

# Run the example
echo "🚀 Running QuickStartExample..."
echo ""

cd notification-lib-examples
mvn exec:java -Dexec.mainClass="com.example.notification.examples.QuickStartExample" -q

echo ""
echo "============================================================"
echo "  Example execution completed!"
echo "============================================================"
