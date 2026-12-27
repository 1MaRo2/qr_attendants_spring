# QR Attendants (Spring Boot + PostgreSQL)

A Java Spring Boot rebuild of the original Node.js/Express QR attendance backend, redesigned with **PostgreSQL + Spring Data JPA** for a clean relational schema, real foreign keys, and easier querying/reporting.

Route paths and request/response shapes are kept close to the original so existing clients can be migrated with minimal changes.

## Tech stack

- Java 17
- Spring Boot 3.2.x (Spring Web, Spring Data JPA, Validation)
- PostgreSQL (`org.postgresql:postgresql`)
- Spring Security Crypto (`BCryptPasswordEncoder`)
- JWT (`jjwt`) stateless auth
- Maven

## Relational data model

```text
users (id PK, user_code UNIQUE, name, email UNIQUE, password, role, level, logged_in, created_at, updated_at)
  │  role: 1=super admin, 2=admin, 3=doctor, 4=student
  │
  ├──< doctor_materials (doctor_id FK -> users.id, material_id FK -> materials.id, PK(doctor_id, material_id))
  ├──< student_materials (student_id FK -> users.id, material_id FK -> materials.id, PK(student_id, material_id))
  └──< student_attendance (id PK, student_id FK -> users.id, topic_id FK -> topics.id, attended_at, legacy fields)

materials (id PK, material_code UNIQUE, name, code, level, created_at, updated_at)
  └──< topics (id PK, topic_code, name, QR, material_id FK -> materials.id, UNIQUE(name, material_id))
```

- One `users` table holds credentials/roles for every role (no duplicated accounts or passwords across five tables).
- Material assignments use join tables with composite primary keys and foreign keys instead of string lists, preventing invalid references and duplicate assignments.
- Topics belong to a material via a real foreign key, with a unique constraint on `(name, material_id)`.
- `StudentAttendance` is modeled with FKs to `users` and `topics` (no attendance endpoint existed in the original API).

### ID compatibility

- `user_code` / `material_code` / `topic_code` preserve the legacy `ID` fields used by the API (`ID`, `mID`, `dID`, `sID`, `Mat_ID`).
- `_id`, `MId`, and `Mat_ref` values return numeric database IDs as strings; lookups accept the database ID first and fall back to the legacy code when needed.

## Project structure

```text
pom.xml
src/main/
├── resources/application.properties
├── resources/db/migration/V1__init.sql
└── java/com/qr/attendants/
    ├── QrAttendantsApplication.java
    ├── config/SecurityConfig.java
    ├── controller/
    │   ├── UserController.java
    │   ├── SuperAdminController.java
    │   ├── AdminController.java
    │   ├── DoctorController.java
    │   ├── StudentController.java
    │   ├── AttendanceController.java
    │   └── MatrialController.java (placeholder)
    ├── service/
    │   ├── EntityResolver.java
    │   ├── UserService.java
    │   ├── AdminService.java
    │   ├── DoctorService.java
    │   ├── StudentService.java
    │   └── AttendanceService.java
    ├── security/{JwtUtil.java,AuthGuard.java}
    ├── exception/{ApiException.java,GlobalExceptionHandler.java}
    ├── model/{User,Material,Topic,StudentMaterial,DoctorMaterial,StudentAttendance}.java
    └── repository/{UserRepository,MaterialRepository,TopicRepository,
                    StudentMaterialRepository,DoctorMaterialRepository,
                    AttendanceRepository}.java
src/test/
├── resources/application-test.properties
└── java/com/qr/attendants/ApiFlowTest.java
```

## Quick start with Docker Compose

```bash
# set real secrets first (PowerShell example)
$env:DB_PASSWORD="your-db-password"
$env:JWT_SECRET="a-long-random-secret-at-least-32-chars"
docker compose up --build
```

Starts PostgreSQL 16 and the app (`http://localhost:5000`) with Flyway migrations applied automatically. Data persists in the `pgdata` volume.

## Run locally

### Prerequisites
- JDK 17+
- Maven 3.9+
- PostgreSQL (local or hosted), with an empty database (e.g. `qr_attendants`)

### Configure environment

