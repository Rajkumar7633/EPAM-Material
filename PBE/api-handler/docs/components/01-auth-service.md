[Architecture](../../ARCHITECTURE.md) > [Components](README.md) > Auth Service

# Auth Service

**Type:** Microservice

**Bounded Context:** Authentication & Authorization (user identity management, token generation, role-based access control)

**Technology:** Java 17, Spring Boot 3.0.3, Spring Security
**Version:** 0.0.1-SNAPSHOT
**Location:** `com.epam.edp.demo.controller.AuthController`
**Team Owner:** [Your Team]

**Purpose:**
Manages user authentication, registration, and JWT token generation for secure API access across the system.

**Responsibilities:**
- User registration with role assignment (CUSTOMER, TRAVEL_AGENT, ADMIN)
- User authentication with JWT token issuance
- Password validation and secure storage
- Role-based access control enforcement

---

## API Specification

**API Type:** REST

**Base URL:** `/api/v1/auth`

**Authentication:** None (public endpoints for sign-up/sign-in)

**Endpoints:**

| Method | Path | Description | Request | Response | Status Codes |
|--------|------|-------------|---------|----------|--------------|
| POST | `/sign-up` | Register new user | SignUpRequest | AuthResponse | 201, 400, 409 |
| POST | `/sign-in` | Authenticate user | SignInRequest | AuthResponse | 200, 401 |

**OpenAPI Spec:** `/openapi.json` (static spec at `/src/main/resources/static/openapi.json`)

---

## Data Management

**Database Type:** In-Memory (ConcurrentHashMap)
**Data Store:** `UserRepository` (in-memory)
**Schema:** User entity with username, password, role

**Data Ownership:** Source of truth for user credentials and roles

**Data Access Patterns:**
- Lookup user by username (for authentication)
- Store new user (for registration)

**Consistency Model:** Strong consistency (in-memory, single JVM)

---

## Service Dependencies

**Synchronous Dependencies:**
- None (standalone authentication service)

**External Dependencies:**
- None (self-contained)

---

## Deployment & Scaling

**Container Image:** [To be defined]

**Resource Requirements:**
- CPU: [To be defined]
- Memory: [To be defined]

**Replicas:**
- Minimum: 1
- Maximum: [To be defined]

**Health Checks:**
- Liveness: Spring Boot Actuator health endpoint
- Readiness: Spring Boot Actuator readiness endpoint

---

## Security

**Authentication:** JWT tokens (Bearer)
**Authorization:** Role-based (CUSTOMER, TRAVEL_AGENT, ADMIN)
**Secrets Management:** [To be defined]
**Encryption:**
- In-transit: HTTPS/TLS
- At-rest: [To be defined for password storage]
