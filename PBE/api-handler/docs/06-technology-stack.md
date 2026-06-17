[Architecture](../ARCHITECTURE.md) > Technology Stack

# Section 8: Technology Stack

## Technology Selection Overview

This section documents all technologies used in the system, their versions, and the rationale for their selection.

---

## Core Application Stack

### Language & Runtime

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Java** | 17 (LTS) | Application runtime | Long-term support, modern language features (records, sealed classes, pattern matching), excellent ecosystem |
| **Spring Boot** | 3.0.3 | Application framework | Industry-standard for Java microservices, comprehensive auto-configuration, embedded server, production-ready features |

**Key Spring Boot Modules**:
- `spring-boot-starter-web`: REST API support with embedded Tomcat
- `spring-boot-starter-security`: Authentication and authorization
- `spring-boot-actuator`: Health checks and operational endpoints

---

## API & Documentation

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Springdoc OpenAPI** | Latest compatible | API documentation | Auto-generates Swagger UI from code annotations, serves static OpenAPI spec |
| **OpenAPI Specification** | 3.0 | API contract definition | Industry standard for REST API documentation, enables code generation and contract testing |

**Swagger UI Endpoint**: `http://localhost:8080/swagger-ui/index.html`

**OpenAPI Spec Location**: `src/main/resources/static/openapi.json` (static spec served as source of truth)

---

## Security

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Spring Security** | 6.x (with Spring Boot 3.0.3) | Authentication & Authorization | Comprehensive security framework, JWT support, role-based access control |
| **JWT (JSON Web Tokens)** | Standard | Stateless authentication | Enables scalable stateless authentication, user context propagation across services |

**JWT Implementation**: Custom or library (to be specified during implementation - candidates: `jjwt`, `nimbus-jose-jwt`)

**Security Annotations**:
- `@PreAuthorize`: Method-level authorization based on roles
- `@Secured`: Role-based access control

**Password Hashing**: BCrypt (via `BCryptPasswordEncoder`) - recommended for production

---

## Data Storage

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **ConcurrentHashMap** | Built-in (Java) | In-memory data storage | Simple, thread-safe, no external dependencies, sufficient for development/demo |

**Current State**: In-memory storage only (no database)

**Target State** (production): Persistent database per service

**Candidate Databases for Future**:
- **PostgreSQL**: Relational data (Auth Service user data, Booking Service structured booking records)
- **MongoDB**: Document store (Tour Service tour catalog with flexible schema)
- **Redis**: Caching layer for frequently accessed data

---

## Build & Dependency Management

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Maven** | 3.x | Build tool | Standard Java build tool, dependency management, multi-module support |

**Maven Configuration**:
- **POM Location**: `pom.xml` at project root
- **Build Command**: `mvn clean package -DskipTests`
- **Run Command**: `mvn spring-boot:run`

**Key Maven Plugins**:
- `spring-boot-maven-plugin`: Creates executable JAR with embedded server
- `maven-compiler-plugin`: Java 17 compiler configuration

**No Maven Wrapper**: System-installed `mvn` must be available on PATH

---

## Testing

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **JUnit** | 4.x | Unit testing framework | Explicitly declared for compatibility with existing tests (note: Spring Boot 3 defaults to JUnit 5) |
| **Spring Test** | 6.x (with Spring Boot 3) | Integration testing | Spring Boot context loading for integration tests |

**Current Tests**:
- `DemoApplicationTests`: Spring Boot context load test (integration test)

**Test Execution**:
- All tests: `mvn test`
- Single test class: `mvn test -Dtest=DemoApplicationTests`
- Single test method: `mvn test -Dtest=DemoApplicationTests#contextLoads`

**Testing Strategy** (target):
- **Unit Tests**: Service layer logic with mocked repositories (Mockito)
- **Integration Tests**: Controller layer with Spring MockMvc or TestRestTemplate
- **Contract Tests**: Pact for service-to-service API contracts (future distributed services)
- **End-to-End Tests**: Postman/Newman collections for critical flows

**Candidate Testing Libraries**:
- **Mockito**: Mocking framework for unit tests
- **AssertJ**: Fluent assertion library
- **TestContainers**: Containerized test dependencies (databases, Kafka) for integration tests
- **REST Assured**: REST API testing library

---

## Containerization & Deployment

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Docker** | Latest | Container packaging | Standard for application deployment, consistent runtime environment |

**Dockerfile Location**: `Dockerfile` at project root

**Build & Run**:
```bash
docker build -t api-handler .
docker run -p 8080:8080 api-handler
```

**Container Orchestration** (target):
- **Kubernetes**: For production multi-service deployment
- **Docker Compose**: For local development multi-service testing

**Image Registry** (target):
- Docker Hub, AWS ECR, or Azure Container Registry

---

## Observability & Monitoring

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Spring Boot Actuator** | Built-in (Spring Boot 3) | Health checks, metrics | Production-ready operational endpoints |

**Actuator Endpoints**:
- `/actuator/health`: Application health check
- `/actuator/health/liveness`: Kubernetes liveness probe
- `/actuator/health/readiness`: Kubernetes readiness probe
- `/actuator/info`: Application information
- `/actuator/metrics`: Micrometer metrics (target)

**Logging**:
- **Logback**: Default logging framework with Spring Boot
- **SLF4J**: Logging facade

**Target Observability Stack**:
- **Micrometer + Prometheus**: Metrics collection and storage
- **Grafana**: Metrics visualization and dashboards
- **ELK Stack** (Elasticsearch, Logstash, Kibana): Log aggregation and search
- **Jaeger or Zipkin**: Distributed tracing (for microservices)

---

