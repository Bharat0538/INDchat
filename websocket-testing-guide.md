# Testing MessageWebSocketController - Complete Guide

## ⚠️ Important: WebSocket vs HTTP
The `MessageWebSocketController` uses **WebSocket/STOMP protocol**, not HTTP REST. Traditional curl commands won't work for the message mappings, but there are several testing approaches.

## 🔧 **Method 1: Basic WebSocket Connection Testing (Curl-like)**

### Test WebSocket Endpoint Availability
```bash
# Test if WebSocket endpoint is accessible
curl -i http://localhost:8083/ws-chat
# Expected: HTTP 400 "Can 'Upgrade' only to 'WebSocket'" (This is good!)

# Through API Gateway
curl -i http://localhost:8080/ws-chat
```

### Test SockJS Fallback
```bash
# Get SockJS info (this works with curl)
curl -X GET http://localhost:8083/ws-chat/info
# Expected: JSON with websocket capabilities

# Test SockJS capabilities
curl -X OPTIONS http://localhost:8083/ws-chat/info
```

### WebSocket Handshake Test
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

## 🔧 **Method 2: WebSocket Client Tools**

### Using websocat (Recommended)
```bash
# Install websocat
brew install websocat  # macOS
# or download from: https://github.com/vi/websocat

# Connect to WebSocket
websocat ws://localhost:8083/ws-chat

# Once connected, you can send STOMP frames manually:
CONNECT
accept-version:1.1,1.0
heart-beat:10000,10000

# Send message (after CONNECTED response)
SEND
destination:/app/chat.sendMessage
content-type:application/json

{"chatId":"123e4567-e89b-12d3-a456-426614174000","senderId":"456e7890-e89b-12d3-a456-426614174001","content":"Hello WebSocket!","messageType":"TEXT"}
```

### Using wscat
```bash
# Install wscat
npm install -g wscat

# Connect to WebSocket
wscat -c ws://localhost:8083/ws-chat

# Send STOMP frames (same as above)
```

## 🔧 **Method 3: JavaScript/Browser Testing**

### Complete WebSocket Test Script
```html
<!-- Save as test_websocket.html -->
<!DOCTYPE html>
<html>
<head>
    <title>WebSocket Tester</title>
    <script src="https://cdn.jsdelivr.net/npm/sockjs-client@1/dist/sockjs.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/@stomp/stompjs@6.1.2/bundles/stomp.umd.min.js"></script>
</head>
<body>
    <h1>MessageWebSocketController Tester</h1>
    <div id="status">Disconnected</div>
    <br>
    
    <button onclick="connect()">Connect</button>
    <button onclick="disconnect()">Disconnect</button>
    <br><br>
    
    <h3>Send Message</h3>
    <input type="text" id="chatId" placeholder="Chat ID" value="123e4567-e89b-12d3-a456-426614174000">
    <input type="text" id="senderId" placeholder="Sender ID" value="456e7890-e89b-12d3-a456-426614174001">
    <input type="text" id="content" placeholder="Message content" value="Hello from browser!">
    <button onclick="sendMessage()">Send Message</button>
    <br><br>
    
    <h3>Send Typing Indicator</h3>
    <button onclick="sendTyping(true)">Start Typing</button>
    <button onclick="sendTyping(false)">Stop Typing</button>
    <br><br>
    
    <h3>Mark as Read</h3>
    <input type="text" id="messageIds" placeholder="Message IDs (comma separated)" value="msg1,msg2">
    <button onclick="markAsRead()">Mark as Read</button>
    <br><br>
    
    <h3>Messages</h3>
    <div id="messages"></div>

    <script>
        let stompClient = null;
        const chatId = "123e4567-e89b-12d3-a456-426614174000";
        const userId = "456e7890-e89b-12d3-a456-426614174001";

        function connect() {
            const socket = new SockJS('http://localhost:8083/ws-chat');
            stompClient = new StompJs.Client({
                webSocketFactory: () => socket,
                onConnect: (frame) => {
                    document.getElementById('status').textContent = 'Connected';
                    console.log('Connected: ' + frame);
                    
                    // Subscribe to chat messages
                    stompClient.subscribe('/topic/chat/' + chatId, (message) => {
                        showMessage('Received Message: ' + message.body);
                    });
                    
                    // Subscribe to typing indicators
                    stompClient.subscribe('/topic/chat/' + chatId + '/typing', (message) => {
                        showMessage('Typing Indicator: ' + message.body);
                    });
                    
                    // Subscribe to read receipts
                    stompClient.subscribe('/user/' + userId + '/queue/read-receipt', (message) => {
                        showMessage('Read Receipt: ' + message.body);
                    });
                },
                onStompError: (frame) => {
                    console.error('Broker reported error: ' + frame.headers['message']);
                    console.error('Additional details: ' + frame.body);
                }
            });
            
            stompClient.activate();
        }

        function disconnect() {
            if (stompClient !== null) {
                stompClient.deactivate();
                document.getElementById('status').textContent = 'Disconnected';
            }
        }

        function sendMessage() {
            if (stompClient && stompClient.connected) {
                const message = {
                    chatId: document.getElementById('chatId').value,
                    senderId: document.getElementById('senderId').value,
                    content: document.getElementById('content').value,
                    messageType: 'TEXT'
                };
                
                stompClient.publish({
                    destination: '/app/chat.sendMessage',
                    body: JSON.stringify(message)
                });
                
                showMessage('Sent: ' + JSON.stringify(message));
            }
        }

        function sendTyping(isTyping) {
            if (stompClient && stompClient.connected) {
                const typing = {
                    userId: document.getElementById('senderId').value,
                    chatId: document.getElementById('chatId').value,
                    isTyping: isTyping
                };
                
                stompClient.publish({
                    destination: '/app/chat.typing',
                    body: JSON.stringify(typing)
                });
                
                showMessage('Typing: ' + JSON.stringify(typing));
            }
        }

        function markAsRead() {
            if (stompClient && stompClient.connected) {
                const messageIds = document.getElementById('messageIds').value.split(',');
                const request = {
                    chatId: document.getElementById('chatId').value,
                    messageIds: messageIds
                };
                
                stompClient.publish({
                    destination: '/app/chat.markAsRead',
                    body: JSON.stringify(request)
                });
                
                showMessage('Mark as Read: ' + JSON.stringify(request));
            }
        }

        function showMessage(message) {
            const messages = document.getElementById('messages');
            const messageElement = document.createElement('div');
            messageElement.innerHTML = '<strong>' + new Date().toLocaleTimeString() + '</strong>: ' + message;
            messages.appendChild(messageElement);
            messages.scrollTop = messages.scrollHeight;
        }
    </script>
</body>
</html>
```

