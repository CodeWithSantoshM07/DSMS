# Digital Scholarship Management System (DSMS)

A full-stack web application that digitizes the university scholarship lifecycle —
student registration, scholarship application, document verification, automatic
eligibility checking and transparent allocation.

The project follows **Object-Oriented Analysis and Design (OOAD)** principles and
supports **UN SDG 4 (Quality Education)** by making scholarships easier to access,
track and allocate fairly.

```
┌──────────────────────┐         ┌──────────────────────────┐
│  frontend/           │  REST   │  backend/                │
│  Static HTML + CSS + │ ──────► │  Spring Boot 3 (Java 17) │
│  vanilla JS (fetch)  │  /api/**│  Spring Data JPA + MySQL │
└──────────────────────┘         └──────────────────────────┘
```

## Tech Stack

| Layer     | Technology |
|-----------|------------|
| Backend   | Java 17, Spring Boot 3.2, Spring Web, Spring Data JPA, Spring Security (BCrypt), Bean Validation, Lombok |
| Database  | MySQL 8 |
| Frontend  | Plain HTML5, CSS3, vanilla JavaScript (no framework), Chart.js via CDN |
| Build     | Maven |

## OOAD / Class Design

The four core domain classes from the UML class diagram are implemented exactly:

- **Student** — `studentId, name, department, cgpa, income, email, password`
  with domain methods `register()`, `applyScholarship()`, `viewStatus()`.
- **Scholarship** — abstract base class with `checkEligibility(Student)` and abstract
  `calculateAmount(Student)`. **`MeritScholarship`** and **`NeedBasedScholarship`**
  subclasses override `calculateAmount()` polymorphically (JPA `JOINED` inheritance).
- **Verification** — `verificationId, documents, status` with `verifyDocuments()` and
  `updateStatus()`; one-to-one with each Application.
- **Admin** — `adminId, name, role` with `approveScholarship()` and `generateReport()`.

Relationships implemented in the schema and code:

- Student **applies for** Scholarship → `applications` join table (one student → many applications)
- Application **verified by** Verification → one-to-one per application
- Scholarship **managed by** Admin → `managed_by_admin_id` FK
- Admin **validates** Verification → `validated_by_admin_id` FK

> OOP principles are commented in the source where applied (encapsulation, inheritance,
> polymorphism, single-responsibility) so they are easy to point to during a viva.

## Project Structure

```
dsms/
├── backend/
│   ├── src/main/java/com/dsms/
│   │   ├── model/          (Student, Scholarship, MeritScholarship, NeedBasedScholarship,
│   │   │                    Verification, Admin, Application + enums)
│   │   ├── repository/     (Spring Data JPA repositories)
│   │   ├── service/        (business logic incl. automatic eligibility checking)
│   │   ├── controller/     (REST controllers under /api)
│   │   ├── dto/            (request/response objects, validation)
│   │   ├── config/         (Security config, BCrypt password encoder, CORS)
│   │   ├── exception/      (centralized error handling)
│   │   ├── dataloader/     (DataSeeder - demo admin/scholarships/student)
│   │   └── DsmsApplication.java
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── schema.sql      (reference MySQL schema matching the entity mappings)
│   ├── uploads/            (locally stored uploaded documents)
│   └── pom.xml
├── frontend/
│   ├── index.html               (landing page)
│   ├── student-register.html
│   ├── student-login.html
│   ├── student-dashboard.html
│   ├── apply.html               (scholarship application + document upload)
│   ├── admin-login.html
│   ├── admin-dashboard.html
│   ├── verification.html        (admin document verification view)
│   ├── reports.html             (statistics + Chart.js charts)
│   ├── css/style.css
│   └── js/                      (one file per page using fetch())
└── README.md
## Prerequisites

- **Java 17** (JDK)
- **Maven 3.6+**
- **MySQL 8** running locally on `localhost:3306`

## Setup & Run

### 1. Configure MySQL credentials

Edit `backend/src/main/resources/application.properties` and set your MySQL
`username` / `password`:

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

The database `dsms` is created automatically on first run
(`createDatabaseIfNotExist=true`), and Hibernate creates/updates all tables from
the entities (`spring.jpa.hibernate.ddl-auto=update`). No manual `CREATE DATABASE`
is required.

### 2. Start the backend

```bash
cd backend
mvn spring-boot:run
```

On startup the **DataSeeder** inserts demo data automatically (idempotent):

| Account | Email | Password |
|---------|-------|----------|
| Admin | `admin@dsms.edu` | `admin123` |
| Student | `student@dsms.edu` | `student123` |

plus two sample scholarships:
- **Academic Excellence Scholarship** (Merit — base ₹15,000, min CGPA 3.50)
- **Financial Aid Scholarship** (Need-Based — base ₹20,000, max income ₹2,50,000)

The API is available at `http://localhost:8080/api`.

