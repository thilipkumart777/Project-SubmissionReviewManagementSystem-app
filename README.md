# Submission Review Management System (FSD-11) — Backend API

## Project Overview

A Spring Boot + MongoDB REST API implementing a **Submission Review Management System** with stateless JWT authentication, role-based access control (`CONTRIBUTOR` and `REVIEWER`), and a strict **maximum 2 resubmissions per entry** business rule.

## Live Deployment

- **Backend API (Render):** [https://project-submissionreviewmanagementsystem.onrender.com/swagger-ui/index.html#/](https://project-submissionreviewmanagementsystem.onrender.com/swagger-ui/index.html#/)


## Tech Stack

* **Java 17** & **Spring Boot 3.4.3**
* **Spring Security + JJWT (JWT Authentication & RBAC)**
* **Spring Data MongoDB** (`submission_review_db`)
* **Springdoc OpenAPI / Swagger UI**

## User Roles & Permissions

* **CONTRIBUTOR**: Register, login, create submissions, view own submission status, view submission details, and resubmit rejected entries (up to 2 resubmissions max).
* **REVIEWER**: Register, login, view all submissions, view submission details, and approve or reject submissions with review comments.

## Sample Data & Localhost Seed Credentials

Both `users.json` and `submissions.json` are included at the project root for MongoDB Compass import, and `DataSeeder.java` automatically populates these records into `submission_review_db` on startup if the database is empty:

* **Contributor Logins**:
  * `asha@contributor.test` / `Password@123`
  * `karthik@contributor.test` / `Password@123`
  * `meera@contributor.test` / `Password@123`
* **Reviewer Logins**:
  * `ravi@reviewer.test` / `Password@123`
  * `priya@reviewer.test` / `Password@123`

## Authentication Header

For all protected endpoints, include the JWT token returned from `/api/auth/login` or `/api/auth/register` in the `Authorization` header:

```http
Authorization: Bearer <your_jwt_token>
```

---

## Complete API Endpoints

### Summary Table

| Method | Endpoint | Access / Role | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new `CONTRIBUTOR` or `REVIEWER` |
| `POST` | `/api/auth/login` | Public | Authenticate user and receive JWT token |
| `POST` | `/api/submissions` | `CONTRIBUTOR` | Submit a new entry (`PENDING` status) |
| `GET` | `/api/submissions/my` | `CONTRIBUTOR` | List all submissions created by the logged-in contributor |
| `PUT` | `/api/submissions/{id}/resubmit` | `CONTRIBUTOR` | Resubmit a `REJECTED` entry (max 2 resubmissions allowed) |
| `GET` | `/api/submissions` | `REVIEWER` | Retrieve all submissions across all contributors |
| `GET` | `/api/submissions/{id}` | Authenticated (`CONTRIBUTOR` / `REVIEWER`) | Retrieve full details of a single submission by ID |
| `PATCH` | `/api/submissions/{id}/review` | `REVIEWER` | Approve or reject a submission with an optional comment |

### API Documentation (separate from the 8 application API endpoints)

- **Swagger UI:** [Open Swagger UI](/swagger-ui/index.html)
- **OpenAPI specification:** `/v3/api-docs`

---

### Detailed Endpoint Specifications

#### 1. Register User
* **Endpoint:** `POST /api/auth/register`
* **Access:** Public
* **Request Body (`application/json`):**
  ```json
  {
    "name": "Asha Nair",
    "email": "asha@contributor.test",
    "password": "Password@123",
    "role": "CONTRIBUTOR"
  }
  ```
  *(Valid roles: `CONTRIBUTOR`, `REVIEWER`; password minimum length: 6 characters)*
* **Response (`201 Created`):**
  ```json
  {
    "token": "<jwt_token>",
    "id": "675c1a2b3c4d5e6f7a8b9c0d",
    "name": "Asha Nair",
    "email": "asha@contributor.test",
    "role": "CONTRIBUTOR"
  }
  ```

#### 2. Login User
* **Endpoint:** `POST /api/auth/login`
* **Access:** Public
* **Request Body (`application/json`):**
  ```json
  {
    "email": "asha@contributor.test",
    "password": "Password@123"
  }
  ```
* **Response (`200 OK`):**
  ```json
  {
    "token": "<jwt_token>",
    "id": "675c1a2b3c4d5e6f7a8b9c0d",
    "name": "Asha Nair",
    "email": "asha@contributor.test",
    "role": "CONTRIBUTOR"
  }
  ```

#### 3. Create Submission
* **Endpoint:** `POST /api/submissions`
* **Access:** `CONTRIBUTOR` (Bearer Token required)
* **Request Body (`application/json`):**
  ```json
  {
    "title": "FSD-11 Spring Boot Architecture Document",
    "description": "Covers MongoDB schema design and JWT role-based security.",
    "contentUrl": "https://github.com/example/fsd11-architecture"
  }
  ```
* **Response (`201 Created`):** Returns the created `Submission` object with `status: "PENDING"` and `resubmissionCount: 0`.

#### 4. Get My Submissions
* **Endpoint:** `GET /api/submissions/my`
* **Access:** `CONTRIBUTOR` (Bearer Token required)
* **Response (`200 OK`):** Returns a JSON array of all `Submission` objects belonging to the authenticated contributor.

#### 5. Resubmit Rejected Submission
* **Endpoint:** `PUT /api/submissions/{id}/resubmit`
* **Access:** `CONTRIBUTOR` (Bearer Token required)
* **Path Parameter:** `id` — MongoDB document ID of the submission
* **Business Rules:**
  * Only the original contributor can resubmit their own submission.
  * Submission status must currently be `REJECTED`.
  * Fails with `400 Bad Request` if `resubmissionCount >= 2`.
* **Request Body (`application/json`):**
  ```json
  {
    "title": "REST API Endpoint Specification (Revised)",
    "description": "Added 400 and 403 error response status codes.",
    "contentUrl": "https://github.com/example/fsd11-api-spec"
  }
  ```
* **Response (`200 OK`):** Returns the updated `Submission` with `status: "PENDING"` and incremented `resubmissionCount`.

#### 6. Get All Submissions
* **Endpoint:** `GET /api/submissions`
* **Access:** `REVIEWER` (Bearer Token required)
* **Response (`200 OK`):** Returns a JSON array of all `Submission` objects in the database.

#### 7. Get Submission by ID
* **Endpoint:** `GET /api/submissions/{id}`
* **Access:** Authenticated (`CONTRIBUTOR` or `REVIEWER`, Bearer Token required)
* **Path Parameter:** `id` — MongoDB document ID of the submission
* **Response (`200 OK`):** Returns the matching `Submission` object (or `404 Not Found` if ID does not exist).

#### 8. Review Submission (Approve / Reject)
* **Endpoint:** `PATCH /api/submissions/{id}/review`
* **Access:** `REVIEWER` (Bearer Token required)
* **Path Parameter:** `id` — MongoDB document ID of the submission
* **Request Body (`application/json`):**
  ```json
  {
    "status": "APPROVED",
    "reviewerComment": "Clean filter chain and role validation."
  }
  ```
  *(Valid status values: `APPROVED`, `REJECTED`)*
* **Response (`200 OK`):** Returns the updated `Submission` object with `status`, `reviewerComment`, and `reviewedBy` populated.

---

## Database Collections (MongoDB)

* `users`: `_id`, `name`, `email`, `password` (BCrypt), `role` (`CONTRIBUTOR` | `REVIEWER`), `createdAt`
* `submissions`: `_id`, `title`, `description`, `contentUrl`, `contributorId`, `contributorName`, `contributorEmail`, `status` (`PENDING` | `APPROVED` | `REJECTED`), `reviewerComment`, `reviewedBy`, `resubmissionCount`, `createdAt`, `updatedAt`

## Environment Variables

* `MONGO_URI` (default: `mongodb://localhost:27017/submission_review_db`)
* `JWT_SECRET` (Base64-encoded 256-bit secret key)
* `JWT_EXPIRATION_MS` (default: `86400000` — 24 hours)
* `PORT` (default: `8080`)

## Steps to Run Locally

1. Ensure MongoDB is running on `mongodb://localhost:27017`.
2. Run the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. Open Swagger UI in your browser: `http://localhost:8080/swagger-ui.html`