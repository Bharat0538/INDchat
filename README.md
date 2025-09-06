# INDChat - Instant Messaging Platform

INDChat is a comprehensive WhatsApp-like instant messaging platform built with a microservices architecture using Spring Boot and modern cloud-native technologies.

## Architecture Overview

INDChat follows a microservices architecture pattern with the following components:

- **API Gateway**: Entry point for all client requests, handles routing and authentication
- **Auth Service**: Manages user authentication, registration, and token generation
- **User Service**: Handles user profile management and user-related operations
- **Message Service**: Core service for sending, receiving, and storing messages
- **Group Service**: Manages group creation, membership, and group message distribution
- **Media Service**: Handles media file uploads, storage, and retrieval using MinIO
- **Presence Service**: Tracks user online/offline status and last seen information
- **Notification Service**: Sends push notifications for new messages and events

## Technology Stack

- **Backend**: Spring Boot 3.5.0, Spring Cloud 2024.0.0
- **Database**: 
  - Cassandra (for messages and high-throughput data)
  - H2/PostgreSQL (for user data and relational data)
  - Redis (for caching and presence information)
- **Message Broker**: Apache Kafka for asynchronous communication between services
- **Storage**: MinIO for object storage (media files, voice messages, etc.)
- **Containerization**: Docker and Docker Compose for local development
- **Container Orchestration**: Kubernetes configurations included for production deployment
- **Java Version**: Java 21

## Project Structure

```
INDChat/
├── api-gateway/           # API Gateway service
├── auth-service/          # Authentication service
├── user-service/          # User management service
├── message-service/       # Message handling service
├── group-service/         # Group management service
├── media-service/         # Media file handling service
├── presence-service/      # User presence tracking service
├── notification-service/  # Push notification service
├── shared/                # Shared library used across services
├── config/                # Configuration files
├── kubernetes/            # Kubernetes deployment manifests
└── docker-compose.yml     # Docker Compose configuration for local development
```

## Getting Started

### Prerequisites

- Docker and Docker Compose
- Java 21 JDK
- Maven

### Running Locally with Docker Compose

1. Clone the repository:
   ```bash
   git clone https://github.com/Bharat0538/INDchat.git
   cd INDchat
   ```

2. Build and start all services:
   ```bash
   docker compose up -d
   ```

3. Access the services:
   - API Gateway: http://localhost:8080
   - Auth Service: http://localhost:8081
   - User Service: http://localhost:8082
   - Message Service: http://localhost:8083
   - Group Service: http://localhost:8084
   - Media Service: http://localhost:8085
   - Presence Service: http://localhost:8086
   - Notification Service: http://localhost:8087
   - MinIO Console: http://localhost:9001 (Username: indchat, Password: indchat123)

### Development Setup

1. Import the project into your IDE as a Maven project
2. Run `mvn clean install` to build all modules
3. Each service can be run individually using the Spring Boot Maven plugin:
   ```bash
   cd [service-name]
   ./mvnw spring-boot:run
   ```

## Service Details

### API Gateway
- Port: 8080
- Routes client requests to appropriate microservices
- Implements authentication and request validation
- Provides unified API interface for clients

### Auth Service
- Port: 8081
- Handles user registration and authentication
- Issues JWT tokens for authenticated users
- Manages OTP-based authentication flow

### User Service
- Port: 8082
- Manages user profiles and contacts
- Handles user settings and preferences
- Provides user search functionality

### Message Service
- Port: 8083
- Handles sending and receiving messages
- Stores message history in Cassandra
- Supports real-time messaging via WebSockets
- Publishes message events to Kafka

### Group Service
- Port: 8084
- Manages group creation and membership
- Handles group settings and administrators
- Coordinates group message distribution

### Media Service
- Port: 8085
- Manages file uploads (images, videos, documents)
- Stores files in MinIO object storage
- Provides secure download URLs for media content

### Presence Service
- Port: 8086
- Tracks user online status
- Manages "last seen" timestamps
- Uses Redis for real-time presence data

### Notification Service
- Port: 8087
- Sends push notifications for new messages and events
- Integrates with Firebase Cloud Messaging
- Consumes events from Kafka topics

## Data Storage

- **Cassandra**: Used for message storage and high-throughput data
- **H2/PostgreSQL**: Used for user profiles, authentication, and other relational data
- **Redis**: Used for caching, session management, and presence information
- **MinIO**: Used for object storage (media files, voice messages, documents)

## Docker Infrastructure Services

- **Cassandra**: Port 9042
- **Redis**: Port 6379
- **MinIO**: Ports 9000 (API) and 9001 (Console)
- **Kafka**: Port 9092
- **Zookeeper**: Port 2181

## Kubernetes Deployment

The `/kubernetes` directory contains Kubernetes deployment manifests for all services. These can be used to deploy the application to a Kubernetes cluster:

```bash
kubectl apply -f kubernetes/
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgements

- Spring Boot and Spring Cloud for the microservices framework
- Apache Cassandra for high-throughput, distributed data storage
- Redis for caching and real-time presence information
- MinIO for S3-compatible object storage
- Apache Kafka for event streaming


##test data

# Through API Gateway
curl -X POST http://localhost:8080/auth/send-otp \
-H "Content-Type: application/json" \
-d '{"phoneNumber": "+919876543210"}'

curl -X POST http://localhost:8080/auth/register \
-H "Content-Type: application/json" \
-d '{
"phoneNumber": "+919876543210",
"name": "Test User",
"otp": "123456"
}'