`application.properties` defaults to a local PostgreSQL instance:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/qr_attendants"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-password"
$env:PORT="5000"
$env:JWT_SECRET="replace-with-a-long-random-secret"
```

Other settings: `JPA_DDL_AUTO` (default `validate` — schema is managed by Flyway migrations in `src/main/resources/db/migration`), `FLYWAY_ENABLED` (default `true`), and `JWT_EXPIRATION_MS` (default `86400000`).

**Secrets:** see `.env.example` for the full list of environment variables. Never commit real `DB_PASSWORD` or `JWT_SECRET` values; `.env` is gitignored. The defaults in `application.properties` are for local development only. If a password was shared or exposed, rotate it (in PostgreSQL: `ALTER USER postgres WITH PASSWORD 'new-password';`) and update `DB_PASSWORD`.

### Start the app

```powershell
mvn spring-boot:run
# or build first
mvn clean package
java -jar target/qr-attendants-1.0.0.jar
```

Flyway applies `V1__init.sql` on first startup (existing Hibernate-created databases are baselined automatically), and Hibernate validates the schema (`ddl-auto=validate`). The server listens on `http://localhost:5000` by default.

## API endpoints

All protected endpoints require `Authorization: Bearer <token>`.

### Auth / User
- `GET /app` (public health check)
- `POST /logIn` body `{ "Email": "...", "Password": "..." }` -> profile + `token`
- `POST /logout` body `{ "ID": 123 }` (self or super admin)
- `PUT /changePassword` body `{ "ID": 123, "oldPassword": "...", "newPassword": "...", "cPassword": "..." }` (self or super admin)

### Super Admin (role 1)
- `POST /addAdmin`
- `POST /add_S_Admin` (allowed without auth only when no super admin exists yet; bootstrap)

### Admin (roles 1,2)
- `POST /addStudent` (`ID`, `Name`, `Email`, `Level`, `Password`, optional `Subjects`)
- `POST /addDoctor` (`ID`, `Name`, `Email`, `Password`, optional `matrials` / `Subjects`)
- `POST /addMatrial` (`ID`, `Name`, `Code`, `Level`)
- `POST /addMatrialtoDoc` (`mID`, `dID`)
- `POST /addMatrialtoOneStud` (`mID`, `sID`)
- `PUT /AddMatrialToAllStud` (`mID`, `sLv`)
- `PATCH /RemoveMatrialtoOneStud` (`mID`, `sID`)

### Doctor (roles 1,2,3)
- `GET /getDrmat` (`dID` body or `?dID=1`)
- `POST /addtopic` (`Name`, `Mat_ID`)
- `GET /getDrAlltopic` (`MId` = material DB id or legacy code, body or query)
- `GET /getDronetopic` (`MId` = topic DB id or legacy code, body or query)
- `DELETE /removetopic` (`Name`, `Mat_ref` = material DB id or legacy code)
- `PUT /updateDronetopic` (`MId`, `Name`)

### Student
- `GET /getStmat` (roles 1,2,4; `sID` body or `?sID=1`)
- `GET /getStAlltopic` (roles 1,2,3,4; `MId` = material DB id or legacy code)
- `GET /getStonetopic` (roles 1,2,3,4; `MId` = topic DB id or legacy code)

### Attendance (new — QR check-in)
- `POST /checkIn` body `{ "sID": 10, "QR": "1-100" }` (or `"MId"` = topic DB id/legacy code); roles 1,2,3,4, students can only check in themselves. Requires the student to be assigned to the topic's material; duplicate check-ins return 409.
- `GET /getAttendance` (roles 1,2,3,4; optional `?sID=`, `?topicId=`, `?MId=` = material DB id/code; students see only their own records)
- `DELETE /removeAttendance` (roles 1,2) body `{ "ID": "<attendance _id>" }`

## Local files

- `Dockerfile` and `docker-compose.yml` provide an optional one-command local stack (Postgres + app).
- `.env.example` lists all configuration variables.

## Notes

- Route paths are preserved. GET/DELETE endpoints still accept request bodies (original behavior) and also accept query parameters where convenient.
- Errors return structured JSON `{ "status": "error", "message": "..." }` with proper HTTP status codes (400/401/403/404/405/409/500).
- Passwords are BCrypt-hashed and omitted from login/profile responses.
- Database-level constraints (unique codes/emails, foreign keys, unique topic names per material, unique attendance per student/topic) back up service-level validation.
- Attendance check-in is a new endpoint (the original API had no attendance routes despite defining an attendance model).

## Tests

`mvn test` runs an end-to-end API flow test (`ApiFlowTest`) against an in-memory H2 database in PostgreSQL compatibility mode — no external PostgreSQL instance required for tests.

## Build a jar

```bash
mvn clean package
java -jar target/qr-attendants-1.0.0.jar
```
