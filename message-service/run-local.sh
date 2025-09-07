#!/bin/bash

echo "🚀 Starting Message Service locally..."
echo "📍 Current directory: $(pwd)"

# Check if we're in the message-service directory
if [[ ! -f "pom.xml" ]] || [[ ! -d "src" ]]; then
    echo "❌ Please run this script from the message-service directory"
    echo "💡 Try: cd message-service && ./run-local.sh"
    exit 1
fi

# Set the active profile to local
export SPRING_PROFILES_ACTIVE=local

echo ""
echo "🔧 Running with local profile (connects to localhost services)"
echo "📊 Service will be available at: http://localhost:8083"
echo "🐞 Perfect for debugging with your IDE!"
echo ""

# Run the application
./mvnw spring-boot:run
