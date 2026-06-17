# 🚀 Complete REST API Learning Guide

## Employee Management System with Spring Boot

A complete, production-ready REST API implementation covering all fundamental to advanced concepts.

---

## 📚 Documentation Index

### Complete Learning Path (Read in Order)

1. **[REST Fundamentals](./01_REST_FUNDAMENTALS.md)**
   - What is REST?
   - 6 Architectural Constraints
   - REST vs SOAP
   - HTTP Methods & Status Codes
   - Statelessness & Idempotency

2. **[Spring REST Controllers](./02_SPRING_REST_CONTROLLERS.md)**
   - @RestController Deep Dive
   - @PathVariable vs @RequestParam vs @RequestBody
   - Request/Response Handling with Jackson
   - ResponseEntity
   - Error & Exception Handling with @RestControllerAdvice

3. **[Validation, CRUD & Pagination](./03_VALIDATION_CRUD_PAGINATION.md)**
   - Bean Validation (JSR-380)
   - Custom Validators
   - Complete CRUD Implementation with JPA
   - Layered Architecture (Controller → Service → Repository)
   - Pagination and Sorting with Spring Data
   - PUT vs PATCH

4. **[Swagger & Best Practices](./04_SWAGGER_BEST_PRACTICES.md)**
   - API Documentation with Swagger/OpenAPI
   - OpenAPI Annotations
   - URI Design Principles
   - DTOs vs Entities
   - API Versioning Strategies
   - Security Best Practices
   - Performance Optimization
   - Production Checklist

5. **[Interview Questions & Answers](./05_INTERVIEW_QUESTIONS.md)**
   - 50+ Common Interview Questions
   - Detailed Answers with Examples
   - Quick Reference Cards
   - HTTP Status Codes Guide
   - Best Practices Summary

---

## 🎯 Quick Start

### 1. Run the Application

```powershell
# Navigate to project
cd C:\Users\RajKumar5\Desktop\codechef\prac

# Run with Maven
mvn spring-boot:run

# OR run JAR directly
java -jar target\prac-1.0-SNAPSHOT.jar
```

### 2. Access Points

| Resource | URL |
|----------|-----|
| **Swagger UI** | http://localhost:8080/swagger-ui.html |
| **API Docs (JSON)** | http://localhost:8080/api-docs |
| **H2 Console** | http://localhost:8080/h2-console |
| **API Base** | http://localhost:8080/api/employees |

### 3. Test the API

#### Using Swagger UI (Recommended for Beginners)
1. Open http://localhost:8080/swagger-ui.html
2. Explore all endpoints with interactive documentation
3. Click "Try it out" on any endpoint
4. Fill parameters and click "Execute"
5. View request/response in real-time

#### Using PowerShell

```powershell
# Create employee
$employee = @{
    name = "John Doe"
    email = "john@example.com"
    department = "IT"
    salary = 75000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/employees" -Method POST -Body $employee -ContentType "application/json"

# Get all employees (with pagination)
Invoke-RestMethod -Uri "http://localhost:8080/api/employees?page=0&size=10" -Method GET

# Get employee by ID
Invoke-RestMethod -Uri "http://localhost:8080/api/employees/1" -Method GET

# Update employee
$update = @{
    name = "Jane Doe"
    email = "jane@example.com"
    department = "HR"
    salary = 80000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/employees/1" -Method PUT -Body $update -ContentType "application/json"

# Delete employee
Invoke-RestMethod -Uri "http://localhost:8080/api/employees/1" -Method DELETE
```

---

## 📖 Learning Path for Freshers

### Week 1: Fundamentals
- [ ] Read [REST Fundamentals](./01_REST_FUNDAMENTALS.md)
- [ ] Understand HTTP methods and status codes
- [ ] Learn Richardson Maturity Model
- [ ] Practice with Swagger UI

### Week 2: Spring Boot Basics
- [ ] Read [Spring REST Controllers](./02_SPRING_REST_CONTROLLERS.md)
- [ ] Understand @RestController, @GetMapping, @PostMapping
- [ ] Learn @PathVariable and @RequestParam
- [ ] Implement simple GET/POST endpoints
- [ ] Practice exception handling

### Week 3: CRUD & Validation
- [ ] Read [Validation, CRUD & Pagination](./03_VALIDATION_CRUD_PAGINATION.md)
- [ ] Implement complete CRUD operations
- [ ] Add Bean Validation
- [ ] Implement pagination and sorting
- [ ] Test all endpoints

### Week 4: Advanced Topics
- [ ] Read [Swagger & Best Practices](./04_SWAGGER_BEST_PRACTICES.md)
- [ ] Set up Swagger documentation
- [ ] Learn DTOs and API versioning
- [ ] Implement security best practices
- [ ] Review production checklist

### Week 5: Interview Prep
- [ ] Read [Interview Questions](./05_INTERVIEW_QUESTIONS.md)
- [ ] Practice answering questions
- [ ] Build a sample project
- [ ] Prepare to explain your code

---

## 🏗️ Project Structure

