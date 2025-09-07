# Message Service - Complete Testing Guide

## ⚠️ Important Discovery
The message service has BOTH WebSocket AND REST endpoints! I found the missing REST controller and created it.

## 🔥 **REST ENDPOINTS** (New - These were missing!)

### 1. Send Message (REST Alternative)
```bash
# Send a message via REST API
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001", 
    "content": "Hello from REST API!",
    "messageType": "TEXT",
    "mediaUrl": null
  }'

# Through API Gateway
curl -X POST http://localhost:8080/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Hello through API Gateway!",
    "messageType": "TEXT"
  }'
```

### 2. Get Message History
```bash
# Get messages for a chat/conversation
curl -X GET "http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000?limit=20&offset=0" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Through API Gateway
curl -X GET "http://localhost:8080/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000?limit=10&offset=0" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get latest 50 messages
curl -X GET "http://localhost:8083/api/v1/messages/chat/YOUR_CHAT_ID?limit=50&offset=0" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Get User Conversations
```bash
# Get all conversations for a user
curl -X GET http://localhost:8083/api/v1/messages/conversations/456e7890-e89b-12d3-a456-426614174001 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Through API Gateway
curl -X GET http://localhost:8080/api/v1/messages/conversations/YOUR_USER_ID \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Health Check
```bash
# Message service specific health check
curl -X GET http://localhost:8083/api/v1/messages/health

# Standard Spring Boot health check
curl -X GET http://localhost:8083/actuator/health
```

## 🔥 **ADVANCED REST TESTING**

### Test Complete Message Flow
```bash
# 1. Send a message and capture response
MESSAGE_RESPONSE=$(curl -s -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Test message for flow",
    "messageType": "TEXT"
  }')

echo "Sent message: $MESSAGE_RESPONSE"

# 2. Retrieve message history to verify
curl -X GET "http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000?limit=5&offset=0" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Send Different Message Types
```bash
# Text message
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "This is a text message",
    "messageType": "TEXT"
  }'

# Image message
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Check out this image!",
    "messageType": "IMAGE",
    "mediaUrl": "https://example.com/image.jpg"
  }'

# File message
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Document attached",
    "messageType": "FILE",
    "mediaUrl": "https://example.com/document.pdf"
  }'
```

## 🔥 **WEBSOCKET ENDPOINTS** (Real-time)

### Using curl with WebSocket support (if available)
```bash
# Test WebSocket handshake (requires curl with WebSocket support)
curl --include \
     --no-buffer \
     --header "Connection: Upgrade" \
     --header "Upgrade: websocket" \
     --header "Sec-WebSocket-Key: SGVsbG8sIHdvcmxkIQ==" \
     --header "Sec-WebSocket-Version: 13" \
     http://localhost:8083/ws-chat
```

### SockJS Testing
```bash
# Test SockJS info endpoint
curl -X GET http://localhost:8083/ws-chat/info

# Test SockJS server capabilities
curl -X OPTIONS http://localhost:8083/ws-chat/info
```

## 3. 🧪 Alternative Testing Methods

### Using websocat (WebSocket client tool)
```bash
# Install websocat first: brew install websocat (macOS)

# Connect to WebSocket endpoint
websocat ws://localhost:8083/ws-chat

# Through API Gateway
websocat ws://localhost:8080/ws-chat
```

### Using wscat (Another WebSocket client)
```bash
# Install wscat: npm install -g wscat

# Connect to WebSocket
wscat -c ws://localhost:8083/ws-chat

# With headers (if authentication needed)
wscat -c ws://localhost:8083/ws-chat -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 4. 📨 STOMP Protocol Testing

### JavaScript Test (can be run in browser console)
```javascript
// Connect to WebSocket with STOMP
const socket = new SockJS('http://localhost:8083/ws-chat');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function (frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to messages
    stompClient.subscribe('/topic/messages/CONVERSATION_ID', function (message) {
        console.log('Received: ' + message.body);
    });
    
    // Send a message
    stompClient.send("/app/chat.sendMessage", {}, JSON.stringify({
        'senderId': 'USER_ID',
        'recipientId': 'RECIPIENT_ID',
        'content': 'Hello World!',
        'messageType': 'TEXT'
    }));
});
```

## 5. 🐍 Python Test Script
```python
# Save as test_websocket.py
import websocket
import json

def on_message(ws, message):
    print(f"Received: {message}")

def on_error(ws, error):
    print(f"Error: {error}")

def on_close(ws, close_status_code, close_msg):
    print("Connection closed")

def on_open(ws):
    print("Connection opened")
    # Send a test message
    message = {
        "senderId": "test-user-id",
        "recipientId": "recipient-id", 
        "content": "Hello from Python!",
        "messageType": "TEXT"
    }
    ws.send(json.dumps(message))

# Connect to WebSocket
ws = websocket.WebSocketApp("ws://localhost:8083/ws-chat",
                          on_open=on_open,
                          on_message=on_message,
                          on_error=on_error,
                          on_close=on_close)

ws.run_forever()
```

## 6. 🔧 Service Status Verification

### Check if message service is running
```bash
# Check Docker container status
docker ps | grep message-service

# Check service logs
docker logs indchat-message-service-1

# Test port connectivity
telnet localhost 8083
# or
nc -zv localhost 8083
```

