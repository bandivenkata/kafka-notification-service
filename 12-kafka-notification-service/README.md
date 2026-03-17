# 📨 Kafka Notification Service

An **event-driven notification microservice** built with Spring Boot 3 and Apache Kafka. Consumes events from Kafka topics and dispatches Email, SMS, and Push notifications with automatic retry and dead-letter queue support. Reflects real messaging patterns used at AT&T for CDR event processing and RabbitMQ work at Intuit.

## 🏗️ Architecture

```
Any Microservice
    ↓  publishes event
NotificationProducer → Kafka Topics
    ├── email-notifications
    ├── sms-notifications
    └── push-notifications
            ↓
    NotificationConsumer
    (with @RetryableTopic — 3 attempts, exponential backoff)
            ↓
    NotificationDispatchService
    ├── EmailService  → SendGrid / AWS SES
    ├── SmsService    → Twilio / AWS SNS
    └── PushService   → FCM / APNs
            ↓
    MySQL (Notification audit log)
            ↓ (on failure)
    notification-dead-letter topic
```

## 🚀 Tech Stack
| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Messaging | Apache Kafka, Spring Kafka |
| Database | MySQL + Spring Data JPA |
| Retry | @RetryableTopic (exponential backoff) |
| Async | @Async + CompletableFuture |
| Build | Maven, Docker Compose |

## 📦 Features
- ✅ Multi-channel notifications (Email, SMS, Push)
- ✅ Topic-per-channel Kafka routing
- ✅ `@RetryableTopic` — 3 retries with 2s/4s/8s exponential backoff
- ✅ Dead-letter queue for permanently failed events
- ✅ Full notification audit log in MySQL
- ✅ REST API to trigger notifications and view stats
- ✅ Idempotent Kafka producer (no duplicate messages)
- ✅ Docker Compose with Kafka + Zookeeper + MySQL

## 📋 API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/notifications/send` | Publish notification event |
| GET | `/api/v1/notifications/user/{userId}` | Get user notifications |
| GET | `/api/v1/notifications/stats` | Sent/failed/pending counts |

## 🏃 Running Locally
```bash
docker-compose up -d
./mvnw spring-boot:run
```

## 📨 Sample Request
```bash
curl -X POST http://localhost:8085/api/v1/notifications/send \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "ORDER_PLACED",
    "recipientEmail": "customer@example.com",
    "userId": "USR-001",
    "subject": "Your order has been placed!",
    "message": "Thank you for your order. It will arrive in 5 days.",
    "channel": "EMAIL",
    "priority": "HIGH"
  }'
```

## 👤 Author
**Venkata Sri Sai Satya Varun Bandi** — Sr. Java Full Stack Developer  
📧 bandivenkata311@gmail.com
