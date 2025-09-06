# INDChat - Functional Overview and Testing Guide

**Author: Bharat Kumar Ahirwar**

## Functional Overview

INDChat is a comprehensive instant messaging platform that provides a WhatsApp-like experience through a microservice architecture. This document outlines the functional capabilities and technical implementation details of each component, along with testing guidelines.

### Core Functionality

#### 1. User Management
- **User Registration**: Phone number-based registration with OTP verification
- **Profile Management**: User can set profile picture, name, and status
- **Contact Synchronization**: Import contacts from device address book
- **Privacy Settings**: Control profile visibility and read receipts

#### 2. Messaging
- **Private Messaging**: One-to-one encrypted conversations
- **Group Messaging**: Multi-user conversations with admin controls
- **Message Types**: Text, images, videos, documents, location, voice messages
- **Message Status**: Sent, delivered, and read receipts
- **Message Retention**: Configurable message history and automatic deletion

#### 3. Media Sharing
- **Media Upload**: Support for images, videos, documents up to 100MB
- **Compression**: Automatic compression of media for efficient storage
- **Preview Generation**: Thumbnails for images and videos
- **Secure Storage**: End-to-end encrypted media storage

#### 4. Real-time Features
- **Presence Detection**: User online/offline status
- **Typing Indicators**: Real-time typing notifications
- **Delivery Status**: Immediate status updates for message delivery
- **Last Seen**: Timestamp for user's last activity

#### 5. Notifications
- **Push Notifications**: For new messages, group invites, etc.
- **Notification Customization**: Per-conversation notification settings
- **Mute Options**: Ability to mute conversations for specific durations

## Microservice Architecture

### API Gateway (Port 8080)
The API Gateway serves as the entry point for all client requests, providing:
- **Request Routing**: Directs traffic to appropriate microservices
- **Authentication**: Validates JWT tokens for secure access
- **Rate Limiting**: Prevents abuse through request throttling
- **Load Balancing**: Distributes traffic across service instances
- **Circuit Breaking**: Prevents cascading failures through circuit patterns

**Technical Implementation**:
- Built using Spring Cloud Gateway
- Implements Resilience4j for circuit breaking
- Uses Redis for rate limiting and distributed session management
- Implements JWT validation with public key cryptography

### Auth Service (Port 8081)
Handles all authentication and authorization concerns:
- **User Registration Flow**: Collects phone number, sends OTP, verifies identity
- **Token Management**: Issues, validates, and refreshes JWT tokens
- **Password Recovery**: Supports account recovery via OTP
- **Session Management**: Tracks active user sessions

**Technical Implementation**:
- Uses Spring Security with custom authentication providers
- Implements JWT with RS256 algorithm for token signing
- Stores user credentials with BCrypt password hashing
- Uses Redis for OTP storage with time-based expiration

### User Service (Port 8082)
Manages user profile information and relationships:
- **Profile Management**: CRUD operations for user profiles
- **Contact Management**: Maintains user's contact list
- **Blocking Functionality**: Allows users to block/unblock others
- **Search Capability**: Search for users by phone number or username

**Technical Implementation**:
- Uses Spring Data JPA with H2/PostgreSQL for data persistence
- Implements event-driven updates for profile changes
- Uses Elasticsearch for efficient user search operations
- Implements data validation using Hibernate Validator

### Message Service (Port 8083)
Core service handling all messaging functionality:
- **Message Persistence**: Stores and retrieves message history
- **Real-time Delivery**: Enables instant message delivery
- **Message Status Tracking**: Monitors sent/delivered/read status
- **Conversation Management**: Groups messages into conversations

**Technical Implementation**:
- Uses Cassandra for high-throughput message storage
- Implements WebSocket for real-time communication
- Uses Apache Kafka for message event distribution
- Implements data sharding by conversation ID for scalability

### Group Service (Port 8084)
Manages group conversations and member interactions:
- **Group Creation/Management**: CRUD operations for groups
- **Member Management**: Add/remove users, assign admin roles
- **Group Settings**: Configure group permissions and metadata
- **Group Invitations**: Handle join requests and invites

