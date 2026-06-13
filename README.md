# InternConnect

InternConnect is a full-stack internship connection platform that helps students find and apply for internships while allowing companies to post opportunities, review candidates, update application statuses, schedule interviews, and communicate with applicants. The system also includes an admin workspace for monitoring platform users and activity.

## Project Overview

This project is designed as an industry-style internship portal with three main user roles:

- Student: creates a profile, uploads resume, searches internships, applies, tracks application status, receives notifications, and messages companies.
- Company: creates a company profile, posts internships, reviews applications, changes candidate status, schedules interviews, receives notifications, and messages students.
- Admin: views platform analytics, manages users, blocks accounts, and monitors the system.

The application follows a real authentication workflow: registration creates an account, but users must log in separately to receive a JWT session token.

## Tech Stack

Frontend:

- React
- Vite
- Tailwind CSS
- Fetch API

Backend:

- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- BCrypt password hashing
- Maven

Database:

- MySQL

Testing:

- Spring Boot Test
- H2 in-memory database for backend tests
- ESLint and Vite build checks for frontend

## Architecture

```text
React Frontend
      |
      | HTTP REST API + JWT
      v
Spring Boot Backend
      |
      | Spring Data JPA
      v
MySQL Database
```

The React app runs separately from the backend during development. The frontend sends requests to the Spring Boot REST API. Protected API routes require a JWT token in the `Authorization` header.

## User Workflow

### Student Workflow

1. Student registers using name, email, password, phone, college, and department.
2. Student logs in after registration.
3. Student completes profile with skills and resume.
4. Student searches internships using filters such as location, industry, duration, and stipend.
5. Student writes a cover note and applies for internships.
6. Student tracks application status from the dashboard.
7. Student receives notifications when status changes or interviews are scheduled.
8. Student can message companies.

Application statuses:

- `APPLIED`
- `UNDER_REVIEW`
- `SHORTLISTED`
- `REJECTED`
- `SELECTED`

### Company Workflow

1. Company registers using company name, email, password, location, website, and description.
2. Company logs in after registration.
3. Company completes or updates company profile.
4. Company posts internship opportunities.
5. Company reviews applications from students.
6. Company updates application status.
7. Company schedules interviews for selected or shortlisted candidates.
8. Company communicates with students using messages.

### Admin Workflow

1. Admin logs in using seeded admin credentials.
2. Admin views analytics:
   - total students
   - total companies
   - total internships
   - total applications
3. Admin views all users.
4. Admin can block users.
5. Admin can view notification and message modules.

## Authentication and Security

The backend uses Spring Security with JWT.

Authentication flow:

```text
User Login
   |
Backend validates email and password
   |
JWT token generated
   |
Frontend stores token in localStorage
   |
Frontend sends token with protected API requests
```

Security features:

- BCrypt password encryption
- JWT authentication
- Role-based route protection
- CORS configuration for frontend access
- Validation on request DTOs
- JPA-based database access
- Separate public and protected routes

Important behavior:

- Register does not log in automatically.
- Only login returns a JWT token.
- Admin registration is not exposed publicly.
- Admin is seeded from backend startup code.

## Backend Structure

Main backend path:

```text
spring_backend/src/main/java/com/example/spring_backend
```

Important packages:

```text
config        Application configuration, static upload mapping, demo data seeder
controller    REST API controllers
dto           Request and response DTOs
exception     Global exception handling
model         JPA entities and enums
repository    Spring Data JPA repositories
security      JWT and Spring Security configuration
service       Business logic layer
```

## Frontend Structure

Main frontend path:

```text
react_frontend/src
```

Important files:

```text
App.jsx       Main React application, screens, workflows, API calls
index.css     Tailwind CSS entry and global theme
App.css       Minimal compatibility file
main.jsx      React entry point
```

The UI is built with Tailwind CSS and includes:

- professional dashboard layout
- role-aware sidebar
- responsive panels
- status badges
- smooth hover/focus transitions
- structured forms
- student/company/admin workspaces

## Database Design

Main tables:

```text
users
students
companies
internships
applications
notifications
messages
interviews
```

