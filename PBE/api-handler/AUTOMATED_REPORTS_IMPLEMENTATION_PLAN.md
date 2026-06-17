# Implementation Plan: Automated Weekly Reports

**User Story:** As an Admin, I want to receive automated reports containing statistics for each Travel Agent and Tour so that I can monitor and evaluate performance effectively.

---

## Architecture Overview

```
Scheduler (Weekly cron)
    └─→ ReportAggregationService   (collects & computes stats)
           ├─→ BookingRepository   (date-range queries for current & prev week)
           ├─→ ReviewRepository    (feedback per tour for current & prev week)
           ├─→ TourRepository      (tour metadata)
           └─→ UserRepository      (travel agent email/name)
    └─→ ExcelReportService         (Apache POI → .xlsx with 2 sheets)
    └─→ EmailReportService         (Spring Mail → sends to ADMIN)
```

---

## Implementation Checklist

- [ ] **Step 1** – Add `spring-boot-starter-mail` + `poi-ooxml` to `pom.xml`
- [ ] **Step 2** – Add mail + report properties to `application.properties`
- [ ] **Step 3** – Extend `BookingRepository` with date-range query + update `BookingRepositoryImpl`
- [ ] **Step 4** – Extend `ReviewRepository` with date-range query + update `ReviewRepositoryImpl`
- [ ] **Step 5** – Create DTOs: `TravelAgentReportRow`, `TourSalesReportRow`, `WeeklyReportData`
- [ ] **Step 6** – Create `ReportAggregationService` + `ReportAggregationServiceImpl`
- [ ] **Step 7** – Create `ExcelReportService` + `ExcelReportServiceImpl` (2-sheet workbook)
- [ ] **Step 8** – Create `EmailReportService` + `EmailReportServiceImpl`
- [ ] **Step 9** – Create `WeeklyReportScheduler` (cron every Monday at 08:00)
- [ ] **Step 10** – Add `@EnableAsync` + named executor bean to `DemoApplication`
- [ ] **Step 11** – Stub mail properties in `application-local.properties` and `application-test.properties`

---

## Step 1 — `pom.xml` Additions

```xml
<!-- Excel generation (Apache POI) -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.5</version>
</dependency>

<!-- Email sending -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

---

## Step 2 — `application.properties` Additions

```properties
# ── Weekly Report ──────────────────────────────────────────────────────
app.report.recipient-email=${REPORT_RECIPIENT_EMAIL:admin@travel-agency.com}
app.report.base-price-per-person-usd=${REPORT_BASE_PRICE_PER_PERSON:1000}
app.report.sender-name=${REPORT_SENDER_NAME:Travel Agency System}

# ── Spring Mail (prod values injected via env) ─────────────────────────
spring.mail.host=${MAIL_HOST:smtp.gmail.com}
spring.mail.port=${MAIL_PORT:587}
spring.mail.username=${MAIL_USERNAME:noreply@travel-agency.com}
spring.mail.password=${MAIL_PASSWORD:changeme}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

### `application-local.properties` and `application-test.properties` stubs

Add the following so the application context loads without a real SMTP server in local/test environments:

```properties
# Disable real SMTP in local/test
spring.mail.host=localhost
spring.mail.port=3025
spring.mail.username=test
spring.mail.password=test
app.report.recipient-email=dev@localhost
```

---

## Step 3 — `BookingRepository` Date-Range Extension

### Interface (`BookingRepository.java`)

Add two new method signatures:

```java
List<BookingEntity> findByDateBetween(String fromInclusive, String toInclusive);

List<BookingEntity> findByTravelAgentIdAndDateBetween(
    String travelAgentId, String fromInclusive, String toInclusive);
```

### Implementation (`BookingRepositoryImpl.java`)

ISO-format dates (`yyyy-MM-dd`) are lexicographically sortable, so plain `String.compareTo` works correctly:

```java
@Override
public List<BookingEntity> findByDateBetween(String from, String to) {
    return store.values().stream()
        .filter(b -> b.getDate() != null
               && b.getDate().compareTo(from) >= 0
               && b.getDate().compareTo(to)   <= 0)
        .collect(Collectors.toList());
}

@Override
public List<BookingEntity> findByTravelAgentIdAndDateBetween(
        String agentId, String from, String to) {
    return findByDateBetween(from, to).stream()
        .filter(b -> agentId.equals(b.getTravelAgentId()))
        .collect(Collectors.toList());
}
```

