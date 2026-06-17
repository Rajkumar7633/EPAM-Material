# Smart Task Manager - Quick Start Guide

## 5-Minute Quick Start

### 1. **Build & Run** (2 minutes)

```bash
cd SmartTaskManager
mvn clean install
mvn spring-boot:run
```

Server starts at: `http://localhost:8080/api`

### 2. **Create Your First User** (30 seconds)

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","userType":"ADMIN"}'
```

**Copy the returned `id` value** (e.g., "550e8400...")

### 3. **Create Your First Task** (30 seconds)

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Spring Boot","priority":"HIGH"}'
```

**Copy the returned `id` value**

### 4. **Assign Task to User** (30 seconds)

```bash
curl -X POST http://localhost:8080/api/tasks/{TASK_ID}/assign/{USER_ID}
```

### 5. **View Task Summary** (30 seconds)

```bash
curl -X GET http://localhost:8080/api/tasks/summary/report
```

---

## Core API Endpoints Cheat Sheet

### Tasks
```
POST   /api/tasks                          # Create
GET    /api/tasks                          # Get all
GET    /api/tasks/{id}                     # Get by ID
PUT    /api/tasks/{id}                     # Update
DELETE /api/tasks/{id}                     # Delete
GET    /api/tasks/status/{status}          # Filter by status
GET    /api/tasks/priority/{priority}      # Filter by priority
POST   /api/tasks/{id}/assign/{userId}     # Assign to user
POST   /api/tasks/{id}/unassign            # Unassign
GET    /api/tasks/summary/report           # Summary stats
```

### Users
```
POST   /api/users                          # Create
GET    /api/users                          # Get all
GET    /api/users/{id}                     # Get by ID
DELETE /api/users/{id}                     # Delete
GET    /api/users/type/{type}              # Get by type
GET    /api/users/{id}/is-admin            # Check admin
```

---

## Common Workflows

### Workflow 1: Create & Complete a Task

```bash
# Step 1: Create user
USER=$(curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","userType":"REGULAR"}' | grep -o '"id":"[^"]*' | cut -d'"' -f4)

# Step 2: Create task
TASK=$(curl -s -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Build API","priority":"HIGH"}' | grep -o '"id":"[^"]*' | cut -d'"' -f4)

# Step 3: Assign task
curl -X POST http://localhost:8080/api/tasks/$TASK/assign/$USER

# Step 4: Update status to IN_PROGRESS
curl -X PUT http://localhost:8080/api/tasks/$TASK \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS"}'

# Step 5: Update status to COMPLETED
curl -X PUT http://localhost:8080/api/tasks/$TASK \
  -H "Content-Type: application/json" \
  -d '{"status":"COMPLETED"}'
```

### Workflow 2: Filter High-Priority Tasks

```bash
# Get all HIGH priority tasks
curl -X GET http://localhost:8080/api/tasks/priority/HIGH

# Get all IN_PROGRESS tasks
curl -X GET http://localhost:8080/api/tasks/status/IN_PROGRESS
```

### Workflow 3: Generate Reports

```bash
# Get task summary
curl -X GET http://localhost:8080/api/tasks/summary/report
```

---

## Response Format

All API responses follow this format:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { /* resource data */ },
  "timestamp": "1735395847123"
}
```

---

## Enums Reference

### Priority
- `HIGH`
- `MEDIUM`
- `LOW`

### TaskStatus
- `NEW`
- `IN_PROGRESS`
- `COMPLETED`
- `CANCELLED`

### UserType
- `ADMIN` (can delete tasks, can update any task)
- `REGULAR` (cannot delete tasks, can only update assigned tasks)

---

## Common Status Codes

| Code | Meaning |
|------|---------|
| 200 | Success |
| 201 | Created |
| 400 | Bad Request (validation error) |
| 404 | Not Found |
| 500 | Server Error |

---

## Database Access (Optional)

Access H2 console for development:
- URL: `http://localhost:8080/api/h2-console`
- JDBC URL: `jdbc:h2:mem:taskdb`
- User: `sa`
- Password: (empty)

---

## Troubleshooting Quick Fixes

| Problem | Solution |
|---------|----------|
| Port 8080 in use | Change `server.port` in `application.properties` |
| Dependency errors | Run `mvn clean install -U` |
| Task/User not found | Verify the ID exists with GET endpoints |
| Validation error | Check request JSON format and required fields |

---

## Next Steps

1. Read [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for detailed endpoint docs
2. Read [SPRING_BOOT_README.md](SPRING_BOOT_README.md) for architecture details
3. Try importing the endpoints into Postman
4. Explore the source code in `src/main/java/com/smarttask/`

---

## Tips

- Use a REST client like Postman, Insomnia, or VS Code REST Client for easier testing
- All IDs are auto-generated UUIDs
- Data is stored in-memory and lost on application restart
- Logs are printed to console (configure `logging.file.name` for file logging)

---

**Happy Task Managing!** 🚀
