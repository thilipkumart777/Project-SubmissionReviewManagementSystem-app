# Submission Review Management System (FSD-11) — Backend API

## Project Overview
A Spring Boot + MongoDB REST API implementing a **Submission Review Management System** with JWT authentication, role-based access control (`CONTRIBUTOR` and `REVIEWER`), and a strict **maximum 2 resubmissions per entry** business rule.

## Tech Stack
- **Java 17** & **Spring Boot 3.4.3**
- **Spring Security + JJWT (JWT Authentication & RBAC)**
- **Spring Data MongoDB** (`submission_review_db`)
- **Springdoc OpenAPI / Swagger UI**

## User Roles & Permissions
- **CONTRIBUTOR**: Register, login, create submissions, view own submission status, and resubmit rejected entries (up to 2 resubmissions max).
- **REVIEWER**: Register, login, view all submissions, and approve or reject submissions with review comments.

## Sample Data & Localhost Seed Credentials
Both `users.json` and `submissions.json` are included at the project root for MongoDB Compass import, and `DataSeeder.java` automatically populates these records into `submission_review_db` on startup if the database is empty:
- **Contributor Login**: `asha@contributor.test` / `Password@123`
- **Reviewer Login**: `ravi@reviewer.test` / `Password@123`

## API Endpoints
| Method | Endpoint | Role | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new `CONTRIBUTOR` or `REVIEWER` |
| `POST` | `/api/auth/login` | Public | Authenticate and receive JWT token |
| `POST` | `/api/submissions` | `CONTRIBUTOR` | Submit a new entry |
| `GET` | `/api/submissions/my` | `CONTRIBUTOR` | List contributor's own submissions |
| `PUT` | `/api/submissions/{id}/resubmit` | `CONTRIBUTOR` | Resubmit a `REJECTED` entry (max 2 times) |
| `GET` | `/api/submissions` | `REVIEWER` | View all submissions |
| `PATCH` | `/api/submissions/{id}/review` | `REVIEWER` | Approve or reject a submission |

## Database Collections (MongoDB)
- `users`: `_id`, `name`, `email`, `password` (BCrypt), `role` (`CONTRIBUTOR` | `REVIEWER`), `createdAt`
- `submissions`: `_id`, `title`, `description`, `contentUrl`, `contributorId`, `contributorName`, `contributorEmail`, `status` (`PENDING` | `APPROVED` | `REJECTED`), `reviewerComment`, `reviewedBy`, `resubmissionCount`, `createdAt`, `updatedAt`

## Environment Variables
- `MONGO_URI` (default: `mongodb://localhost:27017/submission_review_db`)
- `JWT_SECRET` (Base64-encoded 256-bit secret key)
- `PORT` (default: `8080`)

## Steps to Run Locally
1. Ensure MongoDB is running on `mongodb://localhost:27017`.
2. Run the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. Open Swagger UI in your browser: `http://localhost:8080/swagger-ui.html`
