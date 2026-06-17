## API Endpoints Summary

### Task Endpoints (11)
1. `POST /api/tasks` - Create task
2. `GET /api/tasks` - Get all tasks
3. `GET /api/tasks/{taskId}` - Get task by ID
4. `PUT /api/tasks/{taskId}` - Update task
5. `DELETE /api/tasks/{taskId}` - Delete task
6. `GET /api/tasks/user/{userId}` - Get by user
7. `GET /api/tasks/priority/{priority}` - Get by priority
8. `GET /api/tasks/status/{status}` - Get by status
9. `POST /api/tasks/{taskId}/assign/{userId}` - Assign task
10. `POST /api/tasks/{taskId}/unassign` - Unassign task
11. `GET /api/tasks/summary/report` - Summary report

### User Endpoints (6)
1. `POST /api/users` - Create user
2. `GET /api/users` - Get all users
3. `GET /api/users/{userId}` - Get user by ID
4. `GET /api/users/type/{userType}` - Get by type
5. `DELETE /api/users/{userId}` - Delete user
6. `GET /api/users/{userId}/is-admin` - Check admin status
