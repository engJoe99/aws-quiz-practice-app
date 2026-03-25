# Quiz System (Spring Boot + Angular)

Production-style quiz platform with JWT authentication, markdown question import, scoring, and attempt history.

## 1) Tech Stack

### Backend
- Java 17+
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- MySQL
- Lombok
- MapStruct

### Frontend
- Angular (standalone components)
- Angular Material
- Reactive Forms
- JWT interceptor + route guard

## 2) Project Layout

- Backend: `src/main/java/com/boghdady/awsqs`
  - `controller`
  - `service`
  - `repository`
  - `domain/entity`
  - `dto`
  - `mapper`
  - `security`
  - `config`
  - `exception`
- Frontend: `frontend/quiz-ui`
- SQL schema: `db/schema.sql`
- Sample markdown: `src/main/resources/sample-questions.md`

## 3) Core APIs

### Auth
- `POST /api/auth/register`
- `POST /api/auth/login`

### Quiz
- `GET /api/questions`
- `POST /api/questions/{questionId}/submit`
- `POST /api/quiz/submit`
- `GET /api/quiz/history`

### Admin
- `POST /api/admin/import` (multipart file, admin-only)
- `POST /api/admin/import-json` (multipart JSON file, admin-only)

## 4) Database Setup (MySQL)

Create a MySQL database named `quiz_system` or let Spring create it using the configured URL.

Default backend settings are in `src/main/resources/application.properties`:
- url: `jdbc:mysql://localhost:3306/quiz_system?...`
- username: `root`
- password: `root`

Update these values for your environment.

## 5) Run Backend

```powershell
Set-Location "D:\Courses\Spring AI\TestProjects\awsQS"
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Backend default URL: `http://localhost:8080`

### Default Admin Bootstrap
When app starts, an admin is created if absent:
- username: `admin`
- password: `Admin@123`

You can disable bootstrap in `application.properties`:
- `app.admin.bootstrap.enabled=false`

## 6) Import Questions

Use admin JWT and upload markdown file:

```powershell
curl.exe -X POST "http://localhost:8080/api/admin/import" `
  -H "Authorization: Bearer <ADMIN_JWT>" `
  -F "file=@src/main/resources/sample-questions.md"
```

Use admin JWT and upload JSON file:

```powershell
curl.exe -X POST "http://localhost:8080/api/admin/import-json" `
  -H "Authorization: Bearer <ADMIN_JWT>" `
  -F "file=@questions.json"
```

## 7) Run Frontend

```powershell
Set-Location "D:\Courses\Spring AI\TestProjects\awsQS\frontend\quiz-ui"
npm install
npm start
```

Frontend URL: `http://localhost:4200`

> Note: Angular 20 requires Node.js `>=20.19`. If your Node version is lower, upgrade Node first.

## 8) Quiz Flow

1. Register or login.
2. Open quiz page and answer one question at a time.
3. Submit each question independently for instant feedback.
4. For multi-answer questions, select all correct options before submitting.
5. Open history page for past attempts.

## 9) Markdown Format

```md
### Question 1

**Question:**
What is Java?

**Choices:**
- A. Coffee
- B. Programming language
- C. Island
- D. All of the above

**Answer:**
D

---
```

## 10) Testing

Backend tests include:
- Context startup test
- Markdown import idempotency test (`MarkdownImportServiceTest`)

Run tests:

```powershell
Set-Location "D:\Courses\Spring AI\TestProjects\awsQS"
.\mvnw.cmd test
```

## 11) Single Docker Image (Backend + Frontend + MySQL)

This project includes a single-image demo setup for client delivery.

Build image:

```powershell
Set-Location "D:\Courses\Spring AI\TestProjects\awsQS"
docker build -t quiz-app .
```

Run container:

```powershell
docker run -p 8080:8080 quiz-app
```

Open:

- `http://localhost:8080`

What happens inside the container:

1. MySQL service starts.
2. Database/user are initialized (`quiz_db`, `quiz_user` / `123456`).
3. Spring Boot JAR starts and serves Angular static files.

