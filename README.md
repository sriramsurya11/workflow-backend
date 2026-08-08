# Workflow Orchestration Backend

A Spring Boot REST API for managing workflow orchestration with task dependency optimization, JWT authentication, and workflow execution.

## Features

- User Registration & Login using JWT Authentication
- Role-based user support (USER / ADMIN)
- Workflow CRUD operations
- Task CRUD operations
- Task Dependency Management
- Workflow Execution
- Topological Sorting for dependency execution order
- Workflow Run History
- Secure REST APIs using Spring Security
- TiDB Cloud / MySQL Database Support
- Environment Variable (.env) configuration

---

## Tech Stack

- Java 17
- Spring Boot 4
- Spring Security
- Spring Data JPA (Hibernate)
- MySQL / TiDB Cloud
- JWT Authentication
- Maven

---

## Project Structure

```
src
 ├── Controller
 ├── Service
 ├── Repository
 ├── Model
 ├── DTO
 ├── Security
 └── Resources
```

---

## Database

The application uses MySQL-compatible databases.

Currently tested with:

- TiDB Cloud
- MySQL 8+

Hibernate automatically creates/updates tables using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

---

## Environment Variables

Create a `.env` file in the project root.

```env
DB_URL=jdbc:mysql://<HOST>:4000/springbootdb
DB_USERNAME=your_username
DB_PASSWORD=your_password

JWT_SECRET=your_jwt_secret

SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=true
```

---

## application.properties

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

jwt.secret=${JWT_SECRET}

spring.jpa.hibernate.ddl-auto=${SPRING_JPA_HIBERNATE_DDL_AUTO}
spring.jpa.show-sql=${SPRING_JPA_SHOW_SQL}
```

---

## Installation

Clone the repository

```bash
git clone https://github.com/<your-username>/workflow-backend.git
```

Move into the project

```bash
cd workflow-backend
```

Install dependencies

```bash
mvn clean install
```

Run the project

```bash
mvn spring-boot:run
```

Backend runs on

```
http://localhost:8080
```

---

## API Endpoints

### Authentication

| Method | Endpoint |
|---------|----------|
| POST | /api/auth/register |
| POST | /api/auth/login |

---

### Workflows

| Method | Endpoint |
|---------|----------|
| GET | /api/workflows |
| GET | /api/workflows/{id} |
| POST | /api/workflows |
| PATCH | /api/workflows/{id} |
| DELETE | /api/workflows/{id} |

---

### Tasks

| Method | Endpoint |
|---------|----------|
| GET | /api/workflows/{workflowId}/tasks |
| POST | /api/workflows/{workflowId}/tasks |
| PATCH | /api/workflows/{workflowId}/tasks/{taskId} |
| DELETE | /api/workflows/{workflowId}/tasks/{taskId} |

---

### Dependencies

| Method | Endpoint |
|---------|----------|
| GET | /api/workflows/{workflowId}/dependencies |
| POST | /api/workflows/{workflowId}/dependencies |
| DELETE | /api/workflows/{workflowId}/dependencies/{dependencyId} |

---

### Workflow Execution

| Method | Endpoint |
|---------|----------|
| GET | /api/workflows/{id}/execution-order |
| POST | /api/workflows/{id}/execute |
| GET | /api/workflow-runs/{workflowId}/runs |
| GET | /api/workflow-runs/{runId} |
| GET | /api/workflow-runs/{runId}/task-runs |

---

## Authentication

Protected endpoints require a JWT token.

```
Authorization: Bearer <JWT_TOKEN>
```

---

## Future Improvements

- Admin Dashboard
- Role-Based Access Control (RBAC)
- Workflow Templates
- Execution Logs
- Notifications
- Docker Support
- CI/CD Pipeline

---

## Author

**Sriram Elangovan**

GitHub: https://github.com/sriramsurya11

LinkedIn: https://www.linkedin.com/in/sriram-elangovan/
