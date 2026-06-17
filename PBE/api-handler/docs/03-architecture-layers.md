<!-- ARCHITECTURE_TYPE: MICROSERVICES -->

[Architecture](../ARCHITECTURE.md) > Architecture Layers

# Section 4: Meta Architecture - Microservices

## Architecture Pattern

This system follows a **Microservices Architecture** with independently deployable services organized around business capabilities (authentication, tour management, booking management).

## Architecture Layers

```mermaid
graph TB
    subgraph Clients["Client Layer"]
        Web[Web Applications]
        Mobile[Mobile Apps]
        API_Consumers[API Consumers]
    end
    
    subgraph Gateway["API Gateway Layer"]
        APIGateway[API Gateway<br/>:8080<br/>Routing, Authentication]
    end
    
    subgraph Services["Service Layer - Microservices"]
        Auth[Auth Service<br/>/api/v1/auth<br/>JWT Generation]
        Tour[Tour Service<br/>/api/v1/tours<br/>Tour Catalog]
        Booking[Booking Service<br/>/api/v1/bookings<br/>Reservations]
    end
    
    subgraph Data["Data Layer"]
        AuthStore[(User Data<br/>ConcurrentHashMap)]
        TourStore[(Tour Data<br/>ConcurrentHashMap)]
        BookingStore[(Booking Data<br/>ConcurrentHashMap)]
    end
    
    Web --> APIGateway
    Mobile --> APIGateway
    API_Consumers --> APIGateway
    
    APIGateway --> Auth
    APIGateway --> Tour
    APIGateway --> Booking
    
    Auth --> AuthStore
    Tour --> TourStore
    Booking --> BookingStore
    
    Booking -.validate tour.-> Tour
    Booking -.validate token.-> Auth
    
    style APIGateway fill:#4a90e2
    style Auth fill:#f39c12
    style Tour fill:#f39c12
    style Booking fill:#f39c12
    style AuthStore fill:#95a5a6
    style TourStore fill:#95a5a6
    style BookingStore fill:#95a5a6
```

---

## Layer 1: Client Layer

**Responsibility**: External consumers of the API (web apps, mobile apps, third-party integrations)

**Key Characteristics**:
- Communicates via HTTPS REST API
- Authenticates using JWT bearer tokens
- Consumes JSON responses

**Current Consumers**: [To be defined based on deployment]

---

## Layer 2: API Gateway Layer

**Responsibility**: Single entry point for all client requests, providing routing, request validation, and cross-cutting concerns

**Key Components**:
- **API Gateway** (Spring Boot application on port 8080)
  - Routes requests to appropriate microservices based on path prefix (`/api/v1/auth`, `/api/v1/tours`, `/api/v1/bookings`)
  - JWT token validation for protected endpoints
  - Request/response logging
  - CORS configuration
  - Rate limiting (target)

**Current Implementation**: Implicit within the Spring Boot application (not a separate gateway service yet)

**Target Implementation**: Could evolve into a separate gateway service (Spring Cloud Gateway or similar)

---

## Layer 3: Service Layer - Microservices

**Responsibility**: Business logic and domain operations, each service owning a bounded context

### 3a. Auth Service

- **Bounded Context**: Authentication & Authorization
- **Base Path**: `/api/v1/auth`
- **Responsibilities**:
  - User registration
  - User authentication
  - JWT token generation and validation
  - Role management (CUSTOMER, TRAVEL_AGENT, ADMIN)
- **Technology**: Spring Boot 3.0.3, Spring Security, Java 17
- **Dependencies**: None (standalone service)
- **Details**: [Auth Service Documentation](components/01-auth-service.md)

### 3b. Tour Service

- **Bounded Context**: Tour Management
- **Base Path**: `/api/v1/tours`
- **Responsibilities**:
  - Destination catalog management
  - Tour availability queries
  - Tour details retrieval
  - Review management
- **Technology**: Spring Boot 3.0.3, Java 17
- **Dependencies**: None (standalone service)
- **Details**: [Tour Service Documentation](components/02-tour-service.md)

### 3c. Booking Service

- **Bounded Context**: Booking Management
- **Base Path**: `/api/v1/bookings`
- **Responsibilities**:
  - Tour booking creation
  - Booking history retrieval
  - Booking validation
- **Technology**: Spring Boot 3.0.3, Java 17
- **Dependencies**:
  - **Synchronous**: Tour Service (validate tour ID), Auth Service (validate JWT)
- **Details**: [Booking Service Documentation](components/03-booking-service.md)

---

## Layer 4: Data Layer

**Responsibility**: Persistent storage for service-specific data

**Current Implementation**: In-memory storage using `ConcurrentHashMap` per service

| Service | Data Store | Entities | Ownership |
|---------|-----------|----------|-----------|
| Auth Service | ConcurrentHashMap | User (username, password, role) | Source of truth for user credentials |
| Tour Service | ConcurrentHashMap | Tour, Destination, Review | Source of truth for tour catalog |
| Booking Service | ConcurrentHashMap | Booking (tourId, userId, dates, status) | Source of truth for bookings |

**Database-per-Service Pattern**: Each service owns its data with no shared databases, ensuring service autonomy (per [Principle: Database-per-Service](02-architecture-principles.md#3-database-per-service-target)).

**Target Implementation**: Could evolve to persistent databases (PostgreSQL, MongoDB, etc.) with each service maintaining its own schema.

**Seeding**: Repositories are seeded with example data from OpenAPI specification examples at construction time.

---

## Service Communication Patterns

### Synchronous Communication

**Pattern**: REST API calls with HTTP/JSON

**Used By**:
- Booking Service → Tour Service (validate tour exists and is available)
- Booking Service → Auth Service (validate JWT token)

**Failure Handling**: Circuit breaker pattern (to be implemented with Resilience4j)

### Asynchronous Communication

**Pattern**: Event-driven messaging (target architecture)

**Not Currently Implemented**: Future evolution could introduce:
- Event bus (Kafka, RabbitMQ) for service-to-service events
- `booking.created` event published by Booking Service
- `tour.availability.changed` event published by Tour Service

---

## Service Independence Characteristics

| Characteristic | Implementation |
|---------------|----------------|
| **Deployability** | Each service can be deployed independently (target: separate JAR/container) |
| **Data Autonomy** | Each service owns its data store (no shared databases) |
| **Technology Autonomy** | Services can use different tech stacks (currently all Spring Boot) |
| **Failure Isolation** | Service failures do not cascade (circuit breakers for sync calls) |
| **Scalability** | Services scale independently based on load characteristics |

---

## Current vs Target State

### Current State (Scaffold/Monolithic)

- Single Spring Boot application containing all three service implementations
- Shared JVM process
- In-memory data stores
- Direct method calls between services (no network overhead)

### Target State (Distributed Microservices)

- Three independently deployable Spring Boot applications
- Separate JVM processes (containerized via Docker)
- HTTP REST communication between services
- Potential external API Gateway (Spring Cloud Gateway, Kong, etc.)
- Persistent databases per service
- Distributed tracing and monitoring

**Migration Path**: The current package structure (`controller/`, `service/`, `repository/` per bounded context) is designed to facilitate future extraction into separate microservices with minimal refactoring.
