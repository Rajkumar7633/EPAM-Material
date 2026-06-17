# CodEval Platform

CodEval is a coding assessment platform with separate admin and candidate applications, Spring Boot microservices, async event processing, AI-assisted content generation, and proctoring support.

## Tech Stack

- Frontend: Next.js 14 App Router, TypeScript, Monaco editor
- Backend: Spring Boot 3 microservices (Java 21), Spring Security JWT
- Data: PostgreSQL, Redis, Kafka, MinIO
- AI Layer: Python FastAPI agent-service (EPAM DIAL / Gemini provider routing)
- DevOps: Docker Compose local, Kubernetes-ready structure

## Running (Local)

1. Copy `.env.secrets.example` to `.env.secrets` and fill real secrets.
2. Start infra + agent:
   - `docker compose -f infra/docker/docker-compose.platform.yml up -d`
3. Start backend modules:
   - `mvn -f backend/pom.xml -DskipTests compile`
4. Start frontend:
   - `cd frontend && npm install && npm run dev`

## Implemented Features

### Admin

- Test creation and list pages
- AI question generation trigger from test-management through agent-service
- Create coding questions with sample + hidden test cases
- Results dashboard with:
  - summary cards (total, active now, completed, average score)
  - search/filter/sort
  - per-session drill-down page
- Proctoring live monitor (SSE stream)

### Candidate

- Session-based test loading
- Dynamic question/language fetch
- Monaco editor for Java/C++/Python
- Run vs Submit flow
- Hidden test cases concealed (only sample visible)
- Auto-save every 30 seconds
- Auto-submit on timer/proctoring threshold
- Results page after submission

### Frontend Design

- Full frontend design document: `frontend/FRONTEND_DESIGN.md`
- Route map, component patterns, and feature matrix for admin and candidate portals
- Recommended completion plan for real backend integration

### Platform Reliability & Security

- JWT auth + refresh + bcrypt password hashing
- Fail-fast JWT secret validation
- Session rate limiting via Redis
- Idempotency-key support on execution run/submit
- Kafka-driven scoring updates
- Dead-letter persistence for malformed scoring events
- Indexed DB tables for hot query paths

## Service Ports

- API Gateway: `8080`
- Auth: `8081`
- Test Management: `8082`
- Candidate: `8083`
- Execution: `8084`
- Scoring/Analytics: `8085`
- Agent Service: `8090`
