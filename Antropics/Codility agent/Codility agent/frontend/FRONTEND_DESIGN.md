# Frontend Design for CodEval

## Overview

This document describes the frontend architecture, page structure, component design, and feature coverage for the CodEval assessment platform.

The frontend should be implemented as a Next.js 14 App Router application with two distinct user experiences:

- Admin portal: `admin.yourdomain.com`
- Candidate portal: `test.yourdomain.com`

UI stack:

- Next.js 14 App Router
- TypeScript
- Tailwind CSS
- shadcn/ui components
- Monaco Editor for code editing
- React Query / SWR for data fetching
- JWT auth / route guards

---

## Frontend Structure

### App layout

- `app/layout.tsx`: global metadata and body wrapper
- `app/globals.css`: Tailwind and global styles
- `components/shared/`: common layout pieces
  - `AdminNavbar`
  - `CandidateNavbar`
  - `Sidebar`
  - `Topbar`
  - `AuthGuard`
- `components/ui/`: shadcn/ui primitives
  - `button.tsx`
  - `input.tsx`
  - `card.tsx`
  - `badge.tsx`
  - `textarea.tsx`
  - `select.tsx`
  - `dialog.tsx`

### Public pages

- `app/page.tsx`: marketing / landing page
- `app/login/page.tsx`: login page for both admins and candidates

### API routes

- `app/api/auth/login/route.ts`
- `app/api/questions/route.ts`
- `app/api/questions/[id]/route.ts`
- `app/api/assessments/route.ts`
- `app/api/assessments/[id]/route.ts`
- `app/api/submissions/route.ts`

These routes should act as a lightweight BFF for the backend microservices.

---

## Admin Portal Pages

### `app/admin/page.tsx`

Dashboard home with summary cards and quick actions.

- total tests created
- active tests now
- candidates assessed
- average score
- recent assessments
- quick links to create test, generate questions, view analytics, manage questions

### `app/admin/questions/page.tsx`

Question bank page with:

- search/filter by topic/difficulty/status
- question list table
- status badges for draft/published/archived
- action buttons: view, edit, delete
- add new question, generate question with AI

### `app/admin/questions/generate/page.tsx`

AI question generation flow:

- difficulty, topic, subtopic, number of questions, test case count
- progress state indicator
- generated item preview cards
- save/review workflow

### Missing or recommended pages to add

- `app/admin/questions/create/page.tsx`
- `app/admin/questions/[id]/edit/page.tsx`
- `app/admin/questions/[id]/page.tsx`
- `app/admin/questions/[id]/drafts/page.tsx`

### `app/admin/tests/page.tsx`

Test management page with:

- list of tests and assessments
- search and filters
- status chips for draft/active/archived
- edit, preview, delete actions
- new test button

### `app/admin/assessments/page.tsx`

Assessment workflows with:

- create/manage test lifecycle
- configure timer and max submissions
- invite link generation
- candidate assignment
- publish / archive

### `app/admin/results/page.tsx`

Results dashboard with:

- candidate results table
- score progress bars
- filters and search
- export buttons
- actions for review and analytics

### `app/admin/candidates/page.tsx`

Candidate management page with:

- CSV bulk invite option
- candidate status and email
- progress, average score, joined date
- invite/resend/lock/unlock actions

### `app/admin/settings/page.tsx`

Platform and exam settings page with:

- execution timeout and auto-grading toggle
- proctoring thresholds
- email / notification config
- default test duration and max candidates
- language whitelist

---

## Candidate Portal Pages

### `app/candidate/page.tsx`

Candidate portal landing page with:

- assigned assessments
- status badges: pending, started, completed
- actions to start / continue / view results
- instructions and exam rules

### `app/candidate/assessment/[id]/page.tsx`

Candidate test page with:

- Monaco editor panel
- problem statement panel
- sample visible test cases
- run vs submit buttons
- language selector
- results output panel (stdout/stderr)
- timer countdown
- navigation between questions
- auto-save every 30 seconds
- keyboard shortcuts (Ctrl+Enter)
- submit confirmation and hidden-case evaluation

### `app/candidate/results/[id]/page.tsx`

Result page with:

- final score summary
- question breakdown
- test case pass/fail summary
- download PDF / share results
- candidate summary or AI insights

### `app/candidate/test/[id]/page.tsx`

Optional landing checkpoint page for:

- rules confirmation
- identity verification
- secure exam start button

---

## Core UI Patterns

### Monaco Editor Integration

- use dynamic import: `dynamic(() => import('@monaco-editor/react'), { ssr: false })`
- configure languages: Java, Python, C++, JavaScript, Go
- store editor state in local state and auto-save to backend
- use dark mode theme support

### Auth and Routing

- login page posts to `api/auth/login`
- store JWT in secure cookies or local storage
- redirect by role to `/admin` or `/candidate`
- guard admin routes and candidate routes with client-side checks

### Data Fetching

- fetch from frontend API routes that proxy to backend microservices
- use React Query or SWR for caching and background refresh
- keep API client centralized in `frontend/lib/api-client.ts`

### Shared Components

- `AdminNavbar` top navigation with sidebar/hamburger menu
- `CandidateNavbar` with timer and exam status when active
- cards for summary stats
- tables for results, questions, and candidates
- dialogs for confirmation and invite CSV upload
- form components with react-hook-form and validation

---

## Feature Coverage Matrix

| Feature                | Current Status        | Notes                           |
| ---------------------- | --------------------- | ------------------------------- |
| Branding landing page  | implemented           | `app/page.tsx` exists           |
| Login page             | implemented           | `app/login/page.tsx`            |
| Admin dashboard        | implemented           | placeholder data only           |
| Question bank          | implemented           | placeholder list                |
| AI generation flow     | implemented           | UI stub with mock data          |
| Test management        | implemented           | mock data page                  |
| Assessment creation    | needs dedicated page  | route exists for listing only   |
| Candidate portal       | implemented           | placeholder list                |
| Candidate test page    | implemented           | basic Monaco + run/submit stubs |
| Candidate results page | implemented           | result summary exists           |
| Settings page          | implemented           | settings panel with toggles     |
| Backend BFF API routes | partially implemented | route stubs exist               |

---

## Recommended Completion Plan

1. Convert placeholder data into real API integration.
2. Add missing admin pages for create/edit/review flows.
3. Implement auth guards and role-based routing.
4. Hook Monaco editor to execution API and auto-save.
5. Add hidden-case submit workflow and result persistence.
6. Add analytics and export actions.
7. Add proctoring UI indicators and risk score sections.
8. Add mobile-friendly admin pages, but lock candidate test page to desktop only.

---

## Notes

This repo already contains a strong frontend skeleton. The main remaining work is wiring the UI to the backend services, adding the missing admin editorial pages, and completing the candidate exam flow with real execution and scoring data.
