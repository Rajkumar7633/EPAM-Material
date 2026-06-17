[Architecture](../ARCHITECTURE.md) > Data Flow Patterns

# Section 6: Data Flow Patterns

## Overview

This section documents the key data flows through the system, illustrating how requests are processed across service boundaries.

---

## Pattern 1: User Registration Flow

**Scenario**: New user signs up for an account

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway
    participant Auth as Auth Service
    participant UserRepo as User Repository<br/>(ConcurrentHashMap)
    
    Client->>Gateway: POST /api/v1/auth/sign-up<br/>{username, password, role}
    Gateway->>Auth: route request
    Auth->>Auth: validate input<br/>(username not empty, password strong)
    Auth->>UserRepo: check if username exists
    alt Username already exists
        UserRepo-->>Auth: user found
        Auth-->>Gateway: 409 Conflict
        Gateway-->>Client: 409 Conflict<br/>{error: "Username already exists"}
    else Username available
        UserRepo-->>Auth: not found
        Auth->>Auth: hash password
        Auth->>UserRepo: store new user
        Auth->>Auth: generate JWT token
        Auth-->>Gateway: 201 Created<br/>{token, username, role}
        Gateway-->>Client: 201 Created<br/>{token, username, role}
    end
```

**Key Steps**:
1. Client submits registration request with username, password, and role
2. Auth Service validates input format and business rules
3. Auth Service checks for username uniqueness in User Repository
4. If unique: password is hashed, user stored, JWT token generated
5. If duplicate: 409 Conflict returned
6. Response includes JWT token for immediate authenticated access

**Data Validation**:
- Username: non-empty, unique
- Password: minimum strength requirements
- Role: must be one of CUSTOMER, TRAVEL_AGENT, ADMIN

---

## Pattern 2: User Authentication Flow

**Scenario**: Existing user signs in

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway
    participant Auth as Auth Service
    participant UserRepo as User Repository<br/>(ConcurrentHashMap)
    
    Client->>Gateway: POST /api/v1/auth/sign-in<br/>{username, password}
    Gateway->>Auth: route request
    Auth->>UserRepo: lookup user by username
    alt User found and password matches
        UserRepo-->>Auth: user entity
        Auth->>Auth: verify password hash
        Auth->>Auth: generate JWT token
        Auth-->>Gateway: 200 OK<br/>{token, username, role}
        Gateway-->>Client: 200 OK<br/>{token, username, role}
    else User not found or password mismatch
        UserRepo-->>Auth: not found or invalid
        Auth-->>Gateway: 401 Unauthorized
        Gateway-->>Client: 401 Unauthorized<br/>{error: "Invalid credentials"}
    end
```

**Key Steps**:
1. Client submits credentials
2. Auth Service retrieves user by username
3. Password hash is verified
4. If valid: JWT token generated with user role embedded
5. If invalid: 401 Unauthorized returned

**JWT Token Structure** (target):
- Header: Algorithm (HS256 or RS256)
- Payload: username, role, expiration timestamp
- Signature: Signed with secret key

---

## Pattern 3: Browse Available Tours (Public Access)

**Scenario**: Anonymous user searches for available tours

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway
    participant Tour as Tour Service
    participant TourRepo as Tour Repository<br/>(ConcurrentHashMap)
    
    Client->>Gateway: GET /api/v1/tours/available<br/>?destination=Paris&startDate=2026-07-01
    Gateway->>Tour: route request (no auth required)
    Tour->>TourRepo: query tours by filters
    TourRepo-->>Tour: matching tours
    Tour->>Tour: apply business logic<br/>(filter by availability, sort)
    Tour-->>Gateway: 200 OK<br/>[{tour1}, {tour2}, ...]
    Gateway-->>Client: 200 OK<br/>[{tour1}, {tour2}, ...]
```

**Key Steps**:
1. Client requests tours with optional filters (destination, dates, budget)
2. No authentication required (public catalog)
3. Tour Service queries repository with filters
4. Results are filtered for availability and sorted
5. Tour list returned as JSON array

**Query Parameters**:
- `destination` (optional): filter by destination
- `startDate` (optional): filter by start date range
- `endDate` (optional): filter by end date range
- `minPrice`, `maxPrice` (optional): budget filters

---

## Pattern 4: Create Booking (Authenticated)

**Scenario**: Authenticated user creates a tour booking

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway
    participant Booking as Booking Service
    participant Tour as Tour Service
    participant BookingRepo as Booking Repository<br/>(ConcurrentHashMap)
    
    Client->>Gateway: POST /api/v1/bookings<br/>Authorization: Bearer <JWT><br/>{tourId, startDate, endDate}
    Gateway->>Gateway: validate JWT token
    alt JWT invalid or expired
        Gateway-->>Client: 401 Unauthorized
    else JWT valid
        Gateway->>Booking: route request with user context
        Booking->>Tour: GET /api/v1/tours/{tourId}<br/>(validate tour exists)
        alt Tour not found
            Tour-->>Booking: 404 Not Found
            Booking-->>Gateway: 404 Not Found
            Gateway-->>Client: 404 Not Found<br/>{error: "Tour not found"}
        else Tour exists
            Tour-->>Booking: 200 OK {tour details}
            Booking->>Booking: validate dates<br/>(dates in future, tour available)
            alt Validation fails
                Booking-->>Gateway: 400 Bad Request
                Gateway-->>Client: 400 Bad Request<br/>{error: "Invalid booking dates"}
            else Validation passes
                Booking->>Booking: create booking entity<br/>(bookingId, userId from JWT, tourId, dates)
                Booking->>BookingRepo: store booking
                Booking-->>Gateway: 201 Created<br/>{bookingId, tourId, status, dates}
                Gateway-->>Client: 201 Created<br/>{bookingId, tourId, status, dates}
            end
        end
    end
```

