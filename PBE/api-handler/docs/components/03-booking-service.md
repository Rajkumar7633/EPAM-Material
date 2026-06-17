[Architecture](../../ARCHITECTURE.md) > [Components](README.md) > Booking Service

# Booking Service

**Type:** Microservice

**Bounded Context:** Booking Management (tour bookings, reservations, booking history)

**Technology:** Java 17, Spring Boot 3.0.3
**Version:** 0.0.1-SNAPSHOT
**Location:** `com.epam.edp.demo.controller` (to be implemented)
**Team Owner:** [Your Team]

**Purpose:**
Manages tour bookings, reservations, and booking history for authenticated users.

**Responsibilities:**
- Create new tour bookings
- Retrieve user booking history
- Validate booking requests
- Track booking status

---

## API Specification

**API Type:** REST

**Base URL:** `/api/v1/bookings`

**Authentication:** JWT (Bearer token) - Required for all endpoints

**Endpoints:**

| Method | Path | Description | Request | Response | Status Codes |
|--------|------|-------------|---------|----------|--------------|
| POST | `/` | Create new booking | BookingRequest | Booking | 201, 400, 404 |
| GET | `/` | List user bookings | ?userId=xxx | List<Booking> | 200, 401 |

**OpenAPI Spec:** `/openapi.json`

---

## Data Management

**Database Type:** In-Memory (ConcurrentHashMap)
**Data Store:** `BookingRepository` (to be implemented)
**Schema:** Booking entity with tour ID, user ID, dates, status

**Data Ownership:** Source of truth for all booking records

**Data Access Patterns:**
- Create new booking
- Query bookings by user ID

**Consistency Model:** Strong consistency (in-memory)

---

## Service Dependencies

**Synchronous Dependencies:**
- Tour Service: Validate tour ID and availability
- Auth Service: Validate JWT token

---

## Deployment & Scaling

**Resource Requirements:**
- CPU: [To be defined]
- Memory: [To be defined]

**Replicas:**
- Minimum: 2 (for availability)
- Maximum: [To be defined based on booking traffic]

---

## Security

**Authentication:** JWT (Bearer token)
**Authorization:** Users can only access their own bookings
**Data Privacy:** Booking data restricted to booking owner and admins