---

## Step 4 — `ReviewRepository` Date-Range Extension

### Interface (`ReviewRepository.java`)

```java
List<ReviewEntity> findByTourIdAndCreatedAtBetween(
    String tourId, String fromInclusive, String toInclusive);
```

### Implementation (`ReviewRepositoryImpl.java`)

Filter using the same ISO lexicographic comparison on `ReviewEntity.createdAt`.

---

## Step 5 — DTOs

### `TravelAgentReportRow.java` (record)

```java
package com.epam.edp.demo.report;

import java.time.LocalDate;

public record TravelAgentReportRow(
    String    agentName,
    String    agentEmail,
    LocalDate periodStart,
    LocalDate periodEnd,
    int       toursSold,
    Double    deltaToursPercent,       // null when no previous-week data
    double    avgFeedbackRate,
    int       minFeedbackRate,
    Double    deltaAvgFeedbackPercent,
    long      revenueUsd,
    Double    deltaRevenuePercent
) {}
```

### `TourSalesReportRow.java` (record)

```java
package com.epam.edp.demo.report;

import java.time.LocalDate;

public record TourSalesReportRow(
    String    tourName,
    String    country,                 // parsed from TourEntity.destination (right of last comma)
    String    city,                    // parsed from TourEntity.destination (left of last comma)
    LocalDate periodStart,
    LocalDate periodEnd,
    int       toursSold,
    Double    deltaToursPercent,
    double    avgFeedbackRate,
    int       minFeedbackRate,
    Double    deltaAvgFeedbackPercent,
    long      revenueUsd,
    Double    deltaRevenuePercent
) {}
```

> **`destination` parsing rule:** split on the **last comma** in the string.  
> Example: `"Punta Cana, Dominican Republic"` → `city = "Punta Cana"`, `country = "Dominican Republic"`.

### `WeeklyReportData.java` (record)

```java
package com.epam.edp.demo.report;

import java.time.LocalDate;
import java.util.List;

public record WeeklyReportData(
    LocalDate                  periodStart,
    LocalDate                  periodEnd,
    List<TravelAgentReportRow> agentRows,
    List<TourSalesReportRow>   tourRows
) {}
```

---

## Step 6 — `ReportAggregationService`

### Interface

```java
package com.epam.edp.demo.service;

import com.epam.edp.demo.report.WeeklyReportData;
import java.time.LocalDate;

public interface ReportAggregationService {
    WeeklyReportData buildReport(LocalDate periodStart, LocalDate periodEnd);
}
```

### `ReportAggregationServiceImpl` Algorithm

```
periodStart, periodEnd          ← current 7-day window
prevStart   = periodStart - 7
prevEnd     = periodEnd   - 7

currentBookings  = bookingRepo.findByDateBetween(periodStart, periodEnd)
previousBookings = bookingRepo.findByDateBetween(prevStart, prevEnd)

────── Travel Agent rows ──────────────────────────────────────────────
For each User where role == TRAVEL_AGENT:

  curAgentBookings = currentBookings
      .filter(b → b.travelAgentId == agent.id && b.state != "CANCELLED")

  prevAgentBookings = previousBookings
      .filter(same)

  toursSold         = curAgentBookings.size()
  deltaToursPercent = delta(prevAgentBookings.size(), toursSold)

  reviews = curAgentBookings
      .flatMap(b → reviewRepo.findByTourIdAndCreatedAtBetween(b.tourId, start, end))

  avgFeedbackRate       = mean(reviews[].rate)   or 0.0 if empty
  minFeedbackRate       = min(reviews[].rate)    or 0   if empty
  prevAvgFeedback       = same calculation for prev period
  deltaAvgFeedbackPct   = delta(prevAvgFeedback, avgFeedbackRate)

  revenueUsd  = Σ (b.adultCount + b.childrenCount) * basePricePerPerson
  prevRevenue = same for prev bookings
  deltaRevenuePct = delta(prevRevenue, revenueUsd)

  → emit TravelAgentReportRow

────── Tour Sales rows ────────────────────────────────────────────────
For each distinct tourId in (currentBookings ∪ previousBookings):

  Fetch TourEntity by tourId
  Parse country/city from TourEntity.destination

  curTourBookings  = currentBookings.filter(b → b.tourId == tourId && state != CANCELLED)
  prevTourBookings = previousBookings.filter(same)

  Compute same 7 metric columns as above

  → emit TourSalesReportRow
```

