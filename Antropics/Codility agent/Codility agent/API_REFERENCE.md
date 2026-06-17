# CodEval API Reference

Base URL (gateway): `http://localhost:8080`

## Auth Service (`/api/auth`)

- `POST /login`
- `POST /refresh`
- `POST /users` (admin role)
- `GET /me`
- `GET /health`

## Test Management (`/api/test-management`)

- `POST /tests`
- `GET /tests`
- `POST /questions`
- `GET /questions/{questionId}/candidate`
- `POST /questions/generate`
- `GET /health`

## Candidate (`/api/candidate`)

- `POST /bulk-import`
- `POST /invite`
- `POST /sessions/{sessionId}/start`
- `GET /sessions/{sessionId}/context`
- `POST /sessions/{sessionId}/autosave`
- `GET /sessions/{sessionId}/code`
- `POST /sessions/{sessionId}/run-attempt`
- `POST /sessions/{sessionId}/submit`
- `POST /sessions/{sessionId}/proctoring`
- `GET /admin/sessions`
- `GET /admin/proctoring-events`
- `GET /admin/proctoring-events/{sessionId}`
- `GET /admin/proctoring-stream` (SSE)
- `GET /health`

## Execution (`/api/execution`)

- `POST /run` (supports `Idempotency-Key` header)
- `POST /submit` (supports `Idempotency-Key` header)
- `GET /jobs/{jobId}`
- `GET /health`

## Scoring (`/api/scoring`)

- `GET /leaderboard`
- `GET /leaderboard/page?page={n}&size={n}`
- `GET /analytics`
- `GET /results`
- `GET /results/{sessionId}`
- `GET /health`

## Agent Service (direct, port `8090`)

- `GET /health`
- `GET /agents`
- `POST /generate-questions`
- `POST /calibrate-difficulty`
- `POST /generate-test-cases`
- `POST /validate-test-cases`
- `POST /generate-candidate-summary`
- `POST /detect-plagiarism`
- `POST /evaluate-proctoring-risk`
- `POST /generate-candidate-report`
