[Architecture](../ARCHITECTURE.md) > Operational Considerations

# Section 11: Operational Considerations

## Deployment Strategy

### Current Deployment

**Environment**: Local development

**Deployment Method**: 
- JAR execution: `java -jar target/java-maven-springboot-0.0.1-SNAPSHOT.jar`
- Maven run: `mvn spring-boot:run`
- Docker: `docker build -t api-handler . && docker run -p 8080:8080 api-handler`

**Port**: 8080 (single instance)

---

### Target Deployment (Production)

**Platform**: Kubernetes (cloud-agnostic) or cloud-native container services (AWS ECS/EKS, Azure AKS, Google GKE)

**Deployment Pattern**: Blue-Green or Rolling Update

#### Rolling Update Strategy (Recommended)

**Benefits**:
- Zero-downtime deployments
- Gradual rollout minimizes blast radius of bugs
- Easy rollback (revert to previous version)

**Configuration** (Kubernetes):
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: tour-service
spec:
  replicas: 3
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxUnavailable: 1  # Max 1 pod down during update
      maxSurge: 1        # Max 1 extra pod during update
  template:
    spec:
      containers:
      - name: tour-service
        image: company.azurecr.io/tour-service:v1.2.3
        ports:
        - containerPort: 8080
```

**Deployment Steps**:
1. Build new Docker image with version tag (e.g., `v1.2.3`)
2. Push image to container registry
3. Update Kubernetes deployment manifest with new image tag
4. Apply manifest: `kubectl apply -f deployment.yaml`
5. Monitor rollout: `kubectl rollout status deployment/tour-service`
6. Rollback if needed: `kubectl rollout undo deployment/tour-service`

---

## Monitoring & Observability

### Health Checks

**Liveness Probe**: Determines if container should be restarted

**Endpoint**: `GET /actuator/health/liveness`

**Success Criteria**: Returns 200 OK with `{"status": "UP"}`

**Kubernetes Configuration**:
```yaml
livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  initialDelaySeconds: 60
  periodSeconds: 30
  timeoutSeconds: 5
  failureThreshold: 3
```

**Readiness Probe**: Determines if container can receive traffic

**Endpoint**: `GET /actuator/health/readiness`

**Kubernetes Configuration**:
```yaml
readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  initialDelaySeconds: 30
  periodSeconds: 10
  timeoutSeconds: 5
  failureThreshold: 3
```

---

### Logging Strategy

**Current State**: Console output (stdout/stderr) with Logback

**Log Levels**:
- **Development**: DEBUG (verbose for troubleshooting)
- **Production**: INFO (standard operational logs)
- **Error Scenarios**: WARN, ERROR (for exceptions and failures)

**Structured Logging** (target):

**Format**: JSON for machine parsing

**Example**:
```json
{
  "timestamp": "2026-06-05T10:30:00.000Z",
  "level": "INFO",
  "logger": "com.epam.edp.demo.service.BookingService",
  "message": "Booking created successfully",
  "traceId": "abc123",
  "userId": "user-456",
  "bookingId": "booking-789",
  "tourId": "tour-123"
}
```

**Key Fields**:
- `traceId`: Correlation ID for distributed tracing (tracks request across services)
- `userId`: User context (who made the request)
- `bookingId`, `tourId`: Business context (what was affected)

**Log Aggregation** (target):

**Stack**: ELK (Elasticsearch, Logstash, Kibana) or CloudWatch Logs

**Retention**: 30 days standard, 90 days for security logs

---

### Metrics Collection

**Framework**: Micrometer (Spring Boot integration)

**Exporter**: Prometheus format (`/actuator/prometheus`)

**Key Metrics**:

| Metric Name | Type | Purpose |
|------------|------|---------|
| `http_server_requests_seconds` | Histogram | Request latency (p50, p95, p99) |
| `http_server_requests_total` | Counter | Total request count by endpoint |
| `jvm_memory_used_bytes` | Gauge | JVM heap usage |
| `jvm_threads_live` | Gauge | Active thread count |
| `bookings_created_total` | Counter | Business metric: bookings created |
| `tours_searched_total` | Counter | Business metric: tour searches |

**Visualization**: Grafana dashboards

**Sample Dashboard Panels**:
- Request rate (requests per second) over time
- Response latency (p95, p99) over time
- Error rate (% of 5xx responses) over time
- JVM heap usage and GC pause time
- Business metrics (bookings per day, tours searched)

---

### Distributed Tracing (Target for Microservices)

**Purpose**: Track request flow across services

**Technology**: Jaeger, Zipkin, or AWS X-Ray

**Trace Example**:
```
Client Request (traceId: abc123)
  └─ API Gateway (spanId: 1) [10ms]
       └─ Booking Service (spanId: 2) [150ms]
            ├─ Tour Service (spanId: 3) [50ms] - validate tour
            └─ Booking Repository (spanId: 4) [20ms] - store booking
