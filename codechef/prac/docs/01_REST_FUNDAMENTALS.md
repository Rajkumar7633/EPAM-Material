# RESTful Web Services with Spring REST
## Complete Learning Guide for Freshers to

 Advanced

**Covers:** REST Principles | Spring Controllers | CRUD & JPA | Validation | Exception Handling | Pagination | Swagger | Richardson Maturity Model | Best Practices | Interview Q&A

---

## Table of Contents

1. [Introduction to REST](#1-introduction-to-rest)
2. [Setting Up Spring REST](#2-setting-up-spring-rest)
3. [Richardson Maturity Model](#3-richardson-maturity-model)
4. [Spring REST Controllers](#4-spring-rest-controllers)
5. [Request and Response Handling](#5-request-and-response-handling)
6. [Error & Exception Handling](#6-error--exception-handling)
7. [REST Validation](#7-rest-validation)
8. [Implementing CRUD with JPA](#8-implementing-crud-with-jpa)
9. [Pagination and Sorting](#9-pagination-and-sorting)
10. [API Documentation with Swagger](#10-api-documentation-with-swagger)
11. [Best Practices](#11-best-practices)
12. [Interview Questions](#12-interview-questions)

---

## 1. Introduction to REST

### What is REST?

**REST (Representational State Transfer)** is an architectural style, NOT a protocol or standard. It was defined by Roy Fielding in his PhD dissertation at UC Irvine in 2000.

**Key Insight:** REST captures the architectural decisions that made the World Wide Web successful and applies those same principles to APIs.

### The 6 Architectural Constraints of REST

#### 1. **Statelessness** — The Most Critical Constraint

Every HTTP request must contain ALL information needed to understand the request. The server stores NO client session state between requests.

**Why it matters:**
- Enables horizontal scalability
- Any server in a cluster can handle any request
- Can restart servers without losing client context
- Simplifies load balancing

**Example:**
```
Bad:  Server remembers "user X is logged in"
Good: Client sends JWT token with EVERY request
```

#### 2. **Client-Server Separation**

- Client handles UI/UX
- Server handles data storage & business logic
- They communicate through a well-defined API contract
- Neither knows internal workings of the other

**Benefits:**
- Frontend and backend teams work independently
- Can replace frontend (web → mobile → desktop) without changing server
- Can swap databases without changing client

#### 3. **Uniform Interface** — REST's Defining Characteristic

Four sub-constraints:
1. **Resource identification** — Use URIs (`/employees/{id}`)
2. **Resource manipulation through representations** — Send JSON/XML
3. **Self-descriptive messages** — Each message has enough info to process it
4. **HATEOAS** — Responses include links to related actions

#### 4. **Layered System**

Client cannot tell if connected to end server or intermediary (load balancer, CDN, API gateway).

**Allows:** Security layers, caching layers, routing layers transparently

#### 5. **Cacheable**

Responses must define themselves as cacheable or non-cacheable using HTTP headers (`Cache-Control`, `ETag`, `Last-Modified`).

#### 6. **Code on Demand** (Optional)

Servers can send executable code (JavaScript). Most REST APIs don't use this.

---

### REST vs SOAP

| Aspect | REST | SOAP |
|--------|------|------|
| Type | Architectural Style | Protocol |
| Format | JSON/XML (flexible) | XML only |
| Communication | Stateless, resource-based | Stateful, action-based |
| URL Structure | `/employees/1` | `/employeeService` |
| Scalability | Excellent (stateless) | Good but complex |
| Caching | Built-in HTTP caching | Limited |
| Use Cases | Modern web APIs | Enterprise/Banking systems |

---

### Why is Statelessness Important?

**Benefits:**
1. **Horizontal Scalability** — Any server can handle any request
2. **Fault Tolerance** — Server restarts don't break clients
3. **Load Balancing** — No sticky sessions needed
4. **Easier Testing** — Each request is independent

**Tradeoff:** Each request is slightly larger (must carry authentication context like JWT)

---

### HTTP Methods in REST

| HTTP Method | Purpose | Idempotent | Safe | Example |
|-------------|---------|-----------|------|---------|
| **GET** | Retrieve resource(s) | ✅ Yes | ✅ Yes | Get employee list |
| **POST** | Create new resource | ❌ No | ❌ No | Create employee |
| **PUT** | Replace entire resource | ✅ Yes | ❌ No | Update full employee |
| **PATCH** | Partial update | ⚠️ Maybe | ❌ No | Update only salary |
| **DELETE** | Remove resource | ✅ Yes | ❌ No | Delete employee |

**Idempotent:** Calling multiple times = same result as calling once  
**Safe:** Does not modify server state

---

### HTTP Status Codes

#### Success (2xx)
- **200 OK** — Request succeeded (GET, PUT, PATCH)
- **201 Created** — Resource created (POST)
- **204 No Content** — Success, no response body (DELETE)

#### Client Errors (4xx)
- **400 Bad Request** — Validation failed
- **401 Unauthorized** — Authentication required
- **403 Forbidden** — Authenticated but not authorized
- **404 Not Found** — Resource doesn't exist
- **409 Conflict** — Duplicate resource / constraint violation

#### Server Errors (5xx)
- **500 Internal Server Error** — Unexpected server error
- **503 Service Unavailable** — Server temporarily down

---

## 2. Setting Up Spring REST

### Why Spring Boot for REST APIs?

**Before Spring Boot:**
- Dozens of XML configuration files
- Manual bean definitions
- Complex web server configuration

**With Spring Boot:**
- Single dependency (`spring-boot-starter-web`)
- Auto-configuration
- Embedded web server (Tomcat)

### Maven Dependencies (pom.xml)

```xml
<dependencies>
    <!-- Spring Web (REST API) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Data JPA (Database) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- H2 Database -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Lombok (optional) -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- Swagger/OpenAPI -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.3.0</version>
    </dependency>
</dependencies>
```

### Application Configuration (application.properties)

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/api

# Database Configuration
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Jackson (JSON) Configuration
spring.jackson.serialization.indent-output=true

# Swagger Configuration
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/api-docs
```

### What spring-boot-starter-web Includes:

1. **Spring MVC** — Web framework
2. **Jackson** — JSON serialization/deserialization
3. **Embedded Tomcat** — No external server needed
4. **Auto-configuration** — DispatcherServlet, MessageConverters
5. **Hibernate Validator** — Bean validation

---

## 3. Richardson Maturity Model

The Richardson Maturity Model classifies REST APIs into 4 levels based on how correctly they use REST principles.

### Level 0 — The Swamp of POX (Plain Old XML)

HTTP used only as a transport mechanism. Single endpoint, single HTTP method.

```http
POST /employeeService
Body: { "action": "getEmployee", "id": 1 }

POST /employeeService
Body: { "action": "deleteEmployee", "id": 1 }
```

**Problems:**
- URL carries no meaning
- HTTP verbs not used correctly
- No caching possible
- This is RPC over HTTP, NOT REST

### Level 1 — Resources

Different resources get different URLs, but still using single HTTP method (usually POST).

```http
POST /employees          (to create)
POST /employees/1        (to get employee 1)
POST /employees/1/delete (to delete)
```

**Progress:** URLs have meaning  
**Regression:** HTTP verbs still unused

### Level 2 — HTTP Verbs (Most Production APIs)

Correctly uses HTTP verbs and proper status codes.

```http
GET    /employees       → 200 OK (list all)
POST   /employees       → 201 Created (create)
GET    /employees/1     → 200 OK (get one)
PUT    /employees/1     → 200 OK (replace)
PATCH  /employees/1     → 200 OK (partial update)
DELETE /employees/1     → 204 No Content (delete)
```

**This is the minimum for production APIs!**

### Level 3 — HATEOAS (Hypermedia)

Responses include hypermedia links showing available actions.

```json
{
  "id": 1,
  "name": "Alice",
  "salary": 75000,
  "_links": {
    "self": { "href": "/employees/1" },
    "update": { "href": "/employees/1", "method": "PUT" },
    "delete": { "href": "/employees/1", "method": "DELETE" },
    "department": { "href": "/departments/5" }
  }
}
```

**Benefits:**
- Self-documenting API
- Clients discover actions from responses
- Truly decoupled from URL structure

---

### Summary Table

| Level | Feature | Status Codes | caching |
|-------|---------|--------------|---------|
| 0 | Single endpoint | Not meaningful | ❌ No |
| 1 | Multiple URIs | Not meaningful | ❌ No |
| 2 | HTTP Verbs | Proper codes | ✅ Yes |
| 3 | HATEOAS | Proper + links | ✅ Yes |

**Target:** Level 2 minimum, Level 3 ideal

---

[Continue to Part 2 →](./02_SPRING_REST_CONTROLLERS.md)

