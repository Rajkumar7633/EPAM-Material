<!-- PO_SPEC_GATE: SKIPPED (user override at 2026-06-05) -->

[Architecture](../ARCHITECTURE.md) > System Overview

# Section 1: Executive Summary

## Business Context

[Describe the business problem this system solves and the value it provides]

## System Purpose

Tour Booking API - A REST-based API system that enables users to browse tour destinations, search available tours, and create bookings with secure authentication.

## Key Stakeholders

- **End Users**: Customers browsing and booking tours
- **Travel Agents**: Managing tour inventory and availability
- **Administrators**: System management and oversight

## Key Business Metrics

| Metric | Target Value | Current Value |
|--------|-------------|---------------|
| Daily Active Users | [Target] | [To be measured] |
| Tours Available | [Target] | [To be measured] |
| Booking Success Rate | [Target %] | [To be measured] |
| API Response Time (p95) | [Target ms] | [To be measured] |
| System Availability | [Target %] | [To be measured] |

---

# Section 2: System Overview

## System Description

A RESTful API system built with Spring Boot 3.0.3 and Java 17 that provides tour booking capabilities. The system manages three core business domains: user authentication, tour catalog management, and booking operations.

**Current Implementation State**: Scaffold phase - only `GET /api/hello` endpoint is implemented. Full REST API specification exists in OpenAPI format.

**Target Architecture**: Microservices architecture with independently deployable services organized around business capabilities.

## Core Capabilities

1. **Authentication & Authorization**
   - User registration with role assignment (CUSTOMER, TRAVEL_AGENT, ADMIN)
   - JWT-based authentication for secure API access
   - Role-based access control

2. **Tour Catalog Management**
   - Browse available destinations
   - Search tours with filtering capabilities
   - View detailed tour information
   - Access customer reviews and ratings

3. **Booking Management**
   - Create tour bookings for authenticated users
   - Retrieve user booking history
   - Track booking status

## System Boundaries

**In Scope:**
- REST API for tour browsing and booking
- User authentication and authorization
- In-memory data storage (development/demo)

**Out of Scope:**
- Payment processing integration
- Real-time inventory synchronization
- External tour provider integrations
- Persistent database (current implementation)

## High-Level Architecture Diagram

```mermaid
graph TB
    Client[Client Applications]
    
    subgraph API["API Layer"]
        Gateway[API Gateway<br/>Port 8080]
    end
    
    subgraph Services["Microservices"]
        Auth[Auth Service<br/>Authentication & JWT]
        Tour[Tour Service<br/>Tour Catalog]
        Booking[Booking Service<br/>Booking Management]
    end
    
    subgraph Data["Data Layer"]
        AuthDB[(Auth Data<br/>ConcurrentHashMap)]
        TourDB[(Tour Data<br/>ConcurrentHashMap)]
        BookingDB[(Booking Data<br/>ConcurrentHashMap)]
    end
    
    Client --> Gateway
    Gateway --> Auth
    Gateway --> Tour
    Gateway --> Booking
    
    Auth --> AuthDB
    Tour --> TourDB
    Booking --> BookingDB
    Booking -.validates.-> Tour
    Booking -.validates.-> Auth
    
    style Gateway fill:#e1f5ff
    style Auth fill:#fff4e6
    style Tour fill:#fff4e6
    style Booking fill:#fff4e6
    style AuthDB fill:#f0f0f0
    style TourDB fill:#f0f0f0
    style BookingDB fill:#f0f0f0
```

## Technology Stack Summary

- **Platform**: Java 17, Spring Boot 3.0.3
- **API**: REST with OpenAPI specification
- **Security**: Spring Security, JWT
- **Storage**: In-memory ConcurrentHashMap (development phase)
- **Build**: Maven
- **Documentation**: Springdoc OpenAPI (Swagger UI)

## Deployment Model

**Current State**: Single deployable Spring Boot application (monolithic JAR)

**Target State**: Independently deployable microservices with potential containerization (Docker)
