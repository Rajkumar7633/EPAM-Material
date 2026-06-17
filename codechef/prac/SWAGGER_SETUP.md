# Swagger/OpenAPI Documentation Setup Guide

## What is Swagger?

**Swagger** (now OpenAPI) is a framework for automatically generating interactive API documentation from your Spring Boot code.

**Benefits:**
- 📖 Auto-generated, always up-to-date documentation
- 🧪 Interactive testing (no Postman needed!)
- 📝 Clear API contracts for frontend teams
- 🔍 Discover all endpoints automatically

---

## Setup Steps (Already Done!)

### 1. Added Dependency (pom.xml)

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### 2. Configuration (application.properties)

```properties
# Swagger/OpenAPI Configuration
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

### 3. OpenAPI Configuration Class

Located at: `src/main/java/org/example/config/OpenAPIConfig.java`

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
                    .name("API Support Team")
                    .email("api@company.com")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Development Server")
            ));
    }
}
```

### 4. Controller Annotations

Controllers are annotated with OpenAPI documentation:

```java
@RestController
@RequestMapping("api/employees")
@Tag(name = "Employee Management", description = "APIs for managing employees")
public class EmployeeController {

    @Operation(summary = "Get all employees with pagination")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "500", description = "Server error")
    })
    @GetMapping
    public ResponseEntity<Page<Employee>> getAll(...) { }
}
```

---

## Accessing Swagger UI

### Step 1: Start the Application

```powershell
cd C:\Users\RajKumar5\Desktop\codechef\prac
mvn spring-boot:run
```

### Step 2: Open Swagger UI

**URL:** http://localhost:8080/swagger-ui.html

### Step 3: Explore the API

You'll see:
- **Employee Management** — All employee endpoints grouped
- Each endpoint with method (GET, POST, PUT, DELETE)
- Request parameters and body schemas
- Response examples and status codes

---

## Using Swagger UI (Step-by-Step)

### Example: Create an Employee

**1. Open Swagger UI**
- Navigate to http://localhost:8080/swagger-ui.html

**2. Find POST /api/employees**
- Click to expand the endpoint

**3. Click "Try it out" button**
- Input field becomes editable

**4. Enter employee data**

```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "department": "IT",
  "salary": 75000
}
```

**5. Click "Execute" button**

**6. View Response**
- See HTTP status code (201 Created)
- View created employee with ID
- Response body shown in JSON

**7. Copy employee ID for next steps**

---

### Example: Get Employee by ID

**1. Find GET /api/employees/{id}**

**2. Click "Try it out"**

**3. Enter ID**
- Type: `1` (or ID from previous step)

**4. Click "Execute"**

**5. View Response**
- 200 OK → Employee found
- 404 Not Found → Employee doesn't exist

---

### Example: Test Pagination

**1. Find GET /api/employees (with pagination)**

**2. Click "Try it out"**

**3. Set Parameters:**
- page: `0`
- size: `5`
- sortBy: `salary`
- direction: `desc`

**4. Click "Execute"**

**5. View Paginated Response:**
```json
{
  "content": [...],
  "totalElements": 20,
  "totalPages": 4,
  "number": 0,
  "size": 5
}
```

---

## Swagger UI Features

### 1. Schemas Tab
- View all data models (Employee, EmployeeRequest)
- See field types and validation rules
- Example values provided

### 2. Responses Section
- All possible status codes listed
- Example responses for each code
- Error response formats

### 3. Request Body Section
- Interactive JSON editor
- Auto-complete for fields
- Required fields marked

### 4. curl Command
- Swagger generates curl command for each request
- Copy and run in terminal

---

## OpenAPI JSON Spec

**URL:** http://localhost:8080/api-docs

This provides machine-readable API specification in JSON format.

**Use for:**
- Importing into Postman
- Generating client SDKs
- API contract sharing with teams

---

## Key Swagger Annotations

### Controller Level

```java
@Tag(name = "Employee Management", description = "APIs for managing employees")
@RestController
public class EmployeeController { }
```

### Method Level

