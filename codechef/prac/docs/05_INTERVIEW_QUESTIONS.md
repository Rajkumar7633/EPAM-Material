# Part 5: REST API Interview Questions & Answers

[← Back to Part 4](./04_SWAGGER_BEST_PRACTICES.md)

---

## Complete Interview Preparation Guide

This guide contains 50+ commonly asked Spring REST interview questions with detailed answers.

---

## REST Fundamentals

### Q1: What is REST and how does it differ from SOAP?

**Answer:**

REST is an architectural style leveraging HTTP for communication using stateless, resource-based URIs with JSON/XML representations. SOAP is a protocol with strict XML messaging, WSDL contracts, and a fixed `/endpoint` structure.

| Aspect | REST | SOAP |
|--------|------|------|
| Type | Architectural Style | Protocol |
| Format | JSON/XML (flexible) | XML only |
| State | Stateless | Can be stateful |
| Caching | Yes (HTTP caching) | Limited |
| Performance | Faster (lightweight) | Slower (heavyweight) |
| Security | HTTPS, JWT, OAuth2 | WS-Security (built-in) |
| Use Case | Modern web APIs | Enterprise/Banking systems |

**When to use:**
- REST: Modern web/mobile APIs, microservices
- SOAP: Enterprise systems requiring strict contracts, transactions

---

### Q2: Why is statelessness so important in REST?

**Answer:**

Statelessness enables **horizontal scalability** — any server in a cluster can handle any request without needing shared session state.

**Benefits:**
1. **Scalability:** Add/remove servers freely; no sticky sessions
2. **Fault Tolerance:** Server restarts don't break clients
3. **Load Balancing:** Simple round-robin routing works
4. **Caching:** Easier to cache stateless requests
5. **Testing:** Each request is independent and testable

**Tradeoff:** Each request carries authentication context (e.g., JWT token), making requests slightly larger.

---

### Q3: What is idempotency in REST?

**Answer:**

An operation is **idempotent** if calling it multiple times produces the same result as calling it once.

| HTTP Method | Idempotent? | Explanation |
|------------|-------------|-------------|
| GET | ✅ Yes | Read same data multiple times |
| PUT | ✅ Yes | Replace resource with same data |
| DELETE | ✅ Yes | Delete already-deleted resource (still deleted) |
| POST | ❌ No | Creates new resource each time |
| PATCH | ⚠️ Maybe | Depends on implementation |

**Why it matters:** If a DELETE request times out, you can safely retry without risk of extra deletions.

**Example:**
```http
DELETE /employees/1  # Safe to retry if timeout
POST /employees      # Creates duplicate if retried
```

---

### Q4: Explain the 6 constraints of REST.

**Answer:**

1. **Statelessness:** Server stores no client state between requests
2. **Client-Server Separation:** UI and data storage are decoupled
3. **Uniform Interface:** Standardized communication (URIs, HTTP verbs, HATEOAS)
4. **Layered System:** Client can't tell if connected to endpoint or intermediary
5. **Cacheable:** Responses define if they can be cached
6. **Code on Demand (Optional):** Server can send executable code

---

## Richardson Maturity Model

### Q5: Explain the Richardson Maturity Model.

**Answer:**

Leonard Richardson's model classifies REST APIs into 4 levels:

**Level 0 — The Swamp of POX:**
- Single endpoint, single HTTP method
- Action described in request body
- Example: SOAP

**Level 1 — Resources:**
- Resource-based URLs
- Still using single HTTP method (usually POST)
- `/employees/1`, `/employees/2`

**Level 2 — HTTP Verbs:**
- Correct use of HTTP verbs (GET, POST, PUT, DELETE)
- Proper status codes (200, 201, 404, 400)
- **Minimum for production APIs**

**Level 3 — HATEOAS:**
- Responses include hypermedia links
- Client discovers actions from responses
- Self-documenting API

**Best Practice:** Target Level 2 minimum; Level 3 ideal but complex.

---

### Q6: What level of Richardson Maturity Model should we target?

**Answer:**

**Target Level 2** as the minimum for production APIs.

