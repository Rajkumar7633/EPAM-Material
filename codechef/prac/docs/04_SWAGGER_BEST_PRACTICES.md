# Part 4: Swagger Documentation & Best Practices

[← Back to Part 3](./03_VALIDATION_CRUD_PAGINATION.md) | [Continue to Part 5 →](./05_INTERVIEW_QUESTIONS.md)

---

## 10. API Documentation with Swagger/OpenAPI

### Why API Documentation Matters

Without documentation:
- Developers don't know what endpoints exist
- Unknown parameters and responses
- No error information
- APIs become unusable

**Swagger/OpenAPI** generates documentation automatically from code, keeping it always up-to-date.

---

### Setting Up SpringDoc OpenAPI

#### Step 1: Add Dependency (pom.xml)

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

#### Step 2: Configure (application.properties)

```properties
# Swagger/OpenAPI Configuration
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

#### Step 3: Access Swagger UI

After starting application:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/api-docs`

---

### OpenAPI Configuration Class

```java
@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Employee Management API")
                .version("v1.0")
                .description("RESTful API for managing employees")
                .contact(new Contact()
                    .name("API Team")
                    .email("api@company.com")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Development Server"),
                new Server()
                    .url("https://api.company.com")
                    .description("Production Server")
            ));
    }
}
```

---

### Documenting Controllers

```java
@RestController
@RequestMapping("/api/v1/employees")
@Tag(name = "Employee Management", 
     description = "APIs for managing employee records")
public class EmployeeController {

    @Operation(
        summary = "Get all employees",
        description = "Returns paginated list of all employees with sorting"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", 
            description = "List retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "500", 
            description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<Page<Employee>> getAll(Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Create new employee")
    @ApiResponse(responseCode = "201", description = "Employee created")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @PostMapping
    public ResponseEntity<Employee> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Employee data",
                required = true,
                content = @Content(schema = @Schema(implementation = EmployeeRequest.class)))
            @Valid @RequestBody EmployeeRequest req) {
        Employee saved = service.create(req);
        return ResponseEntity.status(201).body(saved);
    }

    @Operation(summary = "Get employee by ID")
    @ApiResponse(responseCode = "200", description = "Employee found")
    @ApiResponse(responseCode = "404", description = "Employee not found")
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getOne(
            @Parameter(description = "Employee ID", required = true, example = "1")
            @PathVariable Long id) {
        return service.findById(id)
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }
}
```

---

### Key OpenAPI Annotations

| Annotation | Purpose | Example |
|-----------|---------|---------|
| `@Tag` | Group endpoints | `@Tag(name = "Employees")` |
| `@Operation` | Describe endpoint | `@Operation(summary = "Get all")` |
| `@ApiResponse` | Document response codes | `@ApiResponse(responseCode = "200")` |
| `@Parameter` | Describe parameter | `@Parameter(description = "ID")` |
| `@Schema` | Describe model | `@Schema(implementation = Employee.class)` |

---

### Document Model/DTO Classes

```java
@Schema(description = "Employee request data")
public class EmployeeRequest {

    @Schema(description = "Employee name", example = "John Doe", required = true)
    @NotBlank
    private String name;

    @Schema(description = "Email address", example = "john@company.com", required = true)
    @Email
    private String email;

    @Schema(description = "Monthly salary", example = "75000", minimum = "10000")
    @Positive
    private BigDecimal salary;
}
```

---

## 11. Spring REST Best Practices

### URI Design Principles

✅ **DO:**
- Use nouns, not verbs: `/employees` not `/getEmployees`
- Use plural nouns: `/employees` not `/employee`
- Use lowercase with hyphens: `/employee-profiles`
- Nest sub-resources: `/employees/{id}/projects`
- Version API: `/api/v1/employees`
- Limit nesting (max 2-3 levels)

❌ **DON'T:**
- Use verbs in URLs
- Deep nesting (`/companies/{id}/departments/{id}/employees/{id}/projects`)
- Mix plural and singular
- Use underscores

---

### Good vs Bad URI Examples

| Bad ❌ | Good ✅ |
|--------|--------|
| `GET /getEmployees` | `GET /employees` |
| `POST /createEmployee` | `POST /employees` |
| `DELETE /deleteEmployee/1` | `DELETE /employees/1` |
| `GET /employee/getAllActive` | `GET /employees?active=true` |
| `/api/emp-service/v1/emp` | `/api/v1/employees` |
| `POST /employees/1/doRaise` | `PATCH /employees/1` (salary in body) |

---

### DTOs vs Entities — Critical Best Practice

**❌ NEVER expose JPA entities directly in controllers:**

```java
// BAD — Exposes entity
@PostMapping
public Employee createEmployee(@RequestBody Employee employee) {
    return repo.save(employee);
}
```

**Problems:**
- Exposes database structure to clients
- Risk of lazy loading exceptions
- JSON infinite recursion with bidirectional relationships
- Can't control what fields are exposed
- Security risk (password fields, internal flags)