**Delta helper:**

```java
private Double delta(double prev, double curr) {
    if (prev == 0) return null;
    return ((curr - prev) / prev) * 100.0;   // percentage, e.g. 10.0 means +10%
}
```

---

## Step 7 — `ExcelReportService`

### Interface

```java
package com.epam.edp.demo.service;

import com.epam.edp.demo.report.WeeklyReportData;

public interface ExcelReportService {
    /** Returns the raw bytes of a .xlsx workbook. */
    byte[] generateXlsx(WeeklyReportData data);
}
```

### `ExcelReportServiceImpl` — Sheet Layout (Apache POI `XSSFWorkbook`)

**Sheet 1 – "Travel Agent Performance"**

| Column | Header | Source field |
|--------|--------|--------------|
| A | Travel Agent | `agentName` |
| B | TA e-mail | `agentEmail` |
| C | Report period start | `periodStart` (dd.MM.yyyy) |
| D | Report period end | `periodEnd` (dd.MM.yyyy) |
| E | Tours sold | `toursSold` |
| F | Delta of tours sold % | `deltaToursPercent` (formatted `+10%`) |
| G | Average Feedback rate (1-5) | `avgFeedbackRate` |
| H | Minimum Feedback rate (1-5) | `minFeedbackRate` |
| I | Delta of Avg Feedback % | `deltaAvgFeedbackPercent` |
| J | Revenue (USD) | `revenueUsd` (`#,##0`) |
| K | Delta of revenue % | `deltaRevenuePercent` |

**Sheet 2 – "Sales Statistics"**

| Column | Header |
|--------|--------|
| A | Tour name |
| B | Country |
| C | City |
| D | Report period start |
| E | Report period end |
| F | Tours sold |
| G | Delta of tours sold % |
| H | Average Feedback rate (1-5) |
| I | Minimum Feedback rate (1-5) |
| J | Delta of Avg Feedback % |
| K | Revenue (USD) |
| L | Delta of revenue % |

**Formatting rules:**
- Row 1: bold font, light-blue fill (`CellStyle`), frozen top row
- Revenue column: `#,##0` number format (no decimals)
- Delta columns: rendered as string `"+10%"` / `"-3%"` / `"N/A"` when null
- `sheet.autoSizeColumn(i)` called for all columns after data rows

---

## Step 8 — `EmailReportService`

### Interface

```java
package com.epam.edp.demo.service;

import com.epam.edp.demo.report.WeeklyReportData;

public interface EmailReportService {
    void sendWeeklyReport(WeeklyReportData data, byte[] xlsxAttachment);
}
```

### `EmailReportServiceImpl`

```
Annotated:  @Service, @Async("reportTaskExecutor")

Constructor-inject: JavaMailSender, @Value("${app.report.recipient-email}")

Email:
  To      : recipient-email
  From    : spring.mail.username
  Subject : "Weekly Travel Agency Report – {periodStart} to {periodEnd}"
  Body    : plain-text summary:
              "Report period: {start} – {end}
               Travel agents covered: {N}
               Tours covered:         {M}
               Total revenue (USD):   {$X,XXX,XXX}"
  Attachment: weekly-report-{yyyy-MM-dd}.xlsx
              MIME: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet
```

Failures are caught and logged (not re-thrown) so a mail outage does not crash the scheduler.

---

## Step 9 — `WeeklyReportScheduler`

