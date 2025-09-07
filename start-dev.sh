#!/bin/bash

echo "🚀 Starting INDChat development environment..."
echo "📦 Infrastructure services (Cassandra, Redis, Kafka) will run in Docker"
echo "🔧 Message service will run locally for debugging"

# Function to check if a service is running
check_service() {
    local service_name=$1
    local port=$2
    local host=${3:-localhost}

    if nc -z $host $port 2>/dev/null; then
        echo "✅ $service_name is running on $host:$port"
        return 0
    else
        echo "❌ $service_name is not running on $host:$port"
        return 1
    fi
}

# Start infrastructure services
echo ""
echo "🐳 Starting infrastructure services with Docker Compose..."
docker-compose -f docker-compose.dev.yml up -d

echo ""
echo "⏳ Waiting for services to be ready..."
sleep 10

# Check if services are running
echo ""
echo "🔍 Checking service status..."
check_service "Cassandra" 9042
check_service "Redis" 6379
check_service "Kafka" 9092
check_service "PostgreSQL" 5432
check_service "MinIO" 9000
check_service "API Gateway" 8080
check_service "Auth Service" 8081

echo ""
echo "📋 Development environment status:"
echo "   • Infrastructure services: Running in Docker"
echo "   • Message service: Ready to run locally"
echo ""
echo "🔧 To run message service locally:"
echo "   cd message-service"
echo "   ./mvnw spring-boot:run"
echo ""
echo "📊 Useful URLs:"
echo "   • MinIO Console: http://localhost:9001 (indchat/indchat123)"
echo "   • API Gateway: http://localhost:8080"
echo "   • Auth Service: http://localhost:8081"
echo ""
echo "🛑 To stop infrastructure services:"
echo "   docker-compose -f docker-compose.dev.yml down"