**✅ Use DTOs (Data Transfer Objects):**

```java
// GOOD — Uses DTO
@PostMapping
public ResponseEntity<EmployeeResponse> create(
        @Valid @RequestBody EmployeeRequest request) {
    Employee entity = service.create(request);
    EmployeeResponse response = mapToResponse(entity);
    return ResponseEntity.status(201).body(response);
}
```

**Benefits:**
- Clean API contract
- Control over exposed fields
- No lazy loading issues
- Security (exclude sensitive fields)
- Validation separate from persistence

---

### API Versioning Strategies

#### 1. URI Versioning (Recommended)

```http
GET /api/v1/employees
GET /api/v2/employees
```

✅ **Pros:** Visible, easy to route, simple  
❌ **Cons:** Pollutes URI

#### 2. Header Versioning

```http
GET /api/employees
Accept: application/vnd.company.app-v1+json
```

✅ **Pros:** Clean URLs  
❌ **Cons:** Harder to test in browser

#### 3. Request Parameter

```http
GET /employees?version=1
```

✅ **Pros:** Simple  
❌ **Cons:** Clutters query parameters

#### 4. Subdomain

```http
https://v1.api.company.com/employees
https://v2.api.company.com/employees
```

✅ **Pros:** Good for large-scale APIs  
❌ **Cons:** Infrastructure overhead

**Most common:** URI versioning (`/api/v1/`)

---

### Security Best Practices

1. ✅ **Always validate input** — Never trust client data
2. ✅ **Use HTTPS only** — Never HTTP in production
3. ✅ **Implement authentication** — JWT or OAuth2 (not sessions)
4. ✅ **Hide internal errors** — Don't expose stack traces
5. ✅ **Implement rate limiting** — Prevent API abuse
6. ✅ **Configure CORS properly** — Restrict origins
7. ✅ **Set cache headers** — Don't cache sensitive data
8. ✅ **Log security events** — Track authentication failures
9. ✅ **Use OWASP guidelines** — Follow security standards
10. ✅ **Validate content types** — Prevent injection attacks

---

### Performance Best Practices

1. ✅ **Always paginate collections**
2. ✅ **Use database indexes** on frequently queried fields
3. ✅ **Implement caching** (Redis, EhCache)
4. ✅ **Use connection pooling** (HikariCP)
5. ✅ **Lazy load associations** when appropriate
6. ✅ **Use async processing** for long-running tasks
7. ✅ **Compress responses** (GZIP)
8. ✅ **Monitor performance** (metrics, logging)

---

### Code Organization Best Practices

```
src/main/java/com/company/
├── controller/      # REST endpoints
├── service/         # Business logic
├── repository/      # Data access
├── model/          # JPA entities
├── dto/            # Request/Response DTOs
├── exception/      # Custom exceptions
├── config/         # Spring configuration
└── util/           # Utility classes
```

**Principles:**
- Single Responsibility
- Dependency Injection
- Loose Coupling
- High Cohesion

---

### Logging Best Practices

```java
@RestController
@Slf4j  // Lombok annotation
public class EmployeeController {

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getOne(@PathVariable Long id) {
        log.info("Fetching employee with id: {}", id);
        
        try {
            Employee emp = service.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
            
            log.debug("Found employee: {}", emp.getName());
            return ResponseEntity.ok(emp);
            
        } catch (ResourceNotFoundException ex) {
            log.warn("Employee not found: {}", id);
            throw ex;
        } catch (Exception ex) {
            log.error("Error fetching employee: {}", id, ex);
            throw ex;
        }
    }
}
```

**Log Levels:**
- **ERROR:** Unexpected failures
- **WARN:** Potential issues (not found, validation)
- **INFO:** Important events (create, update, delete)
- **DEBUG:** Detailed state information
- **TRACE:** Very detailed (rarely used)

---

### Testing Best Practices

```java
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateEmployee() throws Exception {
        String json = "{\"name\":\"Alice\",\"email\":\"alice@test.com\",\"salary\":75000}";
        
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Alice"))
            .andExpect(jsonPath("$.email").value("alice@test.com"));
    }

    @Test
    void shouldReturn404ForNonExistentEmployee() throws Exception {
        mockMvc.perform(get("/api/employees/999"))
            .andExpect(status().isNotFound());
    }
}
```

---

### 10 Production-Ready Checklist

1. ✅ Proper HTTP verbs and status codes
2. ✅ Resource-based URIs (nouns, not verbs)
3. ✅ DTOs to decouple API from database
4. ✅ Global exception handling
5. ✅ Pagination for collections
6. ✅ Input validation (Bean Validation)
7. ✅ API versioning
8. ✅ Swagger/OpenAPI documentation
9. ✅ Security (JWT + HTTPS + rate limiting)
10. ✅ Comprehensive testing

---

[← Back to Part 3](./03_VALIDATION_CRUD_PAGINATION.md) | [Continue to Part 5 →](./05_INTERVIEW_QUESTIONS.md)