## Resilience & Fault Tolerance (Target)

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Resilience4j** | Latest | Circuit breaker, retry, rate limiter | Lightweight, Spring Boot integration, designed for microservices |

**Features to Implement**:
- **Circuit Breaker**: Prevent cascading failures in service-to-service calls
- **Retry**: Automatic retry for transient failures
- **Rate Limiter**: Protect services from overload
- **Bulkhead**: Isolate service dependencies

**Current State**: Not implemented (single JVM, no service-to-service network calls)

---

## API Gateway (Target)

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Spring Cloud Gateway** | Latest | API Gateway for distributed services | Native Spring Boot integration, reactive architecture, supports JWT validation and routing |

**Alternative Options**:
- **Kong**: Open-source API gateway with plugin ecosystem
- **AWS API Gateway**: Managed service for AWS deployments

**Current State**: Implicit gateway within Spring Boot application

---

## Version Control & CI/CD

| Technology | Version | Purpose | Rationale |
|-----------|---------|---------|-----------|
| **Git** | N/A | Version control | Industry standard |

**CI/CD Pipeline** (target):
- **GitHub Actions** or **GitLab CI** or **Jenkins**: Automated build, test, deploy
- **SonarQube**: Code quality and security scanning
- **Dependency Check**: Vulnerability scanning for dependencies

**Branch Strategy**: `main` (production), `documentation` (current branch for architecture docs), feature branches

---

## Cloud & Infrastructure (Target)

**Deployment Platform Options**:

| Platform | Use Case | Services Used |
|----------|----------|---------------|
| **AWS** | Cloud-native deployment | ECS/EKS (containers), RDS (database), S3 (storage), CloudWatch (monitoring) |
| **Azure** | Enterprise deployment | AKS (containers), Azure SQL, Blob Storage, Application Insights |
| **GCP** | Cloud-native deployment | GKE (containers), Cloud SQL, Cloud Storage, Cloud Monitoring |

**Current State**: Local development only (no cloud deployment)

---

## Development Tools

| Tool | Purpose |
|------|---------|
| **IntelliJ IDEA** or **VS Code** | IDE for development |
| **Postman** | API testing and manual endpoint verification |
| **Maven** | Build and dependency management |
| **Docker Desktop** | Local container runtime |
| **Git** | Version control |

---

## Technology Decision Drivers

### Why Spring Boot 3.0.3?
- Industry standard for Java microservices
- Comprehensive ecosystem (security, data, cloud)
- Production-ready features (Actuator, metrics)
- Simplified configuration via auto-configuration
- Native cloud support via Spring Cloud modules

### Why Java 17?
- LTS (Long-Term Support) with extended security updates
- Modern language features (records, sealed classes, pattern matching)
- Performance improvements over Java 11
- Industry adoption reaching critical mass

### Why In-Memory Storage (ConcurrentHashMap)?
- **Development Phase**: Simplifies setup (no database installation)
- **Demo/PoC**: Fast prototyping without infrastructure overhead
- **Trade-off**: Not suitable for production (data loss on restart, no persistence)
- **Migration Path**: Replace repositories with JPA/JDBC implementations without changing service layer

### Why JWT?
- **Stateless**: No server-side session storage required
- **Scalable**: Any service instance can validate tokens without shared state
- **Portable**: User context (role, userId) embedded in token, propagates across services
- **Trade-off**: Token size and revocation complexity vs. scalability benefits

### Why No JPA/Hibernate?
- Explicit project constraint: "No JPA/Hibernate/Spring Data"
- Current implementation uses in-memory storage only
- Repositories manually implement `ConcurrentHashMap` operations
- **Note**: This decision may be revisited if persistent databases are introduced

---

## Technology Stack Summary

```mermaid
graph TB
    subgraph Frontend["Client Applications"]
        Browser[Web Browser]
        Mobile[Mobile Apps]
    end
    
    subgraph API["API Layer"]
        SpringBoot["Spring Boot 3.0.3<br/>Java 17<br/>REST API"]
        Security["Spring Security<br/>JWT Tokens"]
        OpenAPI["Springdoc OpenAPI<br/>Swagger UI"]
    end
    
    subgraph Services["Service Layer"]
        AuthService["Auth Service<br/>(Spring @Service)"]
        TourService["Tour Service<br/>(Spring @Service)"]
        BookingService["Booking Service<br/>(Spring @Service)"]
    end
    
    subgraph Data["Data Layer"]
        Memory["ConcurrentHashMap<br/>In-Memory Storage"]
    end
    
    subgraph Build["Build & Deployment"]
        Maven["Maven<br/>Build Tool"]
        Docker["Docker<br/>Containerization"]
    end
    
    subgraph Monitoring["Observability"]
        Actuator["Spring Boot Actuator<br/>Health & Metrics"]
    end
    
    Browser --> SpringBoot
    Mobile --> SpringBoot
    SpringBoot --> Security
    SpringBoot --> OpenAPI
    SpringBoot --> AuthService
    SpringBoot --> TourService
    SpringBoot --> BookingService
    AuthService --> Memory
    TourService --> Memory
    BookingService --> Memory
    Maven -.builds.-> SpringBoot
    Docker -.packages.-> SpringBoot
    SpringBoot --> Actuator
```

---

## Version Matrix

| Component | Production Version | Development Version | Notes |
|-----------|-------------------|---------------------|-------|
| Java | 17 LTS | 17 LTS | Same in all environments |
| Spring Boot | 3.0.3 | 3.0.3 | Upgrade to latest 3.x patch recommended |
| JUnit | 4.x | 4.x | Consider migration to JUnit 5 |
| Maven | 3.8+ | 3.8+ | System-installed |
| Docker | Latest stable | Latest stable | - |
