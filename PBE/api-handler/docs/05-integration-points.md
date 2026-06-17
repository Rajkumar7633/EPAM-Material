[Architecture](../ARCHITECTURE.md) > Integration Points

# Section 7: Integration Points

## Overview

This section documents all integration points between services and with external systems.

---

## Internal Service Integrations

### Integration 1: Booking Service → Tour Service

**Direction**: Synchronous REST call from Booking Service to Tour Service

**Purpose**: Validate that a tour exists and is available before creating a booking

**Endpoint**: `GET /api/v1/tours/{tourId}`

**Request**:
```http
GET /api/v1/tours/{tourId}
Host: [tour-service-host]
```

**Response**:
```json
{
  "id": "tour-123",
  "destination": "Paris",
  "name": "Paris City Tour",
  "price": 299.99,
  "availability": "AVAILABLE"
}
```

**Error Handling**:
- **404 Not Found**: Tour ID does not exist → Booking Service returns 404 to client
- **Timeout**: Tour Service unreachable → Booking Service returns 503 Service Unavailable (target: circuit breaker pattern)

**Timeout Configuration** (target): 3 seconds

**Retry Policy** (target): 2 retries with exponential backoff (Resilience4j)

**Circuit Breaker** (target):
- Failure threshold: 50% errors over 10 requests
- Open duration: 30 seconds
- Fallback: Return cached tour data or fail booking request

**Current Implementation**: Direct method call within monolithic application (no network overhead)

---

### Integration 2: Booking Service → Auth Service

**Direction**: Synchronous token validation from Booking Service to Auth Service

**Purpose**: Validate JWT token and extract user context

**Endpoint**: `POST /api/v1/auth/validate` (target - not yet implemented)