Relationships:

```text
User 1 -> 1 Student
User 1 -> 1 Company
Company 1 -> many Internships
Student 1 -> many Applications
Internship 1 -> many Applications
User 1 -> many Notifications
User 1 -> many Messages as sender/receiver
Application 1 -> 1 Interview
```

## REST API Summary

### Auth APIs

```text
POST /api/auth/register/student
POST /api/auth/register/company
POST /api/auth/login
```

### Student APIs

```text
GET  /api/student/profile
PUT  /api/student/profile
POST /api/student/upload-resume
GET  /api/student/dashboard
```

### Internship APIs

```text
GET /api/internships
GET /api/internships/{id}
```

### Application APIs

```text
POST /api/applications/apply/{id}
```

### Company APIs

```text
GET  /api/company/profile
PUT  /api/company/profile
POST /api/company/internship
GET  /api/company/internships
GET  /api/company/applications
PUT  /api/company/application/status
POST /api/company/interviews
```

### Admin APIs

```text
GET    /api/admin/users
PUT    /api/admin/user/{id}/block
DELETE /api/admin/user/{id}
GET    /api/admin/reports
GET    /api/admin/analytics
```

### Notification APIs

```text
GET /api/notifications
PUT /api/notifications/{id}/read
```

### Message APIs

```text
POST /api/messages
GET  /api/messages/conversation/{userId}
```

## Seeded Demo Data

On backend startup, the application seeds demo data only if records do not already exist.

Seeded data includes:

- 1 admin account
- 5 student accounts
- 5 company accounts
- 10 internships
- 8 applications with mixed statuses
- notifications
- messages
- interviews

### Demo Login Credentials

Admin:

```text
Email: admin@internconnect.com
Password: Admin@123
```

Student password for all seeded students:

```text
Student@123
```

Student emails:

```text
aarav.student@internconnect.com
diya.student@internconnect.com
rohan.student@internconnect.com
meera.student@internconnect.com
kabir.student@internconnect.com
```

Company password for all seeded companies:

```text
Company@123
```

Company emails:

```text
hr@bluepeak.example
careers@novagrid.example
talent@pixelforge.example
internships@greenvolt.example
campus@finedge.example
```

## Environment Configuration

Backend database configuration is in:

```text
spring_backend/src/main/resources/application.properties
```

Current default values:

```properties
server.port=${PORT:3000}
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:internconnect}?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASS:Balaji@2235}
```

Frontend API configuration is in:

```text
react_frontend/.env
```

```properties
VITE_API_BASE=http://localhost:3000
```

## How to Run

Make sure MySQL is running first.

### Run Backend

Open a terminal:

```powershell
cd C:\Users\Asus\Desktop\InternConnect\spring_backend
.\mvnw.cmd spring-boot:run
```

Backend runs on:

```text
http://localhost:3000
```

### Run Frontend

Open another terminal:

```powershell
cd C:\Users\Asus\Desktop\InternConnect\react_frontend
npm run dev
```

Frontend runs on:

```text
http://localhost:5173
```

## Verification Commands

Backend:

```powershell
cd C:\Users\Asus\Desktop\InternConnect\spring_backend
.\mvnw.cmd test
```

Frontend:

```powershell
cd C:\Users\Asus\Desktop\InternConnect\react_frontend
npm run build
npm run lint
```

## Project Features

Implemented:

- Student registration and login
- Company registration and login
- Admin login through seeded account
- JWT authentication
- Role-based backend authorization
- Student profile management
- Resume upload API
- Internship search and filters
- Internship application submission
- Application status tracking
- Company internship posting
- Company applicant review
- Company application status update
- Interview scheduling backend support
- Notifications
- Messaging
- Admin analytics
- Admin user management
- Seeded realistic demo data
- Professional Tailwind CSS frontend

## Notes

- This project is built as a development-ready full-stack application.
- Email notification configuration exists, but real SMTP credentials must be added before sending real emails.
- Resume upload stores files under the backend upload directory.
- Demo data is non-destructive and does not remove real user data.
- Public admin registration is intentionally not available for security reasons.

