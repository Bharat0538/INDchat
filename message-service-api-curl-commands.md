# Message Service API - Complete Curl Commands Reference

## Base URL
```
http://localhost:8083/api/v1/messages
```

## 1. Send Message (POST)
```bash
curl --location 'http://localhost:8083/api/v1/messages/send' \
--header 'Content-Type: application/json' \
--data '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Hello, this is a test message!",
    "messageType": "TEXT"
}'
```

### Send Image Message
```bash
curl --location 'http://localhost:8083/api/v1/messages/send' \
--header 'Content-Type: application/json' \
--data '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Check out this image!",
    "messageType": "IMAGE",
    "mediaUrl": "https://example.com/image.jpg"
}'
```

### Send Video Message
```bash
curl --location 'http://localhost:8083/api/v1/messages/send' \
--header 'Content-Type: application/json' \
--data '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Here is a video file",
    "messageType": "VIDEO",
    "mediaUrl": "https://example.com/video.mp4"
}'
```

### Send Audio Message
```bash
curl --location 'http://localhost:8083/api/v1/messages/send' \
--header 'Content-Type: application/json' \
--data '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Voice message",
    "messageType": "AUDIO",
    "mediaUrl": "https://example.com/audio.mp3"
}'
```

### Send Document Message
```bash
curl --location 'http://localhost:8083/api/v1/messages/send' \
--header 'Content-Type: application/json' \
--data '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Important document attached",
    "messageType": "DOCUMENT",
    "mediaUrl": "https://example.com/document.pdf"
}'
```

## 2. Get Message History (GET)
```bash
curl --location 'http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000'
```

### Get Message History with Pagination
```bash
# Get 10 messages starting from offset 0
curl --location 'http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000?limit=10&offset=0'
```

```bash
# Get next 10 messages (pagination)
curl --location 'http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000?limit=10&offset=10'
```

```bash
# Get 50 messages starting from offset 20
curl --location 'http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000?limit=50&offset=20'
```

## 3. Health Check (GET)
```bash
curl --location 'http://localhost:8083/api/v1/messages/health'
```

## 4. Get User Conversations (GET)
```bash
curl --location 'http://localhost:8083/api/v1/messages/conversations/456e7890-e89b-12d3-a456-426614174001'
```

## 5. Mark Messages as Read (PUT)
```bash
curl --location --request PUT 'http://localhost:8083/api/v1/messages/mark-read/123e4567-e89b-12d3-a456-426614174000?userId=456e7890-e89b-12d3-a456-426614174001' \
--header 'Content-Type: application/json' \
--data '[
    "789e0123-e89b-12d3-a456-426614174004",
    "890e1234-e89b-12d3-a456-426614174005"
]'
```

## 6. Delete Message (DELETE)
```bash
curl --location --request DELETE 'http://localhost:8083/api/v1/messages/789e0123-e89b-12d3-a456-426614174004'
```

## 7. Update Message (PUT)
```bash
curl --location --request PUT 'http://localhost:8083/api/v1/messages/789e0123-e89b-12d3-a456-426614174004' \
--header 'Content-Type: application/json' \
--data '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Updated message content",
    "messageType": "TEXT"
}'
```

## 8. Search Messages in Chat (GET)
```bash
curl --location 'http://localhost:8083/api/v1/messages/search/123e4567-e89b-12d3-a456-426614174000?query=hello&limit=10&offset=0'
```

```bash
# Search for specific terms
curl --location 'http://localhost:8083/api/v1/messages/search/123e4567-e89b-12d3-a456-426614174000?query=important&limit=20&offset=0'
```

## 9. Get Unread Messages (GET)
```bash
curl --location 'http://localhost:8083/api/v1/messages/unread/456e7890-e89b-12d3-a456-426614174001'
```

## 10. Get Unread Message Count (GET)
```bash
curl --location 'http://localhost:8083/api/v1/messages/count/unread/456e7890-e89b-12d3-a456-426614174001'
```

## WebSocket Endpoints (For Testing with WebSocket Client)

### WebSocket Connection URL
```
ws://localhost:8083/ws
```

### Send Message via WebSocket
**Topic:** `/app/chat.sendMessage`
**Payload:**
```json
{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Hello via WebSocket!",
    "messageType": "TEXT"
}
```

### Mark Messages as Read via WebSocket
**Topic:** `/app/chat.markAsRead`
**Payload:**
```json
{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "messageIds": [
        "msg1",
        "msg2",
        "550e8400-e29b-41d4-a716-446655440000"
    ]
}
```