**Technical Implementation**:
- Uses H2/PostgreSQL for group metadata storage
- Implements event sourcing for group state changes
- Uses Redis for caching frequently accessed group data
- Publishes group events to Kafka for cross-service synchronization

### Media Service (Port 8085)
Handles media file uploads, storage, and delivery:
- **Upload Handling**: Processes incoming media files
- **Thumbnail Generation**: Creates previews for images and videos
- **Secure Storage**: Encrypts and stores media securely
- **Optimized Delivery**: Serves media with appropriate caching

**Technical Implementation**:
- Uses MinIO as S3-compatible object storage
- Implements content-type validation and virus scanning
- Uses server-side encryption for media files
- Generates signed URLs for secure, time-limited access

### Presence Service (Port 8086)
Tracks user online status and activity:
- **Online Status**: Monitors when users are active
- **Last Seen Tracking**: Records last activity timestamp
- **Typing Indicators**: Broadcasts when users are typing
- **Status Subscriptions**: Allows clients to subscribe to status updates

**Technical Implementation**:
- Uses Redis Pub/Sub for real-time status broadcasting
- Implements heartbeat mechanism for presence detection
- Uses Redis Sorted Sets for efficient last seen tracking
- Implements privacy controls based on user settings

### Notification Service (Port 8087)
Manages push notifications across platforms:
- **Push Notification Delivery**: Sends notifications to mobile devices
- **Notification Templates**: Manages different notification formats
- **Delivery Tracking**: Monitors notification delivery status
- **User Preferences**: Respects notification settings per user

**Technical Implementation**:
- Integrates with Firebase Cloud Messaging (FCM)
- Consumes message events from Kafka topics
- Implements retry mechanism for failed notifications
- Uses template engine for notification content generation

## Shared Module
Contains common code used across multiple services:
- **Data Transfer Objects (DTOs)**: Standardized data structures
- **Exception Handling**: Common exception classes and handlers
- **Security Utilities**: JWT helpers and security contexts
- **Validation**: Shared validation logic and annotations

**Technical Implementation**:
- Packaged as a Maven dependency for all services
- Uses Spring's validation framework
- Implements custom annotations for business rule validation
- Provides utilities for consistent error response formatting

## Testing Guide

### Prerequisites for Testing
- Docker and Docker Compose installed
- Postman or similar API testing tool
- JDK 21 installed for local testing
- Maven for building the project

### Infrastructure Setup for Testing
1. Start all infrastructure services:
   ```bash
   docker compose up -d cassandra redis minio kafka zookeeper
   ```
2. Wait for services to be healthy (approximately 1-2 minutes):
   ```bash
   docker compose ps
   ```

### Unit Testing
Each service contains unit tests targeting individual components:
1. Run unit tests for a specific service:
   ```bash
   cd [service-name]
   ./mvnw test
   ```
2. Run all unit tests across the project:
   ```bash
   ./mvnw test
   ```

### Integration Testing
Integration tests verify interactions between components:
1. Start required infrastructure components
2. Run integration tests with the integration profile:
   ```bash
   ./mvnw test -P integration
   ```

### API Testing with Postman
1. Import the Postman collection from `/docs/INDChat.postman_collection.json`
2. Set up environment variables in Postman:
   - `baseUrl`: http://localhost:8080
   - `authToken`: (Leave empty, will be filled automatically)

3. Test authentication flow:
   - Register a new user (POST `/auth/register`)
   - Verify OTP (POST `/auth/verify-otp`)
   - Login (POST `/auth/login`) - This will automatically set the authToken

4. Test messaging features:
   - Get contacts (GET `/users/contacts`)
   - Start conversation (POST `/messages/conversations`)
   - Send message (POST `/messages`)
   - Get conversation history (GET `/messages/conversations/{conversationId}`)

### WebSocket Testing
For real-time functionality testing:
1. Connect to WebSocket endpoint: `ws://localhost:8080/ws`
2. Send a connection frame with the authentication token
3. Subscribe to topics:
   - `/user/queue/messages` (for private messages)
   - `/topic/presence` (for presence updates)
   - `/topic/typing/{conversationId}` (for typing indicators)

