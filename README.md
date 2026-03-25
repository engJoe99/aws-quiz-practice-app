# QuizPulse Platform

Production-ready full-stack quiz system built with Spring Boot, Angular, and MySQL.

## Description

QuizPulse Platform is a complete full-stack quiz application that allows users to register, authenticate, take quizzes, and receive instant feedback.
It supports real-time per-question answer validation and live scoring, including both single-answer and multiple-answer question types.

## Features

- JWT-based user authentication (register/login)
- Secure API endpoints with Spring Security
- Multiple-choice quiz engine
- Support for single and multiple correct answers
- Per-question submission and server-side validation
- Live scoring and progress tracking
- Questions auto-loaded from JSON at startup (when DB is empty)
- Responsive Angular Material UI
- Single Docker image deployment (backend + frontend + MySQL)

## Tech Stack

- Backend: Spring Boot (Java 17+)
- Frontend: Angular + Angular Material
- Database: MySQL
- Authentication: JWT
- Containerization: Docker

## Project Structure

```text
awsQS/
|- src/main/java/com/boghdady/awsqs/     # backend application (controllers, services, security, etc.)
|- src/main/resources/                    # application config + JSON seed data
|- frontend/quiz-ui/                      # Angular frontend application
|- db/schema.sql                          # database schema reference
|- Dockerfile                             # single-image build (frontend + backend + MySQL runtime)
|- start.sh                               # container startup script (MySQL init + app start)
|- pom.xml                                # Maven build file
```

Logical modules:
- `backend`: `src/main/java/com/boghdady/awsqs`
- `frontend`: `frontend/quiz-ui`
- `docker`: `Dockerfile`, `start.sh`
- `resources`: `src/main/resources/SAA-C03_Exam_Questions.json`

## Running Locally (Without Docker)

### Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 20+
- MySQL 8+

### 1) Database Setup

Create and configure MySQL for local execution.

Example values used by the app:
- Database: `quiz_db`
- Username: `quiz_user`
- Password: `123456`

Update `src/main/resources/application.properties` if your local credentials differ.

### 2) Run Backend

```bash
mvn clean install
mvn spring-boot:run
```

Backend URL: `http://localhost:8080`

### 3) Run Frontend

```bash
cd frontend/quiz-ui
npm install
npm run start
```

Frontend URL: `http://localhost:4200`

Development proxy is configured so `/api/*` calls from Angular are forwarded to `http://localhost:8080`.

## Running with Docker (Recommended)

### Build image

```bash
docker build -t quiz-app .
```

### Run container

```bash
docker run -p 8080:8080 quiz-app
```

### Access app

`http://localhost:8080`

## Default Behavior

When the container starts:

- MySQL service starts automatically
- Database and app user are initialized automatically
- Spring Boot application starts automatically
- Questions are auto-loaded from `SAA-C03_Exam_Questions.json` if the database is empty
- Angular UI is served by Spring Boot at the same origin

No manual import is required for first-time startup.


## Future Improvements

- Admin dashboard for question management
- Quiz analytics and performance insights
- Timer per question and timed quiz mode
- Difficulty levels and category filters