**Why:**
- Uses correct HTTP verbs and status codes
- Enables proper caching and proxying
- Works with HTTP infrastructure
- Well-understood and toolable
- Most public APIs (GitHub, Stripe, Twitter) operate at Level 2

**Level 3 (HATEOAS)** is ideal but adds complexity. Use selective HATEOAS links where beneficial.

---

## Spring REST Controllers

### Q7: What is the difference between @Controller and @RestController?

**Answer:**

```java
// @RestController is equivalent to:
@Controller
@ResponseBody
public class EmployeeController { }

// Idiomatic way:
@RestController
public class EmployeeController { }
```

**Difference:**
- `@Controller`: Spring MVC controller, returns view names (Thymeleaf/JSP)
- `@RestController`: REST API controller, returns data (JSON/XML)
- `@RestController` = `@Controller` + `@ResponseBody`

**Use:**
- `@Controller`: Traditional web apps with server-side rendering
- `@RestController`: REST APIs with JSON/XML responses

---

### Q8: What is the difference between @PathVariable and @RequestParam?

**Answer:**

| Annotation | Location | Purpose | Example |
|-----------|----------|---------|---------|
| `@PathVariable` | URL path | Resource identifier | `/employees/{id}` → id=42 |
| `@RequestParam` | Query string | Optional filters/parameters | `/employees?dept=IT` |

**Examples:**

```java
// @PathVariable — part of URL path
@GetMapping("/employees/{id}")
public Employee getOne(@PathVariable Long id) { }
// URL: GET /employees/42

// @RequestParam — query string
@GetMapping("/employees")
public List<Employee> getAll(
    @RequestParam(required = false) String department) { }
// URL: GET /employees?department=IT
```

**When to use:**
- `@PathVariable`: Mandatory resource identifiers
- `@RequestParam`: Optional filtering, sorting, pagination

---

### Q9: What does spring-boot-starter-web include?

**Answer:**

`spring-boot-starter-web` includes:

1. **Spring MVC** — Web framework for building REST APIs
2. **Jackson** — JSON library for serialization/deserialization
3. **Embedded Tomcat** — No external server needed
4. **Auto-configuration** — Automatic DispatcherServlet setup
5. **MessageConverters** — Including MappingJackson2HttpMessageConverter
6. **Hibernate Validator** — Bean validation support

When added to classpath, Spring Boot auto-configures a complete REST API stack.

---

### Q10: What is content negotiation?

**Answer:**

Content negotiation allows clients to specify the format they want via HTTP headers.

**Headers:**
- `Accept:` — Format client wants (JSON/XML)
- `Content-Type:` — Format client is sending

**Example:**

```http
# Client wants JSON
GET /api/employees/1
Accept: application/json

# Client wants XML
GET /api/employees/1
Accept: application/xml

# Client sending JSON
POST /api/employees
Content-Type: application/json
Body: { "name": "Alice", ... }
```

Spring's `ContentNegotiationManager` handles this automatically using appropriate `MessageConverter`.

---

## Request and Response Handling

### Q11: What happens internally when Spring receives JSON with @RequestBody?

**Answer:**

**Step-by-step process:**

1. **DispatcherServlet** receives HTTP request
2. Routes to appropriate controller method
3. Looks for `HttpMessageConverter` supporting `application/json`
4. **MappingJackson2HttpMessageConverter** handles JSON
5. Jackson's `ObjectMapper` reads request InputStream
6. Deserializes JSON to target Java class using setters/fields
7. If `@Valid` present, **Hibernate Validator** validates constraints
8. If validation fails, throws `MethodArgumentNotValidException`
9. Object passed to controller method

---

### Q12: Why use ResponseEntity instead of directly returning objects?

**Answer:**

Direct return = automatic **200 OK**. ResponseEntity gives full control over HTTP response.

**Benefits:**
1. **Custom status codes:** 201 Created, 204 No Content, 404 Not Found
2. **Custom headers:** Location, Content-Type, Cache-Control
3. **Conditional responses:** Empty body for errors

**Examples:**

