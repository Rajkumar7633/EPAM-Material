[Architecture](../ARCHITECTURE.md) > Security Architecture

# Section 9: Security Architecture

## Security Overview

This system implements defense-in-depth security with authentication, authorization, secure communication, and data protection mechanisms.

---

## Authentication Strategy

### JWT-Based Authentication

**Pattern**: Stateless token-based authentication using JSON Web Tokens (JWT)

**Flow**:
1. User provides credentials via `POST /api/v1/auth/sign-in`
2. Auth Service validates credentials and generates signed JWT
3. Client stores JWT (typically in browser localStorage or mobile secure storage)
4. Client includes JWT in `Authorization: Bearer <token>` header for subsequent requests
5. API Gateway/Spring Security validates JWT signature and expiration
6. User context (userId, username, role) extracted from token payload

**JWT Structure** (target):
```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "user-123",
    "username": "john.doe",
    "role": "CUSTOMER",
    "iat": 1717560000,
    "exp": 1717646400
  },
  "signature": "..."
}
```

**Token Expiration** (recommended):
- **Access Token**: 1 hour (short-lived for security)
- **Refresh Token** (future): 7 days (for re-authentication without credentials)

**Signature Algorithm** (target):
- **Development**: HS256 (symmetric key)
- **Production**: RS256 (asymmetric key) for better key distribution in multi-service architecture

**Secret Key Management**:
- **Current**: Embedded in application configuration (not suitable for production)
- **Target**: Environment variable or secrets manager (AWS Secrets Manager, HashiCorp Vault)

---

## Authorization Strategy

### Role-Based Access Control (RBAC)

**Roles**:

| Role | Permissions | Use Case |
|------|-------------|----------|
| **CUSTOMER** | Browse tours (public), create bookings, view own bookings | Standard end user |
| **TRAVEL_AGENT** | All CUSTOMER permissions + manage tour catalog, view all bookings | Tour operator |
| **ADMIN** | Full system access | System administrator |

**Authorization Enforcement**:

1. **Controller Layer** (Spring Security annotations):
   ```java
   @PreAuthorize("hasRole('CUSTOMER')")
   @PostMapping("/bookings")
   public BookingResponse createBooking(@RequestBody BookingRequest request) { ... }
   ```

2. **Service Layer** (business logic checks):
   ```java
   public BookingResponse createBooking(String userId, BookingRequest request) {
       // Verify userId from JWT matches request (users can only book for themselves)
       if (!securityContext.getUserId().equals(userId)) {
           throw new ForbiddenException("Cannot create booking for another user");
       }
   }
   ```

**Current Authorization Rules**:

| Endpoint | Required Role | Additional Checks |
|----------|---------------|-------------------|
| `POST /auth/sign-up` | None (public) | - |
| `POST /auth/sign-in` | None (public) | - |
| `GET /tours/destinations` | None (public) | - |
| `GET /tours/available` | None (public) | - |
| `GET /tours/{id}` | None (public) | - |
| `GET /tours/{id}/reviews` | None (public) | - |
| `POST /bookings` | CUSTOMER or higher | User can only book for self |
| `GET /bookings?userId=` | CUSTOMER or higher | User can only view own bookings (unless ADMIN) |

---

## Secure Communication

### Transport Layer Security (TLS)

**Current State**: HTTP (development only)

**Production Requirement**: HTTPS/TLS 1.3 for all client-facing communication

**Certificate Management** (target):
- **Let's Encrypt**: Free automated SSL certificates
- **AWS Certificate Manager**: Managed certificates for AWS deployments
- **Manual Certificate**: Organization-issued certificates

**TLS Termination**:
- **API Gateway**: Terminate TLS at gateway, use HTTP internally (if services in trusted network)
- **End-to-End TLS**: TLS for both client-to-gateway and service-to-service (higher security)

---

### Service-to-Service Security (Target for Distributed Services)

**Current State**: Not applicable (single JVM, no network calls)

**Target State**: Mutual TLS (mTLS) or service mesh for service-to-service communication

**Options**:
1. **mTLS**: Each service has its own certificate, validates peer certificates
2. **Service Mesh** (Istio, Linkerd): Automatic mTLS at infrastructure layer
3. **Internal API Keys**: Shared secrets for service authentication

**Trust Model**: Services within the same cluster trust the API Gateway's user context forwarding (via custom headers like `X-User-Id`)

---

## Data Protection

### Password Security

**Hashing Algorithm**: BCrypt (recommended)

**Implementation** (target):
```java
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hashedPassword = encoder.encode(plainTextPassword);
boolean matches = encoder.matches(plainTextPassword, hashedPassword);
```

**Salt**: BCrypt automatically generates and stores salt with hash

**Work Factor**: Default (10 rounds) balances security and performance

**Password Requirements** (recommended):
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one digit
- At least one special character

---

### Data-at-Rest Encryption

**Current State**: In-memory storage (no persistence)

**Target State** (when databases introduced):

| Data Type | Encryption Method |
|-----------|------------------|
| User passwords | Hashed with BCrypt (not encrypted, one-way hash) |
| Database files | Full-disk encryption or database-level encryption (AES-256) |
| Sensitive fields (PII) | Field-level encryption with encryption keys stored separately |
| Backup files | Encrypted backups |

