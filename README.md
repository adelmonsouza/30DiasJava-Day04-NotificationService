# Day 04 — Notification Service

> **Notification Service com Event-Driven Architecture, WebSockets e Real-Time Communication - Slack/Discord Style**

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://www.postgresql.org/)
[![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.12-orange.svg)](https://www.rabbitmq.com/)
[![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-green.svg)](https://spring.io/guides/gs/messaging-stomp-websocket/)

## 📖 About

A microservice for real-time notifications using **event-driven architecture** with WebSockets, Server-Sent Events (SSE), and message queues. This project demonstrates how to build a notification system similar to those used by Slack, Discord, and other real-time communication platforms.

**Part of the #30DiasJava Challenge** - Building production-ready Java microservices every day.

## ✨ Features

- ✅ **Event-Driven Architecture**: Spring Events for decoupled communication
- ✅ **WebSocket Support**: Real-time bidirectional communication using STOMP
- ✅ **Server-Sent Events (SSE)**: One-way streaming for notifications
- ✅ **Message Queue Integration**: RabbitMQ for reliable message delivery
- ✅ **Multiple Channels**: Email, SMS, Push notifications, In-app notifications
- ✅ **Notification Preferences**: User-configurable notification settings
- ✅ **Resilience Patterns**: Circuit breakers, retries, and fallbacks
- ✅ **RESTful API**: Complete REST API for notification management
- ✅ **Docker Support**: PostgreSQL + RabbitMQ for local development

## 🛠️ Tech Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring WebSocket** (STOMP)
- **Spring Events** (Application Events)
- **Spring Data JPA**
- **PostgreSQL 15**
- **RabbitMQ** (Message Queue)
- **Resilience4j** (Circuit Breaker, Retry)
- **Maven**
- **Docker** & **Docker Compose**

## 🚀 Quick Start

### Prerequisites

- Java 21+
- Maven 3.6+
- Docker & Docker Compose

### 1. Start Infrastructure

```bash
docker-compose up -d
```

This starts:
- PostgreSQL (port 5432)
- RabbitMQ (port 5672, management UI: http://localhost:15672)

### 2. Build and Run

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Verify Installation

```bash
curl http://localhost:8080/actuator/health
```

Expected: `{"status":"UP"}`

## 📚 API Endpoints

### Notifications
- `POST /api/v1/notifications` - Create and send notification
- `GET /api/v1/notifications/{id}` - Get notification by ID
- `GET /api/v1/notifications/user/{userId}` - Get user notifications (paginated)
- `PUT /api/v1/notifications/{id}/read` - Mark notification as read
- `DELETE /api/v1/notifications/{id}` - Delete notification

### WebSocket
- `ws://localhost:8080/ws` - WebSocket endpoint
- Subscribe to `/user/{userId}/notifications` for real-time updates

### Server-Sent Events
- `GET /api/v1/notifications/stream/{userId}` - SSE stream for user notifications

## 📖 Usage Example

```bash
# 1. Send notification via REST API
curl -X POST http://localhost:8080/api/v1/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-123",
    "type": "INFO",
    "title": "New Message",
    "message": "You have a new message",
    "channels": ["EMAIL", "IN_APP"]
  }'

# 2. Get user notifications
curl "http://localhost:8080/api/v1/notifications/user/user-123?page=0&size=10"

# 3. Mark as read
curl -X PUT http://localhost:8080/api/v1/notifications/{id}/read

# 4. Connect via WebSocket (JavaScript)
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);
stompClient.connect({}, () => {
  stompClient.subscribe('/user/user-123/notifications', (message) => {
    console.log('New notification:', JSON.parse(message.body));
  });
});

# 5. Connect via SSE (curl)
curl -N http://localhost:8080/api/v1/notifications/stream/user-123
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run integration tests
mvn test -Dtest=NotificationIntegrationTest
```

## 🏗️ Architecture

### Event-Driven Flow

1. **Application Event**: Service publishes `NotificationEvent`
2. **Event Listener**: `NotificationEventListener` handles the event
3. **Channel Routing**: Routes to appropriate channels (Email, SMS, Push, In-app)
4. **Message Queue**: RabbitMQ for reliable delivery
5. **Real-Time Push**: WebSocket/SSE for immediate client updates

### Notification Channels

- **Email**: SMTP integration with templates
- **SMS**: SMS provider integration (Twilio, etc.)
- **Push**: Mobile push notifications (FCM, APNS)
- **In-App**: Real-time via WebSocket/SSE

### Resilience Patterns

- **Circuit Breaker**: Prevents cascade failures
- **Retry**: Automatic retry with exponential backoff
- **Fallback**: Graceful degradation when services are unavailable
- **Rate Limiting**: Prevents notification spam

## 📝 Key Learnings

This project demonstrates:

- **Event-Driven Architecture**: Decoupled microservices communication
- **Real-Time Communication**: WebSocket and SSE implementations
- **Message Queues**: Asynchronous processing with RabbitMQ
- **Resilience Patterns**: Circuit breakers, retries, fallbacks
- **Multi-Channel Delivery**: Email, SMS, Push, In-app notifications
- **Testing Strategy**: Unit and integration tests for event-driven systems

## 📚 Resources

- **Blog Post**: [Deep-dive article on The Java Place](https://enouveau.io/blog/2025/11/04/notification-service-event-driven-architecture.html)
- **Related Projects**: 
  - [Day 01: User Profile Service](https://github.com/adelmonsouza/30DiasJava-Day01-UserProfileService)
  - [Day 02: Content Catalog API](https://github.com/adelmonsouza/30DiasJava-Day02-ContentCatalog)
  - [Day 03: Recommendation Engine](https://github.com/adelmonsouza/30DiasJava-Day03-RecommendationEngine)

## 🤝 Contributing

This is part of the **30 Days of Java** challenge. Feel free to fork and experiment!

## 📄 License

This project is part of a learning series and is provided as-is for educational purposes.

---

**Built with ❤️ as part of the #30DiasJava challenge**

🔗 **Follow the journey**: [GitHub](https://github.com/adelmonsouza) | [Blog](https://enouveau.io/) | [LinkedIn](https://linkedin.com/in/adelmonsouza)

