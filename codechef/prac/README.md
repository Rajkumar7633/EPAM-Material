# Employee Management System

A Spring Boot REST API for managing employees with full CRUD operations.

## Features

- Create, Read, Update, Delete (CRUD) operations for employees
- Input validation
- H2 in-memory database for easy testing
- Global exception handling
- RESTful API design

## Technologies Used

- Java 21
- Spring Boot 3.3.0
- Spring Data JPA
- Spring Validation
- H2 Database
- Lombok
- Maven

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── org/
│   │       └── example/
│   │           ├── Controller/
│   │           │   └── EmployeeController.java
│   │           ├── Service/
│   │           │   └── EmployeeService.java
│   │           ├── Repository/
│   │           │   └── EmployeeRepository.java
│   │           ├── model/
│   │           │   └── Employee.java
│   │           ├── dto/
│   │           │   └── EmployeeRequest.java
│   │           ├── exception/
│   │           │   ├── ResourceNotFoundException.java
│   │           │   └── GlobalExceptionHandler.java
│   │           └── Main.java
│   └── resources/
│       └── application.properties
```

## Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.6+

### Running the Application

1. Clone or navigate to the project directory:
```bash
cd C:\Users\RajKumar5\Desktop\codechef\prac
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### H2 Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

### Get All Employees
```
GET http://localhost:8080/api/employees
```

### Get Employee by ID
```
GET http://localhost:8080/api/employees/{id}
```

### Create Employee
```
POST http://localhost:8080/api/employees
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "department": "IT",
  "salary": 75000.00
}
```

### Update Employee
```
PUT http://localhost:8080/api/employees/{id}
Content-Type: application/json

{
  "name": "John Doe Updated",
  "email": "john.doe@example.com",
  "department": "HR",
  "salary": 80000.00
}
```

### Delete Employee
```
DELETE http://localhost:8080/api/employees/{id}
```

## Testing with cURL

### Create an Employee
```bash
curl -X POST http://localhost:8080/api/employees -H "Content-Type: application/json" -d "{\"name\":\"John Doe\",\"email\":\"john@example.com\",\"department\":\"IT\",\"salary\":75000}"
```

### Get All Employees
```bash
curl http://localhost:8080/api/employees
```

### Get Employee by ID
```bash
curl http://localhost:8080/api/employees/1
```

### Update Employee
```bash
curl -X PUT http://localhost:8080/api/employees/1 -H "Content-Type: application/json" -d "{\"name\":\"Jane Doe\",\"email\":\"jane@example.com\",\"department\":\"HR\",\"salary\":80000}"
```

### Delete Employee
```bash
curl -X DELETE http://localhost:8080/api/employees/1
```

## Validation Rules

- **Name**: Required, cannot be blank
- **Email**: Required, must be valid email format, unique
- **Department**: Required, cannot be blank
- **Salary**: Required, must be positive number

## Error Handling

The API uses a global exception handler that returns appropriate HTTP status codes:

- `404 Not Found`: When a resource doesn't exist
- `400 Bad Request`: When validation fails
- `500 Internal Server Error`: For unexpected errors

## Database Configuration

The application is pre-configured to use H2 in-memory database for development. To use a different database:

### MySQL
Uncomment the MySQL configuration in `application.properties` and update credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/your_database
spring.datasource.username=root
spring.datasource.password=your_password
```

### PostgreSQL
Uncomment the PostgreSQL configuration in `application.properties` and update credentials:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/your_database
spring.datasource.username=postgres
spring.datasource.password=your_password
```

## Author

Your Name

## License

This project is open source and available under the MIT License.

