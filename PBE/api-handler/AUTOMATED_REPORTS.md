# Automated Weekly Reports — Feature Guide

## Overview

This feature automatically generates and emails a weekly Excel report every **Monday at 08:00 UTC** to the Travel Agency Head (admin). The report contains two sheets:

| Sheet | Content |
|---|---|
| **Agent Performance** | Bookings, revenue, distinct tours, and avg rating per travel agent for the week |
| **Sales Statistics** | Bookings, revenue, distinct agents, and avg rating per tour for the week |

Both sheets include a **% change** column comparing the current week against the previous week.

Revenue is calculated at **$1,000 per person per booking**.

---

## Architecture

```
Booking created / state changes
        │
        ▼
BookingStateChangeEvent  (Spring ApplicationEvent)
        │
        ▼  (@Async)
BookingStateChangeListener
        │
        ▼
TourBookingStatEntity  ──► MongoDB collection: tour_booking_stats
        │
        ▼  (every Monday 08:00 UTC)
WeeklyReportScheduler
        │
        ▼  (@Async)
ReportServiceImpl
  ├── queries tour_booking_stats for current week + previous week
  ├── joins with tours + users collections for names / ratings
  ├── builds 2-sheet .xlsx file (Apache POI)
  └── EmailServiceImpl ──► SMTP ──► Admin inbox
```

**Events are published on every booking state change:**
- `BOOKED` (new booking created)
- `BOOKED → STARTED`, `CONFIRMED → STARTED`, `STARTED → FINISHED` (automatic scheduler)
- `* → CANCELED` (manual cancellation)
- Any manual update via `PUT /bookings/{id}`

---

## Environment Variables

### Required for email delivery

| Variable | Description | Example |
|---|---|---|
| `MAIL_HOST` | SMTP server hostname | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP server port | `587` |
| `MAIL_USERNAME` | SMTP login (sender address) | `reports@youragency.com` |
| `MAIL_PASSWORD` | SMTP password or app password | `secret` |

### Optional overrides

| Variable | Description | Default |
|---|---|---|
| `REPORT_RECIPIENT_EMAIL` | Fixed recipient. If blank, all `ADMIN` users in the DB receive the report | _(blank — use DB admins)_ |
| `REPORT_SENDER_NAME` | Display name on outgoing emails | `Travel Agency Reports` |
| `REPORT_CRON` | Spring cron expression for scheduling | `0 0 8 * * MON` (Mon 08:00 UTC) |

---

## How to Test

### Step 1 — Set up a test SMTP server (no real email needed)

Use [Mailpit](https://github.com/axllent/mailpit) (recommended) or [MailHog](https://github.com/mailhog/MailHog).  
Both run locally and capture outgoing mail in a browser UI — no real emails are sent.

**Mailpit via Docker:**
```bash
docker run -d --name mailpit -p 1025:1025 -p 8025:8025 axllent/mailpit
```
- SMTP port: `1025`
- Web UI: http://localhost:8025

**MailHog via Docker:**
```bash
docker run -d --name mailhog -p 1025:1025 -p 8025:8025 mailhog/mailhog
```

---

### Step 2 — Configure environment variables for local testing

Create or update a local run configuration with:

```bash
export MAIL_HOST=localhost
export MAIL_PORT=1025
export MAIL_USERNAME=test@localhost
export MAIL_PASSWORD=anything
export REPORT_RECIPIENT_EMAIL=admin@test.com

# Trigger the report every minute instead of waiting for Monday
export REPORT_CRON="0 * * * * *"
```

Or set them inline when running Maven:

```bash
MAIL_HOST=localhost \
MAIL_PORT=1025 \
MAIL_USERNAME=test \
MAIL_PASSWORD=test \
REPORT_RECIPIENT_EMAIL=admin@test.com \
REPORT_CRON="0 * * * * *" \
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

> **Note:** Mailpit/MailHog do not require auth, but `spring.mail.properties.mail.smtp.auth=true`
> is already set — both tools accept any credentials without error.

---

### Step 3 — Seed booking data (so the report has rows)

The in-memory booking store already contains one seed booking on startup.  
To generate more data, call the API after signing in:

**1. Register an admin user**
```http
POST /api/v1/auth/sign-up
Content-Type: application/json

{
  "firstName": "Agency",
  "lastName": "Head",
  "email": "admin@test.com",
  "password": "Password1!"
}
```
Then manually set `role: ADMIN` in MongoDB for this user, or add `admin@test.com`
to `APP_PRIVILEGED_EMAILS_SEED_ENABLED` logic if needed.

**2. Register a travel agent**
```http
POST /api/v1/auth/sign-up
Content-Type: application/json

{
  "firstName": "Lola",
  "lastName": "Diaz",
  "email": "travel.agent@example.com",
  "password": "Password1!"
}
```
This email is in `APP_TRAVEL_AGENT_EMAILS` by default, so the user gets `TRAVEL_AGENT` role automatically.

**3. Register a customer and sign in**
```http
POST /api/v1/auth/sign-up
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@test.com",
  "password": "Password1!"
}
```
```http
POST /api/v1/auth/sign-in
Content-Type: application/json

{ "email": "john@test.com", "password": "Password1!" }
```
Use the returned `accessToken` as `Bearer <token>` in the next request.

**4. Create a booking**
```http
POST /api/v1/bookings
Authorization: Bearer <token>
Content-Type: application/json

