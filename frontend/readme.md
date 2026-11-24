# LMS Enterprise Frontend — Next.js 14 App Router

An enterprise web interface for the Learning Management System (LMS), developed using **Next.js 14 (App Router)**, **TypeScript**, and **Tailwind CSS**. Designed for engineering teams, trainers, and platform administrators with responsive navigation, theme gradients, and role-based views.

---

## 🎨 Page & Route Directory

The application structure utilizes Next.js App Router:

| Path | Description | Access Control |
| :--- | :--- | :--- |
| `/` | Enterprise Landing page featuring value props, metrics, and catalog previews | Public |
| `/login` | Authentication portal with fast one-click demo credentials picker | Public |
| `/register` | User onboarding form with role selection (`LEARNER`, `TRAINER`, `ADMIN`) | Public |
| `/courses` | Searchable course catalog with category filters and pagination | Public / Authenticated |
| `/courses/[id]` | Syllabus details view, prerequisites, trainer bio, reviews, and enrol button | Public / Authenticated |
| `/courses/[id]/learn` | Interactive learning player with module/lesson tree and progress tracking | Enrolled Learners |
| `/courses/[id]/assessment` | Quiz assessment engine with instant scoring, timer, and attempt history | Enrolled Learners |
| `/dashboard/learner` | Learner headquarters displaying enrolled tracks, progress, and review modals | `ROLE_LEARNER` |
| `/dashboard/trainer` | Trainer studio with course authoring, module/lesson builder, and rosters | `ROLE_TRAINER` / `ADMIN` |
| `/dashboard/admin` | Command center for tenant isolation, metrics, user statuses, and review queue | `ROLE_ADMIN` |
| `/notifications` | Notification center with mark-as-read actions and priority badges | Authenticated |

---

## 🛠️ Tech Stack & Dependencies

- **Framework:** Next.js 14.2.35
- **UI Library:** React 18.3.1
- **Language:** TypeScript 5.7.2 (strict type checking)
- **Styling:** Tailwind CSS 3.4.17 + PostCSS + Autoprefixer
- **Icons:** Lucide React
- **E2E Testing:** Playwright 1.65.1 (Chromium headless engine)

---

## ⚙️ Environment Configuration

Environment files are provided for each target stage:

- `.env.local` / `.env.development`: Points to `http://localhost:8080/api/v1`
- `.env.test`: Dedicated configuration for Playwright integration runs
- `.env.stage`: Configured for staging backend endpoints
- `.env.production`: Target endpoint for production deployments

Key variable:
```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1
```

---

## 🚀 Running Locally

### Prerequisites
- Node.js 18.x or 20+ LTS
- npm 9+

### 1. Install Dependencies
```bash
npm install --legacy-peer-deps
```

### 2. Run Development Server
```bash
npm run dev
```
Open [http://localhost:3000](http://localhost:3000) to view the application.

### 3. Build & Run Production Bundle
```bash
npm run build
npm run start
```

---

## 🎭 Playwright End-to-End (E2E) Testing

Comprehensive Playwright test specifications are located in `e2e/`:
- `auth.spec.ts`: Tests login forms, demo accounts, and user registration.
- `course-lifecycle.spec.ts`: Tests catalog discovery, search filters, and syllabus viewing.
- `learner-journey.spec.ts`: Tests dashboard progress tracking, player navigation, and quiz views.
- `admin-metrics.spec.ts`: Tests admin analytics, role tab switching, and moderation views.

### Running E2E Tests
```bash
# Run headless tests across all suites
npx playwright test

# Run tests with UI inspector
npx playwright test --ui

# View generated test execution report
npx playwright show-report
```
*Current test suite status: **9 tests run, 9 passed (100% pass rate)***.

---

## 🐳 Containerized Deployment

A multi-stage `Dockerfile` is provided in this directory for production builds:
```bash
docker build -t lms-frontend:4.2.0 .
docker run -p 3000:3000 -e NEXT_PUBLIC_API_BASE_URL=http://backend:8080/api/v1 lms-frontend:4.2.0
```