## 🔧 **Method 4: Python WebSocket Client**

### Python Test Script
```python
# Save as test_websocket.py
import websocket
import json
import threading
import time
from websocket import create_connection

class WebSocketTester:
    def __init__(self, url):
        self.url = url
        self.ws = None
        self.connected = False
        
    def on_message(self, ws, message):
        print(f"Received: {message}")
        
    def on_error(self, ws, error):
        print(f"Error: {error}")
        
    def on_close(self, ws, close_status_code, close_msg):
        print("Connection closed")
        self.connected = False
        
    def on_open(self, ws):
        print("WebSocket connection opened")
        self.connected = True
        
        # Send STOMP CONNECT frame
        connect_frame = "CONNECT\naccept-version:1.1,1.0\nheart-beat:10000,10000\n\n\x00"
        ws.send(connect_frame)
        
    def connect(self):
        websocket.enableTrace(True)
        self.ws = websocket.WebSocketApp(self.url,
                                       on_open=self.on_open,
                                       on_message=self.on_message,
                                       on_error=self.on_error,
                                       on_close=self.on_close)
        
        # Run in separate thread
        self.ws_thread = threading.Thread(target=self.ws.run_forever)
        self.ws_thread.daemon = True
        self.ws_thread.start()
        
        # Wait for connection
        time.sleep(2)
        
    def send_message(self, chat_id, sender_id, content):
        if self.connected:
            message = {
                "chatId": chat_id,
                "senderId": sender_id,
                "content": content,
                "messageType": "TEXT"
            }
            
            frame = f"SEND\ndestination:/app/chat.sendMessage\ncontent-type:application/json\n\n{json.dumps(message)}\x00"
            self.ws.send(frame)
            print(f"Sent message: {message}")
            
    def send_typing(self, user_id, chat_id, is_typing):
        if self.connected:
            typing = {
                "userId": user_id,
                "chatId": chat_id,
                "isTyping": is_typing
            }
            
            frame = f"SEND\ndestination:/app/chat.typing\ncontent-type:application/json\n\n{json.dumps(typing)}\x00"
            self.ws.send(frame)
            print(f"Sent typing indicator: {typing}")
            
    def mark_as_read(self, chat_id, message_ids):
        if self.connected:
            request = {
                "chatId": chat_id,
                "messageIds": message_ids
            }
            
            frame = f"SEND\ndestination:/app/chat.markAsRead\ncontent-type:application/json\n\n{json.dumps(request)}\x00"
            self.ws.send(frame)
            print(f"Sent mark as read: {request}")

# Usage
if __name__ == "__main__":
    tester = WebSocketTester("ws://localhost:8083/ws-chat")
    tester.connect()
    
    # Wait for connection
    time.sleep(3)
    
    # Test sending message
    tester.send_message(
        "123e4567-e89b-12d3-a456-426614174000",
        "456e7890-e89b-12d3-a456-426614174001", 
        "Hello from Python!"
    )
    
    # Test typing indicator
    tester.send_typing(
        "456e7890-e89b-12d3-a456-426614174001",
        "123e4567-e89b-12d3-a456-426614174000",
        True
    )
    
    # Test mark as read
    tester.mark_as_read(
        "123e4567-e89b-12d3-a456-426614174000",
        ["msg1", "msg2"]
    )
    
    # Keep running
    input("Press Enter to exit...")
```