### 3. Serve the frontend

Option A — simple static server (recommended):

```bash
cd frontend
npx live-server --port=5500
```

Option B — open `frontend/index.html` directly in a browser.

Then open `http://localhost:5500`.

## API Overview

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/students/register` | Student registration (BCrypt-hashed password) |
| POST | `/api/students/login` | Student login |
| GET | `/api/students/{id}/profile` | Student profile |
| GET | `/api/scholarships?studentId={id}` | Scholarships + automatic eligibility/amount |
| POST | `/api/applications` | Submit application (multipart, with documents) |
| GET | `/api/applications?studentId={id}` | Student's own applications only |
| GET | `/api/applications/{id}?studentId={id}` | Single application (owner-scoped) |
| POST | `/api/admin/login` | Admin login |
| GET | `/api/admin/applications` | All applications + documents (admin only) |
| POST | `/api/admin/applications/{id}/verify` | Mark documents VERIFIED / REJECTED (admin only) |
| POST | `/api/admin/applications/{id}/status` | APPROVE / REJECT an application (admin only) |
| GET | `/api/admin/reports?adminId={id}` | Aggregated report statistics (admin only) |
| GET | `/api/files/{name}` | Download an uploaded document |

## Key Functional Requirements (as implemented)

- ✅ **Passwords hashed with BCrypt** before storage (Spring Security `BCryptPasswordEncoder`)
- ✅ **Automatic eligibility**: when a student applies, `Scholarship.checkEligibility()`
  compares CGPA/income against the scholarship criteria and flags Eligible / Not
  Eligible *before* an admin ever sees it
- ✅ **Polymorphic amount calculation**: `calculateAmount()` dispatches to the correct
  subclass (`MeritScholarship` vs `NeedBasedScholarship`)
- ✅ **Only admins can change application status** (enforced in the service layer)
- ✅ **Students only see their own applications**; admins see all
- ✅ **Validation on both sides**: HTML5 + JS in the frontend, Bean Validation
  (`@NotBlank`, `@Email`, `@DecimalMin/Max`, `@Size`) in the backend
- ✅ **Demo-ready seed data** (DataSeeder) on first startup

## Running the tests

The backend includes an end-to-end smoke test that runs against an **in-memory H2**
database (test profile) — no MySQL needed:

```bash
cd backend
mvn test
```

It exercises the full flow: registration → login → scholarship listing (with
eligibility) → application submission → admin login → approval → reports, and
verifies that wrong passwords are rejected (401).

## Notes / Demo Tips

- Session state is stored in `localStorage` (simple approach for a student project —
  no JWT required). All admin-only actions take an `adminId` request parameter and
  are enforced server-side in the service layer.
- Uploaded documents are stored under `backend/uploads/`; the database keeps only the
  file reference (simpler to explain in a viva than BLOBs).
- CORS is enabled for `/api/**` so the separately-served frontend can call the API.

## OOAD Highlight (for the viva)

```java
// Scholarship.java (abstract base)
public abstract BigDecimal calculateAmount(Student student);

// MeritScholarship.java
@Override
public BigDecimal calculateAmount(Student student) { /* merit formula */ }

// NeedBasedScholarship.java
@Override
public BigDecimal calculateAmount(Student student) { /* need formula */ }

// ApplicationService.java - called once, dispatch is automatic (polymorphism)
BigDecimal amount = scholarship.calculateAmount(student);
boolean eligible = scholarship.checkEligibility(student);
```