### Network connectivity through API Gateway
```bash
# Test API Gateway routing
curl -v http://localhost:8080/ws-chat/info

# Check API Gateway logs
docker logs indchat-api-gateway-1
```

## 7. 📋 Expected Responses

### Successful WebSocket Endpoint Test:
```
HTTP/1.1 400 Bad Request
Content-Type: text/plain;charset=UTF-8
Content-Length: 26

Can "Upgrade" only to "WebSocket".
```

### Successful Health Check:
```json
{
  "status": "UP",
  "components": {
    "diskSpace": {
      "status": "UP"
    },
    "ping": {
      "status": "UP"
    }
  }
}
```

### SockJS Info Response:
```json
{
  "websocket": true,
  "origins": ["*:*"],
  "cookie_needed": false,
  "entropy": 1234567890
}
```

### Successful Message Send:
```json
{
  "messageId": "789e0123-e89b-12d3-a456-426614174003",
  "chatId": "123e4567-e89b-12d3-a456-426614174000",
  "senderId": "456e7890-e89b-12d3-a456-426614174001",
  "content": "Hello from REST API!",
  "messageType": "TEXT",
  "mediaUrl": null,
  "status": "SENT",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Message History Response:
```json
[
  {
    "messageId": "789e0123-e89b-12d3-a456-426614174003",
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Latest message",
    "messageType": "TEXT",
    "mediaUrl": null,
    "status": "SENT",
    "timestamp": "2024-01-15T10:30:00Z"
  },
  {
    "messageId": "789e0123-e89b-12d3-a456-426614174002",
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Previous message",
    "messageType": "TEXT",
    "mediaUrl": null,
    "status": "READ",
    "timestamp": "2024-01-15T10:25:00Z"
  }
]
```

## 🧪 **COMPREHENSIVE TEST SCENARIOS**

### Scenario 1: Complete Message Exchange
```bash
#!/bin/bash
# Save as test_message_flow.sh

CHAT_ID="123e4567-e89b-12d3-a456-426614174000"
USER1_ID="456e7890-e89b-12d3-a456-426614174001"
USER2_ID="789e0123-e89b-12d3-a456-426614174002"
JWT_TOKEN="YOUR_JWT_TOKEN_HERE"

echo "=== Testing Message Service ==="

# 1. Send message from User 1
echo "1. Sending message from User 1..."
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d "{
    \"chatId\": \"$CHAT_ID\",
    \"senderId\": \"$USER1_ID\",
    \"content\": \"Hello from User 1!\",
    \"messageType\": \"TEXT\"
  }"

# 2. Send message from User 2
echo -e "\n\n2. Sending message from User 2..."
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d "{
    \"chatId\": \"$CHAT_ID\",
    \"senderId\": \"$USER2_ID\",
    \"content\": \"Hello back from User 2!\",
    \"messageType\": \"TEXT\"
  }"

# 3. Get message history
echo -e "\n\n3. Getting message history..."
curl -X GET "http://localhost:8083/api/v1/messages/chat/$CHAT_ID?limit=10&offset=0" \
  -H "Authorization: Bearer $JWT_TOKEN"

echo -e "\n\n=== Test Complete ==="
```

### Scenario 2: Load Testing
```bash
#!/bin/bash
# Save as load_test_messages.sh

CHAT_ID="123e4567-e89b-12d3-a456-426614174000"
USER_ID="456e7890-e89b-12d3-a456-426614174001"
JWT_TOKEN="YOUR_JWT_TOKEN_HERE"

echo "=== Load Testing Message Service ==="

for i in {1..10}; do
  echo "Sending message $i..."
  curl -s -X POST http://localhost:8083/api/v1/messages/send \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer $JWT_TOKEN" \
    -d "{
      \"chatId\": \"$CHAT_ID\",
      \"senderId\": \"$USER_ID\",
      \"content\": \"Load test message $i\",
      \"messageType\": \"TEXT\"
    }" > /dev/null
  
  if [ $? -eq 0 ]; then
    echo "✅ Message $i sent successfully"
  else
    echo "❌ Message $i failed"
  fi
done

echo "Getting all messages..."
curl -X GET "http://localhost:8083/api/v1/messages/chat/$CHAT_ID?limit=20&offset=0" \
  -H "Authorization: Bearer $JWT_TOKEN"
```

## 🎯 **QUICK TEST COMMANDS**

```bash
# 1. Test REST endpoint availability
curl -i http://localhost:8083/api/v1/messages/health

# 2. Test through API Gateway
curl -i http://localhost:8080/api/v1/messages/health

# 3. Send a quick test message
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -d '{
    "chatId": "test-chat-123",
    "senderId": "test-user-456",
    "content": "Quick test message",
    "messageType": "TEXT"
  }'

# 4. Get message history
curl -X GET "http://localhost:8083/api/v1/messages/chat/test-chat-123" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# 5. Check service status
docker logs indchat-message-service-1
```

## 🔧 **ERROR TROUBLESHOOTING**

### Common Issues and Solutions
```bash
# If you get 404 - service not running
docker ps | grep message-service

# If you get connection refused
nc -zv localhost 8083

# Check service logs
docker logs indchat-message-service-1 --tail 50

# Restart message service
docker-compose restart message-service

# Check API Gateway routing
curl -v http://localhost:8080/api/v1/messages/health
```
