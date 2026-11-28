# Course Management System API

A RESTful backend built with Java and Spring Boot for managing online courses and the student learning experience. The API supports role-based access for students, instructors, and administrators.

## Features

- **Authentication:** user registration and login with JWT-based authentication.
- **Role-based authorization:** `STUDENT`, `INSTRUCTOR`, and `ADMIN` roles, enforced with Spring Security.
- **Course management:** create, retrieve, update, delete, bulk-create, and search courses.
- **Course content:** organize courses into sections and lessons, including bulk creation.
- **Student enrollment:** enroll in courses, view personal enrollments, and withdraw.
- **Learning progress:** mark lessons as completed and retrieve course progress.
- **Reviews:** create, update, retrieve, and delete course reviews.
- **Validation and error handling:** request validation and centralized exception handling.
- **API documentation:** OpenAPI/Swagger UI.
- **Automated tests:** unit, controller, authorization, and integration tests.

## Technology Stack

- Java 25
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Data JPA / Hibernate
- Spring Security
- JSON Web Tokens (JJWT)
- MySQL
- H2 Database (tests)
- Maven
- springdoc-openapi
- JUnit / Spring Boot Test

## Requirements

- JDK 25
- MySQL Server
- Maven 3.9+ (or use the included Maven Wrapper)

## Getting Started

### 1. Clone the repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd course_management_system
```

### 2. Create the MySQL database

Create a database named `course_management` in MySQL:

```sql
CREATE DATABASE course_management;
```

The application connects to `localhost:3306/course_management`. Update the datasource URL in `src/main/resources/application.properties` if your MySQL host, port, or database name differs.

### 3. Configure environment variables

The application reads database credentials and the JWT signing key from environment variables. Spring Boot does **not** automatically load a `.env` file, so copying `.env.example` to `.env` alone will not configure the application.

Set the variables in the terminal or in your IDE's Run Configuration. For Windows PowerShell, for example:

```powershell
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"

# Generate a fresh 64-byte random key and encode it as Base64.
$bytes = New-Object byte[] 64
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

These values apply to the current PowerShell session. Never commit real credentials, `.env` files, or production JWT secrets. Keep `.env.example` as a placeholder template.

### 4. Run the application

Using the Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Or using an installed Maven version:

```bash
mvn spring-boot:run
```

The API runs on `http://localhost:8080` by default.

## API Documentation

When the application is running, open:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Use the **Authorize** control in Swagger UI to provide a JWT bearer token for protected endpoints.

## Main API Routes

All routes are relative to `http://localhost:8080`.

| Area | Method | Endpoint | Purpose |
|---|---|---|---|
| Authentication | POST | `/api/auth/register` | Register a student account |
| Authentication | POST | `/api/auth/login` | Log in and receive a JWT |
| Courses | GET | `/api/courses` | Search and page through courses |
| Courses | GET | `/api/courses/{id}` | Get a course |
| Courses | POST | `/api/courses` | Create a course (instructor/admin) |
| Courses | PUT | `/api/courses/{id}` | Update a course (instructor/admin) |
| Courses | DELETE | `/api/courses/{id}` | Delete a course (instructor/admin) |
| Sections | POST | `/api/sections` | Create a section |
| Sections | GET | `/api/sections/{id}` | Get a section |
| Lessons | POST | `/api/lessons` | Create a lesson |
| Lessons | GET | `/api/lessons/{id}` | Get a lesson |
| Enrollments | POST | `/api/enrollments?courseId={id}` | Enroll the authenticated student |
| Enrollments | GET | `/api/enrollments/my-enrollments` | List the student's enrollments |
| Progress | POST | `/api/progress/lessons/{lessonId}/complete` | Mark a lesson complete |
| Progress | GET | `/api/progress/courses/{courseId}` | Get course progress |
| Reviews | POST | `/api/reviews/courses/{courseId}` | Create a course review |
| Reviews | GET | `/api/reviews/courses/{courseId}` | List reviews for a course |

Some routes require authentication and specific roles. See the Swagger documentation and controller authorization rules for the complete endpoint list and access requirements.

## Running Tests

Run the complete test suite with:

```powershell
.\mvnw.cmd clean test
```

Or:

```bash
mvn clean test
```

Test reports are generated under `target/surefire-reports/`.

## Configuration Notes

- Database credentials are supplied through `DB_USERNAME` and `DB_PASSWORD`.
- `JWT_SECRET` must be a valid Base64-encoded key with sufficient length for the configured HMAC signing algorithm. Generate a unique key for each environment.
- JWT expiration is currently configured as `3600000` milliseconds (one hour) in `application.properties`.
- JPA schema management is currently configured with `spring.jpa.hibernate.ddl-auto=update`. For production deployments, use a deliberate schema migration strategy and review database settings before deployment.

## Project Structure

```text
src/
├── main/
│   ├── java/com/ahmedmedhat/course_management_system/
│   │   ├── config/          # Security and OpenAPI configuration
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Request and response DTOs
│   │   ├── entity/          # JPA entities and roles
│   │   ├── exception/       # Application exceptions and error handling
│   │   ├── repository/      # Spring Data repositories
│   │   ├── service/         # Business logic
│   │   └── specification/  # Dynamic course search specifications
│   └── resources/
│       └── application.properties
└── test/
    └── java/                # Unit, controller, security, and integration tests
```

## Notes

This repository contains the backend API only. A frontend application is not included.
