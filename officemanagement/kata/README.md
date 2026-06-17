# Office Supply Management System

Spring Boot backend with AI-powered approval using EPAM AI DIAL (GPT-4o Mini).

## Tech Stack

- Java 21, Spring Boot 3.3.5
- Spring Security + JWT Authentication
- Spring Data JPA + H2 In-Memory Database
- EPAM AI DIAL Integration (GPT-4o Mini)

## Default Users (Seeded on Startup)

| Email               | Password  | Role     |
|---------------------|-----------|----------|
| admin@company.com   | admin123  | ADMIN    |
| emp@company.com     | emp123    | EMPLOYEE |

## API Endpoints

Base URL: `http://localhost:8080`

### Authentication (`/api/auth`)

| Method | Endpoint               | Auth     | Description                          |
|--------|------------------------|----------|--------------------------------------|
| POST   | `/api/auth/signup`     | Public   | Register a new user                  |
| POST   | `/api/auth/login`      | Public   | Login and get JWT token              |
| GET    | `/api/auth/role/{email}` | Public | Get role for a user by email         |

#### POST `/api/auth/signup`

**Request:**
```json
{
  "email": "user@example.com",
  "password": "password123",
  "role": "EMPLOYEE"
}
```
**Response (200):**
```json
{
  "message": "User registered successfully",
  "email": "user@example.com",
  "role": "EMPLOYEE"
}
```
**Errors:** `400` (short password) | `409` (duplicate email)

---

#### POST `/api/auth/login`

**Request:**
```json
{
  "email": "emp@company.com",
  "password": "emp123"
}
```
**Response (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "role": "EMPLOYEE",
  "email": "emp@company.com"
}
```
**Errors:** `401` (invalid credentials)

---

#### GET `/api/auth/role/{email}`

**Response (200):**
```json
{
  "email": "emp@company.com",
  "role": "EMPLOYEE"
}
```
**Errors:** `404` (user not found)

---

### Inventory (`/api/inventory`)

| Method | Endpoint                      | Auth       | Description                     |
|--------|-------------------------------|------------|---------------------------------|
| GET    | `/api/inventory/all`          | ADMIN      | View all inventory items        |
| POST   | `/api/inventory/check`        | Public     | Check stock by item name (body) |
| GET    | `/api/inventory/check/{name}` | Public     | Check stock by item name (path) |
| PUT    | `/api/inventory/update`       | ADMIN      | Update stock quantity           |
| POST   | `/api/inventory/add`          | ADMIN      | Add new inventory item          |

#### GET `/api/inventory/all`

**Headers:** `Authorization: Bearer <token>`

**Response (200):**
```json
[
  { "id": 1, "itemName": "Pens", "quantity": 100 },
  { "id": 2, "itemName": "Notebooks", "quantity": 50 }
]
```

---

#### POST `/api/inventory/check`

**Request:**
```json
{
  "itemName": "Pens"
}
```
**Response (200):**
```json
{
  "itemName": "Pens",
  "available": 100
}
```
**Errors:** `400` (blank item name)

---

#### GET `/api/inventory/check/{itemName}`

**Response (200):**
```json
{
  "itemName": "Pens",
  "available": 100
}
```

---

#### PUT `/api/inventory/update`

**Headers:** `Authorization: Bearer <token>`

**Request:**
```json
{
  "itemName": "Pens",
  "quantity": 200
}
```
**Response (200):**
```json
{
  "itemName": "Pens",
  "oldQuantity": -1,
  "newQuantity": 200,
  "message": "Stock updated successfully"
}
```
**Errors:** `400` (negative quantity) | `404` (item not found)

---

#### POST `/api/inventory/add`

**Headers:** `Authorization: Bearer <token>`

**Request:**
```json
{
  "itemName": "Whiteboard Markers",
  "quantity": 30
}
```
**Response (200):**
```json
{
  "itemName": "Whiteboard Markers",
  "oldQuantity": 0,
  "newQuantity": 30,
  "message": "Item added successfully"
}
```
**Errors:** `400` (blank name / negative qty) | `409` (item already exists)

---

### Supply Requests (`/api/requests`)

| Method | Endpoint                | Auth            | Description                              |
|--------|-------------------------|-----------------|------------------------------------------|
| POST   | `/api/requests/submit`  | EMPLOYEE, ADMIN | Submit a new supply request (AI-processed) |
| GET    | `/api/requests/history` | EMPLOYEE, ADMIN | View own request history                 |
| GET    | `/api/requests/all`     | ADMIN           | View all requests                        |
| POST   | `/api/requests/approve` | ADMIN           | Manually approve/reject a pending request |

#### POST `/api/requests/submit`

**Headers:** `Authorization: Bearer <token>`

**Request:**
```json
{
  "itemName": "Pens",
  "quantity": 10,
  "remarks": "For office use"
}
```
**Response (200):**
```json
{
  "id": 1,
  "requestId": "REQ-A1B2C3D4",
  "userEmail": "emp@company.com",
  "itemName": "Pens",
  "quantity": 10,
  "remarks": "For office use",
  "status": "APPROVED",
  "rejectionReason": null,
  "submittedAt": "2026-04-20T10:00:00",
  "resolvedAt": "2026-04-20T10:00:01"
}
```
**Errors:** `400` (blank item / zero quantity)

> The request is automatically processed by EPAM AI DIAL. If the AI service is unavailable, a rule-based engine handles the approval.

---

#### GET `/api/requests/history`

**Headers:** `Authorization: Bearer <token>`

**Response (200):**
```json
[
  {
    "requestId": "REQ-A1B2C3D4",
    "itemName": "Pens",
    "quantity": 10,
    "status": "APPROVED",
    "submittedAt": "2026-04-20T10:00:00"
  }
]
```

---

#### GET `/api/requests/all`

**Headers:** `Authorization: Bearer <token>` (ADMIN only)

**Response (200):** Array of all supply requests.

---

#### POST `/api/requests/approve`

**Headers:** `Authorization: Bearer <token>` (ADMIN only)

**Request:**
```json
{
  "requestId": "REQ-A1B2C3D4",
  "action": "approve",
  "reason": "Looks good"
}
```
**Response (200):** Updated supply request object.

**Errors:** `400` (request not found / not PENDING / insufficient stock)

---

## Agents

| Agent              | Description                                          |
|--------------------|------------------------------------------------------|
| **UserAgent**      | Signup, login, role verification, JWT authentication |
| **ApprovalAgent**  | AI-powered (EPAM DIAL) + rule-based approval engine  |
| **RequestAgent**   | Submit, track, and manage supply requests            |
| **InventoryAgent** | Check, update, add, and deduct stock                 |
| **NotificationAgent** | In-memory notification system per user            |
| **AuditAgent**     | Logs all actions to database audit trail             |

## Running

```bash
./mvnw spring-boot:run
```

## Testing

```bash
./mvnw test
```

132 tests | 100% coverage on all agents, controllers, services, and security.
