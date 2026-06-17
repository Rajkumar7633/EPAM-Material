# CodEval Platform Blueprint

## Version 1.0

### 1. Project Overview

CodEval is a secure, scalable coding assessment platform for admins, managers, and candidates. It automates test creation, AI-backed question generation, isolated code execution, scoring, analytics, and reporting.

Core goals:

- Automate question generation, assessment creation, evaluation, and reporting.
- Deliver reliable runtime execution with low latency under concurrent load.
- Provide analytics and insights for admins and candidates.
- Enforce strong security, exam integrity, and auditability.

---

## 2. Tech Stack Decision

### Frontend

- Next.js 14 App Router
- TypeScript
- TailwindCSS + shadcn/ui
- Monaco Editor for code editing
- Two separate applications:
  - `admin.yourdomain.com` (admin/manager portal)
  - `test.yourdomain.com` (candidate test experience)
- Server-side rendering for admin dashboards, static pages for marketing, and API routes for lightweight BFF calls.

### Backend

- Spring Boot 3 microservices (Java 21)
- PostgreSQL per service schema
- Spring Security with JWT
- Spring Cloud Gateway API Gateway
- REST for synchronous calls
- Kafka for async events (`submissions`, `results`, `notifications`)

### Infrastructure

- PostgreSQL for primary persistence
- Redis for job queue support and session cache
- MinIO / S3 for submitted code and audit artifacts
- Docker Compose for local development
- Kubernetes (EKS/GKE) for production
- NGINX Ingress, HPA on execution service

### AI Layer

- Python FastAPI agent service separate from Spring Boot
- Calls Claude / GPT-4o APIs
- Hosts AI endpoints for question generation, difficulty calibration, test case generation, validation, and summaries

---

## 3. Services and Responsibilities

### 3.1 Auth Service — Port 8081

Responsibilities:

- Login, JWT issue and refresh
- Role management: `ADMIN`, `MANAGER`, `CANDIDATE`
- Spring Security + OAuth2 support
- Stores users in PostgreSQL
- Issues:
  - access tokens: 15 minutes
  - refresh tokens: 7 days

### 3.2 Test Management Service — Port 8082

Responsibilities:

- CRUD for tests, questions, test cases
- Test lifecycle: `DRAFT` → `PUBLISHED` → `ACTIVE` → `COMPLETED`
- Stores questions, test cases, difficulty tags in PostgreSQL
- Exposes admin/AI endpoints for generated questions and test case management

### 3.3 Candidate Service — Port 8083

Responsibilities:

- Candidate registration and profile management
- Bulk invitation via CSV
- Session token generation for one-time secure links
- Candidate progress states: `NOT_STARTED` → `IN_PROGRESS` → `SUBMITTED`
- Sends invite emails via SendGrid
- Stores proctoring event metadata

### 3.4 Execution Service — Port 8084

Responsibilities:

- Receives code submissions and execution requests
- Queues work via Redis + BullMQ equivalent or Java queue
- Runs submissions inside Docker containers with CPU/memory limits and 5s timeout
- Returns stdout, stderr, pass/fail per test case
- Supports languages: Python, Java, C++, JavaScript, Go
- Optionally integrates Judge0 for an initial sandbox implementation

### 3.5 Scoring + Analytics Service — Port 8085

Responsibilities:

- Consumes execution results and calculates final scores
- Partial scoring by percent passed × question weight
- Stores scores, time per question, submission count in PostgreSQL
- Exposes leaderboard, question pass-rate analytics, candidate history
- Produces AI-generated candidate summary text

---

## 4. Infrastructure and Messaging

### Databases

- PostgreSQL: separate schema per microservice
- Redis: execution queue, session cache, rate limiting, auto-save state
- MinIO / S3: submitted code audit artifacts and exported reports

### Async Messaging

- Kafka topics:
  - `submissions`
  - `results`
  - `notifications`
- Execution service consumes `submissions`, produces `results`
- Scoring consumes `results`
- Notification events support email/websocket and audit triggers

### Code Execution Sandbox

- Docker containers with isolation and cgroups
- Limits:
  - 256 MB RAM
  - 1 CPU
  - 5 second wall-clock timeout
- Alternative path: Judge0 self-hosted for faster initial implementation

---

## 5. AI Agent Layer

### Python FastAPI Service

- Separate service from Java microservices
- Exposes endpoints for:
  - `/generate-questions`
  - `/calibrate-difficulty`
  - `/generate-test-cases`
  - `/validate-test-cases`
  - `/generate-candidate-summary`
- Uses Pydantic models for input/output
- Calls Claude or GPT-4o with structured prompts
- Returns structured JSON

### Agent Prompt Patterns

#### Microservice prompt pattern

"Build a Spring Boot 3 microservice called `[name]-service`. It uses PostgreSQL via JPA, exposes REST endpoints, uses Spring Security JWT auth. Here are the entities: [...]. Here are the endpoints: [...]. Return the full Maven project structure with pom.xml, all entity classes, repositories, services, and controllers."