### Send Typing Indicator via WebSocket
**Topic:** `/app/chat.typing`
**Payload:**
```json
{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "userId": "456e7890-e89b-12d3-a456-426614174001",
    "isTyping": true
}
```

## Sample UUIDs for Testing
```
Chat IDs:
- 123e4567-e89b-12d3-a456-426614174000
- 234e5678-e89b-12d3-a456-426614174001
- 345e6789-e89b-12d3-a456-426614174002

User IDs:
- 456e7890-e89b-12d3-a456-426614174001
- 567e8901-e89b-12d3-a456-426614174002
- 678e9012-e89b-12d3-a456-426614174003

Message IDs (auto-generated but you can provide):
- 789e0123-e89b-12d3-a456-426614174004
- 890e1234-e89b-12d3-a456-426614174005
```

## Response Examples

### Successful Message Send Response:
```json
{
    "messageId": "789e0123-e89b-12d3-a456-426614174004",
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "Hello, this is a test message!",
    "messageType": "TEXT",
    "mediaUrl": null,
    "status": "SENT",
    "timestamp": "2025-09-07T07:30:00.000Z"
}
```

### Message History Response:
```json
[
    {
        "messageId": "789e0123-e89b-12d3-a456-426614174004",
        "chatId": "123e4567-e89b-12d3-a456-426614174000",
        "senderId": "456e7890-e89b-12d3-a456-426614174001",
        "content": "Hello, this is a test message!",
        "messageType": "TEXT",
        "mediaUrl": null,
        "status": "SENT",
        "timestamp": "2025-09-07T07:30:00.000Z"
    }
]
```

### User Conversations Response:
```json
[
    "123e4567-e89b-12d3-a456-426614174000",
    "234e5678-e89b-12d3-a456-426614174001"
]
```

### Unread Message Count Response:
```json
5
```

### Search Results Response:
```json
[
    {
        "messageId": "789e0123-e89b-12d3-a456-426614174004",
        "chatId": "123e4567-e89b-12d3-a456-426614174000",
        "senderId": "456e7890-e89b-12d3-a456-426614174001",
        "content": "Hello, this matches your search!",
        "messageType": "TEXT",
        "mediaUrl": null,
        "status": "SENT",
        "timestamp": "2025-09-07T07:30:00.000Z"
    }
]
```

## Testing Tips

1. **Start your message service locally:**
   ```bash
   cd message-service && ./run-local.sh
   ```

2. **Ensure infrastructure is running:**
   ```bash
   ./start-dev.sh
   ```

3. **Check Kafka topics:**
   ```bash
   ./kafka-setup.sh
   ```

4. **Test in order:**
   - First test health endpoint
   - Then send a message
   - Get message history
   - Test other CRUD operations

5. **Use different UUIDs for different chats/users to test isolation**

## Testing Workflow Example

```bash
# 1. Check health
curl --location 'http://localhost:8083/api/v1/messages/health'

# 2. Send a message
curl --location 'http://localhost:8083/api/v1/messages/send' \
--header 'Content-Type: application/json' \
--data '{
    "chatId": "123e4567-e89b-12d3-a456-426614174000",
    "senderId": "456e7890-e89b-12d3-a456-426614174001",
    "content": "My first test message",
    "messageType": "TEXT"
}'

# 3. Get message history
curl --location 'http://localhost:8083/api/v1/messages/chat/123e4567-e89b-12d3-a456-426614174000'

# 4. Get user conversations
curl --location 'http://localhost:8083/api/v1/messages/conversations/456e7890-e89b-12d3-a456-426614174001'

# 5. Search messages
curl --location 'http://localhost:8083/api/v1/messages/search/123e4567-e89b-12d3-a456-426614174000?query=test'

# 6. Get unread count
curl --location 'http://localhost:8083/api/v1/messages/count/unread/456e7890-e89b-12d3-a456-426614174001'
```

## Available Message Types:
- `TEXT` - Plain text messages
- `IMAGE` - Image messages (requires mediaUrl)
- `VIDEO` - Video messages (requires mediaUrl)
- `AUDIO` - Audio messages (requires mediaUrl)
- `DOCUMENT` - Document messages (requires mediaUrl)

## Available Message Status:
- `SENT` - Message has been sent
- `DELIVERED` - Message has been delivered
- `READ` - Message has been read

## Error Handling
All endpoints return appropriate HTTP status codes:
- `200 OK` - Success
- `400 Bad Request` - Invalid UUID format or request data
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error
