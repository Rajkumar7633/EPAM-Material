# Part 2: Spring REST Controllers & Request Handling

[← Back to Part 1](./01_REST_FUNDAMENTALS.md) | [Continue to Part 3 →](./03_VALIDATION_CRUD_PAGINATION.md)

---

## 4. Spring REST Controllers

### @RestController Annotation

`@RestController` is a composed annotation combining `@Controller` + `@ResponseBody`.

```java
// These are equivalent:

// Option 1:
@Controller
@ResponseBody
public class EmployeeController { }

// Option 2 (Recommended):
@RestController
public class EmployeeController { }
```

**What it does:**
- `@Controller` — Registers class as Spring MVC controller bean
- `@ResponseBody` — Serializes return values to JSON/XML (not view names)

### Complete Controller Example

```java
@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable Long id) {
        return employeeService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Employee> createEmployee(@Valid @RequestBody EmployeeRequest req) {
        Employee saved = employeeService.create(req);
        URI location = URI.create("/api/v1/employees/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest req) {
        return ResponseEntity.ok(employeeService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

### URL Mapping Annotations

| Annotation | HTTP Method | Usage |
|-----------|-------------|-------|
| `@GetMapping` | GET | Retrieve resource(s). Safe & idempotent. Cacheable. |
| `@PostMapping` | POST | Create new resource. NOT idempotent. Returns 201. |
| `@PutMapping` | PUT | Replace entire resource. Idempotent. Send full object. |
| `@PatchMapping` | PATCH | Partial update. Send only changed fields. |
| `@DeleteMapping` | DELETE | Remove resource. Idempotent. Returns 204. |

---

### @PathVariable vs @RequestParam vs @RequestBody

#### 1. @PathVariable — Part of URL Path

```java
// URL: GET /employees/42
@GetMapping("/{id}")
public Employee getEmployee(@PathVariable Long id) {
    return employeeService.findById(id);
}
```

**Use for:** Resource identifiers (mandatory part of URL)

#### 2. @RequestParam — Query String Parameters

```java
// URL: GET /employees?department=IT&active=true
@GetMapping
public List<Employee> getEmployees(
    @RequestParam(required = false) String department,
    @RequestParam(defaultValue = "true") boolean active) {
    return employeeService.findByDeptAndStatus(department, active);
}
```

**Use for:** Filtering, sorting, pagination parameters (optional)

#### 3. @RequestBody — HTTP Request Body

```java
// POST /employees
// Body: { "name": "Alice", "salary": 75000, "department": "IT" }
@PostMapping
public ResponseEntity<Employee> createEmployee(@Valid @RequestBody EmployeeRequest request) {
    Employee saved = employeeService.create(request);
    URI location = URI.create("/api/v1/employees/" + saved.getId());
    return ResponseEntity.created(location).body(saved);
}
```

**Use for:** Creating/updating resources (JSON/XML in request body)

---

### Quick Comparison

| Annotation | Location in Request | Mandatory | Example |
|------------|---------------------|-----------|---------|
| `@PathVariable` | URL path | Usually yes | `/employees/{id}` where id=42 |
| `@RequestParam` | Query string | Optional | `/employees?dept=IT&active=true` |
| `@RequestBody` | Request body | Yes for POST/PUT | JSON object in body |

---

## 5. Request and Response Handling

### How Jackson Works

**Jackson** is the default JSON library in Spring Boot.

#### Serialization (Java → JSON)

When a controller returns an object, Spring's `MappingJackson2HttpMessageConverter` calls `ObjectMapper.writeValueAsString()`.

```java
@GetMapping("/{id}")
public Employee getEmployee(@PathVariable Long id) {
    return employeeService.findById(id); // Jackson converts to JSON
}
```

#### Deserialization (JSON → Java)

When `@RequestBody` is used, Jackson reads JSON and calls setters (or sets fields directly).

```java
@PostMapping
public Employee create(@RequestBody EmployeeRequest req) {
    // Jackson converts JSON to EmployeeRequest object
    return employeeService.create(req);
}
```

---

### Jackson Annotations

```java
public class Employee {
    @JsonProperty("employee_id")   // Custom JSON key name
    private Long id;

    @JsonIgnore                    // Exclude from JSON
    private String password;

    @JsonFormat(pattern = "dd-MM-yyyy") // Date format
    private LocalDate joiningDate;