**Key Steps**:
1. Client includes JWT token in Authorization header
2. API Gateway validates token (extracts userId and role)
3. Booking Service validates tour exists by calling Tour Service
4. Booking Service validates business rules (dates in future, tour available on those dates)
5. If valid: booking entity created and stored with unique bookingId
6. Response includes booking details with status (typically `PENDING` or `CONFIRMED`)

**Service Dependencies**:
- **Synchronous**: Booking Service → Tour Service (tour validation)
- **Authentication**: JWT token validation at Gateway layer
- **Authorization**: Users can only create bookings for themselves (userId extracted from JWT)

**Error Scenarios**:
- 401: Invalid or expired JWT token
- 404: Tour ID does not exist
- 400: Invalid booking dates or tour not available on requested dates

---

## Pattern 5: Retrieve User Booking History (Authenticated)

**Scenario**: User retrieves their booking history

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway
    participant Booking as Booking Service
    participant BookingRepo as Booking Repository<br/>(ConcurrentHashMap)
    
    Client->>Gateway: GET /api/v1/bookings?userId=user123<br/>Authorization: Bearer <JWT>
    Gateway->>Gateway: validate JWT and extract userId
    alt JWT invalid or userId mismatch
        Gateway-->>Client: 401 Unauthorized
    else Authorized
        Gateway->>Booking: route request
        Booking->>BookingRepo: query bookings by userId
        BookingRepo-->>Booking: list of bookings
        Booking-->>Gateway: 200 OK<br/>[{booking1}, {booking2}, ...]
        Gateway-->>Client: 200 OK<br/>[{booking1}, {booking2}, ...]
    end
```

**Key Steps**:
1. Client includes JWT token and specifies userId in query parameter
2. API Gateway validates token and verifies userId matches the token's userId (prevents users from viewing others' bookings)
3. Booking Service queries repository by userId
4. Booking list returned

**Authorization Rule**: Users can only retrieve their own bookings. Admins may have elevated access (to be implemented).

---

## Data Consistency Patterns

### Pattern: Strong Consistency (In-Memory)

**Current Implementation**: All services use in-memory `ConcurrentHashMap` storage within a single JVM, providing strong consistency.

- **Reads**: Always reflect the latest writes (no stale data)
- **Writes**: Atomic operations via `ConcurrentHashMap` methods
- **Transactions**: Not applicable (no database transactions)

### Pattern: Eventual Consistency (Target for Distributed Services)

**Future State**: When services are distributed with separate databases, eventual consistency patterns will be required for cross-service data.

**Example Scenario**: Booking Service caches tour availability data from Tour Service
- **Challenge**: Tour availability may change after cache is populated
- **Solution**: Event-driven cache invalidation or short TTL (Time-To-Live) on cached data
- **Trade-off**: Slight risk of booking a tour that just became unavailable vs. reduced latency

---

## Error Handling Patterns

### Pattern: Fail Fast with Clear Errors

All services validate inputs immediately and return specific error messages:

| HTTP Status | Scenario | Example Response |
|-------------|----------|------------------|
| 400 Bad Request | Invalid input format or business rule violation | `{error: "Invalid booking dates"}` |
| 401 Unauthorized | Missing, invalid, or expired JWT token | `{error: "Invalid or expired token"}` |
| 404 Not Found | Resource does not exist | `{error: "Tour not found"}` |
| 409 Conflict | Uniqueness constraint violation | `{error: "Username already exists"}` |
| 500 Internal Server Error | Unexpected service failure | `{error: "Internal server error"}` |

### Pattern: Circuit Breaker (Target for Service-to-Service Calls)

**Not Yet Implemented**: Future Booking Service → Tour Service calls should use circuit breaker pattern (Resilience4j) to prevent cascading failures:

- **Closed State**: Normal operation, requests flow through
- **Open State**: After threshold of failures, circuit opens and requests fail fast
- **Half-Open State**: Periodic retry attempts to check if downstream service recovered

---

## Summary

These data flow patterns demonstrate:
1. **Clear service boundaries** with REST API contracts
2. **Synchronous validation** for critical operations (tour existence check before booking)
3. **JWT-based authorization** with user context propagation
4. **Strong consistency** in current in-memory implementation
5. **Fail-fast error handling** with specific HTTP status codes
