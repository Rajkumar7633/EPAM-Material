# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build (skip tests)
mvn clean package -DskipTests

# Run
mvn spring-boot:run
# or
java -jar target/java-maven-springboot-0.0.1-SNAPSHOT.jar

# Docker
docker build -t api-handler . && docker run -p 8080:8080 api-handler
```

No Maven wrapper is present — use a system-installed `mvn`. The app starts on port 8080. Swagger UI is at `http://localhost:8080/swagger-ui/index.html` (backed by the static spec at `/openapi.json`).

## Tests

```bash
mvn test                                              # all tests
mvn test -Dtest=DemoApplicationTests                  # single class
mvn test -Dtest=DemoApplicationTests#contextLoads     # single method
```

The only current test is a Spring Boot context-load integration test. It uses JUnit 4 (`@RunWith(SpringRunner.class)`) despite Spring Boot 3 — a JUnit 4 dependency is explicitly declared in `pom.xml` to support this.

## Architecture

**Stack:** Spring Boot 3.0.3, Java 17, Maven, Springdoc OpenAPI. No database, no JPA/Hibernate/H2.

**Current state:** The project is a scaffold. Only `GET /api/hello` (returns `"Hello, EDP!"`) is implemented. The full REST API is specified in `src/main/resources/static/openapi.json`.

**Intended package structure** under `com.epam.edp.demo`:

| Package | Responsibility |
|---|---|
| `controller/` | HTTP layer only — no business logic |
| `service/` | Business logic via interfaces + implementations |
| `repository/` | `ConcurrentHashMap`-backed in-memory storage, seeded with spec example data |
| `mapper/` | DTO ↔ Entity conversion |
| `dto/` | Request/response DTOs |
| `entity/` | Domain model objects |

**Key design constraints:**
- **No JPA/Hibernate/Spring Data** — persistence is `ConcurrentHashMap` only
- Use `jakarta.*` imports throughout (not `javax.*`)
- Strict layer separation: no business logic in controllers or repositories
- Repositories are seeded with example data from the OpenAPI spec at construction time

## API Surface (from `openapi.json`, base path `/api/v1`)

- `POST /auth/sign-up`, `POST /auth/sign-in` — registration and JWT auth (returns role: CUSTOMER / TRAVEL_AGENT / ADMIN)
- `GET /tours/destinations`, `GET /tours/available`, `GET /tours/{id}`, `GET /tours/{id}/reviews` — tour catalog
- `POST /bookings`, `GET /bookings?userId=` — bookings (Bearer JWT required)

## Custom Slash Command

`/generate-project-files` — scaffolds all layers (controller, service, repository, mapper, dto, entity) for every endpoint in `openapi.json`. Use this as the primary tool to build out the full API implementation.