    @JsonInclude(Include.NON_NULL)  // Exclude null fields
    private String middleName;
}
```

---

### ResponseEntity — Full HTTP Response Control

`ResponseEntity<T>` wraps response body with HTTP metadata (status code, headers).

#### Why use ResponseEntity?

Direct return = automatic 200 OK. ResponseEntity gives control over status codes.

```java
// Return 200 OK
@GetMapping("/{id}")
public ResponseEntity<Employee> getEmployee(@PathVariable Long id) {
    Optional<Employee> employee = service.findById(id);
    if (employee.isPresent()) {
        return ResponseEntity.ok(employee.get());           // 200 OK
    } else {
        return ResponseEntity.notFound().build();           // 404 Not Found
    }
}

// Return 201 Created
@PostMapping
public ResponseEntity<Employee> createEmployee(@RequestBody Employee emp) {
    Employee saved = service.save(emp);
    URI uri = URI.create("/api/v1/employees/" + saved.getId());
    return ResponseEntity.created(uri).body(saved);        // 201 Created
}

// Return 204 No Content
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
    service.deleteById(id);
    return ResponseEntity.noContent().build();             // 204 No Content
}

// Add custom headers
@GetMapping("/export")
public ResponseEntity<byte[]> exportReport() {
    byte[] data = reportService.generate();
    return ResponseEntity.ok()
        .header("Content-Disposition", "attachment; filename=report.csv")
        .header("Content-Type", "text/csv")
        .body(data);
}
```

---

### ResponseEntity Builder Methods

| Method | Status Code | When to Use |
|--------|-------------|-------------|
| `ok()` | 200 | Successful GET/PUT/PATCH |
| `created(URI)` | 201 | Resource created (POST) |
| `noContent()` | 204 | Successful DELETE/PUT (no body) |
| `badRequest()` | 400 | Validation failed |
| `notFound()` | 404 | Resource doesn't exist |
| `internalServerError()` | 500 | Unexpected error |

---

## 6. Error & Exception Handling

### Why Global Exception Handling Matters

Without proper exception handling:
- Spring returns default whitelabel error page (not useful for APIs)
- OR returns raw stack trace (security vulnerability!)

**Goal:** Return structured, consistent error responses with appropriate HTTP status codes.

---

### @RestControllerAdvice — Global Exception Handler

`@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`

```java
// 1. Create standardized error response
public class ErrorResponse {
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;

    // Constructors, getters, setters...
}

// 2. Create custom exceptions
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
    }
}

// 3. Global exception handler
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handle resource not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex, 
            HttpServletRequest request) {
        
        ErrorResponse error = new ErrorResponse(
            404, 
            "Not Found", 
            ex.getMessage(), 
            request.getRequestURI(), 
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Handle validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException ex) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err ->
            errors.put(err.getField(), err.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(errors);
    }

    // Catch-all for unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex, 
            HttpServletRequest request) {
        
        ErrorResponse error = new ErrorResponse(
            500, 
            "Internal Server Error",
            "An unexpected error occurred",  // Don't expose details!
            request.getRequestURI(), 
            LocalDateTime.now()
        );
        return ResponseEntity.internalServerError().body(error);
    }
}
```

---

### Error Response Example

**Request:**
```http
GET /api/employees/999
```

**Response:** (404 Not Found)
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with id: 999",
  "path": "/api/employees/999",
  "timestamp": "2026-05-22T14:30:00"
}
```

---

### Validation Error Response

**Request:**
```http
POST /api/employees
{
  "name": "",
  "email": "invalid-email",
  "salary": -1000
}
```

**Response:** (400 Bad Request)
```json
{
  "name": "Name is required",
  "email": "Must be a valid email address",
  "salary": "Salary must be positive"
}
```

---

### How @RestControllerAdvice Works Internally

1. Spring registers `@RestControllerAdvice` beans as `HandlerExceptionResolver`
2. When controller throws exception, `DispatcherServlet` catches it
3. Iterates through `ExceptionResolvers`
4. `ExceptionHandlerExceptionResolver` finds matching `@ExceptionHandler`
5. Method is invoked, return value serialized to JSON
6. Response written to client

**Priority:** More specific exception classes take priority over general ones.

---

### Best Practices for Exception Handling

✅ **DO:**
- Return consistent error structure
- Use appropriate HTTP status codes
- Log errors on server side
- Return user-friendly messages

❌ **DON'T:**
- Expose stack traces to clients
- Return internal system details
- Use generic 500 errors for everything
- Ignore validation errors

---

[← Back to Part 1](./01_REST_FUNDAMENTALS.md) | [Continue to Part 3 →](./03_VALIDATION_CRUD_PAGINATION.md)

