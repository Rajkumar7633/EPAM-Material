[Architecture](../ARCHITECTURE.md) > Scalability and Performance

# Section 10: Scalability and Performance

## Performance Overview

This section defines scalability strategies, performance targets, and optimization techniques for the system.

---

## Performance Targets

### Response Time Targets (Production)

| Operation | Target p50 | Target p95 | Target p99 | Notes |
|-----------|-----------|-----------|-----------|-------|
| User sign-in | <100ms | <200ms | <300ms | Critical path |
| User sign-up | <150ms | <300ms | <500ms | Less critical |
| List tours | <100ms | <250ms | <400ms | High-traffic endpoint |
| Get tour details | <80ms | <150ms | <250ms | High-traffic endpoint |
| Create booking | <200ms | <400ms | <600ms | Includes tour validation |
| List bookings | <100ms | <200ms | <350ms | Per-user query |

**Current State**: Not measured (development phase with in-memory storage)

**Measurement**: Use Micrometer metrics with Prometheus (see [Technology Stack](06-technology-stack.md#observability--monitoring))

---

## Throughput Targets

| Metric | Target | Current | Notes |
|--------|--------|---------|-------|
| **Requests per second (total)** | 1000 RPS | [To be measured] | Across all endpoints |
| **Peak concurrent users** | 500 | [To be measured] | Authenticated users |
| **Bookings per day** | 10,000 | [To be measured] | Business metric |
| **Tours in catalog** | 1,000 | [To be measured] | Data volume |

---

## Scalability Strategy

### Horizontal Scaling (Microservices Target Architecture)

**Pattern**: Scale services independently based on load characteristics

| Service | Expected Load Pattern | Scaling Strategy |
|---------|----------------------|------------------|
| **Auth Service** | Moderate (sign-in bursts) | 2-5 replicas, scale on CPU/request rate |
| **Tour Service** | High (read-heavy, public) | 3-10 replicas, scale on request rate |
| **Booking Service** | Variable (write-heavy, auth) | 2-8 replicas, scale on request rate |

**Current State**: Single JVM instance (monolithic)

**Target State**: Independent container replicas per service

**Scaling Trigger**: CPU utilization >70% or request rate >100 RPS per instance

---

### Vertical Scaling (Current Monolithic State)

**Current Deployment**: Single Spring Boot application

**Scaling Option**: Increase JVM heap size and CPU allocation

**Limitations**:
- Single point of failure
- Maximum capacity limited by single-instance hardware
- No independent service scaling

**Recommended Migration**: Transition to horizontal scaling with microservices architecture

---

## Performance Optimization Techniques

### Caching Strategy

**Current State**: No caching (in-memory storage provides fast reads)

**Target State** (when persistent databases introduced):

#### 1. Application-Level Caching

**Technology**: Caffeine (in-process cache) or Redis (distributed cache)

**Cache Candidates**:

| Data | Cache Duration | Invalidation Strategy |
|------|---------------|----------------------|
| Tour catalog | 5 minutes | Time-to-live (TTL) + event-driven invalidation |
| Destination list | 15 minutes | TTL (rarely changes) |
| User profile | 10 minutes | Invalidate on user update |
| Tour reviews | 5 minutes | Invalidate on new review submission |

**Example Implementation** (Spring Cache):
```java
@Cacheable(value = "tours", key = "#tourId")
public Tour getTourById(String tourId) {
    return tourRepository.findById(tourId);
}

@CacheEvict(value = "tours", key = "#tourId")
public void updateTour(String tourId, Tour tour) {
    tourRepository.save(tour);
}
```

#### 2. HTTP Caching (CDN for Static Content)

**Candidates**:
- OpenAPI specification (`/openapi.json`)
- Swagger UI assets (`/swagger-ui/**`)
- Tour destination images (future)

**Headers**:
- `Cache-Control: public, max-age=3600` (1 hour cache)
- `ETag`: Content-based versioning for conditional requests

---

### Database Query Optimization (Future)

**Current State**: In-memory `ConcurrentHashMap` (O(1) lookups, no query optimization needed)

**Target State** (when databases introduced):

#### Indexing Strategy

**Auth Service (PostgreSQL)**:
```sql
CREATE INDEX idx_users_username ON users(username);
-- Speeds up sign-in queries: SELECT * FROM users WHERE username = ?
```

**Booking Service (PostgreSQL)**:
```sql
CREATE INDEX idx_bookings_user_id ON bookings(user_id);
-- Speeds up booking history: SELECT * FROM bookings WHERE user_id = ?
```

**Tour Service (MongoDB)**:
```javascript
db.tours.createIndex({ "destination": 1 });
db.tours.createIndex({ "price": 1, "availability": 1 });
// Speeds up tour searches by destination and price range
```

#### Query Patterns

**Avoid N+1 Queries**: Use batch fetches or joins to load related data in single query

**Pagination**: Limit result set size for list endpoints
```java
@GetMapping("/tours/available")
public Page<Tour> getAvailableTours(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size
) {
    return tourService.getAvailableTours(PageRequest.of(page, size));
}
```

---

### Connection Pooling (Future)

**Current State**: No database connections

**Target State**: Configure connection pool for each service's database

**HikariCP Configuration** (Spring Boot default):
```properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=2
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
```

**Guidelines**:
- **Auth Service**: Small pool (5-10 connections, low query volume)
- **Tour Service**: Medium pool (10-20 connections, read-heavy)
- **Booking Service**: Medium pool (10-15 connections, write-heavy)

---

### Asynchronous Processing (Future)

**Current State**: All operations synchronous

**Target Use Cases**:

#### 1. Email Notifications (Non-Critical)

**Pattern**: Publish event, process asynchronously

```java
// Synchronous booking creation
Booking booking = bookingService.createBooking(request);

// Asynchronous email notification (does not block response)
eventPublisher.publish(new BookingCreatedEvent(booking));

return ResponseEntity.status(201).body(booking);
```

**Benefits**:
- Faster response to client (don't wait for email service)
- Resilient to email service outages (retry via message queue)

#### 2. Batch Reports (Background Jobs)

**Pattern**: Schedule background tasks for resource-intensive operations

**Example**: Daily booking report generation (runs at 2 AM, does not impact user-facing API)

---

### Load Balancing

**Current State**: Single instance (no load balancing)

**Target State** (distributed microservices):

#### API Gateway Load Balancing

**Technology**: Kubernetes Service (round-robin) or Spring Cloud LoadBalancer

**Strategy**: Distribute requests across service replicas

```
Client → API Gateway → [Auth Service 1, Auth Service 2, Auth Service 3]
                    ↘ [Tour Service 1, Tour Service 2, ...]
                    ↘ [Booking Service 1, Booking Service 2, ...]
```

**Health Checks**: Only route to healthy instances (Spring Boot Actuator `/actuator/health`)

---

## Bottleneck Analysis

### Current Bottlenecks (In-Memory Architecture)

**1. Memory Capacity**:
- **Limitation**: All data stored in JVM heap (user data, tours, bookings)
- **Impact**: System crashes if heap exhausted (no persistent backup)
- **Mitigation**: Migrate to persistent databases

**2. Single-Threaded Bottlenecks**:
- **Potential**: Blocking operations in service layer
- **Mitigation**: Use async methods for non-critical operations (Spring @Async)

**3. CPU-Bound Operations**:
- **Example**: BCrypt password hashing (intentionally slow for security)
- **Mitigation**: Offload to separate thread pool, tune BCrypt work factor

---

### Future Bottlenecks (Distributed Microservices)

**1. Network Latency**:
- **Challenge**: Service-to-service calls introduce network overhead
- **Example**: Booking Service → Tour Service validation adds 10-50ms latency
- **Mitigation**: 
  - Cache frequently accessed data (tour catalog)
  - Use asynchronous patterns where possible
  - Colocate services in same data center/region

**2. Database Query Performance**:
- **Challenge**: Database queries slower than in-memory lookups
- **Mitigation**:
  - Proper indexing (see above)
  - Read replicas for read-heavy services (Tour Service)
  - Caching layer (Redis)

**3. Synchronous Dependencies**:
- **Challenge**: Booking Service blocked if Tour Service is down
- **Mitigation**:
  - Circuit breaker pattern (Resilience4j)
  - Fallback to cached tour data (eventual consistency acceptable)

---

## Capacity Planning

### Resource Requirements per Service (Target)

| Service | Replicas | CPU per Instance | Memory per Instance | Notes |
|---------|----------|-----------------|---------------------|-------|
| Auth Service | 2-5 | 500m (0.5 core) | 512Mi | Low traffic |
| Tour Service | 3-10 | 1000m (1 core) | 1Gi | High read traffic |
| Booking Service | 2-8 | 1000m (1 core) | 1Gi | Moderate write traffic |

**Autoscaling** (Kubernetes HPA):
- **Scale up**: When CPU >70% or request rate >100 RPS
- **Scale down**: When CPU <40% and request rate <50 RPS (with 5-minute cooldown)

---

## Performance Monitoring

### Key Metrics to Track

| Metric | Purpose | Alerting Threshold |
|--------|---------|-------------------|
| **Response Time (p95)** | Detect slow requests | >500ms for any endpoint |
| **Request Rate (RPS)** | Monitor load | >1000 RPS total (capacity planning) |
| **Error Rate** | Detect failures | >5% for 5 minutes |
| **JVM Heap Usage** | Prevent OutOfMemory errors | >85% |
| **Database Connection Pool** | Detect connection exhaustion | >80% utilized |
| **Circuit Breaker State** | Detect dependency failures | Transitions to OPEN state |

**Monitoring Stack** (target): Micrometer + Prometheus + Grafana (see [Technology Stack](06-technology-stack.md#observability--monitoring))

---

## Load Testing

**Purpose**: Validate performance targets and identify breaking points

**Tools**: JMeter, Gatling, k6, or Locust

**Test Scenarios**:

### Scenario 1: Peak Load Test

**Goal**: Validate system handles target 1000 RPS

**Profile**:
- Ramp up to 1000 RPS over 5 minutes
- Sustain 1000 RPS for 10 minutes
- Ramp down

**Success Criteria**:
- p95 latency <500ms
- Error rate <1%
- No crashes or OutOfMemory errors

---

### Scenario 2: Stress Test

**Goal**: Identify breaking point

**Profile**:
- Ramp up to 2000 RPS, then 3000 RPS, then 4000 RPS
- Identify at what point error rate exceeds 5%

**Expected Outcome**: Determine maximum capacity and plan scaling accordingly

---

### Scenario 3: Endurance Test

**Goal**: Detect memory leaks or resource exhaustion

**Profile**:
- Sustain 500 RPS for 4 hours
- Monitor JVM heap, database connections, thread count

**Success Criteria**:
- No memory leaks (heap usage stable over time)
- No connection pool exhaustion
- Performance remains consistent (no degradation)

---

## Performance Best Practices

1. **Avoid Premature Optimization**: Profile first, optimize second
2. **Use Caching Wisely**: Cache read-heavy, rarely-changing data only
3. **Database Indexing**: Index columns used in WHERE, ORDER BY, JOIN clauses
4. **Connection Pooling**: Never create new database connections per request
5. **Asynchronous Processing**: Offload non-critical operations (emails, reports)
6. **Pagination**: Always paginate large result sets (default 20 items per page)
7. **Circuit Breakers**: Fail fast on failing dependencies (prevent cascading failures)
8. **Timeouts**: Configure timeouts for all external calls (database, service-to-service, HTTP clients)

---

## Scalability Roadmap

### Phase 1: Current State (Monolithic)

- ✅ Single Spring Boot application
- ✅ In-memory storage (ConcurrentHashMap)
- ❌ No horizontal scaling
- ❌ No caching
- ❌ No performance monitoring

---

### Phase 2: Containerization & Monitoring

- [ ] Dockerize application
- [ ] Deploy to Kubernetes (horizontal pod autoscaling)
- [ ] Enable Micrometer metrics + Prometheus
- [ ] Configure Spring Boot Actuator health checks
- [ ] Baseline load testing (establish current capacity)

---

### Phase 3: Persistent Storage & Caching

- [ ] Migrate to persistent databases (PostgreSQL, MongoDB)
- [ ] Configure database connection pooling
- [ ] Implement application-level caching (Caffeine or Redis)
- [ ] Re-run load tests (measure impact of persistent storage)

---

### Phase 4: Distributed Microservices

- [ ] Extract services into separate deployable units
- [ ] Implement API Gateway (Spring Cloud Gateway)
- [ ] Configure circuit breakers (Resilience4j)
- [ ] Enable distributed tracing (Jaeger or Zipkin)
- [ ] Validate independent service scaling

---

## Summary

**Current Scalability**: Limited to single JVM instance (vertical scaling only)

**Target Scalability**: Independently scalable microservices with horizontal scaling (Kubernetes HPA)

**Key Performance Enablers**:
1. Horizontal scaling with container orchestration
2. Caching for read-heavy endpoints (Tour Service)
3. Database query optimization with proper indexing
4. Asynchronous processing for non-critical operations
5. Circuit breakers for resilience

**Next Steps**:
1. Establish baseline performance metrics (load testing)
2. Implement monitoring (Prometheus + Grafana)
3. Migrate to persistent databases with caching
4. Extract services for independent scaling