```

**Integration**: Spring Cloud Sleuth (auto-instruments HTTP calls, database queries)

**Sampling**: 100% for errors, 10% for successful requests (reduce overhead)

---

## Alerting

**Purpose**: Proactive notification of operational issues

**Alerting Platform** (target): Prometheus Alertmanager, PagerDuty, or Opsgenie

**Critical Alerts** (Page On-Call Engineer Immediately):

| Alert | Condition | Action |
|-------|-----------|--------|
| Service Down | 0 healthy replicas for >2 minutes | Immediate investigation |
| High Error Rate | >5% 5xx responses for >5 minutes | Check logs, recent deployments |
| Database Down | Database connection failures for >1 minute | Check database health |
| High Latency | p95 latency >1s for >10 minutes | Investigate slow queries, scaling |

**Warning Alerts** (Slack Channel or Email):

| Alert | Condition | Action |
|-------|-----------|--------|
| Elevated Error Rate | >2% 5xx responses for >5 minutes | Monitor, investigate if persists |
| Memory Usage High | JVM heap >85% for >10 minutes | Consider scaling or memory leak |
| Circuit Breaker Open | Circuit breaker opens (dependency failure) | Check dependent service |
| Slow Response | p95 latency >500ms for >10 minutes | Investigate performance |

---

## Backup & Disaster Recovery

### Current State (In-Memory)

**Data Persistence**: None (data lost on restart)

**Disaster Recovery**: Restart application (no data to recover)

---

### Target State (Persistent Databases)

**Backup Strategy**:

#### Database Backups

| Database | Backup Frequency | Retention | Method |
|----------|-----------------|-----------|--------|
| Auth Service DB | Daily (automated) | 30 days | Automated cloud backup (AWS RDS, Azure SQL) |
| Tour Service DB | Daily | 30 days | Automated backup |
| Booking Service DB | Hourly | 7 days (point-in-time recovery) | Automated backup |

**Backup Testing**: Monthly restore drill to validate backup integrity

**Recovery Time Objective (RTO)**: <1 hour (time to restore service)

**Recovery Point Objective (RPO)**: <1 hour (max data loss acceptable)

---

#### Disaster Recovery Scenarios

**Scenario 1: Service Failure**

**Impact**: Single service instance crashes

**Recovery**:
- Kubernetes automatically restarts pod (liveness probe failure)
- Load balancer routes traffic to healthy replicas
- No manual intervention required

**RTO**: <1 minute

---

**Scenario 2: Database Failure**

**Impact**: Database unavailable

**Recovery**:
1. Managed database service (AWS RDS, Azure SQL) performs automated failover to standby replica (<1 minute)
2. If standby not available: restore from latest backup (<30 minutes)
3. Application reconnects via connection pool retry

**RTO**: <5 minutes (with standby), <30 minutes (restore from backup)

---

**Scenario 3: Full Region Outage**

**Impact**: Entire cloud region unavailable

**Recovery** (requires multi-region setup):
1. DNS failover to backup region
2. Services deployed in backup region (warm standby or cold standby)
3. Database replica promoted to primary in backup region

**RTO**: <15 minutes (warm standby), <1 hour (cold standby)

**Current State**: Not implemented (single-region deployment)

---

## Configuration Management

**Current State**: `application.properties` or `application.yml` in JAR

**Target State**: Externalized configuration

**Configuration Sources** (Spring Cloud Config or Kubernetes ConfigMaps):

| Configuration | Method | Update Strategy |
|--------------|--------|-----------------|
| Database connection strings | Environment variables or Secrets Manager | Restart required |
| Feature flags | Externalized config server | Hot reload (no restart) |
| JWT signing key | Secrets Manager (Vault, AWS Secrets) | Restart required |
| Log level | ConfigMap or config server | Hot reload |

**Environment-Specific Configs**:
- `application-dev.properties`: Development settings (verbose logging, relaxed security)
- `application-prod.properties`: Production settings (INFO logging, strict security)

**Spring Profile Activation**:
```bash
java -jar app.jar --spring.profiles.active=prod
```

---

## Secrets Management

**Current State**: Secrets in `application.properties` (not secure)

**Target State**: External secrets manager

**Secrets to Externalize**:
- JWT signing key
- Database passwords
- API keys (payment gateway, email service)

**Integration** (target):
- **AWS**: Spring Cloud AWS Secrets Manager integration
- **Kubernetes**: Secrets mounted as environment variables or volumes
- **Vault**: HashiCorp Vault with Spring Vault integration

**Access Pattern**:
```java
@Value("${jwt.secret}")
private String jwtSecret;  // Resolved from Secrets Manager at startup
```

---

## Capacity Planning

**Current Capacity**: Limited to single JVM instance

**Target Capacity** (distributed microservices):

| Service | Expected Load | Min Replicas | Max Replicas | Scale Trigger |
|---------|--------------|--------------|--------------|---------------|
| Auth Service | 100 RPS | 2 | 5 | CPU >70% or RPS >50 per pod |
| Tour Service | 500 RPS | 3 | 10 | CPU >70% or RPS >100 per pod |
| Booking Service | 200 RPS | 2 | 8 | CPU >70% or RPS >80 per pod |

**Resource Allocation per Pod**:
```yaml
resources:
  requests:
    cpu: 500m       # 0.5 CPU core guaranteed
    memory: 512Mi   # 512 MB RAM guaranteed
  limits:
    cpu: 2000m      # Max 2 CPU cores
    memory: 2Gi     # Max 2 GB RAM