{
  "tourId": "123e4567-e89b-12d3-a456-426614174003",
  "date": "2025-08-01",
  "duration": "7 days",
  "mealPlan": "BB",
  "guests": { "adult": 2, "children": 1 },
  "personalDetails": [
    { "firstName": "John", "lastName": "Doe" }
  ]
}
```

Each booking creation fires a `BookingStateChangeEvent` and persists a stat record to MongoDB immediately.

---

### Step 4 — Verify stats are stored in MongoDB

```bash
mongosh "mongodb://localhost:27018/travel-agency" \
  --eval "db.tour_booking_stats.find().pretty()"
```

You should see documents like:
```json
{
  "_id": "...",
  "bookingId": "...",
  "tourId": "123e4567-...",
  "travelAgentId": "...",
  "adultCount": 2,
  "childrenCount": 1,
  "state": "BOOKED",
  "capturedAt": ISODate("2025-07-28T10:05:00Z")
}
```

---

### Step 5 — Trigger the report immediately

**Option A — Wait for the cron** (if you set `REPORT_CRON="0 * * * * *"`, it fires every minute).

**Option B — Call the scheduler method directly** by exposing a test endpoint (dev only):

Add a temporary controller for smoke-testing:

```java
// Temporary test endpoint — remove before production
@RestController
@RequestMapping("/api/v1/internal")
public class ReportTestController {
    private final ReportService reportService;
    public ReportTestController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/trigger-report")
    public ResponseEntity<String> trigger() {
        reportService.generateAndSendWeeklyReport();
        return ResponseEntity.ok("Report generation triggered");
    }
}
```

Then call:
```bash
curl -X POST http://localhost:8080/api/v1/internal/trigger-report
```

---

### Step 6 — Inspect the report in Mailpit / MailHog

1. Open http://localhost:8025
2. Look for the email with subject: `Weekly Travel Agency Report - DD.MM.YYYY to DD.MM.YYYY`
3. Download the `.xlsx` attachment
4. Open in Excel / LibreOffice Calc — you will see two sheets:
   - **Agent Performance**
   - **Sales Statistics**

---

## Excel Report Format

### Sheet 1: Agent Performance

| Name | Email | Week Start | Week End | Total Bookings | Change % | Avg Rating | Distinct Tours | Change % | Revenue ($) | Change % |
|---|---|---|---|---|---|---|---|---|---|---|
| Lola Diaz | LolaDiaz@sparkl.com | 15.01.2025 | 22.01.2025 | 130 | +10% | 4.5 | 3 | +5% | 246500 | +5% |
| Diana Rossi | DiRossi@sparkl.com | 15.01.2025 | 22.01.2025 | 128 | -4% | 3.7 | 2 | -10% | 229120 | -3% |

### Sheet 2: Sales Statistics

| Tour Name | Destination | Location | Week Start | Week End | Total Bookings | Change % | Avg Rating | Distinct Agents | Change % | Revenue ($) | Change % |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Tropical Caribe | Dominican Republic | Punta Cana | 15.01.2025 | 22.01.2025 | 254 | +9% | 4.8 | 3 | +5% | 472650 | +5% |
| Garden Resort & SPA | Dominican Republic | Punta Cana | 15.01.2025 | 22.01.2025 | 179 | -2% | 3.9 | 2 | -10% | 335730 | -3% |

**Revenue formula:** `(adultCount + childrenCount) × $1,000` per booking, summed for the week.  
**Change %:** `((current − previous) / previous) × 100`. Shows `N/A` if there is no previous-week data.

---

## Production Deployment Checklist

- [ ] Set `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` in your deployment environment
- [ ] Set `REPORT_RECIPIENT_EMAIL` to the Travel Agency Head's email **or** ensure at least one `ADMIN` user exists in MongoDB
- [ ] Confirm `REPORT_CRON` is NOT overridden (default `0 0 8 * * MON` = every Monday 08:00 UTC)
- [ ] Verify MongoDB `tour_booking_stats` collection is writable by the app
- [ ] If using Gmail, generate an **App Password** (not your account password): Google Account → Security → 2-Step Verification → App passwords

---

## Troubleshooting

| Symptom | Likely Cause | Fix |
|---|---|---|
| No email received | `MAIL_USERNAME` / `MAIL_PASSWORD` wrong | Check SMTP credentials; test with `telnet $MAIL_HOST $MAIL_PORT` |
| Empty report (no rows) | No bookings created this week | Create at least one booking, then re-trigger |
| `Could not connect to SMTP` | Wrong host/port | Confirm Mailpit/MailHog is running: `docker ps` |
| `Failed to generate weekly report` in logs | POI write error or OOM | Check heap; upgrade to `poi-ooxml 5.2.5` if not already |
| Stats not persisted | MongoDB unreachable | Check `MONGO_URI` / `spring.profiles.active=local` |
| Report fires at wrong time | `REPORT_CRON` misconfigured | Validate cron at https://crontab.guru — note Spring uses 6-field cron (seconds first) |

---

## Key Classes Reference

| Class | Package | Responsibility |
|---|---|---|
| `TourBookingStatEntity` | `entity` | MongoDB document — one record per booking event |
| `TourBookingStatRepository` | `repository` | Date-range query: `findByCapturedAtBetween` |
| `BookingStateChangeEvent` | `event` | Payload: `BookingEntity` + `previousState` |
| `BookingStateChangeListener` | `event` | `@Async @EventListener` — saves stat to Mongo |
| `ReportServiceImpl` | `service.impl` | Aggregates stats, builds Excel via Apache POI |
| `EmailServiceImpl` | `service.impl` | Sends MIME email with `.xlsx` attachment |
| `WeeklyReportScheduler` | `scheduler` | `@Scheduled` cron — fires `ReportService` |
| `ReportProperties` | `config` | Binds `app.report.*` properties |