```java
// Direct return — always 200 OK
@GetMapping("/{id}")
public Employee getOne(@PathVariable Long id) {
    return service.findById(id);  // Always 200
}

// ResponseEntity — full control
@GetMapping("/{id}")
public ResponseEntity<Employee> getOne(@PathVariable Long id) {
    return service.findById(id)
        .map(ResponseEntity::ok)              // 200 if found
        .orElse(ResponseEntity.notFound().build());  // 404 if not found
}
```

---

### Q13: What is the difference between PUT and PATCH?

**Answer:**

| Aspect | PUT | PATCH |
|--------|-----|-------|
| **Purpose** | Replace entire resource | Partial update |
| **Fields** | Must send ALL fields | Send only changed fields |
| **Idempotent** | ✅ Yes | ⚠️ Maybe |
| **Missing fields** | Set to null/default | Unchanged |

**Examples:**

```java
// PUT — Replace entire resource
@PutMapping("/{id}")
public Employee updateFull(
    @PathVariable Long id,
    @RequestBody Employee emp) {
    // All fields must be provided
}

// PATCH — Partial update
@PatchMapping("/{id}")
public Employee updatePartial(
    @PathVariable Long id,
    @RequestBody Map<String, Object> updates) {
    // Only include changed fields
}
```

---

## Exception Handling

### Q14: How does Spring's @RestControllerAdvice work internally?

**Answer:**

**Process:**

1. Spring registers `@RestControllerAdvice` beans as `HandlerExceptionResolver`
2. When controller throws exception, `DispatcherServlet` catches it
3. Iterates through registered `ExceptionResolvers`
4. `ExceptionHandlerExceptionResolver` finds `@RestControllerAdvice`
5. Matches exception type using class hierarchy
6. Invokes matching `@ExceptionHandler` method
7. Return value serialized to JSON (due to `@ResponseBody`)
8. Response written to client

**Priority:** More specific exception classes take priority over general ones.

---

### Q15: What is the difference between @ControllerAdvice and @RestControllerAdvice?

**Answer:**

```java
// @RestControllerAdvice is equivalent to:
@ControllerAdvice
@ResponseBody
public class GlobalExceptionHandler { }
```

**Use:**
- `@RestControllerAdvice`: REST APIs (returns JSON/XML)
- `@ControllerAdvice`: Traditional MVC (returns view names)

In REST API projects, always use `@RestControllerAdvice`.

---

## Validation

### Q16: What is the difference between @NotNull, @NotEmpty, and @NotBlank?

**Answer:**

| Annotation | Works On | Null | Empty String | Whitespace | Best For |
|-----------|----------|------|--------------|------------|----------|
| `@NotNull` | Any type | ❌ Fails | ✅ Passes | ✅ Passes | Required objects |
| `@NotEmpty` | String/Collection | ❌ Fails | ❌ Fails | ✅ Passes | Required collections |
| `@NotBlank` | String only | ❌ Fails | ❌ Fails | ❌ Fails | Required strings |

**Examples:**

```java
@NotNull
private String name;       // Fails on null, passes on "" and "   "

@NotEmpty
private String name;       // Fails on null and "", passes on "   "

@NotBlank
private String name;       // Fails on null, "", and "   " — STRICTEST
```

**Best Practice:**
- Use `@NotBlank` for String fields with meaningful content
- Use `@NotNull` for non-String required fields
- Use `@NotEmpty` for required collections

---

### Q17: How do you implement custom validation in Spring?

**Answer:**

**3-step process:**

```java
// Step 1: Create annotation
@Documented
@Constraint(validatedBy = UniqueEmailValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueEmail {
    String message() default "Email already registered";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

// Step 2: Create validator
public class UniqueEmailValidator 
        implements ConstraintValidator<UniqueEmail, String> {

    @Autowired
    private EmployeeRepository repo;

    @Override
    public boolean isValid(String email, ConstraintValidatorContext ctx) {
        if (email == null) return true;
        return !repo.existsByEmail(email);
    }
}

// Step 3: Use it
public class EmployeeRequest {
    @UniqueEmail
    @Email
    private String email;
}
```

---

## JPA and CRUD