## 🔧 **Method 5: cURL Alternative for Testing**

### Test Service Health & WebSocket Availability
```bash
#!/bin/bash
# Save as test_websocket_service.sh

echo "=== Testing MessageWebSocketController Service ==="

# 1. Test basic connectivity
echo "1. Testing WebSocket endpoint availability..."
RESPONSE=$(curl -s -i http://localhost:8083/ws-chat)
echo "$RESPONSE"

if echo "$RESPONSE" | grep -q "Can \"Upgrade\" only to \"WebSocket\""; then
    echo "✅ WebSocket endpoint is available"
else
    echo "❌ WebSocket endpoint issue"
fi

# 2. Test SockJS info
echo -e "\n2. Testing SockJS info..."
curl -s http://localhost:8083/ws-chat/info | jq . 2>/dev/null || curl -s http://localhost:8083/ws-chat/info

# 3. Test through API Gateway
echo -e "\n3. Testing through API Gateway..."
curl -s -i http://localhost:8080/ws-chat | head -5

# 4. Test service health
echo -e "\n4. Testing service health..."
curl -s http://localhost:8083/actuator/health | jq . 2>/dev/null || curl -s http://localhost:8083/actuator/health

# 5. Check if service is running
echo -e "\n5. Checking service status..."
if docker ps | grep -q message-service; then
    echo "✅ Message service container is running"
else
    echo "❌ Message service container is not running"
fi

echo -e "\n=== Test Complete ==="
```

## 🎯 **Quick Start Testing Commands**

### Immediate Tests You Can Run:
```bash
# 1. Basic connectivity
curl -i http://localhost:8083/ws-chat

# 2. SockJS info
curl http://localhost:8083/ws-chat/info

# 3. Service health
curl http://localhost:8083/actuator/health

# 4. Through API Gateway
curl -i http://localhost:8080/ws-chat

# 5. Check logs
docker logs indchat-message-service-1 --tail 20
```

## 📋 **Expected Results**

### WebSocket Endpoint Test:
```
HTTP/1.1 400 Bad Request
Content-Type: text/plain;charset=UTF-8

Can "Upgrade" only to "WebSocket".
```
**✅ This is GOOD - means WebSocket endpoint exists!**

### SockJS Info Response:
```json
{
  "websocket": true,
  "origins": ["*:*"],
  "cookie_needed": false,
  "entropy": 1234567890
}
```

## 🚨 **Testing the Actual Message Mappings**

**Important:** The three message mappings in your controller:
- `@MessageMapping("/chat.sendMessage")`
- `@MessageMapping("/chat.markAsRead")`  
- `@MessageMapping("/chat.typing")`

**Cannot be tested with curl** because they require:
1. **WebSocket connection**
2. **STOMP protocol**
3. **Session management** (your controller checks user sessions)

Use the JavaScript/Python methods above for complete testing of these endpoints.

## 🔧 **Troubleshooting**

```bash
# If WebSocket test fails:
docker ps | grep message-service
docker logs indchat-message-service-1

# If connection refused:
nc -zv localhost 8083

# Check API Gateway routing:
docker logs indchat-api-gateway-1 --tail 20
```

The JavaScript HTML file is the easiest way to fully test your WebSocket controller!
