# SarwarRnD — Spring Boot Microservices with RabbitMQ & Kafka

A hands-on research project exploring messaging patterns with RabbitMQ and Kafka across a set of Spring Boot microservices. Covers Direct, Topic, and Fanout exchanges, Dead Letter Queues (DLQ), Kafka producers/consumers, JWT authentication via Keycloak, and observability with Grafana, Tempo, Prometheus, and Loki.

---

## Services

| Service | Port | Messaging |
|---|---|---|
| chat-service | 8081 | RabbitMQ (producer) |
| delivery-service | 8082 | RabbitMQ (consumer) |
| order-service | 8083 | Kafka (producer) |
| inventory-service | 8084 | Kafka (consumer) |
| payment-service | 8085 | Kafka (consumer) |

---

## Messaging Architecture

### RabbitMQ (chat-service → delivery-service)

**Direct Exchange** (`chat.exchange`)
- Queue: `message.sent.queue` → routing key `message.sent`
- Dead Letter Exchange: `chat.dlx` → DLQ: `message.sent.dlq`

**Topic Exchange** (`chat.topic.exchange`)
- `message.events.queue` — matches pattern `message.*`
- `all.events.queue` — matches pattern `#` (everything)

**Fanout Exchange** (`chat.fanout.exchange`)
- `fanout.delivery.queue`
- `fanout.audit.queue`

### Kafka (order-service → inventory-service, payment-service)

- order-service publishes `OrderPlacedEvent` to a Kafka topic
- inventory-service and payment-service consume with manual ack mode
- inventory-service also exposes a `/replay` endpoint to replay events

---

## Infrastructure (Docker Compose)

| Service | URL |
|---|---|
| RabbitMQ Management UI | http://localhost:15672 (guest / guest) |
| Kafka UI | http://localhost:8090 |
| Keycloak | http://localhost:8080 (admin / admin) |
| Grafana | http://localhost:3000 (admin / admin) |
| Prometheus | http://localhost:9090 |
| Tempo | http://localhost:3200 |
| Loki | http://localhost:3100 |

---

## Running the Project

**Prerequisites:** Java 21, Maven, Docker

### 1. Start infrastructure

```bash
docker-compose up -d kafka rabbitmq keycloak postgres grafana tempo prometheus loki
```

### 2. Build and run services

```bash
# From the root
mvn clean install -DskipTests

# Run each service
cd chat-service      && mvn spring-boot:run
cd delivery-service  && mvn spring-boot:run
cd order-service     && mvn spring-boot:run
cd inventory-service && mvn spring-boot:run
cd payment-service   && mvn spring-boot:run
```

Or build Docker images for chat-service and delivery-service and run everything via Compose:

```bash
docker-compose up --build
```

---

## Authentication

chat-service is secured with Keycloak JWT (OAuth2 Resource Server).

- Realm: `sarwarnd-realm`
- Issuer: `http://localhost:8080/realms/sarwarnd-realm`

Obtain a token from Keycloak and pass it as `Authorization: Bearer <token>` on secured endpoints.

---

## Observability

Distributed tracing is wired through OpenTelemetry → Tempo. Metrics are scraped by Prometheus. Logs ship to Loki. All three are visualized in Grafana.

Actuator endpoints exposed: `health`, `prometheus`
