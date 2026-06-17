# Quick Start Guide - Employee Management System

## ✅ Your Application is Ready!

All components have been created and tested successfully. The application is fully functional.

## 📁 Project Structure

```
C:\Users\RajKumar5\Desktop\codechef\prac\
├── pom.xml                          # Maven configuration with all dependencies
├── README.md                        # Complete documentation
├── test-api.ps1                     # Comprehensive API test script
├── src\
│   └── main\
│       ├── java\org\example\
│       │   ├── Main.java            # Spring Boot application entry point
│       │   ├── Controller\
│       │   │   └── EmployeeController.java    # REST API endpoints
│       │   ├── Service\
│       │   │   └── EmployeeService.java       # Business logic
│       │   ├── Repository\
│       │   │   └── EmployeeRepository.java    # Data access layer
│       │   ├── model\
│       │   │   └── Employee.java              # Entity class
│       │   ├── dto\
│       │   │   └── EmployeeRequest.java       # Request DTO with validation
│       │   └── exception\
│       │       ├── ResourceNotFoundException.java
│       │       └── GlobalExceptionHandler.java
│       └── resources\
│           └── application.properties         # Application configuration
└── target\
    └── prac-1.0-SNAPSHOT.jar        # Executable JAR file
```

## 🚀 How to Run the Application

### Option 1: Using Maven (Recommended for Development)
```powershell
cd C:\Users\RajKumar5\Desktop\codechef\prac
mvn spring-boot:run
```

### Option 2: Using the JAR file
```powershell
cd C:\Users\RajKumar5\Desktop\codechef\prac
java -jar target\prac-1.0-SNAPSHOT.jar
```

The application will start on: **http://localhost:8080**

## 🧪 Testing the Application

### Run All Tests Automatically
```powershell
cd C:\Users\RajKumar5\Desktop\codechef\prac
.\test-api.ps1
```

### Manual Testing

#### Create an Employee
```powershell
$employee = @{
    name = "John Doe"
    email = "john@example.com"
    department = "IT"
    salary = 75000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/employees" -Method POST -Body $employee -ContentType "application/json"
```

#### Get All Employees
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/employees" -Method GET | Format-Table
```

#### Get Employee by ID
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/employees/1" -Method GET
```

#### Update Employee
```powershell
$update = @{
    name = "Jane Doe"
    email = "jane@example.com"
    department = "HR"
    salary = 80000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/employees/1" -Method PUT -Body $update -ContentType "application/json"
```

#### Delete Employee
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/employees/1" -Method DELETE
```

## 🗄️ Database Access

### H2 Console
- URL: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## 📋 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/employees` | Get all employees |
| GET | `/api/employees/{id}` | Get employee by ID |
| POST | `/api/employees` | Create new employee |
| PUT | `/api/employees/{id}` | Update employee |
| DELETE | `/api/employees/{id}` | Delete employee |

## ✅ Features Implemented

✓ Complete CRUD operations
✓ Input validation with error messages
✓ Global exception handling
✓ H2 in-memory database
✓ JPA/Hibernate for data persistence
✓ RESTful API design
✓ Lombok for boilerplate reduction
✓ Proper HTTP status codes
✓ Request/Response DTOs

## 🔧 Technologies Used

- Java 21
- Spring Boot 3.3.0
- Spring Data JPA
- Spring Validation
- H2 Database
- Lombok
- Maven

## 📝 Next Steps

1. **Run the application**: `mvn spring-boot:run`
2. **Test the API**: `.\test-api.ps1`
3. **Access H2 Console**: http://localhost:8080/h2-console
4. **Read full documentation**: See README.md

## 🛑 Stopping the Application

Press `Ctrl + C` in the terminal where the application is running.

## 💡 Tips

- The H2 database is in-memory, so data will be lost when the application stops
- To use MySQL or PostgreSQL, uncomment the relevant section in `application.properties`
- All validation rules are defined in `EmployeeRequest.java`
- Check `GlobalExceptionHandler.java` for error handling logic

---

**Your application is fully configured and ready to use!** 🎉

