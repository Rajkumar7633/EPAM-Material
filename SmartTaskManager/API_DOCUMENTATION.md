# Smart Task Manager - Spring Boot REST API Documentation

## Overview
Smart Task Manager is a Spring Boot application that provides a comprehensive REST API for managing tasks and users with role-based access control.

---

## Base URL
```
http://localhost:8080/api
```

---

## Endpoints

### Tasks API

#### 1. Create a New Task
- **Method**: `POST`
- **URL**: `/api/tasks`
- **Request Body**:
```json
{
  "title": "Implement feature X",
  "priority": "HIGH"
}
```
- **Response** (201 Created):
```json
{
  "success": true,
  "message": "Task created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Implement feature X",
    "priority": "HIGH",
    "status": "NEW",
    "assignedUserId": null
  },
  "timestamp": "1735395847123"
}
```

#### 2. Get Task by ID
- **Method**: `GET`
- **URL**: `/api/tasks/{taskId}`
- **Response** (200 OK):
```json
{
  "success": true,
  "message": "Task retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Implement feature X",
    "priority": "HIGH",
    "status": "NEW",
    "assignedUserId": null
  }
}
```

#### 3. Get All Tasks
- **Method**: `GET`
- **URL**: `/api/tasks`
- **Response** (200 OK):
```json
{
  "success": true,
  "message": "Tasks retrieved successfully",
  "data": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "title": "Implement feature X",
      "priority": "HIGH",
      "status": "NEW",
      "assignedUserId": null
    }
  ]
}
```

#### 4. Update a Task
- **Method**: `PUT`
- **URL**: `/api/tasks/{taskId}`
- **Request Body** (all fields optional):
```json
{
  "title": "Updated title",
  "priority": "MEDIUM",
  "status": "IN_PROGRESS",
  "assignedUserId": "user-id-123"
}
```
- **Response** (200 OK): Updated task object

#### 5. Delete a Task
- **Method**: `DELETE`
- **URL**: `/api/tasks/{taskId}`
- **Response** (200 OK):
```json
{
  "success": true,
  "message": "Task deleted successfully",
  "data": null
}
```

#### 6. Get Tasks by User ID
- **Method**: `GET`
- **URL**: `/api/tasks/user/{userId}`
- **Response** (200 OK): List of tasks assigned to user

#### 7. Get Tasks by Priority
- **Method**: `GET`
- **URL**: `/api/tasks/priority/{priority}`
- **Path Parameters**: `priority` = LOW, MEDIUM, or HIGH
- **Response** (200 OK): List of tasks with specified priority

#### 8. Get Tasks by Status
- **Method**: `GET`
- **URL**: `/api/tasks/status/{status}`
- **Path Parameters**: `status` = NEW, IN_PROGRESS, COMPLETED, or CANCELLED
- **Response** (200 OK): List of tasks with specified status

#### 9. Assign Task to User
- **Method**: `POST`
- **URL**: `/api/tasks/{taskId}/assign/{userId}`
- **Response** (200 OK): Updated task with assigned user

#### 10. Unassign Task from User
- **Method**: `POST`
- **URL**: `/api/tasks/{taskId}/unassign`
- **Response** (200 OK): Updated task with assignedUserId set to null

#### 11. Get Task Summary Report
- **Method**: `GET`
- **URL**: `/api/tasks/summary/report`
- **Response** (200 OK):
```json
{
  "success": true,
  "message": "Summary report generated",
  "data": {
    "totalTasks": 5,
    "byStatus": {
      "NEW": 2,
      "IN_PROGRESS": 2,
      "COMPLETED": 1,
      "CANCELLED": 0
    },
    "byPriority": {
      "HIGH": 2,
      "MEDIUM": 2,
      "LOW": 1
    },
    "assigned": 3,
    "unassigned": 2
  }
}
```

---

### Users API

#### 1. Create a New User
- **Method**: `POST`
- **URL**: `/api/users`
- **Request Body**:
```json
{
  "name": "John Doe",
  "userType": "ADMIN"
}
```
- **Response** (201 Created):
```json
{
  "success": true,
  "message": "User created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "name": "John Doe",
    "userType": "ADMIN"
  }
}
```

#### 2. Get User by ID
- **Method**: `GET`
- **URL**: `/api/users/{userId}`
- **Response** (200 OK): User object

#### 3. Get All Users
- **Method**: `GET`
- **URL**: `/api/users`
- **Response** (200 OK): List of all users

#### 4. Get Users by Type
- **Method**: `GET`
- **URL**: `/api/users/type/{userType}`
- **Path Parameters**: `userType` = ADMIN or REGULAR
- **Response** (200 OK): List of users with specified type

#### 5. Delete a User
- **Method**: `DELETE`
- **URL**: `/api/users/{userId}`
- **Response** (200 OK):
```json
{
  "success": true,
  "message": "User deleted successfully",
  "data": null
}
```

#### 6. Check if User is Admin
- **Method**: `GET`
- **URL**: `/api/users/{userId}/is-admin`
- **Response** (200 OK):
```json
{
  "success": true,
  "message": "Admin check completed",
  "data": true
}
```

---

## HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 400 | Bad Request - Invalid input or validation error |
| 404 | Not Found - Resource not found |
| 500 | Internal Server Error - Server error |

---

## Error Response Format

```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": "1735395847123"
}
```

### Validation Errors

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "title": "Title cannot be blank",
    "priority": "Priority is required"
  },
  "timestamp": "1735395847123"
}
```

---

## Priority Levels

- **HIGH** - High priority task
- **MEDIUM** - Medium priority task
- **LOW** - Low priority task

---

## Task Status

- **NEW** - Newly created task
- **IN_PROGRESS** - Task is being worked on
- **COMPLETED** - Task is completed
- **CANCELLED** - Task is cancelled

---

## User Types

- **ADMIN** - Administrator with full permissions
- **REGULAR** - Regular user with limited permissions

---

## Example API Usage

### Example 1: Create a Task and Assign to User

```bash
# Create a user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "userType": "REGULAR"
  }'

# Response: User ID = "550e8400-e29b-41d4-a716-446655440001"

# Create a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Fix bug in login",
    "priority": "HIGH"
  }'

# Response: Task ID = "550e8400-e29b-41d4-a716-446655440000"

# Assign task to user
curl -X POST http://localhost:8080/api/tasks/550e8400-e29b-41d4-a716-446655440000/assign/550e8400-e29b-41d4-a716-446655440001
```

### Example 2: Get Task Summary

```bash
curl -X GET http://localhost:8080/api/tasks/summary/report
```

### Example 3: Filter Tasks by Status

```bash
curl -X GET http://localhost:8080/api/tasks/status/IN_PROGRESS
```

---

## Running the Application

### Prerequisites
- Java 11 or higher
- Maven 3.6+

### Build the Project
```bash
mvn clean install
```

### Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access H2 Console (for development)
```
http://localhost:8080/api/h2-console
```
- JDBC URL: `jdbc:h2:mem:taskdb`
- User: `sa`
- Password: (leave blank)

---

## Notes

- All timestamps are in milliseconds since epoch
- User IDs and Task IDs are automatically generated as UUIDs
- Default task status is "NEW"
- Admin users can delete tasks; Regular users cannot
- Regular users can only update tasks assigned to them