```

**Cost Estimation** (example for AWS):
- 3 Tour Service pods × t3.medium instance (~$0.04/hour) = ~$87/month
- 2 Booking Service pods × t3.medium = ~$58/month
- 2 Auth Service pods × t3.small (~$0.02/hour) = ~$29/month
- **Total compute**: ~$174/month (excluding database, load balancer, egress)

---

## Incident Response

**Incident Severity Levels**:

| Severity | Definition | Response Time | Example |
|----------|-----------|---------------|---------|
| **P0 - Critical** | Complete system outage | 15 minutes | All services down, database unavailable |
| **P1 - High** | Major feature unavailable | 1 hour | Booking creation failing (but tours browsable) |
| **P2 - Medium** | Degraded performance | 4 hours | Slow response times, high latency |
| **P3 - Low** | Minor issue | 1 business day | Typo in error message, minor UI bug |

**Incident Response Workflow**:
1. **Detect**: Alert fires (Prometheus Alertmanager, health check failure)
2. **Acknowledge**: On-call engineer acknowledges alert
3. **Triage**: Determine severity and impact
4. **Mitigate**: Apply immediate fix (rollback deployment, restart service, scale resources)
5. **Investigate**: Analyze logs, traces, metrics to identify root cause
6. **Resolve**: Deploy permanent fix
7. **Postmortem**: Document incident, root cause, action items (blameless)

**Communication**:
- **P0/P1**: Status page update, customer notification (if customer-facing)
- **P2/P3**: Internal Slack channel notification

---

## Maintenance Windows

**Rolling Deployments**: No maintenance window required (zero-downtime deployments)

**Database Migrations**: Backward-compatible schema changes (add columns, not drop)

**Planned Downtime** (rare scenarios):
- Major database schema changes (require downtime)
- Infrastructure upgrades (Kubernetes version upgrade)

**Communication**: 48-hour advance notice via status page

---

## Runbooks

**Purpose**: Step-by-step guides for common operational tasks

**Example Runbooks** (target):

### Runbook: Deploy New Version

1. Build Docker image: `docker build -t company.azurecr.io/tour-service:v1.2.3 .`
2. Push image: `docker push company.azurecr.io/tour-service:v1.2.3`
3. Update `deployment.yaml`: Change image tag to `v1.2.3`
4. Apply: `kubectl apply -f deployment.yaml`
5. Monitor: `kubectl rollout status deployment/tour-service`
6. Verify: Check logs, health checks, metrics
7. Rollback if issues: `kubectl rollout undo deployment/tour-service`

---

### Runbook: Investigate High Error Rate

1. Check Grafana dashboard: Identify which endpoint has errors
2. View logs in Kibana: Filter by `level:ERROR` and recent timestamp
3. Check Jaeger traces: Identify slow or failing spans
4. Identify root cause: Database timeout? Dependency failure? Code bug?
5. Apply fix: Rollback deployment, scale resources, or deploy hotfix
6. Verify resolution: Error rate returns to <1%

---

### Runbook: Scale Service Manually

**When**: Traffic spike anticipated (e.g., marketing campaign)

**Steps**:
1. Identify service: `kubectl get deployments`
2. Scale replicas: `kubectl scale deployment/tour-service --replicas=10`
3. Verify: `kubectl get pods -l app=tour-service`
4. Monitor: Watch metrics for CPU, memory, request rate
5. Scale down after spike: `kubectl scale deployment/tour-service --replicas=3`

---

## Documentation Maintenance

**Architecture Documentation**: This document (ARCHITECTURE.md + docs/)

**Update Triggers**:
- New service added: Update [Components](components/README.md)
- Technology change: Update [Technology Stack](06-technology-stack.md)
- Security change: Update [Security Architecture](07-security-architecture.md)
- Major deployment change: Update this section

**Review Cadence**: Quarterly architecture review (validate documentation accuracy)

---

## Summary

**Operational Maturity Roadmap**:

### Phase 1: Current State (Development)
- ✅ Spring Boot Actuator health checks
- ✅ Docker packaging
- ❌ No monitoring (Prometheus, Grafana)
- ❌ No structured logging
- ❌ No alerting
- ❌ No backups (in-memory data)

### Phase 2: Production-Ready (Target)
- [ ] Kubernetes deployment with autoscaling
- [ ] Prometheus + Grafana monitoring
- [ ] Structured JSON logging with ELK
- [ ] Alerting with Prometheus Alertmanager
- [ ] Database backups (automated)
- [ ] Externalized secrets (Vault or cloud secrets manager)
- [ ] Incident response playbook
- [ ] Runbooks for common tasks

### Phase 3: Advanced Operations (Future)
- [ ] Multi-region deployment
- [ ] Distributed tracing (Jaeger)
- [ ] Chaos engineering (test resilience)
- [ ] Self-healing infrastructure (automated incident response)