**Key Management** (target): AWS KMS, Azure Key Vault, or HashiCorp Vault

---

### Data-in-Transit Protection

**Current State**: HTTP (development)

**Production Requirements**:
- **Client ↔ API Gateway**: TLS 1.3
- **Service ↔ Service**: mTLS or internal network isolation
- **Service ↔ Database**: TLS/SSL encrypted connections

---

## Input Validation & Injection Prevention

### SQL Injection (Future)

**Current State**: No database, no SQL injection risk

**Target State**: Use parameterized queries or ORM (JPA) to prevent SQL injection

**Example** (unsafe - DO NOT USE):
```java
String query = "SELECT * FROM users WHERE username = '" + username + "'";
```

**Example** (safe - use prepared statements):
```java
String query = "SELECT * FROM users WHERE username = ?";
PreparedStatement stmt = connection.prepareStatement(query);
stmt.setString(1, username);
```

---

### Cross-Site Scripting (XSS)

**Risk**: Malicious scripts injected via user inputs (reviews, usernames)

**Mitigation**:
1. **Input Validation**: Sanitize inputs at controller layer (reject scripts, limit allowed characters)
2. **Output Encoding**: Escape HTML when rendering user-generated content (if web UI is added)
3. **Content Security Policy** (CSP): HTTP headers to restrict script sources

**Current State**: JSON API only (no HTML rendering), but input validation still recommended

---

### Cross-Site Request Forgery (CSRF)

**Current State**: Not applicable (stateless JWT authentication)

**Rationale**: CSRF attacks target session-based authentication. JWT tokens in `Authorization` headers are not automatically sent by browsers (unlike cookies), so CSRF is not a risk.

**If Cookies Used**: Enable CSRF protection via Spring Security's `csrf()` configuration

---

### Request Validation

**Strategy**: Validate all inputs at controller layer before processing

**Validation Types**:
1. **Format Validation**: Email format, date format, UUID format
2. **Range Validation**: Prices must be positive, dates must be in future
3. **Business Rule Validation**: Tour must exist, user must be authenticated

**Spring Validation** (target):
```java
@PostMapping("/bookings")
public BookingResponse createBooking(@Valid @RequestBody BookingRequest request) {
    // @Valid triggers JSR-303 validation annotations
}
```

**Example DTO with validation**:
```java
public class BookingRequest {
    @NotNull(message = "Tour ID is required")
    private String tourId;
    
    @Future(message = "Start date must be in the future")
    private LocalDate startDate;
    
    @NotNull
    private LocalDate endDate;
}
```

---

## Security Headers

**Recommended HTTP Security Headers** (target for production):

| Header | Value | Purpose |
|--------|-------|---------|
| `Strict-Transport-Security` | `max-age=31536000; includeSubDomains` | Force HTTPS |
| `X-Content-Type-Options` | `nosniff` | Prevent MIME-type sniffing |
| `X-Frame-Options` | `DENY` | Prevent clickjacking |
| `Content-Security-Policy` | `default-src 'self'` | Restrict resource loading |
| `X-XSS-Protection` | `1; mode=block` | Enable browser XSS filter (legacy) |

**Spring Security Configuration** (target):
```java
http
    .headers()
    .contentSecurityPolicy("default-src 'self'")
    .and()
    .frameOptions().deny();
```

---

## Secrets Management

### Current State (Development)

**Problems**:
- Secrets (JWT signing key, API keys) hardcoded or in `application.properties`
- Not suitable for production (secrets visible in version control or container images)

### Target State (Production)

**External Secrets Management**:

| Solution | Use Case |
|----------|----------|
| **AWS Secrets Manager** | Managed secrets for AWS deployments |
| **Azure Key Vault** | Managed secrets for Azure deployments |
| **HashiCorp Vault** | Cloud-agnostic, self-hosted or managed |
| **Kubernetes Secrets** | K8s-native secrets (with encryption at rest) |

**Access Pattern**:
1. Application starts and authenticates to secrets manager (IAM role, service account)
2. Retrieve secrets at startup and cache in memory
3. Rotate secrets periodically (automated rotation where supported)

**Environment Variables**: Secrets injected as environment variables (never hardcoded)

---

## Rate Limiting & DDoS Protection

**Purpose**: Prevent abuse and protect against denial-of-service attacks

**Current State**: Not implemented

**Target Implementation**:

### API Gateway Rate Limiting

| Client Type | Rate Limit | Window |
|-------------|-----------|--------|
| Anonymous (by IP) | 100 requests | 1 minute |
| Authenticated (by userId) | 1000 requests | 1 minute |
| Burst limit | 20 requests | 1 second |

**Implementation Options**:
- **Spring Cloud Gateway** with Redis-based rate limiter
- **Kong API Gateway** with rate limiting plugin
- **Resilience4j RateLimiter** at service level

**Response**: `429 Too Many Requests` with `Retry-After` header

---

## Audit Logging

**Purpose**: Track security-relevant events for compliance and incident response

