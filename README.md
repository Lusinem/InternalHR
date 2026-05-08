# PeopleCore HR MVP

Phase 1 internal HR management MVP built with Java 21, Spring Boot, Spring Security, Spring Data JPA, H2/PostgreSQL, Vue 3, TypeScript, Vite, Pinia, Vue Router, Tailwind CSS, and PrimeVue.

## Run Locally

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The Vite dev server proxies `/api` to `http://localhost:8087`.

## Docker

H2 full stack:

```bash
docker compose --profile local-h2 up --build
```

PostgreSQL full stack:

```bash
docker compose --profile local-postgres up --build
```

Docker frontend runs at `http://localhost:3000`; backend runs at `http://localhost:8087`.

## Default Users

All demo passwords are `password`.

| Role | Username |
| --- | --- |
| Employee | `employee@demo.local` |
| Manager | `manager@demo.local` |
| HR Admin | `hr@demo.local` |
| System Admin | `admin@demo.local` |

## Database Profiles

Default local backend startup uses in-memory H2 with seeded demo data. H2 console is available at `http://localhost:8087/h2-console`.

Use PostgreSQL with:

```bash
cd backend
SPRING_PROFILES_ACTIVE=postgres \
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/hrm \
SPRING_DATASOURCE_USERNAME=hrm \
SPRING_DATASOURCE_PASSWORD=hrm \
mvn spring-boot:run
```

## API Overview

- `POST /api/auth/login`, `GET /api/auth/me`
- `GET/POST/PUT /api/employees`, `PATCH /api/employees/{id}/deactivate`
- `GET /api/departments`, `GET /api/teams`, `GET /api/teams/direct-reports`
- `GET/POST /api/absences`, `POST /api/absences/{id}/approve|reject|cancel`, `GET /api/absences/balance`
- `POST /api/time-entries`, `GET /api/time-entries/monthly`, `GET /api/time-entries/team`
- `GET/POST/PUT/DELETE /api/documents`, `GET /api/documents/expiring`, `GET /api/documents/missing`
- `GET /api/dashboard`, `GET /api/dashboard/notifications`
- `GET /api/audit-logs`

## Architecture

Backend follows a layered structure:

- `domain`: JPA entities and enums
- `dto`: API request/response contracts
- `repository`: persistence-only Spring Data interfaces
- `mapper`: entity-to-DTO mapping
- `service`: transactions, permissions and business rules
- `controller`: HTTP routing and validation entrypoints
- `security`: JWT, user details and current-user handling
- `exception`: global JSON error responses
- `config`: security, profiles and seed data

Frontend follows feature folders:

- `src/app`: app bootstrap, router and API client
- `src/shared`: reusable UI components
- `src/features/auth`
- `src/features/dashboard`
- `src/features/employees`
- `src/features/organization`
- `src/features/absences`
- `src/features/time-tracking`
- `src/features/documents`
- `src/features/audit`

## Tests

Backend:

```bash
cd backend
mvn test
```

Frontend:

```bash
cd frontend
npm test
npm run build
```

## Manual Test Checklist

- Log in as each default user and verify route access matches role.
- HR Admin creates, edits and deactivates an employee.
- Employee submits an absence request.
- Manager approves and rejects a direct report absence.
- Duplicate overlapping absence request is rejected.
- Employee saves a daily time entry and sees monthly overtime.
- Manager sees team time entries.
- HR Admin assigns a document and sees expiring/missing document dashboards.
- Employee cannot access audit logs.
- Dashboard counts update after creating employees, absences and documents.
