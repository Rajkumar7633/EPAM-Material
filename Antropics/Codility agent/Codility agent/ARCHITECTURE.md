# CodEval Architecture

## High-level

Two frontend apps communicate through an API Gateway to five Spring Boot microservices, with a separate FastAPI AI agent layer.

```text
admin.yourdomain.com (Next.js 14)      test.yourdomain.com (Next.js 14)
                 \                     /
                  \                   /
                   ------ API Gateway (8080) ------
                    /      /      |      \      \
                 Auth   TestMgmt Candidate Execution Scoring
                 8081     8082     8083      8084     8085
                               \      /
                                \    /
                                 Kafka
```

## Data + Infra

- PostgreSQL: persistent state (users, tests, sessions, scores, proctoring)
- Redis: queue support, rate limit counters, idempotency keys
- Kafka topics:
  - `submissions`
  - `results`
  - `notifications`
- MinIO/S3: artifact/audit storage

## Key Runtime Flows

### Candidate Test Flow

1. Invite creates session token with assigned question and duration.
2. Candidate starts session (`/sessions/{id}/start`).
3. Candidate loads question (`/questions/{id}/candidate`) with sample tests only.
4. Run action queues execution run and records run attempt.
5. Submit action locks session, queues hidden-case evaluation, redirects to results.

### Proctoring Flow

1. Client emits tab/focus/camera/fullscreen events.
2. Candidate service stores events and publishes SSE stream to admin page.
3. Risk threshold policy can trigger auto-submit.

### Scoring Flow

1. Execution publishes result events to Kafka.
2. Scoring service consumes events, applies scoring policy, persists score entries.
3. Admin and candidate pages read scoring APIs.

## Scalability + Safety Decisions

- Stateless services behind gateway for horizontal scaling.
- DB indexing on hot columns (score, timestamps, session, risk).
- Redis-backed session rate limiting to protect exam stability.
- Execution idempotency to prevent duplicate run/submit processing.
- Dead-letter persistence for malformed scoring payloads.
- JWT + bcrypt + secret validation.

## UI Structure

- Admin app:
  - test creation
  - AI generation
  - results dashboard with filter/search/sort
  - session drill-down
  - proctoring monitor
- Candidate app:
  - coding test page
  - Monaco editor
  - run/submit controls
  - result page

## Full Platform Blueprint

For the complete product requirements, module design, AI prompts, and implementation phases, see `PLATFORM_BLUEPRINT.md`.
