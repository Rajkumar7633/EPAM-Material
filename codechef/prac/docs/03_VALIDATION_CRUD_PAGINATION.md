# Part 3: Validation, CRUD Operations & Pagination

[← Back to Part 2](./02_SPRING_REST_CONTROLLERS.md) | [Continue to Part 4 →](./04_SWAGGER_BEST_PRACTICES.md)

---

## 7. REST Validation with Hibernate Validator

### The Validation Stack

Spring Boot uses **JSR-380 (Bean Validation 2.0)** with **Hibernate Validator** as the implementation.

**Two-stage process:**
1. Annotate model/DTO fields with constraint annotations
2. Trigger validation with `@Valid` on `@RequestBody` parameter

---

### Validation Example

```java
public class EmployeeRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
    private String name;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "10000", message = "Minimum salary is 10000")
    @DecimalMax(value = "1000000", message = "Maximum salary is 1000000")
    private BigDecimal salary;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    @NotNull(message = "Department is required")
    private String department;

    @Past(message = "Joining date must be in the past")
    private LocalDate joiningDate;
    
    // Getters and setters...
}
```

### Using in Controller

```java
@PostMapping
public ResponseEntity<Employee> create(
        @Valid @RequestBody EmployeeRequest req) {  // @Valid triggers validation
    Employee saved = employeeService.create(req);
    return ResponseEntity.status(201).body(saved);
}
```

---

### Common Validation Annotations

| Annotation | Purpose | Example |
|-----------|---------|---------|
| `@NotNull` | Field cannot be null | Required object fields |
| `@NotBlank` | String cannot be null, empty, or whitespace | Required String fields |
| `@NotEmpty` | Collection/String cannot be null or empty | Required list fields |
| `@Size(min,max)` | String/Collection length constraint | `@Size(min=2, max=50)` |
| `@Min` / `@Max` | Numeric value constraint | `@Min(0)` for age |
| `@Email` | Valid email format | user@domain.com |
| `@Pattern(regexp)` | Regex pattern match | Phone number format |
| `@Past` / `@Future` | Date must be past/future | Birth date validation |
| `@Positive` / `@Negative` | Number must be > 0 or < 0 | Price, quantity fields |
| `@DecimalMin` / `@DecimalMax` | BigDecimal constraints | Salary range |

---

### @NotNull vs @NotEmpty vs @NotBlank

| Annotation | Works On | Null | Empty String | Whitespace |
|-----------|----------|------|--------------|------------|
| `@NotNull` | Any type | ❌ Fails | ✅ Passes | ✅ Passes |
| `@NotEmpty` | String/Collection | ❌ Fails | ❌ Fails | ✅ Passes |
| `@NotBlank` | String only | ❌ Fails | ❌ Fails | ❌ Fails |

**Best Practice:**
- Use `@NotBlank` for String fields with meaningful content
- Use `@NotNull` for non-String required fields
- Use `@NotEmpty` for required collections

---

### Custom Validation

Create custom validators for business-specific rules.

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
        if (email == null) return true; // Let @NotNull handle nulls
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

## 8. Implementing REST CRUD Operations with JPA

### Full CRUD Architecture

**Layered Architecture:**
1. **Entity Layer** — Data model (JPA entities)
2. **Repository Layer** — Data access (Spring Data JPA)
3. **Service Layer** — Business logic
4. **Controller Layer** — HTTP concerns (REST endpoints)

---

### 1. Entity Layer

```java
@Entity
@Table(name = "employees")
public class Employee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private BigDecimal salary;
    private String department;

    @CreatedDate
    private LocalDateTime createdAt;
    
    // Getters, setters, constructors...
}
```

---

### 2. Repository Layer

```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // Spring Data JPA generates implementation automatically
    List<Employee> findByDepartment(String department);
    Optional<Employee> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Employee> findBySalaryGreaterThan(BigDecimal amount);
}
```

**What JpaRepository provides:**
- `findAll()` — Get all records
- `findById(Long id)` — Get by ID
- `save(Employee emp)` — Insert or update
- `deleteById(Long id)` — Delete by ID
- `count()` — Count total records
- And many more...

---

### 3. Service Layer

```java
@Service
@Transactional
public class EmployeeService {

    @Autowired
    private EmployeeRepository repo;

    public List<Employee> findAll() { 
        return repo.findAll(); 
    }

    public Optional<Employee> findById(Long id) { 
        return repo.findById(id); 
    }

    public Employee create(EmployeeRequest req) {
        Employee emp = new Employee();
        emp.setName(req.getName());
        emp.setEmail(req.getEmail());
        emp.setSalary(req.getSalary());
        emp.setDepartment(req.getDepartment());
        return repo.save(emp);
    }

    public Employee update(Long id, EmployeeRequest req) {
        Employee emp = repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        emp.setName(req.getName());
        emp.setEmail(req.getEmail());
        emp.setSalary(req.getSalary());
        emp.setDepartment(req.getDepartment());
        return repo.save(emp);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResourceNotFoundException("Employee", id);
        }
        repo.deleteById(id);
    }
}
```