#### Frontend prompt pattern

"Build a Next.js 14 App Router page at `/admin/tests/create`. It calls `POST /api/test-management/tests`. Use shadcn/ui components, TailwindCSS, and react-hook-form. The form fields are: [topic, difficulty range, num questions, duration, candidate emails]. On submit, show an agent progress indicator, then redirect to the preview page."

#### Agent service prompt pattern

"Build a Python FastAPI service with 5 endpoints: `/generate-questions`, `/calibrate-difficulty`, `/generate-test-cases`, `/validate-test-cases`, `/generate-candidate-summary`. Each calls Claude API with a structured prompt and returns JSON. Include Pydantic models for all inputs/outputs."

---

## 6. UI and Experience

### Admin / Manager Dashboard

Key pages and features:

- Summary cards: total tests created, active tests, candidates assessed
- AI-powered test creation flow
- Question bank with topic/difficulty filters
- Live monitor for active tests and candidate activity
- Results dashboard with leaderboard, drill-down analytics, anomaly flags
- Candidate management: bulk CSV upload, invite emails, resend links, lock/unlock access
- Settings: proctoring thresholds, plagiarism sensitivity, scoring weights, language whitelist

Advanced features:

- AI-written candidate summaries after completion
- Plagiarism detection using AST-based code similarity
- Question difficulty validation via agent-run reference solutions
- Proctoring signals: tab switch, focus-loss, time-gap anomalies, risk score
- Export PDF reports and CSV bulk exports
- ATS integration webhook

### Candidate Test Experience

Test environment pages:

- Landing page: verify identity, read rules, start test
- Problem view: statement left, Monaco editor right, language selector, run button
- Output panel: stdout, stderr, sample test results
- Question nav sidebar: status (not started / attempted / submitted)
- Timer: global countdown, auto-submit on expiry
- Results page: score, time taken, language used

Candidate UX details:

- Auto-save code every 30s to server and restore on reload
- Run vs Submit are separate actions
- Run checks sample cases only; submit runs all hidden cases
- Keyboard shortcuts like `Ctrl+Enter`
- Dark mode editor
- Desktop-only secure exam environment

---

## 7. Product Requirements and Module Design

### Module 1 — AI Services

Responsibilities:

- Manage question lifecycle from generation to draft and publishing
- Store published questions in a database
- Provide admin review/edit interface
- Generate sample solution code and test cases
- Validate generated questions against reference execution

### Module 2 — Execution Engine

Responsibilities:

- Provide isolated execution for candidate and admin code
- Run compile-and-test work per submission
- Support hidden and visible test cases
- Enforce submit limits and timeout auto-submit
- Persist execution results and code snapshots

### Module 3 — User Management

Responsibilities:

- Authenticate users and manage roles
- Issue secure one-time assessment links
- Send assessment invites by email
- Track session state and timer configuration
- Expose candidate history and profile

### Module 4 — Statistical Review

Responsibilities:

- Persist submission and scoring data
- Apply scoring rules and final score aggregation
- Provide analytics for admins and candidates
- Support reports, leaderboards, and historical review

---

## 8. End-to-End Flows

### Admin Flow

1. Login securely
2. Generate or select questions
3. Review/edit questions and validate sample code
4. Configure assessment settings and candidate access
5. Send invites with secure links
6. Monitor live activity and review results

### Candidate Flow

1. Receive invite email
2. Open secure assessment link
3. Start exam and write solution in Monaco editor
4. Run sample tests and submit final code
5. View results and feedback after scoring

---

## 9. Phase Delivery Plan

### Phase 1 — Core

- Auth service
- Test management service
- Basic admin UI: create/list tests
- Candidate service and invite flow

### Phase 2 — Test Taking

- Candidate test platform UI
- Monaco editor integration
- Execution service with sandbox or Judge0
- Scoring service
- Basic results page

### Phase 3 — AI Agents

- Python FastAPI agent service
- Connect AI agents to test management
- Admin AI-powered test creator flow
- Question preview + confirm UI

### Phase 4 — Advanced

- Plagiarism detection
- Proctoring signals
- AI candidate summaries
- Analytics dashboard
- PDF export
- Kafka scale and production readiness

---

## 10. Non-Functional Requirements

- Performance: compile and execution within seconds
- Isolation: no cross-session contamination
- Scalability: support multiple languages and concurrent users
- Security: unique time-bound links, server-side submit enforcement
- Reliability: auto-save, auto-submit on timeout, audit logs
- Maintainability: microservice separation and schema ownership

---

## 11. Recommended Implementation Notes

- Use Spring Cloud Gateway as API Gateway in front of all services
- Keep services stateless wherever possible
- Use PostgreSQL schemas to isolate service data
- Use Kafka for event-driven decoupling between execution and scoring
- Start execution sandbox with Judge0 if speed of delivery is key, then evolve to Docker container cgroups
- Keep AI prompt patterns consistent for automated codegen and service scaffolding

---

## 12. References

- `ARCHITECTURE.md`
- `README.md`
- `backend/README.md`
