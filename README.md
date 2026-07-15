# Customer Ops Java Platform

Full-stack **Java / Spring Boot + React** customer-operations app — designed as a resume project for SDE / fullstack roles.

## Stack

| Layer | Tech |
|-------|------|
| Backend | Java 17, Spring Boot 3, Spring Security, JPA |
| Auth | JWT + RBAC (`ADMIN`, `AGENT`) |
| Data | PostgreSQL, Redis cache |
| Frontend | React + Vite |
| Ops | Docker Compose, Actuator health/metrics |
| Tests | JUnit 5 + MockMvc integration tests |

## Features

- Register / login with JWT
- Role-based access (only `ADMIN` can delete)
- Customer CRUD with email uniqueness
- Task CRUD linked to customers (`OPEN` / `IN_PROGRESS` / `DONE`)
- Ops summary metrics endpoint
- Audit logging for auth + mutating actions
- Redis-backed customer list caching
- React ops console (login, create customer/task, summary cards)

## Quick start (Docker)

```bash
docker compose up --build
```

- UI: http://localhost:3000  
- API: http://localhost:8080  
- Health: http://localhost:8080/actuator/health  

**Seeded users**

| User | Password | Role |
|------|----------|------|
| `admin` | `admin123` | ADMIN |
| `agent` | `agent123` | AGENT |

## Local backend (tests)

```bash
cd backend
mvn test
```

## Local full stack without Docker UI build

```bash
# terminal 1: infra
docker compose up db redis

# terminal 2: API
cd backend
mvn spring-boot:run

# terminal 3: UI
cd frontend
npm install
npm run dev
```

Open http://localhost:5173

## Example API flow

```bash
# login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | jq -r .token)

# create customer
curl -s -X POST http://localhost:8080/api/customers \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Acme Corp","email":"ops@acme.test","phone":"555-0100","status":"ACTIVE"}'

# list + summary
curl -s http://localhost:8080/api/customers -H "Authorization: Bearer $TOKEN"
curl -s http://localhost:8080/api/ops/summary -H "Authorization: Bearer $TOKEN"
```

## Resume bullets (ready to paste)

- Built a full-stack customer operations platform with **Java 17 / Spring Boot**, React, PostgreSQL, and Docker Compose, featuring JWT RBAC, audit logging, and Redis caching.
- Implemented REST APIs for customers/tasks with role-gated deletes, validation, and ops summary metrics; covered core flows with **JUnit/MockMvc** integration tests.
- Packaged API + Postgres + Redis + nginx UI via Docker Compose for one-command local demos.

## Project layout

```
backend/     Spring Boot API
frontend/    React UI
docker-compose.yml
```
