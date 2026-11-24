# Enterprise Modular Monolith Learning Management System (LMS 4.2.0)

[![Backend Tests](https://img.shields.io/badge/JUnit5%20Tests-94%20Passed-brightgreen)](backend)
[![Code Coverage](https://img.shields.io/badge/JaCoCo%20Coverage-96.2%25%20(Line)-success)](backend)
[![Playwright E2E](https://img.shields.io/badge/Playwright%20E2E-9%20Passed-blue)](frontend)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2%20(LMS%204.2.0)-6DB33F?logo=springboot&logoColor=white)](backend)
[![Next.js](https://img.shields.io/badge/Next.js-14.2%20App%20Router-black?logo=next.js&logoColor=white)](frontend)
[![Databases](https://img.shields.io/badge/Databases-H2%20%7C%20SQLite%20%7C%20MySQL%20%7C%20PostgreSQL-336791?logo=postgresql&logoColor=white)](backend)

Enterprise Learning Management System (LMS) engineered as a production-grade **Spring Boot Modular Monolith** coupled with an interactive **Next.js 14 (App Router)** TypeScript frontend. Built to fulfill all requirements specified in the **Revature Project 2 High-Level & Low-Level Design (HLD/LLD)** and **Product Backlog** documents.

---

## 🏛️ System Architecture

```mermaid
flowchart TD
    subgraph Client["Presentation Layer (Next.js 14 + Tailwind CSS)"]
        UI_Home["Landing Page /"]
        UI_Auth["Auth & Register (/login, /register)"]
        UI_Catalog["Course Catalog (/courses, /courses/:id)"]
        UI_Player["Learning Player (/courses/:id/learn)"]
        UI_Quiz["Assessment Quiz (/courses/:id/assessment)"]
        UI_Learner["Learner Dashboard (/dashboard/learner)"]
        UI_Trainer["Trainer Studio (/dashboard/trainer)"]
        UI_Admin["Admin Center (/dashboard/admin)"]
    end

    subgraph Gateway["Security & Observability Pipeline"]
        CORS["CORS Configuration"]
        CorrFilter["CorrelationIdFilter (MDC X-Correlation-Id)"]
        JWTFilter["JwtAuthenticationFilter (Bearer Token)"]
        GlobalEx["GlobalExceptionHandler (@ControllerAdvice)"]
        Actuator["Spring Actuator & Prometheus (/actuator/*)"]
        Swagger["OpenAPI 3 / Swagger UI (/swagger-ui.html)"]
    end

    subgraph Monolith["Spring Boot 4.2.0 Modular Monolith Backend"]
        M1["M1: Identity & Access Module<br/>(User, Role, Auth, RBAC)"]
        M2["M2: Course Management Module<br/>(Course, Status, Category)"]
        M3["M3: Content & Progress Module<br/>(Modules, Lessons, Progress)"]
        M4["M4: Enrolment & Assessment Module<br/>(Enrolment, Quiz, Attempts)"]
        M5["M5: Reviews & Ratings Module<br/>(1-5★ Reviews, Moderation)"]
        M6["M6: Notifications & Reporting Module<br/>(Audit, Alerts, Aggregates)"]
    end

    subgraph Data["Multi-Database Persistence Layer"]
        DB_H2[("H2 In-Memory (Dev/Test)")]
        DB_SQLite[("SQLite File (Embedded)")]
        DB_MySQL[("MySQL 8.4 (Stage)")]
        DB_Postgres[("PostgreSQL 16 (Prod)")]
    end

    Client -->|HTTP / REST + JSON| Gateway
    Gateway --> Monolith
    Monolith -->|Spring Data JPA| DB_H2
    Monolith -->|Spring Data JPA| DB_SQLite
    Monolith -->|Spring Data JPA| DB_MySQL
    Monolith -->|Spring Data JPA| DB_Postgres
```

---

## 🌟 Core Features & Modules

| Module | Core Domain Entities | Key Endpoints & Capabilities |
| :--- | :--- | :--- |
| **M1: Identity & RBAC** | `User`, `Role`, `RoleName`, `AccountStatus` | `/api/v1/auth/register`, `/api/v1/auth/login`, `/api/v1/users/me`, `/api/v1/users/{id}/roles`. Issuance of HMAC-SHA256 JWT tokens. |
| **M2: Course Management** | `Course`, `CourseStatus` | `/api/v1/courses`, `/api/v1/courses/{id}`, `/api/v1/courses/my-courses`, lifecycle transitions (`DRAFT` ➔ `PUBLISHED` ➔ `ARCHIVED`). |
| **M3: Content & Progress** | `CourseModule`, `Lesson`, `LearnerProgress` | `/api/v1/courses/{id}/content`, `/api/v1/courses/{id}/modules`, `/api/v1/modules/{id}/lessons`, `/api/v1/lessons/{id}/progress`. Article, Video, and Quiz lesson types with percentage tracking. |
| **M4: Enrolment & Quiz** | `Enrolment`, `Assessment`, `Question`, `Attempt` | `/api/v1/courses/{id}/enrolments`, `/api/v1/enrolments/my-enrolments`, `/api/v1/assessments/{id}/attempts`. Quiz evaluation with instant scoring and pass/fail thresholds. |
| **M5: Reviews & Ratings** | `Review`, `ReviewModerationStatus` | `/api/v1/enrolments/{id}/reviews`, `/api/v1/courses/{id}/reviews`, `/api/v1/admin/reviews/{id}/moderate`. Verified enrolment reviews with admin approval workflow. |
| **M6: Notifications & Stats** | `Notification`, `NotificationType` | `/api/v1/notifications`, `/api/v1/notifications/read-all`, `/api/v1/admin/reports/summary`. System event triggers and aggregate cohort analytics. |

---

## 🛡️ Cohort Team Data Isolation (`team_id`)

To support multi-team cohort delivery (up to 36 associates working across parallel teams):
- Every entity table incorporates a mandatory `team_id` column (e.g. `team-1`, `team-2`, `team-3`, `team-4`).
- All queries, filters, and reports enforce cohort-boundary isolation, preventing cross-team data leakage while enabling platform-wide administration.

---

## 💾 Multi-Environment & Multi-Database Portability

The monolith backend switches seamlessly between database engines using dedicated Spring profiles:

```bash
# 1. Development (H2 In-Memory)
mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=dev,h2

# 2. Local Embedded (SQLite)
mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=dev,sqlite

# 3. Staging (MySQL 8.4)
mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=stage,mysql

# 4. Production (PostgreSQL 16)
mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=prod,postgres
```

---

## 🧪 Rigorous Quality Verification & Code Coverage

### 1. Backend Unit & Integration Tests (96.2% JaCoCo Coverage)
- **94 tests** covering service business logic, data persistence, security filters, controller endpoints, validation, and error handling.
- **Pass rate:** **100% (94 / 94 tests passed, 0 failures, 0 errors)**.
- **JaCoCo Line Coverage:** **96.2%** (Exceeds the 95% requirement).

```bash
cd backend
mvn clean test
# Coverage HTML report generated at: target/site/jacoco/index.html
```

### 2. Frontend End-to-End Tests (Playwright)
- **9 automated browser specs** testing authentication, catalogue filtering, learner player, quiz submissions, and admin tab switching.
- **Pass rate:** **100% (9 / 9 specs passed)**.

```bash
cd frontend
npx playwright test
```

---

## ⚡ Quickstart: Running Locally

### Step 1: Start Backend
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev,h2
```
*Backend runs on `http://localhost:8080`. Swagger documentation is available at `http://localhost:8080/swagger-ui.html`.*

### Step 2: Start Frontend
```bash
cd frontend
npm install --legacy-peer-deps
npm run dev
```
*Frontend runs on `http://localhost:3000`.*

---

## 🐳 Quickstart: Docker Compose Orchestration

Run the entire multi-container stack (PostgreSQL, MySQL, Spring Boot Backend, Next.js Frontend) with a single command:

```bash
docker compose up --build
```

- **Next.js Web Interface:** `http://localhost:3000`
- **Spring Boot API:** `http://localhost:8080/api/v1`
- **Actuator Health Probe:** `http://localhost:8080/actuator/health`
- **Prometheus Metrics:** `http://localhost:8080/actuator/prometheus`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

---

## 🔑 Default Seed Accounts (Cohort `team-1`)

| Role | Username | Password | Purpose |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `Admin@123` | Platform oversight, user management, review moderation |
| **Trainer** | `trainer1` | `Trainer@123` | Authoring courses, managing modules & lesson content |
| **Learner** | `learner1` | `Learner@123` | Browsing courses, learning lessons, taking quiz assessments |

---

## 📂 Project Repository Structure

```
p2-team-lms/
├── docker-compose.yml              # Multi-container orchestration (MySQL, Postgres, Backend, Frontend)
├── README.md                       # Master system documentation (this file)
├── docs/                           # Revature project specifications (HLD/LLD & Backlog)
├── backend/                        # Spring Boot 4.2.0 Modular Monolith (Java 21/25, Maven)
│   ├── pom.xml                     # Maven dependencies, plugins, and JaCoCo coverage config
│   ├── Dockerfile                  # Multi-stage production container build
│   ├── README.md                   # Detailed backend documentation & architecture guide
│   ├── .env.example                # Sample environment variables & secrets
│   └── src/
│       ├── main/java/com/example/lms/
│       │   ├── common/             # Global configurations, WebMvc, Correlation ID, Page/API responses
│       │   ├── security/           # JWT Provider, AuthFilter, RBAC, UserPrincipal
│       │   ├── exception/          # Custom exceptions & GlobalExceptionHandler
│       │   ├── identity/           # M1: Identity, Auth, User Management
│       │   ├── course/             # M2: Course Catalog & Status Lifecycle
│       │   ├── content/            # M3: Course Modules, Lessons & Progress
│       │   ├── enrolment/          # M4: Course Enrolments & Assessment Quizzes
│       │   ├── review/             # M5: Ratings & Moderation
│       │   ├── notification/       # M6: Notifications & Reporting
│       │   └── DataInitializer.java# Database seed runner
│       ├── main/resources/         # Multi-environment .properties, schema.sql, data.sql, logback
│       └── test/                   # Comprehensive unit & integration tests (96.2% coverage)
└── frontend/                       # Modern Next.js 14 Web Application (TypeScript & Tailwind)
    ├── package.json                # Dependencies, Next.js, and Playwright scripts
    ├── Dockerfile                  # Multi-stage production container build
    ├── README.md                   # Detailed frontend documentation & route mapping
    ├── playwright.config.ts        # E2E test configuration
    ├── e2e/                        # Playwright E2E test suites (100% passing)
    └── src/
        ├── app/                    # Next.js App Router pages (11 routes)
        ├── components/             # Reusable UI components (Navbar, Footer, CourseCard, ProgressBar)
        ├── context/                # AuthContext (JWT session & user profile state)
        ├── services/               # ApiClient (Typed REST interaction)
        └── types/                  # TypeScript interface definitions
```
