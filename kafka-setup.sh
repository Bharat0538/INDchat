#!/bin/bash

echo "🔧 Kafka Topic Management Script"
echo "================================"

# Function to check if Kafka is running
check_kafka() {
    if docker ps --filter "name=kafka" --format "{{.Names}}" | grep -q kafka; then
        echo "✅ Kafka is running"
        return 0
    else
        echo "❌ Kafka is not running"
        return 1
    fi
}

# Function to list topics
list_topics() {
    echo "📋 Current Kafka topics:"
    docker exec indchat-kafka-1 kafka-topics.sh --list --bootstrap-server localhost:9092 2>/dev/null
}

# Function to create message-events topic if it doesn't exist
create_message_events_topic() {
    echo "🚀 Creating message-events topic..."
    docker exec indchat-kafka-1 kafka-topics.sh --create --topic message-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1 2>/dev/null
    if [ $? -eq 0 ]; then
        echo "✅ message-events topic created successfully"
    else
        echo "ℹ️  message-events topic already exists or created"
    fi
}

# Main execution
echo ""
if check_kafka; then
    echo ""
    list_topics
    echo ""
    create_message_events_topic
    echo ""
    echo "🎯 Kafka is ready for your message service!"
    echo "   You can now test:"
    echo "   curl --location 'http://localhost:8083/api/v1/messages/send' \\"
    echo "   --header 'Content-Type: application/json' \\"
    echo "   --data '{"
    echo "     \"chatId\": \"123e4567-e89b-12d3-a456-426614174000\","
    echo "     \"senderId\": \"456e7890-e89b-12d3-a456-426614174001\","
    echo "     \"content\": \"Test message from curl\","
    echo "     \"messageType\": \"TEXT\""
    echo "   }'"
else
    echo ""
    echo "🛠️  To start Kafka:"
    echo "   docker-compose -f docker-compose.dev.yml up -d kafka zookeeper"
fi
