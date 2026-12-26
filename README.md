# QR Attendants (Spring Boot Rebuild)

This folder contains a Java Spring Boot rebuild of the original Node.js/Express QR attendance backend in the repository root.

It keeps the same API route paths and request/response shapes where practical, so existing clients can be migrated with minimal changes.

## What was rebuilt

- Express app -> Spring Boot (Web) app
- Mongoose models -> Spring Data MongoDB documents
- Route modules/controllers -> Spring `@RestController` classes
- `bcryptjs` password hashing -> Spring Security `BCryptPasswordEncoder`
- Same Mongo env var name: `Mongo_Atlas_Connection_Str`

## Tech stack

- Java 17
- Spring Boot 3.2.x
- Spring Web
- Spring Data MongoDB
- Spring Security Crypto (BCrypt)
- JWT (`jjwt`) for stateless auth
- Maven

## Project structure

```text
updateded/
├── pom.xml
└── src/main/
    ├── resources/
    │   └── application.properties
    └── java/com/qr/attendants/
        ├── QrAttendantsApplication.java
        ├── config/
        │   └── SecurityConfig.java
        ├── controller/
        │   ├── UserController.java
        │   ├── SuperAdminController.java
        │   ├── AdminController.java
        │   ├── DoctorController.java
        │   ├── StudentController.java
        │   └── MatrialController.java
        ├── service/
        │   ├── UserService.java
        │   ├── AdminService.java
        │   ├── DoctorService.java
        │   └── StudentService.java
        ├── security/
        │   ├── JwtUtil.java
        │   └── AuthGuard.java
        ├── exception/
        │   ├── ApiException.java
        │   └── GlobalExceptionHandler.java
        ├── model/
        │   ├── User.java
        │   ├── SuperAdmin.java
        │   ├── Admin.java
        │   ├── Doctor.java
        │   ├── Student.java
        │   ├── Matrial.java
        │   ├── Topic.java
        │   └── StudentAttendance.java
        └── repository/
            ├── UserRepository.java
            ├── SuperAdminRepository.java
            ├── AdminRepository.java
            ├── DoctorRepository.java
            ├── StudentRepository.java
            ├── MatrialRepository.java
            └── TopicRepository.java
```

## Run

### Prerequisites
- JDK 17+
- Maven 3.9+ (or add the Maven wrapper)
- MongoDB (local or Atlas)

### Configure environment

`application.properties` reads the same connection variable as the original project:

```bash
# Windows PowerShell
$env:Mongo_Atlas_Connection_Str="mongodb://localhost:27017/qr_attendants"
$env:PORT="5000"
$env:JWT_SECRET="change-this-to-a-long-random-secret"
```

### Start the app

```bash
mvn spring-boot:run
```

The server starts on `http://localhost:5000` by default.

## API endpoints (same paths as original)

### Auth / User
- `POST /logIn` body: `{ "Email": "...", "Password": "..." }` -> returns profile + `token`
- `POST /logout` (auth required) body: `{ "ID": 123 }`
- `PUT /changePassword` (auth required, self or super admin) body: `{ "ID": 123, "oldPassword": "...", "newPassword": "...", "cPassword": "..." }`
- `GET /app` (public health check)

For protected endpoints send:
`Authorization: Bearer <token>`

### Super Admin (role 1)
- `POST /addAdmin`
- `POST /add_S_Admin` (bootstrap: allowed without auth only when no super admin exists yet)

### Admin (roles 1,2)
- `POST /addStudent`
- `POST /addDoctor`
- `POST /addMatrial`
- `POST /addMatrialtoDoc`
- `POST /addMatrialtoOneStud`
- `PUT /AddMatrialToAllStud`
- `PATCH /RemoveMatrialtoOneStud`

### Doctor (roles 1,2,3)
- `GET /getDrmat` (body `{ "dID": 1 }` or query `?dID=1`)
- `POST /addtopic`
- `GET /getDrAlltopic` (body/query `MId` = material Mongo `_id`)
- `GET /getDronetopic` (body/query `MId` = topic Mongo `_id`)
- `DELETE /removetopic` (body: `{ "Name": "...", "Mat_ref": "<materialMongoId>" }`)
- `PUT /updateDronetopic`

### Student
- `GET /getStmat` (roles 1,2,4; body `{ "sID": 1 }` or query `?sID=1`)
- `GET /getStAlltopic` (roles 1,2,3,4; body/query `MId` = material Mongo `_id`)
- `GET /getStonetopic` (roles 1,2,3,4; body/query `MId` = topic Mongo `_id`)

## Notes / compatibility choices

- Route paths are preserved. GET/DELETE endpoints still accept request bodies (original behavior) and also accept query params where convenient.
- Responses/errors were cleaned up: validation and auth failures return structured JSON errors (`{ "status": "error", "message": "..." }`) with proper HTTP status codes (previously many errors returned `200` with ad-hoc strings).
- Login now returns a JWT `token`; protected endpoints require `Authorization: Bearer <token>`.
- Passwords are hashed with BCrypt. Password fields are omitted from login/profile responses.
- Original message typos/quirks were normalized for clarity (this is an intentional behavior cleanup).
- `StudentAttendance` model is included (as in the original), but no attendance check-in endpoint existed in the original routes.

## Build a jar

```bash
mvn clean package
java -jar target/qr-attendants-1.0.0.jar
```