```java
@Operation(
    summary = "Get employee by ID",
    description = "Returns a single employee by their unique identifier"
)
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Employee found"),
    @ApiResponse(responseCode = "404", description = "Employee not found")
})
@GetMapping("/{id}")
public ResponseEntity<Employee> getOne(
    @Parameter(description = "Employee ID", example = "1")
    @PathVariable Long id) { }
```

### DTO/Model Level

```java
@Schema(description = "Employee request data")
public class EmployeeRequest {

    @Schema(description = "Employee name", example = "John Doe", required = true)
    @NotBlank
    private String name;
}
```

---

## Customization Options

### Change Swagger UI Path

```properties
# Default: /swagger-ui.html
# Custom: /docs
springdoc.swagger-ui.path=/docs
```

### Change API Docs Path

```properties
# Default: /api-docs
# Custom: /openapi
springdoc.api-docs.path=/openapi
```

### Disable Swagger in Production

```properties
# Disable in production
springdoc.swagger-ui.enabled=false
```

Or use profiles:

```properties
# application-prod.properties
springdoc.swagger-ui.enabled=false
```

---

## Testing Workflow with Swagger

### 1. Create Test Data

Use POST endpoints to create employees

### 2. Test Retrieval

Use GET endpoints to verify created data

### 3. Test Pagination

Try different page sizes and sort orders

### 4. Test Validation

Try creating employee with invalid data (blank name, invalid email)

### 5. Test Updates

Use PUT to update employees

### 6. Test Deletion

Use DELETE and verify with GET (should return 404)

---

## Comparison: Swagger vs Postman

| Feature | Swagger UI | Postman |
|---------|-----------|---------|
| **Setup** | Auto-generated | Manual collection creation |
| **Updates** | Always current | Must update manually |
| **Sharing** | URL only | Export/import collections |
| **Testing** | Basic | Advanced (tests, variables) |
| **Documentation** | Built-in | Separate documentation |
| **Best For** | Development & demos | Complex testing workflows |

**Recommendation:** Use Swagger for development, Postman for advanced testing

---

## Troub|eshooting

### Swagger UI Not Loading

**Check:**
1. Application is running: `netstat -ano | findstr :8080`
2. Correct URL: `http://localhost:8080/swagger-ui.html`
3. Dependency added to pom.xml
4. Maven dependencies downloaded: `mvn clean install`

### Endpoints Not Showing

**Solutions:**
1. Check `@RestController` annotation on controller
2. Verify `@RequestMapping` path
3. Restart application
4. Clear browser cache

### 404 on Swagger UI

**Check:**
- URL path configuration in application.properties
- Application context path

---

## Best Practices

### 1. Document All Endpoints

Add `@Operation` to every controller method

### 2. Describe Parameters

Use `@Parameter` for clear parameter descriptions

### 3. Document Error Cases

Use `@ApiResponses` for all possible status codes

### 4. Add Examples

Include `example` attribute in `@Schema` and `@Parameter`

### 5. Group Endpoints

Use `@Tag` to organize related endpoints

### 6. Keep Descriptions Clear

Write descriptions for non-technical users understanding

---

## Security Considerations

### Disable in Production

```properties  
# application-prod.properties
springdoc.swagger-ui.enabled=false
springdoc.api-docs.enabled=false
```

### Protect with Authentication

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/swagger-ui/**", "/api-docs/**")
            .hasRole("ADMIN")  // Only admins can access Swagger
            .anyRequest().authenticated());
        
        return http.build();
    }
}
```

---

## Summary

### What You Have Now:

✅ **Swagger UI** at http://localhost:8080/swagger-ui.html  
✅ **OpenAPI JSON** at http://localhost:8080/api-docs  
✅ **Interactive testing** for all endpoints  
✅ **Auto-generated documentation** that's always current  
✅ **Clear API contracts** for team collaboration  

### Next Steps:

1. Start the application
2. Open Swagger UI
3. Test all endpoints
4. Share the URL with your team
5. Use for API development and testing

---

**Happy API Testing!** 🎉

