# WebSocket Testing with curl and Alternative Tools

## ❌ Why curl is Limited for WebSocket Testing

WebSocket endpoints (especially with SockJS/STOMP) are difficult to test with curl because:
1. They require a WebSocket handshake protocol
2. SockJS uses polling/streaming fallbacks
3. STOMP protocol needs frame formatting
4. Persistent connection management

## ✅ REST Endpoints You CAN Test with curl

### 1. Health Check
```bash
curl -i http://localhost:8083/api/v1/messages/health
```

### 2. Get Message History
```bash
curl -i http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000
```

### 3. Send Message via REST
```bash
curl -i -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -d '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Test message from curl",
    "messageType": "TEXT"
  }'
```

### 4. Get User Conversations
```bash
curl -i http://localhost:8083/api/v1/messages/conversations/456e7890-e89b-12d3-a456-426614174001
```

## 🔍 WebSocket Endpoint Testing Alternatives

### Option 1: Use websocat (Better than curl)
```bash
# Install websocat if not already installed
brew install websocat

# Test WebSocket connection (expect this to work better than curl)
websocat ws://localhost:8083/ws-chat/websocket

# Or with SockJS info endpoint
curl http://localhost:8083/ws-chat/info
```

### Option 2: Use wscat (Node.js WebSocket client)
```bash
# Install wscat
npm install -g wscat

# Connect to WebSocket
wscat -c ws://localhost:8083/ws-chat/websocket
```

### Option 3: Use your HTML test client (Recommended)
Open the test_websocket.html file in browser - this is the most reliable method.

### Option 4: Test with SockJS endpoints
```bash
# Test SockJS info
curl -i http://localhost:8083/ws-chat/info

# Test SockJS iframe
curl -i http://localhost:8083/ws-chat/iframe.html

# Test SockJS transport (polling fallback)
curl -i -X POST http://localhost:8083/ws-chat/xhr_streaming
```

## 🚀 STOMP Frame Testing (Advanced)

If you want to test STOMP frames manually, you need to format them properly:

### CONNECT Frame
```
CONNECT
accept-version:1.1,1.0
heart-beat:10000,10000

^@
```

### SEND Frame (Send Message)
```
SEND
destination:/app/chat.sendMessage
content-type:application/json

{"chatId":"123e4567-e89b-12d3-a456-426614174000","senderId":"456e7890-e89b-12d3-a456-426614174001","content":"Test message","messageType":"TEXT"}^@
```

### SUBSCRIBE Frame
```
SUBSCRIBE
id:sub-0
destination:/topic/chat/123e4567-e89b-12d3-a456-426614174000

^@
```

## 📋 Quick Test Commands Summary

### Test REST endpoints:
```bash
# Health check
curl http://localhost:8083/api/v1/messages/health

# Send message via REST
curl -X POST http://localhost:8083/api/v1/messages/send \
  -H "Content-Type: application/json" \
  -d '{"chatId":"123e4567-e89b-12d3-a456-426614174000","senderId":"456e7890-e89b-12d3-a456-426614174001","content":"Test","messageType":"TEXT"}'
```

### Test WebSocket endpoints:
```bash
# Use the HTML test client (most reliable)
open test_websocket.html

# Or try websocat
websocat ws://localhost:8083/ws-chat/websocket
```

## 🔧 Troubleshooting

If curl commands return empty:
1. Check if service is running: `docker ps | grep message-service`
2. Check service logs: `docker-compose logs message-service`
3. Verify port 8083 is accessible: `netstat -an | grep 8083`
4. Use the HTML test client as the most reliable method
```