### Q18: What does @Transactional do in the service layer?

**Answer:**

`@Transactional` wraps method execution in a database transaction.

**Behavior:**
- Method completes successfully → **COMMIT**
- Unchecked exception thrown → **ROLLBACK**
- Checked exception → **COMMIT** (unless specified otherwise)

**Benefits:**
1. **Atomicity:** All-or-nothing execution
2. **Unit of Work:** Hibernate tracks entity changes
3. **Multiple operations:** Single transaction for multiple repository calls

**Example:**

```java
@Service
@Transactional
public class EmployeeService {

    @Transactional
    public void transferEmployee(Long id, String newDept) {
        Employee emp = repo.findById(id).orElseThrow();
        emp.setDepartment(newDept);
        
        logService.logTransfer(emp);  // Participates in same transaction
        
        // If logService.logTransfer() fails, both operations rollback
    }
}
```

**Where to use:** Service layer (NOT repository layer) for business logic transactions.

---

### Q19: What causes LazyInitializationException and how to fix it?

**Answer:**

**Cause:**

JPA entity with lazy-loaded relationships is returned from controller. Jackson tries to serialize lazy collections, but Hibernate Session is already closed (transaction committed in service layer).

**Example:**

```java
@Entity
public class Employee {
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "employee")
    private List<Project> projects;  // Lazy-loaded
}

@GetMapping("/{id}")
public Employee getOne(@PathVariable Long id) {
    return service.findById(id);  // Session closed after this
    // Jackson tries to serialize projects → LazyInitializationException
}
```

**Solutions:**

1. **Use DTOs (RECOMMENDED):**
```java
public class EmployeeResponse {
    private Long id;
    private String name;
     // No lazy collections
}
```

2. **Use @EntityGraph:**
```java
@EntityGraph(attributePaths = {project"})
Optional<Employee> findById(Long id);
```

3. **Open Session in View (NOT recommended for production):**
```properties
spring.jpa.open-in-view=true
```

**Best Solution:** Always use DTOs to decouple API from JPA entities.

---

### Q20: What is the difference between @JsonManagedReference and @JsonBackReference?

**Answer:**

Used to handle bidirectional JPA relationships during JSON serialization to prevent infinite recursion.

**Example:**

```java
@Entity
public class Employee {
    @JsonManagedReference  // Parent side — serialized normally
    @OneToMany(mappedBy = "employee")
    private List<Project> projects;
}

@Entity
public class Project {
    @JsonBackReference  // Child side — excluded from serialization
    @ManyToOne
    private Employee employee;
}
```

**Alternative (Better):** Use DTOs to avoid this problem entirely.

---

## Pagination and Sorting

### Q21: How would you implement cursor-based pagination vs offset-based pagination?

**Answer:**

**Offset-Based (page=0&size=10):**

✅ **Pros:** Simple, jump to any page  
❌ **Cons:** Performance degrades, page drift

```java
@GetMapping
public Page<Employee> getAll(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size) {
    
    Pageable pageable = PageRequest.of(page, size);
    return repo.findAll(pageable);
}
```

**Cursor-Based (lastId=100):**

✅ **Pros:** Faster for large datasets, consistent under changes  
❌ **Cons:** Can't jump to specific page

```java
@GetMapping("/cursor")
public List<Employee> getCursor(
    @RequestParam Long lastId,
    @RequestParam(defaultValue = "10") int limit) {
    
    Pageable pageable = PageRequest.of(0, limit);
    return repo.findByIdGreaterThan(lastId, pageable);
}
```

**When to use:**
- Offset-based: Admin UIs, reports
- Cursor-based: Infinite scroll, mobile feeds

---

## Spring Boot & Auto-Configuration

### Q22: How does Spring Boot auto-configuration work?

**Answer:**

**Process:**

