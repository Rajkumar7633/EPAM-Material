[Architecture](../../ARCHITECTURE.md) > [Components](README.md) > Tour Service

# Tour Service

**Type:** Microservice

**Bounded Context:** Tour Management (tour catalog, destinations, availability, reviews)

**Technology:** Java 17, Spring Boot 3.0.3
**Version:** 0.0.1-SNAPSHOT
**Location:** `com.epam.edp.demo.controller` (to be implemented)
**Team Owner:** [Your Team]

**Purpose:**
Manages the tour catalog including destinations, available tours, tour details, and customer reviews.

**Responsibilities:**
- List available destinations
- Query available tours with filtering
- Retrieve detailed tour information
- Manage tour reviews and ratings

---

## API Specification

**API Type:** REST

**Base URL:** `/api/v1/tours`

**Authentication:** None for read operations (public catalog)

**Endpoints:**

| Method | Path | Description | Request | Response | Status Codes |
|--------|------|-------------|---------|----------|--------------|
| GET | `/destinations` | List all destinations | - | List<Destination> | 200 |
| GET | `/available` | Search available tours | Query params | List<Tour> | 200 |
| GET | `/{id}` | Get tour details | Path param | Tour | 200, 404 |
| GET | `/{id}/reviews` | Get tour reviews | Path param | List<Review> | 200, 404 |

**OpenAPI Spec:** `/openapi.json`

---

## Data Management

**Database Type:** In-Memory (ConcurrentHashMap)
**Data Store:** `TourRepository` (to be implemented)
**Schema:** Tour, Destination, Review entities

**Data Ownership:** Source of truth for tour catalog and reviews

**Data Access Patterns:**
- List all destinations
- Search tours by filters (destination, dates, budget)
- Lookup tour by ID
- Retrieve reviews for specific tour

**Consistency Model:** Strong consistency (in-memory)

---

## Service Dependencies

**Synchronous Dependencies:**
- None (standalone tour catalog)

---

## Deployment & Scaling

**Resource Requirements:**
- CPU: [To be defined]
- Memory: [To be defined for tour catalog data]

**Replicas:**
- Minimum: 1
- Maximum: [To be defined based on read traffic]

---

## Security

**Authentication:** Public read access, JWT required for review submission
**Authorization:** Any authenticated user can submit reviews
