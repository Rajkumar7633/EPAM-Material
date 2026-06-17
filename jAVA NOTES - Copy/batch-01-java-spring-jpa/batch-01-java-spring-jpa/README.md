# Batch 01 — Java 8, Spring Boot, Spring Data JPA (Multi-Module)

This repository contains **10 project modules** (5 small, 3 medium, 2 large). Target runtime: **JDK 8**, **Spring Boot 2.7.x**, **Spring Data JPA**.

## Build & Run

```bash
mvn -q -B clean verify
cd modules/s1-employee-directory && mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Modules
Small: s1, s2, s3, s4, s5 — Medium: m1, m2, m3 — Large: l1, l2.