**Request**:
```http
POST /api/v1/auth/validate
Content-Type: application/json

{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response**:
```json
{
  "valid": true,
  "userId": "user-123",
  "username": "john.doe",
  "role": "CUSTOMER"
}
```

**Error Handling**:
- **401 Unauthorized**: Token invalid or expired → Booking Service returns 401 to client
- **Timeout**: Auth Service unreachable → Booking Service returns 503 Service Unavailable

**Current Implementation**: JWT validation performed by Spring Security filter at API Gateway layer (no explicit service-to-service call)

**Note**: In distributed microservices architecture, this may be handled via:
- Shared JWT validation library
- API Gateway handling all token validation (preferred)
- Explicit validation endpoint (as documented above)

---

## External Integrations

**Current State**: No external integrations implemented

**Future External Systems** (target):

### Payment Gateway Integration (Future)

**Purpose**: Process tour booking payments

**Candidate Providers**: Stripe, PayPal, Square

**Integration Pattern**: REST API with webhook callbacks

**Data Flow**:
1. Booking Service initiates payment request to payment gateway
2. Payment gateway processes payment
3. Payment gateway sends webhook callback to confirm payment status
4. Booking Service updates booking status to CONFIRMED

**Security**: API keys stored in environment variables or secrets manager

---

### Email Notification Service (Future)

**Purpose**: Send booking confirmation and reminder emails

**Candidate Providers**: SendGrid, AWS SES, Mailgun

**Integration Pattern**: REST API or SMTP

**Triggered Events**:
- Booking created → Send confirmation email
- Booking cancelled → Send cancellation notification
- Tour start date approaching → Send reminder email

---

### External Tour Provider APIs (Future)

**Purpose**: Synchronize tour availability and pricing from third-party tour operators

**Integration Pattern**: Scheduled polling or webhook-based updates

**Challenges**:
- Data format transformation
- Rate limiting
- Availability synchronization delays

---

## API Gateway Integration Patterns

**Current State**: Single Spring Boot application serves as implicit gateway

**Target State**: Explicit API Gateway (Spring Cloud Gateway, Kong, or similar)

### Gateway Responsibilities

| Responsibility | Implementation |
|---------------|----------------|
| **Routing** | Route requests to appropriate service based on path prefix (`/api/v1/auth` → Auth Service) |
| **Authentication** | Validate JWT tokens before forwarding to services |
| **Rate Limiting** | Prevent abuse by limiting requests per client IP or API key |
| **CORS** | Handle cross-origin requests for web clients |
| **Request Logging** | Log all incoming requests for observability |
| **Response Aggregation** | Combine responses from multiple services (if needed) |

---

## Service Mesh Integration (Future)

**Purpose**: Provide service-to-service communication infrastructure for distributed microservices

**Candidate Technologies**: Istio, Linkerd, Consul Connect

**Features**:
- **mTLS**: Mutual TLS for secure service-to-service communication
- **Traffic Management**: Canary deployments, A/B testing
- **Observability**: Distributed tracing and metrics
- **Resilience**: Circuit breakers, retries, timeouts at infrastructure level

**Current State**: Not required (monolithic deployment)

---

## Data Integration Patterns

### Pattern: Synchronous Request-Response

**Used For**: Real-time validation and critical operations (e.g., tour existence check before booking)

**Characteristics**:
- Immediate response required
- Strong consistency
- Tight coupling between services

**Example**: Booking Service → Tour Service validation call

---

### Pattern: Asynchronous Event-Driven (Future)

**Used For**: Non-critical operations and cross-service state updates

**Characteristics**:
- Eventual consistency acceptable
- Loose coupling between services
- Better resilience to service outages

**Example Use Cases**:
- `booking.created` event published by Booking Service → consumed by Notification Service
- `tour.availability.changed` event published by Tour Service → consumed by Booking Service to invalidate cache

**Event Bus** (target): Kafka, RabbitMQ, or AWS EventBridge

---

## Integration Security

### JWT Token Propagation

**Pattern**: JWT token passed from client through API Gateway to backend services

**Current Implementation**:
- Client includes JWT in `Authorization: Bearer <token>` header
- Spring Security validates token at Gateway layer
- User context (userId, role) extracted and available to services

**Target Implementation (distributed services)**:
- API Gateway validates JWT once
- Gateway forwards requests with user context in custom headers (`X-User-Id`, `X-User-Role`) or via internal token
- Backend services trust Gateway (no re-validation needed)

### Service-to-Service Authentication (Future)

**Pattern**: Mutual TLS (mTLS) or internal API keys for service-to-service calls

**Not Currently Required**: All services in same JVM

**Target State**: Service mesh provides mTLS automatically

---

## Integration Monitoring

### Metrics to Track (Target)

| Metric | Purpose |
|--------|---------|
| Service-to-service call latency | Identify slow dependencies |
| Service-to-service error rate | Detect failing integrations |
| Circuit breaker state changes | Resilience health check |
| Retry count | Understand transient failure frequency |

**Collection**: Micrometer metrics exposed to Prometheus

**Alerting**: Alert on error rate > 5% or latency p95 > threshold

---

## Integration Testing Strategy

### Contract Testing (Target)

**Purpose**: Ensure service contracts are compatible without requiring full integration environment

**Approach**: Pact consumer-driven contracts

**Example**:
- **Booking Service (Consumer)**: Defines expected Tour Service response format
- **Tour Service (Provider)**: Validates it can produce responses matching the contract

**Benefits**:
- Catch breaking changes early
- Services can test in isolation
- Clear ownership of API contracts

**Current State**: Not implemented (single codebase makes this less critical)

---

## Summary

| Integration | Type | Status | Critical Path |
|-------------|------|--------|---------------|
| Booking → Tour (validation) | Sync REST | Implemented (in-process) | Yes |
| Booking → Auth (token validation) | Sync (via Gateway) | Implemented | Yes |
| Payment Gateway | External REST | Planned | Yes (for production) |
| Email Notifications | External REST | Planned | No (can fail gracefully) |
| Service Mesh | Infrastructure | Future consideration | No |