1. Spring Boot reads `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
2. Lists hundreds of `@Configuration` classes
3. Each uses conditional annotations to check if should activate:
   - `@ConditionalOnClass` — Class exists on classpath
   - `@ConditionalOnMissingBean` — Bean not already defined
   - `@ConditionalOnProperty` — Property value matches

**Example:**

```java
@Configuration
@ConditionalOnClass(DataSource.class)  // Only if DB driver present
@ConditionalOnMissingBean(DataSource.class)  // User hasn't defined one
public class DataSourceAutoConfiguration {
    @Bean
    public DataSource dataSource() {
        // Auto-configure DataSource
    }
}
```

---

### Q23: What is the difference between @Component, @Service, @Repository, and @Controller?

**Answer:**

All are **stereotypes of @Component** — they register class as Spring bean.

| Annotation | Purpose | Extra Functionality |
|-----------|---------|-------------------|
| `@Component` | Generic bean | None |
| `@Service` | Business logic layer | None (semantic only) |
| `@Repository` | Data access layer | **Exception translation** (DB→Spring) |
| `@Controller` | Spring MVC controller | **View resolution** |
| `@RestController` | REST API controller | `@ResponseBody` |

**Best Practice:** Use appropriate stereotype for clarity and any extra functionality.

---

## Security

### Q24: How do you secure a Spring REST API?

**Answer:**

**1. Add Dependencies:**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

**2. Configure Security:**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // For REST APIs
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui/**", "/api-docs/**").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2.jwt());
        
        return http.build();
    }
}
```

**3. JWT Authentication:**

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://auth.company.com
```

**4. Method-Level Security:**

```java
@PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/{id}")
public void delete(@PathVariable Long id) { }
```

---

### Q25: How do you handle CORS in Spring Boot?

**Answer:**

CORS (Cross-Origin Resource Sharing) controls which origins can access your API.

**Method 1: @CrossOrigin Annotation**

```java
@RestController
@CrossOrigin(origins = "https://frontend.com")
public class EmployeeController { }
```

**Method 2: Global Configuration**

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("https://frontend.com")
            .allowedMethods("GET", "POST", "PUT", "DELETE")
            .allowedHeaders("*")
            .allowCredentials(true)
            .maxAge(3600);
    }
}
```

**Security Warning:** Never use `allowedOrigins("*")` for APIs with sensitive data.

---

## Additional Questions

### Q26: What are the key best practices for designing a production-ready REST API?

**Answer:**

1. ✅ Use proper HTTP verbs and status codes
2. ✅ Design resource-based URIs (nouns, not verbs)
3. ✅ Use DTOs to decouple API from database
4. ✅ Implement global exception handling
5. ✅ Always paginate collection endpoints
6. ✅ Validate all incoming requests
7. ✅ Version your API from day one
8. ✅ Document with Swagger/OpenAPI
9. ✅ Never expose internal details (stack traces, entities)
10. ✅ Implement security (JWT + HTTPS + rate limiting)

---

### Q27: How do you test REST APIs in Spring Boot?

**Answer:**

```java
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnAllEmployees() throws Exception {
        mockMvc.perform(get("/api/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldCreateEmployee() throws Exception {
        String json = "{\"name\":\"Alice\",\"email\":\"alice@test.com\"}";
        
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void shouldReturn404ForNonExistentEmployee() throws Exception {
        mockMvc.perform(get("/api/employees/999"))
            .andExpect(status().isNotFound());
    }
}
```

---

## Quick Reference Card

### HTTP Status Codes

| Code | Name | When to Use |
|------|------|-------------|
| 200 | OK | Successful GET/PUT/PATCH |
| 201 | Created | Successful POST |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Validation failed |
| 401 | Unauthorized | Authentication required |
| 403 | Forbidden | Not authorized |
| 404 | Not Found | Resource doesn't exist |
| 409 | Conflict | Duplicate/constraint violation |
| 500 | Internal Server Error | Unexpected error |

### HTTP Methods

| Method | Idempotent | Safe | Purpose |
|--------|-----------|------|---------|
| GET | ✅ | ✅ | Retrieve |
| POST | ❌ | ❌ | Create |
| PUT | ✅ | ❌ | Replace |
| PATCH | ⚠️ | ❌ | Update |
| DELETE | ✅ | ❌ | Remove |

---

[← Back to Part 4](./04_SWAGGER_BEST_PRACTICES.md)

