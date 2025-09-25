# Mini Supply Chain Traceability Platform

A backend service for simplified supply chain tracking, built with **Java 21, Spring Boot 3, PostgreSQL, Liquibase, Lombok, and JWT security**.

---

## ✨ Features
- Register products with metadata (ID, type, manufacturing date, origin).
- Track product movements between locations with timestamps.
- Retrieve full immutable product history.
- RESTful API with **Swagger/OpenAPI documentation**.
- Data persisted in **PostgreSQL** (with Liquibase migrations).
- Secure API using **JWT authentication**.
- Global error handling, DTO validation, clean layered architecture.
- Docker Compose for one‑command setup.

---

## 🛠️ Tech Stack
- **Java 21**
- **Spring Boot 3.5.x**
- **Spring Data JPA (Hibernate)**
- **PostgreSQL 16**
- **Liquibase** for DB migrations
- **Lombok** for boilerplate reduction
- **JWT** for authentication/authorization
- **Springdoc OpenAPI** for API documentation
- **JUnit 5 + Mockito + Testcontainers** for testing
- **Docker + Docker Compose** for containerization

---

## 🚀 Getting Started

### Prerequisites
- Docker & Docker Compose installed
- JDK 21+ (optional if you want to run outside Docker)

### Run with Docker Compose
```bash
docker compose up --build -d
```

- API runs on: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI docs: `http://localhost:8080/v3/api-docs`

### Database
- Host: `localhost`
- Port: `5432`
- DB: `supply_chain`
- User: `sc_user`
- Password: `sc_pass`

---

## 🔐 Authentication

Default users are defined in `SecurityConfig`:

| Username | Password | Role     |
|----------|----------|----------|
| api      | secret   | API_USER |
| auditor  | secret   | AUDITOR  |

### Obtain JWT Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/token   -H "Content-Type: application/json"   -d '{"username":"api","password":"secret"}'
```

Use the token in requests:
```bash
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/products
```

---

## 📚 API Endpoints

- `POST /api/v1/products` → Register a product
- `POST /api/v1/movements` → Register product movement
- `GET /api/v1/movements/{productId}` → Get product history (with pagination)
- `POST /api/v1/auth/token` → Get JWT token

Explore them all in Swagger: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## 🧪 Tests

Run unit + integration tests:
```bash
./mvnw test
```

Tests use **Testcontainers** to spin up PostgreSQL for integration testing.

---

## 🐳 Docker Details

- **Dockerfile** is multi-stage: first builds JAR with Maven, then runs on slim JRE.
- **docker-compose.yaml** launches both `db` (Postgres) and `app` services.

To rebuild images:
```bash
docker compose build --no-cache
```

---

## 🗂️ Project Structure

```
src/main/java/com/example/supplychain/
 ├── config/          # Security & OpenAPI configuration
 ├── controller/      # REST controllers
 ├── dto/             # Request/response DTOs (Java records)
 ├── entity/          # JPA entities (Product, Movement)
 ├── repository/      # Spring Data repositories
 ├── service/         # Business logic services
 └── exception/       # Custom exceptions & global handler

src/main/resources/
 ├── db/changelog/    # Liquibase changesets
 ├── application.yml  # Config
```

---

## 📦 Deployment

### Build JAR (without Docker)
```bash
./mvnw clean package -DskipTests
java -jar target/*.jar
```

### Environment Variables
- `APP_JWT_SECRET` → Secret key for JWT signing (default: `change-me-please-change-me-please-32bytes-minimum`)
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

---

## 📄 License
This project is provided for **technical assessment & demo purposes**. Free to use for learning and testing.
