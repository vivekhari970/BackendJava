# Hostel Management System - Backend (Spring Boot)

## Prereqs
- Java 17+
- Maven 3.9+
- Docker (optional, for Postgres)

## Option A: Run with PostgreSQL (recommended)
This repo includes `docker-compose.yml` which creates the DB automatically (`hostel_db`).

### 1) Start Postgres
```bash
cd hostel-backend
docker compose up -d
```

Postgres details (as you requested):
- user: `postgres`
- password: `Viyona@2003`
- db: `hostel_db`
- port: `5432`

### 2) Run Spring Boot
```bash
mvn spring-boot:run
```

Backend runs on: `http://localhost:8080`

> Tables are created automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

## Option B: Run with H2 (no Postgres needed)
```bash
cd hostel-backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

H2 console: `http://localhost:8080/h2`

## How to import/open in IntelliJ / Spring Tool Suite
1. Unzip the project
2. Open IDE → **Open** → select the `hostel-backend` folder (where `pom.xml` exists)
3. Wait for Maven import
4. Run `HostelBackendApplication`

## API (quick)
- `GET /api/members?search=&room=`
- `POST /api/members`
- `PUT /api/members/{id}`
- `DELETE /api/members/{id}` (soft delete)

- `POST /api/payments/mark-paid`

- `GET /api/dashboard?month=YYYY-MM&status=ALL|ACTIVE|PENDING&search=&room=`