```java
package com.epam.edp.demo.scheduler;

import com.epam.edp.demo.report.WeeklyReportData;
import com.epam.edp.demo.service.EmailReportService;
import com.epam.edp.demo.service.ExcelReportService;
import com.epam.edp.demo.service.ReportAggregationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class WeeklyReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportScheduler.class);

    private final ReportAggregationService aggregationService;
    private final ExcelReportService       excelReportService;
    private final EmailReportService       emailReportService;

    public WeeklyReportScheduler(ReportAggregationService aggregationService,
                                 ExcelReportService excelReportService,
                                 EmailReportService emailReportService) {
        this.aggregationService = aggregationService;
        this.excelReportService = excelReportService;
        this.emailReportService = emailReportService;
    }

    /**
     * Fires every Monday at 08:00 local time.
     * Reports on the previous Mon–Sun window (last full week).
     */
    @Scheduled(cron = "0 0 8 * * MON")
    public void generateAndSendWeeklyReport() {
        LocalDate today       = LocalDate.now();
        LocalDate periodEnd   = today.minusDays(1);      // last Sunday
        LocalDate periodStart = periodEnd.minusDays(6);  // previous Monday

        log.info("Generating weekly report for period {} – {}", periodStart, periodEnd);

        WeeklyReportData data = aggregationService.buildReport(periodStart, periodEnd);
        byte[]           xlsx = excelReportService.generateXlsx(data);
        emailReportService.sendWeeklyReport(data, xlsx);

        log.info("Weekly report dispatched for period {} – {}", periodStart, periodEnd);
    }
}
```

---

## Step 10 — Async Configuration in `DemoApplication`

Add `@EnableAsync` alongside the existing `@EnableScheduling`, and register a named thread-pool executor:

```java
// DemoApplication.java – add @EnableAsync to class annotations

@Bean("reportTaskExecutor")
public Executor reportTaskExecutor() {
    ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
    exec.setCorePoolSize(1);
    exec.setMaxPoolSize(2);
    exec.setQueueCapacity(10);
    exec.setThreadNamePrefix("report-");
    exec.initialize();
    return exec;
}
```

---

## New File Map

```
src/main/java/com/epam/edp/demo/
├── report/
│   ├── TravelAgentReportRow.java          ← DTO record
│   ├── TourSalesReportRow.java            ← DTO record
│   └── WeeklyReportData.java              ← DTO record (aggregates both lists)
├── service/
│   ├── ReportAggregationService.java      ← interface
│   ├── ExcelReportService.java            ← interface
│   ├── EmailReportService.java            ← interface
│   └── impl/
│       ├── ReportAggregationServiceImpl.java
│       ├── ExcelReportServiceImpl.java    ← Apache POI XSSFWorkbook
│       └── EmailReportServiceImpl.java    ← JavaMailSender + @Async
└── scheduler/
    └── WeeklyReportScheduler.java         ← @Scheduled(cron = "0 0 8 * * MON")

src/main/resources/
├── application.properties                 ← add mail + report props
├── application-local.properties           ← stub SMTP settings
└── application-test.properties            ← stub SMTP settings
```

---

## Key Design Decisions

| Decision | Rationale |
|---|---|
| Apache POI `.xlsx` | Editable Excel format as required by the spec; supports rich formatting |
| ISO-string lexicographic date comparison | `yyyy-MM-dd` is lexicographically sortable; no parsing overhead in the in-memory repo |
| `@Async` on email send | Keeps scheduler thread free; mail failure does not crash the report generation loop |
| Split into 3 services (aggregate / excel / email) | SOLID – each responsibility is independently testable and swappable |
| `cron = "0 0 8 * * MON"` | Fires each Monday at 08:00, reports the previous Mon–Sun week; easily adjust via `CRON_WEEKLY_REPORT` env override |
| `$1,000/person/week` externalized | `app.report.base-price-per-person-usd` can be changed via env without code changes |
| `destination` split on last comma | Matches actual tour data format `"City, Country"`; avoids DB schema changes |
| `null` delta when prev-week count is 0 | Avoids division-by-zero; rendered as `"N/A"` in the Excel output |

---

## Revenue Calculation Formula

```
revenue = Σ  (booking.adultCount + booking.childrenCount)  ×  basePricePerPerson
           ∀ non-cancelled bookings whose start date falls within the report window
```

Where `basePricePerPerson = $1,000` (configurable via `app.report.base-price-per-person-usd`).

---

## Report Period Logic

```
Report runs:  every Monday at 08:00
Period end:   last Sunday  = today − 1 day
Period start: last Monday  = today − 7 days

Previous period (for deltas):
  prev_end   = period_start − 1 day
  prev_start = period_start − 7 days
```

---

*Generated: 2026-05-12 | Sprint scope: backend only*