**Events to Log** (target):

| Event | Details Logged |
|-------|---------------|
| User sign-up | Username, role, timestamp, IP address |
| User sign-in (success) | Username, timestamp, IP address |
| User sign-in (failure) | Username, timestamp, IP address, reason (invalid password, user not found) |
| Booking created | User ID, tour ID, booking ID, timestamp |
| Unauthorized access attempt | Endpoint, HTTP method, JWT token (if present), IP address |
| Permission denied | User ID, attempted action, timestamp |

**Log Storage** (target):
- **Development**: Local log files
- **Production**: Centralized log aggregation (ELK Stack, CloudWatch Logs, Splunk)

**Retention**: Security logs retained for at least 90 days (compliance requirement varies)

---

## Compliance Considerations

**Current State**: Development/demo system, no compliance requirements

**Future Considerations** (if production deployment required):

### GDPR (EU General Data Protection Regulation)

- **Right to Access**: Users can request their data (bookings, profile)
- **Right to Deletion**: Users can request account deletion (hard delete or anonymization)
- **Data Minimization**: Only collect necessary user data
- **Consent**: Explicit consent for data processing

### PCI DSS (Payment Card Industry Data Security Standard)

- **Scope**: If payment processing is added, system must comply with PCI DSS
- **Mitigation**: Use third-party payment gateway (Stripe) to avoid handling card data directly (reduces PCI scope)

---

## Security Testing

**Testing Layers** (target):

| Test Type | Tools | Frequency |
|-----------|-------|-----------|
| **Static Analysis (SAST)** | SonarQube, SpotBugs | Every commit (CI pipeline) |
| **Dependency Scanning** | OWASP Dependency-Check, Snyk | Daily (automated) |
| **Dynamic Analysis (DAST)** | OWASP ZAP, Burp Suite | Pre-release |
| **Penetration Testing** | Manual testing by security team | Quarterly |
| **Secret Scanning** | GitLeaks, TruffleHog | Every commit |

**Security Review Checklist**:
- [ ] All endpoints have authentication/authorization checks
- [ ] JWT tokens expire after 1 hour
- [ ] Passwords hashed with BCrypt
- [ ] HTTPS enforced in production
- [ ] Security headers configured
- [ ] Secrets externalized (not in code)
- [ ] Input validation on all endpoints
- [ ] Audit logging enabled

---

## Incident Response

**Security Incident Types**:
- Unauthorized access (compromised credentials)
- Data breach (exposure of user data)
- Denial of service (system unavailable)

**Response Procedure** (target):
1. **Detect**: Monitor logs and alerts for suspicious activity
2. **Contain**: Revoke compromised credentials, block malicious IPs
3. **Investigate**: Analyze logs to determine scope of breach
4. **Remediate**: Patch vulnerabilities, rotate secrets
5. **Notify**: Inform affected users if data breach (GDPR requirement)

**Monitoring Alerts** (target):
- Multiple failed login attempts from same IP (potential brute force)
- JWT token reuse after expiration (potential replay attack)
- Unusual booking patterns (potential fraud)

---

## Security Architecture Diagram

```mermaid
graph TB
    Client[Client<br/>Web/Mobile]
    
    subgraph Security["Security Layer"]
        TLS[TLS 1.3<br/>Encrypted Communication]
        JWT[JWT Validation<br/>Spring Security]
        RBAC[Role-Based Access Control<br/>CUSTOMER/AGENT/ADMIN]
    end
    
    subgraph Services["Service Layer"]
        Auth[Auth Service<br/>Password Hashing BCrypt]
        Tour[Tour Service]
        Booking[Booking Service<br/>Authorization Checks]
    end
    
    subgraph Data["Data Layer"]
        Memory[(In-Memory<br/>ConcurrentHashMap)]
    end
    
    subgraph Secrets["Secrets Management"]
        Vault[Secrets Manager<br/>Target: Vault/AWS Secrets]
    end
    
    Client -->|HTTPS| TLS
    TLS --> JWT
    JWT --> RBAC
    RBAC --> Auth
    RBAC --> Tour
    RBAC --> Booking
    Auth --> Memory
    Tour --> Memory
    Booking --> Memory
    Auth -.retrieves secrets.-> Vault
    
    style TLS fill:#e74c3c
    style JWT fill:#e74c3c
    style RBAC fill:#e74c3c
    style Vault fill:#f39c12
```

---

## Summary

**Current Security Posture**:
- ✅ JWT-based stateless authentication
- ✅ Role-based access control (CUSTOMER, TRAVEL_AGENT, ADMIN)
- ✅ Password hashing (BCrypt recommended)
- ⚠️ HTTP only (HTTPS required for production)
- ⚠️ Secrets in configuration (external secrets manager required)
- ❌ Rate limiting not implemented
- ❌ Audit logging not implemented

**Production Readiness Gaps**:
1. Enable HTTPS/TLS 1.3
2. Externalize secrets to Vault or cloud secrets manager
3. Implement rate limiting at API Gateway
4. Enable audit logging for security events
5. Configure security HTTP headers
6. Conduct security testing (SAST, DAST, dependency scanning)
