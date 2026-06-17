# Sprint 2 — Full Detailed User Story Documentation
## Project: Team-6_R23 | Travel Agency Application

---

## Table of Contents
1. [US_8 — Tour Booking Management by Travel Agent](#us_8)
2. [US_10 — Automated Reports](#us_10)
3. [US_7 — Documents Uploading by Customer (Optional)](#us_7)
4. [US_11 — Reporting Interface / Feedback Moderation (Optional)](#us_11)
5. [US_12 — Update Profile Information (Optional)](#us_12)
6. [US_13 — User Password Recovery (Optional)](#us_13)
7. [QA & AQA Process Overview](#qa)

---

<a name="us_8"></a>
## US_8 — Tour Booking Management by Travel Agent

| Field | Value |
|-------|-------|
| **Epic** | Tour Booking Management |
| **US Name** | Tour Booking Management by Travel Agent |
| **Role** | Travel Agent |
| **Created by** | Veronika Krasilia |
| **Last Updated** | Apr 16, 2026 |
| **Priority** | Core (Mandatory) |

### Description
As a Travel Agent, I want to manage Customer bookings, including changing dates and canceling reservations, so I can provide personalized support to my Customers.

### Acceptance Criteria

1. The Tour Booking Management interface should be accessible from the Travel Agent dashboard.
2. The Travel Agent's contact data is automatically included in the booking, as each Travel Agent is assigned to a specific tour.
3. The Travel Agent should check and confirm all documents provided by the Customer and, after approval, mark the booking as "Confirmed".
4. Once a tour is "Confirmed" by the Travel Agent, no further changes to the quantity of guests or the meal plan can be made; only cancellation remains possible.
5. The application should automatically update the status of a Tour to "Finished" once the tour end date has been reached.
6. The Travel Agent can cancel a scheduled Tour if there is a significant reason (e.g., Customer or hotel emergency).
7. Cancellation of the Tour without any fees is possible no later than 10 days before the actual tour start date.
8. The booked Tours should be stored securely and accessible only to the Customer and the assigned Travel Agent.
9. The Travel Agent should have the ability to edit Tours assigned to them (quantity of tourists, meal plan, days in tour) with confirmation from the Customer. Confirmation can be handled:
   - Offline (in person or by phone)
   - Inside the application via a change request (Optional)

### Tour Status Lifecycle

| Status | Definition | Available Actions |
|--------|-----------|-------------------|
| **Booked** | Tour is booked, documents are not yet checked | Cancel the tour, Check and confirm |
| **Confirmed** | Tour is booked, all documents checked and approved by Travel Agent, tour start date has not arrived yet | Cancel the tour |
| **Started** | Tour start date has arrived; the tour has started | No actions |
| **Finished** | Tour end date has arrived | No actions |
| **Canceled** | Tour was canceled | No actions |

### Figma References
- Travel Agent Board
- Tour Booking by Travel Agent
- Tour Cancellation
- Tour Cancellation 2

---

<a name="us_10"></a>
## US_10 — Automated Reports

| Field | Value |
|-------|-------|
| **Epic** | Reporting System |
| **US Name** | Automated Reports |
| **Role** | Admin |
| **Created by** | Veronika Krasilia |
| **Last Updated** | Apr 17, 2026 |
| **Priority** | Core (Mandatory) |

### Description
As an Admin, I want to receive automated reports containing statistics for each Travel Agent and Tour so that I can monitor and evaluate performance effectively.

### Acceptance Criteria (Backend Scope)

1. **Data Capture:** The system must automatically capture and store tour booking data for each Travel Agent, triggered by tour state change events within the application.
2. **Data Storage:** Tour statistics must be stored securely in the database, structured to support efficient retrieval and aggregation for reporting purposes.
3. **Report Generation:** The reporting component of the backend application must compile tour booking statistics into a report format, aggregating data such as sales statistics, revenue, and client satisfaction.
4. **Scheduling:** The application must be configured to trigger the report generation process on a weekly basis.
5. **Email Distribution:** The compiled reports must be sent to the Travel Agency Head's email using the integrated email distribution service, ensuring reliability and timeliness.
6. **Data Integrity and Security:** All processes from data capture to email distribution must maintain high levels of data integrity and comply with security standards.
7. **Report Format:** Reports should be sent in an editable file format (Excel, CSV, etc.).

### Best Practices
- Use Spring Boot Scheduling or Kubernetes CronJobs for reliable weekly report triggers.
- Implement asynchronous processing for report generation to avoid blocking core application performance.
- Follow SOLID principles to separate data aggregation logic from the email delivery service.
- **Revenue Placeholder:** Use a test value of **$1,000 per person per week** for reporting logic. The team may adjust this mock price as needed for development.

### Report Templates

#### 1. Travel Agent Performance Report

| Agent Name | Email | Start Date | End Date | Bookings | Growth | Rating | Tours | Tour Growth | Revenue | Revenue Growth |
|-----------|-------|-----------|---------|----------|--------|--------|-------|-------------|---------|----------------|
| Lola Diaz | LolaDiaz@sparkl.com | 15.01.2025 | 22.01.2025 | 130 | +10% | 4.5 | 3 | +5% | 246,500 | +5% |
| Diana Rossi | DiRossi@sparkl.com | 15.01.2025 | 22.01.2025 | 128 | -4% | 3.7 | 2 | -10% | 229,120 | -3% |
| Mark Fisher | MarkFisher@sparkl.com | 15.01.2025 | 22.01.2025 | 138 | +15% | 4.7 | 3 | +10% | 267,820 | +10% |

#### 2. Sales Statistics Report

| Hotel Name | Country | City | Start Date | End Date | Bookings | Growth | Rating | Tours | Tour Growth | Revenue | Revenue Growth |
|-----------|---------|------|-----------|---------|----------|--------|--------|-------|-------------|---------|----------------|
| Tropical Caribe | Dominican Republic | Punta Cana | 15.01.2025 | 22.01.2025 | 254 | +9% | 4.8 | 3 | +5% | 472,650 | +5% |
| Garden Resort & SPA | Dominican Republic | Punta Cana | 15.01.2025 | 22.01.2025 | 179 | -2% | 3.9 | 2 | -10% | 335,730 | -3% |
| Haven Island | Dominican Republic | Barahona | 15.01.2025 | 22.01.2025 | 154 | -6% | 4.3 | 3 | -5% | 298,760 | -10% |

---

<a name="us_7"></a>
## US_7 — Documents Uploading by Customer (Optional)

| Field | Value |
|-------|-------|
| **Epic** | Tour Booking Management |
| **US Name** | Tour Booking Management by Customer |
| **Role** | Customer |
| **Created by** | Veronika Krasilia |
| **Last Updated** | Apr 16, 2026 |
| **Priority** | Optional |

### Description
As a Customer, I want to be able to upload passports and confirmations to my booking so that the Travel Agent can check and confirm the documents on time.

### Acceptance Criteria

1. The booked Tour is accessible for management from the Customer dashboard.
2. At the booked Tour tile, a Customer can see the "Upload documents" button.
3. Depending on the quantity of guests, the "Upload documents" form is opened with the corresponding prerequisite parameters.
4. In the modal window shown after clicking the "Upload documents" button, the Customer can upload passports for all tourists listed on the booking, as well as payment confirmations.

### Figma References
- Customers page
- Documents upload (1 guest)
- Documents upload (3 guests)
- Payment confirmation upload

---

<a name="us_11"></a>
## US_11 — Reporting Interface / Feedback Moderation by Admin (Optional)

| Field | Value |
|-------|-------|
| **Epic** | Tour Booking Management |
| **US Name** | Feedback Moderation by Admin |
| **Role** | Admin |
| **Created by** | Veronika Krasilia |
| **Last Updated** | Apr 16, 2026 |
| **Priority** | Optional |

### Description
As an Admin, I want to be able to moderate customer feedback so that I can ensure the quality and appropriateness of content displayed on the tour pages.

### Acceptance Criteria

1. The Admin can access the Feedback Moderation panel from the Admin Dashboard.
2. The interface must display a list of all submitted feedback, including the customer name, tour name, rating (stars), and textual comment.
3. The Admin should have the ability to change the visibility status of any feedback (e.g., "Published" or "Hidden").
4. Feedback marked as "Hidden" must be immediately removed from the public Tour detailed information page.
5. The Admin can filter feedback by rating (e.g., show only 1-star reviews) or by tour category to identify areas for service improvement.
6. The application logic should automatically flag feedback containing prohibited keywords for manual review by the Admin.

### Best Practices
- Use Spring Data MongoDB for efficient filtering and status updates of large volumes of feedback data.
- Implement caching (e.g., Redis) for published feedback to ensure high performance when customers view tour details.
- Ensure the moderation actions are logged in the system for audit purposes within the Kubernetes environment.

### Figma References
- Admin Dashboard Reference
- Feedback Display Reference

---

<a name="us_12"></a>
## US_12 — Update Profile Information (Optional)

| Field | Value |
|-------|-------|
| **Epic** | User Profile Management |
| **US Name** | Update Profile Information |
| **Role** | Customer, Travel Agent, Admin |
| **Created by** | Veronika Krasilia |
| **Last Updated** | Apr 16, 2026 |
| **Priority** | Optional |

### Description
As a user, I want to update my profile information so that my details remain current and accurate.

### Acceptance Criteria

1. The profile update form is accessible from the user's dashboard.
2. Users can navigate to the profile section and edit the following fields:
   - First name
   - Last name
   - E-mail
   - Photo (optional)
   - Password
3. The e-mail change functionality is located in a separate section of the Profile.
4. When changing an e-mail, the system must send a verification message to the new address containing a secure confirmation link or verification code.
5. The e-mail address is only updated in the user profile after successful verification (clicking the link or entering the code).
6. Each field has appropriate validation (e.g., e-mail format, required fields).
7. Upon successful submission, the user receives a confirmation message (HTTP 200 OK response).
8. If a submission error occurs, the user receives a message detailing the specific issue.
9. Sensitive data, such as passwords, must be handled securely (encrypted/hashed) by the backend application.

### Best Practices
- Implement Rate Limiting on profile updates and e-mail verification requests to prevent abuse.
- Use Atomic Operations in the database to ensure that e-mail updates only persist after successful token validation.
- Ensure that password updates require the user to enter their current password for additional security.

### Figma References
- Profile reference
- Name change mode
- Change e-mail
- Change e-mail filled in
- Confirmation link reference
- Confirmation of e-mail change
- Password change
- Change confirmation message
- Error reference

---

<a name="us_13"></a>
## US_13 — User Password Recovery (Optional)

| Field | Value |
|-------|-------|
| **Epic** | User Profile Management |
| **US Name** | User Password Recovery |
| **Role** | Customer, Travel Agent, Admin |
| **Created by** | Veronika Krasilia |
| **Last Updated** | Apr 16, 2026 |
| **Priority** | Optional |

### Description
As a Customer/Travel Agent/Admin, I want to be able to recover my password in case I forgot it so that I can access my account smoothly and continue using the travel agency application.

### Acceptance Criteria

1. A "Forgot Password?" link or button must be available on the login page and easily accessible to users.
2. The application must require the user to provide their registered email address to initiate the password recovery process.
3. Users must receive a secure verification code sent to their registered email.
4. The verification code must expire after a predefined period (e.g., 15–30 minutes) to ensure security.
5. The user must be able to provide a new password that meets complexity requirements.
6. Upon successful password reset, users must receive a confirmation notification and be redirected to the "Sign in" page.

### Best Practices
- To prevent account enumeration, the application should return a generic success message (e.g., "If this email exists, a code has been sent") even if the email is not in the database.
- Password security guidelines follow NIST SP 800-63B standards.
- Passwords must be hashed using strong algorithms like BCrypt or Argon2 before being stored in the database.

### Figma References
- Forgot password link
- Reset password e-mail requirement
- Verification code reference
- Reset password page
- Confirmation of password change

---

<a name="qa"></a>
## QA & AQA Process Overview — Sprint 2

### Sprint 2 QA Plan

| Activity | AQA | MQA |
|----------|-----|-----|
| Covering API test cases by automation checks | ✅ | — |
| Choosing tool for API test case runs | — | ✅ |
| UI test cases (document) creation | — | ✅ |
| Covering UI test cases by automation checks | ✅ | — |
| Running API test cases using chosen tool | — | ✅ |
| Test Result Report creation | ✅ | ✅ |

### API Test Automation Guidelines
- Use test design techniques to cover all relevant scenarios with minimal redundancy
- Test cases should NOT be connected with the number of endpoints
- Include both negative and positive checks
- Test cases must be independent
- Do NOT use specific dates — use `LocalDate.now().plusDays(n)` instead
- Use Java naming conventions for method names
- Do NOT store passwords in Git — use property files archived with password
- Add logs for transparency
- Commit messages must be understandable to teammates
- Verify responses, status codes, returned fields, and values (not just that request was sent)

### UI Test Automation Guidelines
- Test cases must be independent
- Written based on test design techniques
- Expected result for each step
- Peer review inside the QA team

### Test Result Report Structure
1. **Introduction** — Overview, test execution statistics, testing environment
2. **Automation Progress** — Test cases automated, total scope covered
3. **Critical Issues Identified** — Blocker issues, impact, ticket links
4. **Testing Coverage Exceptions** — Areas not covered and reasons
5. **Suggested Actions** — Recommendations to resolve issues and improve coverage

---

*Generated: May 25, 2026 | Source: Jira Board Team-6_R23, Sprint 2*
