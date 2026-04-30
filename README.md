# Travel Itinerary Service

The **Travel Itinerary Service** is a core microservice within the Travel Platform responsible for managing user trip plans, schedules, and daily itinerary items. It features role-based access control, Redis-backed caching for high-performance reads, and an event-driven architecture that publishes state changes to Apache Kafka.

## Technology Stack

* **Language:** Java 21
* **Framework:** Spring Boot 3.x
* **Database:** PostgreSQL (with Flyway for migrations)
* **Caching:** Redis (Spring Cache)
* **Messaging:** Apache Kafka (Producer)
* **Security:** Spring Security, OAuth2 Resource Server (JWT via Keycloak)
* **Mapping & Boilerplate:** MapStruct, Lombok
* **Observability:** Micrometer, Prometheus, Spring Boot Actuator

---

## Key Features

1. **Role-Based Access Control (RBAC):** Distinct controllers (`AdminItineraryController` and `ItineraryController`) ensure users can only modify their own itineraries, while administrators have elevated oversight capabilities.
2. **Event-Driven Architecture:** Lifecycle changes (Create, Update, Delete) publish `ItineraryEventDto` payloads to the `itinerary-events` Kafka topic, allowing asynchronous processing by downstream services.
3. **High-Performance Reads:** Caching via Spring `@Cacheable` and `@CacheEvict` backed by Redis ensures frequent queries (like users fetching their active itineraries) are served with minimal database latency. Cache keys are strictly bound to user IDs to prevent IDOR vulnerabilities.
4. **Conflict Resolution:** Domain-level validation prevents overlapping itinerary items (time conflicts) for a smooth scheduling experience, returning clean `409 Conflict` HTTP responses.

---

## Configuration & Prerequisites

To run this service locally, you need the following infrastructure components:

* **PostgreSQL** (Default port: `5432`)
* **Redis** (Default port: `6379`)
* **Apache Kafka** (Default port: `9092`)
* **Keycloak** (Running locally, configured for JWT token issuance)

### Environment Variables

You can override the default `application.yml` properties using the following environment variables:

| Variable | Description | Default |
| :--- | :--- | :--- |
| `SERVER_PORT` | Port the service runs on | `8084` |
| `DB_HOST` | PostgreSQL database host | `localhost` |
| `DB_PORT` | PostgreSQL database port | `5432` |
| `DB_NAME` | PostgreSQL database name | `travel_db` |
| `DB_USER` | PostgreSQL username | *None* |
| `DB_PASSWORD` | PostgreSQL password | *None* |
| `REDIS_HOST` | Redis server host | `localhost` |
| `REDIS_PORT` | Redis server port | `6379` |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka broker URL | `localhost:9092` |

---

## API Endpoints

All endpoints require a valid JWT Bearer token in the `Authorization` header.

### User Endpoints (`ROLE_USER`)
*Strictly isolated to the authenticated user's ID.*

**Itineraries**
* **GET** `/api/v1/itineraries` - Get all itineraries for the authenticated user.
* **GET** `/api/v1/itineraries/{id}` - Get a specific itinerary.
* **POST** `/api/v1/itineraries` - Create a new itinerary.
* **PUT** `/api/v1/itineraries/{id}` - Fully update an itinerary.
* **DELETE** `/api/v1/itineraries/{id}` - Soft delete an itinerary.

**Itinerary Items (Activities)**
* **POST** `/api/v1/itineraries/{id}/items` - Add a new item/activity to an itinerary.
* **PUT** `/api/v1/itineraries/{id}/items/{itemId}` - Update a specific itinerary item.
* **DELETE** `/api/v1/itineraries/{id}/items/{itemId}` - Remove an item from an itinerary.

### Admin Endpoints (`ROLE_ADMIN`)
*Global access to system itineraries.*

* **GET** `/api/v1/admin-itineraries/user/{userId}` - Get all itineraries for a specific user.
* **POST** `/api/v1/admin-itineraries` - Create an itinerary on behalf of a user.
* **PUT** `/api/v1/admin-itineraries/{id}` - Update any itinerary.
* **DELETE** `/api/v1/admin-itineraries/{id}` - Soft delete any itinerary.

---

## Kafka Events

The service publishes messages to the `itinerary-events` topic using the itinerary ID as the message key.

**Message Payload (`ItineraryEventDto`):**
```json
{
  "itineraryId": "123e4567-e89b-12d3-a456-426614174000",
  "userId": "987e6543-e21b-12d3-a456-426614174000",
  "status": "CREATED", 
  "timestamp": 1713620000000
}
```
*Valid `status` values include: `CREATED`, `UPDATED`, `DELETED`.*

---

## Running the Service

**Local Development**
Ensure Docker Compose is running your infrastructure, then start the service using Gradle:

```bash
./gradlew :travel-itinerary-service:bootRun
```

**Running Tests**
The service uses Testcontainers for integration testing against ephemeral PostgreSQL databases. To run the test suite:

```bash
./gradlew :travel-itinerary-service:test
```