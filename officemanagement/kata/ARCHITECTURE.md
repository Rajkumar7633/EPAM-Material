# Office Supply Management System Architecture

## 1) Purpose
This document describes the backend architecture for the Office Supply Management System in `kata`.

## 2) Functional Scope
- Roles: `ADMIN`, `EMPLOYEE`
- Employees submit office supply requests with:
  - `itemName` (required)
  - `quantity` (required)
  - `remarks` (optional)
- Admin can:
  - View inventory
  - Approve or reject requests
  - Provide optional rejection reason
- Approved requests reduce inventory stock
- System stores a complete request history with status changes

## 3) Proposed Backend Stack
- Java 21+
- Spring Boot
- Spring Web (REST APIs)
- Spring Data JPA
- H2/PostgreSQL (dev/prod profile split)
- Bean Validation (`jakarta.validation`)

## 4) High-Level Architecture
The backend follows a layered architecture:
- **Controller layer**: REST endpoints, request validation, HTTP response mapping
- **Service layer**: business rules and workflow orchestration
- **Repository layer**: persistence access through Spring Data JPA
- **Domain layer**: entities, enums, and value constraints

```
[Client UI]
   |
   v
[REST Controllers] -> [Services] -> [Repositories] -> [Database]
                        |
                        v
                   [Audit/History]
```

## 5) Domain Model
### InventoryItem
- `id`
- `name` (unique)
- `availableQuantity`
- `updatedAt`

### SupplyRequest
- `id`
- `employeeName` (or employee id)
- `itemName`
- `quantity`
- `remarks` (optional)
- `status` (`PENDING`, `APPROVED`, `REJECTED`)
- `rejectionReason` (optional)
- `createdAt`
- `updatedAt`
- `reviewedBy` (admin user)

### RequestStatusHistory
- `id`
- `requestId`
- `fromStatus`
- `toStatus`
- `actionBy`
- `reason` (optional)
- `actionAt`

## 6) API Design (Suggested)
### Employee APIs
- `POST /api/requests`
  - Creates a new `PENDING` request
- `GET /api/requests/my`
  - Returns employee's request history

### Admin APIs
- `GET /api/inventory`
  - Returns current inventory snapshot
- `GET /api/requests?status=PENDING`
  - Returns requests for review
- `PATCH /api/requests/{id}/approve`
  - Approves request if stock is sufficient
- `PATCH /api/requests/{id}/reject`
  - Rejects request with optional reason
- `GET /api/requests/history`
  - Returns full request timeline

## 7) Core Business Rules
1. New requests start as `PENDING`.
2. Only admin can approve/reject requests.
3. Approval requires `availableQuantity >= requestedQuantity`.
4. On approval, inventory decreases atomically.
5. Rejections can include optional reason.
6. Every state change is appended to history.
7. A finalized request (`APPROVED`/`REJECTED`) cannot be reprocessed.

## 8) Transaction and Consistency
- Approval runs in a single DB transaction:
  1. Lock inventory row
  2. Validate stock
  3. Decrement stock
  4. Update request status
  5. Insert history event
- Use optimistic/pessimistic locking to prevent over-allocation on concurrent approvals.

## 9) Authorization Strategy
- Role-based authorization:
  - Employee endpoints: `EMPLOYEE`
  - Admin endpoints: `ADMIN`
- For initial phase, role can be mocked from request context.
- Later: integrate Spring Security + JWT.

## 10) Error Handling
- Validation errors -> `400 Bad Request`
- Not found -> `404 Not Found`
- Insufficient stock -> `409 Conflict`
- Forbidden action by role -> `403 Forbidden`
- Unexpected errors -> `500 Internal Server Error`

## 11) Non-Functional Requirements
- Clear and predictable API contracts
- Fast list endpoints with pagination for history
- Auditability of all decision points
- Basic observability via logs and request IDs

## 12) MVP Delivery Plan
1. Create entities + repositories
2. Implement request submission + inventory listing
3. Implement approve/reject workflow
4. Add history tracking and list APIs
5. Add role checks and integration tests

