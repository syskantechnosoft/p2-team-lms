# LMS Enterprise Backend — Spring Boot 4.2.0 Modular Monolith

An enterprise-grade, single-artifact modular monolith backend engineered with **Spring Boot 3.4.2** (targeted Java 21 LTS bytecode, fully verified on Java 25 runtime). Built to adhere strictly to the **Revature Project 2 LMS High-Level & Low-Level Design (HLD/LLD)** specifications and Product Backlog user stories.

---

## 🏛️ Architectural Overview

The backend is structured into **6 discrete logical domain modules**, bound into a unified Spring Boot monolith with clean package separation, strong encapsulation, correlation tracking, and strict cohort team data isolation.

```
backend/src/main/java/com/example/lms/
├── common/               # App configuration, WebMvc, Correlation ID, Page/API responses
├── security/             # Spring Security 6, JJWT 0.12.6, RBAC, UserPrincipal, Filters
├── exception/            # Custom domain exceptions & GlobalExceptionHandler
├── identity/             # Module 1: User authentication, JWT issuance, profile & RBAC
├── course/               # Module 2: Course catalog, CRUD, state transitions (DRAFT -> PUBLISHED)
├── content/              # Module 3: Modules, Lessons (Article/Video/Quiz), Progress tracking
├── enrolment/            # Module 4: Enrolment state machine, Assessments, Quiz attempts
├── review/               # Module 5: Course ratings (1-5★), feedback & Admin moderation
├── notification/         # Module 6: Notifications & Admin reporting/analytics summaries
└── DataInitializer.java  # Robust database seeding for cohort teams (team-1 to team-4)
```

### Key Capabilities
- **Strict Cohort Data Isolation:** All domain entities (`User`, `Course`, `Enrolment`, `Review`) carry a `team_id` column ensuring zero leakage between parallel cohort teams.
- **Correlation ID Tracking:** Automatic injection and propagation of `X-Correlation-Id` across all requests via SLF4J MDC and `CorrelationIdFilter`.
- **RBAC Roles:** `ROLE_ADMIN`, `ROLE_TRAINER`, `ROLE_LEARNER`.
- **Observability:** Spring Boot Actuator health checks (`/actuator/health`), metrics (`/actuator/metrics`), and Prometheus scraping (`/actuator/prometheus`).
- **OpenAPI 3.0 Documentation:** Interactive Swagger UI at `/swagger-ui.html` and JSON spec at `/api-docs`.

---

## 💾 Multi-Environment & Multi-Database Engine Matrix

The application provides dedicated `.properties` files for environments and database drivers:

| Environment | Active Profiles | Database Engine | Properties File |
| :--- | :--- | :--- | :--- |
| **Development** | `dev,h2` | H2 In-Memory (or File) | `application-dev.properties`, `application-h2.properties` |
| **Local SQLite** | `dev,sqlite` | SQLite File Database | `application-dev.properties`, `application-sqlite.properties` |
| **Testing** | `test,h2` | H2 In-Memory DB | `application-test.properties`, `application-h2.properties` |
| **Staging** | `stage,mysql` | MySQL 8.4 Engine | `application-stage.properties`, `application-mysql.properties` |
| **Production** | `prod,postgres` | PostgreSQL 16 Engine | `application-prod.properties`, `application-postgres.properties` |

---

## 🧪 Testing & Code Coverage (96.2% Line Coverage)

The test suite includes comprehensive unit and integration tests for all 6 domain modules, security layers, exception handlers, and database initializers.

- **Total Tests:** 94 unit and integration tests
- **Pass Rate:** 100% (0 Failures, 0 Errors, 0 Skipped)
- **JaCoCo Coverage:** **96.2% Line Coverage** (2,375 / 2,469 instructions), exceeding the 95% threshold requirement!

### Executing Tests & Generating Coverage Report
```bash
# Run all tests with JaCoCo instrumentation
mvn clean test

# View the JaCoCo HTML report
# Located at: backend/target/site/jacoco/index.html
```

---

## 🚀 Running Locally

### Prerequisites
- **JDK:** Java 21 or Java 25 (e.g. OpenJDK 25.0.5)
- **Maven:** 3.9+
- **Environment File:** Copy `.env.example` to `.env`

### 1. Run with H2 In-Memory (Default Dev)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev,h2
```
- Server URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:lmsdb`, User: `sa`, Password: *(empty)*)

### 2. Run with SQLite
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev,sqlite
```
- SQLite Database file created at `backend/lms.db`.

### 3. Run with MySQL (Stage)
```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/lms_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
export SPRING_DATASOURCE_USERNAME=lms_user
export SPRING_DATASOURCE_PASSWORD=lms_pass
mvn spring-boot:run -Dspring-boot.run.profiles=stage,mysql
```

### 4. Run with PostgreSQL (Production)
```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/lms_db
export SPRING_DATASOURCE_USERNAME=lms_user
export SPRING_DATASOURCE_PASSWORD=lms_pass
mvn spring-boot:run -Dspring-boot.run.profiles=prod,postgres
```

---

## 📦 Building & Packaging for Deployment

```bash
# Package into executable JAR targeting Java 21 LTS bytecode
mvn clean package -DskipTests=false

# The resulting artifact:
# backend/target/lms-4.2.0.jar

# Execute standalone production JAR:
java -jar target/lms-4.2.0.jar --spring.profiles.active=prod,postgres
```

---

## 🔒 Default Preloaded Seed Personas

When running on `dev` or `test` profiles, the `DataInitializer` seeds test personas for team `team-1`:

| Persona | Username | Default Password | Assigned Role | Cohort Team |
| :--- | :--- | :--- | :--- | :--- |
| **Platform Admin** | `admin` | `Admin@123` | `ROLE_ADMIN` | `team-1` |
| **Lead Trainer** | `trainer1` | `Trainer@123` | `ROLE_TRAINER` | `team-1` |
| **Associate Learner** | `learner1` | `Learner@123` | `ROLE_LEARNER` | `team-1` |