### Load Testing
Performance testing with JMeter:
1. Load the JMeter test plan from `/docs/INDChat_LoadTest.jmx`
2. Configure thread groups for desired load levels:
   - Low load: 10 concurrent users
   - Medium load: 50 concurrent users
   - High load: 100+ concurrent users
3. Monitor service metrics during test execution

### Security Testing
1. Test authentication bypass attempts:
   - Send requests without tokens
   - Send requests with expired tokens
   - Send requests with manipulated tokens

2. Test authorization controls:
   - Access other users' conversations
   - Modify messages from other users
   - Join private groups without invitation

3. Test input validation:
   - Send oversized messages/files
   - Send malformed JSON payloads
   - Attempt SQL injection in query parameters

### Monitoring During Testing
1. View service logs:
   ```bash
   docker compose logs -f [service-name]
   ```

2. Monitor infrastructure metrics:
   - Redis: `redis-cli info`
   - Cassandra: `nodetool status`
   - Kafka: `kafka-topics --list --bootstrap-server localhost:9092`

3. Check container resource usage:
   ```bash
   docker stats
   ```

## Common Testing Scenarios

### User Registration and Authentication
1. Register a new user with a phone number
2. Verify OTP (use the console logs to see the OTP in test mode)
3. Complete registration with user profile information
4. Log in with credentials and verify token issuance
5. Use the token to access protected resources

### Messaging Functionality
1. Send a text message to another user
2. Send a media message (image, video, document)
3. Create a group and add members
4. Send a message to the group
5. Verify message delivery status and read receipts

### Real-time Feature Testing
1. Monitor presence status changes when users connect/disconnect
2. Observe typing indicators when a user is composing a message
3. Verify immediate delivery of messages without polling
4. Test notification delivery when the app is in the background

### Edge Cases to Test
1. Network disconnection during message sending
2. Large group message distribution (100+ members)
3. High-frequency message exchange (stress testing)
4. Concurrent media uploads from multiple users
5. Recovery after infrastructure service failure

## Troubleshooting

### Common Issues and Resolutions

1. **Services failing to start**:
   - Check logs: `docker compose logs [service-name]`
   - Verify dependencies are healthy
   - Ensure ports are not already in use

2. **Authentication issues**:
   - Check token expiration and validity
   - Verify user exists in the database
   - Ensure correct credentials are used

3. **Message delivery problems**:
   - Check Kafka connectivity and topics
   - Verify WebSocket connections are established
   - Ensure services can communicate within the Docker network

4. **Media upload failures**:
   - Check MinIO service is running
   - Verify storage permissions
   - Check file size limitations

5. **Database connectivity issues**:
   - Verify Cassandra/Redis/PostgreSQL are running
   - Check connection strings and credentials
   - Ensure ports are correctly mapped

### Debug Mode

Enable debug logging for detailed diagnostics:
1. Set environment variable for a service:
   ```yaml
   environment:
     LOGGING_LEVEL_ROOT: DEBUG
     LOGGING_LEVEL_COM_INDCHAT: TRACE
   ```

2. View detailed logs:
   ```bash
   docker compose logs -f [service-name]
   ```

## Performance Considerations

### Scalability Testing
- Test vertical scaling (increase container resources)
- Test horizontal scaling (multiple instances of each service)
- Verify load balancing across service instances

### Database Performance
- Monitor Cassandra write/read latencies
- Check Redis memory usage and eviction rate
- Verify connection pooling configuration

### Resource Monitoring
- Track CPU and memory usage during peak loads
- Monitor network I/O between services
- Check disk I/O for storage-intensive operations

## Deployment Verification

After deploying updates, verify:
1. All services are healthy and running
2. API endpoints return expected responses
3. WebSocket connections can be established
4. Infrastructure services are correctly provisioned
5. Security controls are enforced

## Conclusion

This functional overview and testing guide provides a comprehensive approach to verifying the INDChat platform's capabilities. Following these testing procedures ensures a robust, reliable, and performant messaging experience for users.

For additional technical details, refer to the API documentation and service specifications in the `/docs` directory.




# Check each service individually
docker-compose logs auth-service
docker-compose logs media-service  
docker-compose logs presence-service
docker-compose logs notification-service
docker-compose logs api-gateway
docker-compose logs message-service
docker-compose logs group-service
docker-compose logs user-service