```
prac/
├── src/main/
│   ├── java/org/example/
│   │   ├── Main.java                    # Application entry point
│   │   ├── config/
│   │   │   └── OpenAPIConfig.java       # Swagger configuration
│   │   ├── Controller/
│   │   │   └── EmployeeController.java  # REST endpoints
│   │   ├── Service/
│   │   │   └── EmployeeService.java     # Business logic
│   │   ├── Repository/
│   │   │   └── EmployeeRepository.java  # Data access
│   │   ├── model/
│   │   │   └── Employee.java            # JPA Entity
│   │   ├── dto/
│   │   │   └── EmployeeRequest.java     # Request DTO
│   │   └── exception/
│   │       ├── ResourceNotFoundException.java
│   │       └── GlobalExceptionHandler.java
│   └── resources/
│       └── application.properties       # Configuration
├── docs/                                # Learning guides
│   ├── 01_REST_FUNDAMENTALS.md
│   ├── 02_SPRING_REST_CONTROLLERS.md
│   ├── 03_VALIDATION_CRUD_PAGINATION.md
│   ├── 04_SWAGGER_BEST_PRACTICES.md
│   └── 05_INTERVIEW_QUESTIONS.md
├── test-api.ps1                         # API test script
├── test-pagination.ps1                  # Pagination test script
└── pom.xml                              # Maven dependencies
```

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| **Java** | 21 | Programming language |
| **Spring Boot** | 3.3.0 | Application framework |
| **Spring Web** | Included | REST API support |
| **Spring Data JPA** | Included | Database operations |
| **Spring Validation** | Included | Input validation |
| **H2 Database** | Runtime | In-memory database |
| **Lombok** | Latest | Reduce boilerplate code |
| **SpringDoc OpenAPI** | 2.3.0 | Swagger documentation |
| **Maven** | 3.x | Build tool |

---

## 📋 API Endpoints

### Employee Management

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| GET | `/api/employees` | Get all employees (paginated) | 200 |
| GET | `/api/employees/{id}` | Get employee by ID | 200, 404 |
| POST | `/api/employees` | Create new employee | 201, 400 |
| PUT | `/api/employees/{id}` | Update employee | 200, 404, 400 |
| DELETE | `/api/employees/{id}` | Delete employee | 204, 404 |

### Pagination Parameters

| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | 0 | Page number (0-indexed) |
| `size` | 10 | Items per page |
| `sortBy` | id | Field to sort by |
| `direction` | asc | Sort direction (asc/desc) |

**Example:** `GET /api/employees?page=0&size=10&sortBy=salary&direction=desc`

---

## ���Features Implemented

### Core Functionality
- [x] Complete CRUD operations
- [x] RESTful API design (Level 2 Richardson Maturity)
- [x] H2 in-memory database
- [x] JPA/Hibernate integration
- [x] Automatic schema generation

### Validation & Error Handling
- [x] Bean Validation (JSR-380)
- [x] Custom validators
- [x] Global exception handling
- [x] Structured error responses
- [x] Proper HTTP status codes

### Pagination & Sorting
- [x] Page-based pagination
- [x] Custom page sizes
- [x] Multi-field sorting
- [x] Ascending/descending order

### Documentation
- [x] Swagger/OpenAPI integration
- [x] Interactive API documentation
- [x] Request/Response examples
- [x] Comprehensive learning guides

### Best Practices
- [x] Layered architecture
- [x] DTO pattern
- [x] Dependency injection
- [x] Exception handling
- [x] Input validation

---

## 🎓 Learning Resources

### Official Documentation
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [SpringDoc OpenAPI](https://springdoc.org/)
- [RESTful Web Services (Roy Fielding's Dissertation)](https://www.ics.uci.edu/~fielding/pubs/dissertation/rest_arch_style.htm)

### Video Tutorials
- Spring Boot REST API tutorials on YouTube
- Baeldung Spring REST guides
- Official Spring.io guides

---

## 🧪 Testing

### Run Automated Tests

```powershell
# Test all CRUD operations
.\test-api.ps1

# Test pagination and sorting
.\test-pagination.ps1
```

### Manual Testing with Swagger
1. Open http://localhost:8080/swagger-ui.html
2. Expand any endpoint
3. Click "Try it out"
4. Fill in parameters
5. Click "Execute"
6. View response

---

## 🔍 Common Issues & Solutions

### Issue: Port 8080 already in use

**Solution:**
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID)
taskkill /F /PID <PID>
```

### Issue: Maven build fails

**Solution:**
```powershell
# Clean and rebuild
mvn clean install -U
```

### Issue: Swagger UI not loading

**Solution:**
- Check application is running
- Verify URL: http://localhost:8080/swagger-ui.html
- Check logs for errors

---

## 💡 Tips for Success

1. **Start Simple:** Begin with basic GET/POST, then add complexity
2. **Use Swagger:** Test all endpoints interactively
3. **Read Logs:** Check console output for errors
4. **Practice:** Build your own REST API from scratch
5. **Ask Questions:** Use documentation and Stack Overflow

---

## 📞 Next Steps

1. ✅ **Read all documentation** in order (Parts 1-5)
2. ✅ **Run the application** and test with Swagger
3. ✅ **Modify the code** — add new endpoints
4. ✅ **Build your own API** from scratch
5. ✅ **Prepare for interviews** with Part 5

---

## 🎉 You're Ready!

You now have:
- ✅ A working REST API implementation
- ✅ Complete documentation covering all concepts
- ✅ Interactive Swagger UI for testing
- ✅ Interview preparation guide
- ✅ Best practices and real-world examples

**Start your learning journey with [Part 1: REST Fundamentals](./01_REST_FUNDAMENTALS.md)**

---

*Last Updated: May 22, 2026*