**Why @Transactional?**
- Wraps method in database transaction
- Auto-commits on success
- Auto-rollback on exception
- Multiple repository calls in single atomic transaction

---

### 4. Controller Layer (Complete CRUD)

```java
@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService service;

    // CREATE
    @PostMapping
    public ResponseEntity<Employee> create(@Valid @RequestBody EmployeeRequest req) {
        Employee created = service.create(req);
        URI uri = URI.create("/api/v1/employees/" + created.getId());
        return ResponseEntity.created(uri).body(created);
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<Employee>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getOne(@PathVariable Long id) {
        return service.findById(id)
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Employee> update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

### PUT vs PATCH

| Aspect | PUT | PATCH |
|--------|-----|-------|
| **Purpose** | Replace entire resource | Partial update |
| **Fields** | Must send ALL fields | Send only changed fields |
| **Idempotent** | ✅ Yes | ⚠️ Maybe |
| **Example** | Update full employee object | Update only salary |

```java
// PUT — Replace entire resource
@PutMapping("/{id}")
public Employee updateFull(@PathVariable Long id, @RequestBody Employee emp) {
    return service.replaceEmployee(id, emp);
}

// PATCH — Partial update
@PatchMapping("/{id}")
public Employee updatePartial(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
    return service.partialUpdate(id, updates);
}
```

---

## 9. Pagination and Sorting

### Why Pagination is Non-Negotiable

**Without pagination:**
- 1 million records = hundreds of MB memory
- Network transfer overload
- Client crashes
- Request timeouts

**Pagination is mandatory for production APIs!**

---

### Spring Data's Pageable Interface

Spring Data JPA provides `Pageable` and `Page<T>` that handle pagination automatically.

---

### Repository (No Extra Code Needed)

```java
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    // JpaRepository already has findAll(Pageable) built-in!
    Page<Employee> findByDepartment(String department, Pageable pageable);
}
```

---

### Service Layer

```java
@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository repo;

    public Page<Employee> findAll(Pageable pageable) {
        return repo.findAll(pageable);
    }
}
```

---

### Controller with Pagination Parameters

```java
@GetMapping
public ResponseEntity<Page<Employee>> getAll(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size,
    @RequestParam(defaultValue = "id") String sortBy,
    @RequestParam(defaultValue = "asc") String direction) {

    // Create Sort object
    Sort sort = direction.equalsIgnoreCase("desc")
        ? Sort.by(sortBy).descending()
        : Sort.by(sortBy).ascending();

    // Create Pageable object
    Pageable pageable = PageRequest.of(page, size, sort);
    
    // Get paginated result
    Page<Employee> result = service.findAll(pageable);
    
    return ResponseEntity.ok(result);
}
```

---

### API Usage Examples

```http
# Get first page (default)
GET /api/employees

# Get page 2 with 5 items
GET /api/employees?page=1&size=5

# Sort by salary (descending)
GET /api/employees?sortBy=salary&direction=desc

# Combined: Top 10 highest salaries
GET /api/employees?page=0&size=10&sortBy=salary&direction=desc
```

---

### Paginated Response Structure

```json
{
  "content": [
    { "id": 1, "name": "Alice", "salary": 95000 },
    { "id": 2, "name": "Bob", "salary": 88000 }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": { "sorted": true }
  },
  "totalElements": 247,
  "totalPages": 25,
  "last": false,
  "first": true,
  "numberOfElements": 2,
  "empty": false
}
```

---

### Query Parameters

| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | 0 | Page number (0-indexed) |
| `size` | 10 | Items per page |
| `sortBy` | id | Field to sort by |
| `direction` | asc | asc or desc |

---

### Offset-Based vs Cursor-Based Pagination

#### Offset-Based (page=0&size=10)
✅ **Pros:**
- Simple to implement
- Works for most cases
- Jump to any page

❌ **Cons:**
- Performance degrades with large page numbers
- "Page drift" when data changes

#### Cursor-Based (lastId=100)
✅ **Pros:**
- Fast for large datasets
- Consistent under data changes
- Good for infinite scroll

❌ **Cons:**
- Can't jump to specific page
- More complex

```java
// Cursor-based example
@GetMapping("/cursor")
public List<Employee> getCursor(
    @Request Param Long lastId,
    @RequestParam(defaultValue = "10") int limit) {
    
    Pageable pageable = PageRequest.of(0, limit);
    return repo.findByIdGreaterThan(lastId, pageable);
}
```

**Use offset-based for admin UIs, cursor-based for infinite scroll APIs.**

---

[← Back to Part 2](./02_SPRING_REST_CONTROLLERS.md) | [Continue to Part 4 →](./04_SWAGGER_BEST_PRACTICES.md)

