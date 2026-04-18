# 🏢 Employee Management System

A full-stack Employee CRUD application built with **Spring Boot** (backend) and **React + Vite** (frontend), featuring **JWT authentication**, **Redis caching**, **Apache Kafka** event streaming, and **Kong API Gateway**.

---

## 📋 Table of Contents

- [Tech Stack](#-tech-stack)
- [Architecture Overview](#-architecture-overview)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Getting Started](#-getting-started)
  - [1. Start Docker Services](#1-start-docker-services-kafka--kong--redis)
  - [2. Backend (Spring Boot)](#2-backend-spring-boot)
  - [3. Frontend (React + Vite)](#3-frontend-react--vite)
- [Redis — Caching Layer](#-redis--caching-layer)
- [Kafka — Event-Driven Architecture](#-kafka--event-driven-architecture)
- [Default Credentials](#-default-credentials)
- [API Endpoints](#-api-endpoints)
- [Swagger / OpenAPI](#-swagger--openapi)
- [H2 Database Console](#-h2-database-console)
- [Configuration](#-configuration)
- [Troubleshooting](#-troubleshooting)

---

## 🛠 Tech Stack

| Layer           | Technology                                                    |
| --------------- | ------------------------------------------------------------- |
| Backend         | Java 21, Spring Boot 3.4.1, Spring Security, Spring Data JPA |
| Auth            | JWT (jjwt 0.12.5)                                            |
| Database        | H2 (in-memory)                                               |
| Caching         | Redis 7 (Alpine), Spring Cache, Spring Data Redis            |
| Event Streaming | Apache Kafka (Confluent 7.6.0), Spring Kafka                 |
| API Docs        | Swagger UI (springdoc-openapi 2.8.5)                         |
| Frontend        | React 19, Vite 8, Axios, React Router 7                      |
| API Gateway     | Kong 3.8 (Docker)                                            |
| Monitoring      | Kafdrop (Kafka Web UI)                                       |
| Build Tool      | Gradle (backend), npm (frontend)                             |

---

## 🏗 Architecture Overview

```
┌──────────────┐     ┌──────────────┐     ┌──────────────────────────────────┐
│   React SPA  │────▶│  Kong Gateway│────▶│     Spring Boot Backend          │
│  (port 5173) │     │  (port 8000) │     │       (port 8080)                │
└──────────────┘     └──────────────┘     │                                  │
                                          │  ┌────────────┐  ┌────────────┐  │
                                          │  │ REST APIs  │  │ JWT Auth   │  │
                                          │  └─────┬──────┘  └────────────┘  │
                                          │        │                         │
                                          │  ┌─────▼──────┐  ┌────────────┐  │
                                          │  │ Employee   │◄▶│ Redis      │  │
                                          │  │ Service    │  │ Cache:6379 │  │
                                          │  └─────┬──────┘  └────────────┘  │
                                          │        │ publish                 │
                                          │  ┌─────▼──────┐  ┌────────────┐  │
                                          │  │  Kafka     │  │  Kafka     │  │
                                          │  │  Producer  │  │  Consumer  │  │
                                          │  └─────┬──────┘  └─────▲──────┘  │
                                          └────────┼───────────────┼─────────┘
                                                   │               │
                                          ┌────────▼───────────────┼─────────┐
                                          │     Apache Kafka (port 9092)     │
                                          │     Topic: employee-events       │
                                          └──────────────────────────────────┘
                                                         │
                                          ┌──────────────▼───────────────────┐
                                          │  Kafdrop Web UI (port 9000)      │
                                          └──────────────────────────────────┘
```

---

## 📁 Project Structure

```
EmployeeManagement/
├── backend/                    # Spring Boot API
│   ├── src/main/java/com/example/employeemanagement/
│   │   ├── config/             # DataInitializer, OpenApiConfig, RedisConfig
│   │   ├── controller/         # AuthController, EmployeeController, KafkaController
│   │   ├── dto/                # AuthRequest, AuthResponse
│   │   ├── entity/             # Employee, User
│   │   ├── exception/          # GlobalExceptionHandler
│   │   ├── kafka/              # EmployeeEvent, KafkaConfig, Producer, Consumer
│   │   ├── repository/         # EmployeeRepository, UserRepository
│   │   ├── security/           # JwtUtil, JwtAuthFilter, SecurityConfig
│   │   ├── service/            # EmployeeService
│   │   └── EmployeeManagementApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── build.gradle
│   └── gradlew.bat / gradlew
├── frontend/                   # React SPA
│   ├── src/
│   │   ├── api/axios.js        # Axios instance with JWT interceptor
│   │   ├── components/Navbar.jsx
│   │   ├── pages/
│   │   │   ├── LoginPage.jsx
│   │   │   ├── RegisterPage.jsx
│   │   │   └── EmployeesPage.jsx
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── index.css
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── kong/                       # Docker services
│   ├── docker-compose.yml      # Kong + Zookeeper + Kafka + Kafdrop + Redis
│   └── kong.yml                # Kong declarative config
└── README.md
```

---

## ✅ Prerequisites

Make sure you have the following installed:

| Tool           | Version  | Required?   | Check Command          |
| -------------- | -------- | ----------- | ---------------------- |
| **Java (JDK)** | 21+      | ✅ Yes      | `java -version`        |
| **Node.js**    | 18+      | ✅ Yes      | `node -v`              |
| **npm**        | 9+       | ✅ Yes      | `npm -v`               |
| **Docker**     | 20+      | ✅ Yes      | `docker --version`     |

> **Note:** Gradle wrapper (`gradlew`) is included — you do **not** need to install Gradle separately.

---

## 🚀 Getting Started

### 1. Start Docker Services (Kafka + Kong + Redis)

```bash
cd kong

# Start all services (Zookeeper, Kafka, Kafdrop, Kong, Redis)
docker-compose up -d

# Verify services are running
docker-compose ps
```

| Service       | Port   | URL                           |
| ------------- | ------ | ----------------------------- |
| Kong Proxy    | `8000` | http://localhost:8000          |
| Kong Admin    | `8001` | http://localhost:8001          |
| Redis Cache   | `6379` | `localhost:6379` (TCP)        |
| Kafka Broker  | `9092` | `localhost:9092` (TCP)        |
| Kafdrop UI    | `9000` | http://localhost:9000          |
| Zookeeper     | `2181` | `localhost:2181` (TCP)        |

To stop all services:
```bash
docker-compose down
```

---

### 2. Backend (Spring Boot)

```bash
# Navigate to backend directory
cd backend

# Build the project (skip tests for faster startup)
./gradlew build -x test        # Linux/macOS
.\gradlew.bat build -x test    # Windows

# Run the application
./gradlew bootRun              # Linux/macOS
.\gradlew.bat bootRun          # Windows
```

The backend will start on **http://localhost:8080**.

On startup, the app automatically seeds:
- A default admin user (`admin` / `admin123`)
- 3 sample employees (John Doe, Jane Smith, Bob Wilson)

---

### 3. Frontend (React + Vite)

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies (first time only)
npm install

# Start the dev server
npm run dev
```

The frontend will start on **http://localhost:5173**.

#### API Base URL Configuration

The frontend API base URL is configured in `frontend/src/api/axios.js`:

```js
// Direct backend access (default — no Docker required)
const API_BASE_URL = 'http://localhost:8080/api';

// If using Kong Gateway via Docker, change to:
// const API_BASE_URL = 'http://localhost:8000/api';
```

---

## 🚀 Redis — Caching Layer

This project uses **Redis** as a distributed cache to reduce database load and speed up API responses. Employee data is cached automatically using Spring Cache annotations.

### Caching Strategy

| Cache Name   | Key           | TTL     | Operation                                    |
| ------------ | ------------- | ------- | -------------------------------------------- |
| `employees`  | `"all"`       | 5 min   | `GET /api/employees` — cache all employees   |
| `employee`   | Employee ID   | 10 min  | `GET /api/employees/{id}` — cache by ID      |

### Cache Behavior by Operation

| Operation         | Cache Action                                                    |
| ----------------- | --------------------------------------------------------------- |
| **Get All**       | `@Cacheable` — returns cached list, or queries DB on miss       |
| **Get By ID**     | `@Cacheable` — returns cached employee, or queries DB on miss   |
| **Create**        | `@CachePut` — caches the new employee, evicts "all" list        |
| **Update**        | `@CachePut` — refreshes cached employee, evicts "all" list      |
| **Delete**        | `@CacheEvict` — removes employee from cache, evicts "all" list  |

### Data Flow

```
  GET /api/employees/1
         │
         ▼
  ┌──────────────┐    ┌───────────────┐
  │ Redis Cache  │───▶│ Cache HIT?    │──── YES ──▶ Return cached data (fast!)
  └──────────────┘    └───────┬───────┘
                              │ NO
                              ▼
                      ┌───────────────┐
                      │ H2 Database   │──▶ Store in Redis ──▶ Return data
                      └───────────────┘
```

### Verify Caching is Working

Check backend console logs — you'll see:
```
🔍 Cache MISS — loading all employees from database    ← First call (hits DB)
                                                        ← Second call (no log = cache HIT!)
✅ Created employee 4 — cache updated                   ← Create invalidates list cache
🗑️ Deleted employee 4 — cache evicted                   ← Delete evicts cache
```

Inspect Redis directly:
```bash
# Ping Redis
docker exec redis-cache redis-cli ping
# → PONG

# View all cached keys
docker exec redis-cache redis-cli keys "*"

# Check memory usage
docker exec redis-cache redis-cli info memory | head -5
```

---

## 📨 Kafka — Event-Driven Architecture

This project uses **Apache Kafka** to implement an event-driven architecture. Every employee CRUD operation publishes an event to a Kafka topic, which consumers can process asynchronously.

### How It Works

```
  Employee CRUD operation
         │
         ▼
  ┌─────────────────┐     ┌──────────────────┐     ┌──────────────────────┐
  │  EmployeeService │────▶│ EmployeeEvent    │────▶│  Kafka Topic         │
  │  (create/update/ │     │ Producer         │     │  "employee-events"   │
  │   delete)        │     └──────────────────┘     └──────────┬───────────┘
  └─────────────────┘                                          │
                                                               ▼
                                                ┌──────────────────────────┐
                                                │  EmployeeEvent Consumer  │
                                                │  (logs event to console) │
                                                │                          │
                                                │  Could also:             │
                                                │  • Save to audit log     │
                                                │  • Send notifications    │
                                                │  • Update search index   │
                                                │  • Sync to data lake     │
                                                └──────────────────────────┘
```

1. **Producer** — When you create, update, or delete an employee, the `EmployeeService` publishes an `EmployeeEvent` to the `employee-events` Kafka topic.
2. **Consumer** — The `EmployeeEventConsumer` listens to the same topic and logs every event. In production, this would trigger downstream actions.
3. **Graceful degradation** — If Kafka is unavailable, the REST API continues to work normally; events just aren't published.

---

### Kafka Topics

| Topic              | Partitions | Key          | Description                                    |
| ------------------ | ---------- | ------------ | ---------------------------------------------- |
| `employee-events`  | 3          | Employee ID  | All employee lifecycle events (CRUD operations)|

---

### Event Schema

Each event published to Kafka is a JSON message with this structure:

```json
{
  "eventType": "CREATED",
  "employeeId": 4,
  "employeeName": "Alice Johnson",
  "employeeEmail": "alice@company.com",
  "department": "Engineering",
  "salary": 95000.0,
  "timestamp": "2025-04-18T02:45:00"
}
```

| Field           | Type     | Values                            |
| --------------- | -------- | --------------------------------- |
| `eventType`     | String   | `CREATED`, `UPDATED`, `DELETED`   |
| `employeeId`    | Long     | Employee primary key              |
| `employeeName`  | String   | Full name                         |
| `employeeEmail` | String   | Email address                     |
| `department`    | String   | Department name                   |
| `salary`        | Double   | Salary amount                     |
| `timestamp`     | DateTime | ISO-8601 formatted timestamp      |

---

### Viewing Events in Kafdrop

**Kafdrop** is a web UI for inspecting Kafka topics and messages.

1. Open [http://localhost:9000](http://localhost:9000)
2. Click on the `employee-events` topic
3. Click **"View Messages"** to see published events
4. You can filter by partition, offset, or key

---

### Real-World Use Cases

Here are practical scenarios where Kafka shines in an Employee Management context:

#### 1. 📋 Audit Trail & Compliance
> Every employee change is recorded as an immutable event in Kafka. This provides a complete history of who was created, updated, or removed — critical for HR compliance and audit requirements.

#### 2. 📧 Email & Notification Service
> When a new employee is created, a separate notification microservice consumes the `CREATED` event and sends a welcome email, Slack notification, or triggers an onboarding workflow.

```
CREATED event → Notification Service → Welcome Email
                                     → Slack #new-hires
                                     → IT Ticketing (provision laptop)
```

#### 3. 💰 Payroll Integration
> Salary changes (via `UPDATED` events) are consumed by the Payroll microservice to automatically adjust compensation records without tight coupling between systems.

```
UPDATED event (salary changed) → Payroll Service → Update pay schedule
```

#### 4. 🔍 Search & Analytics
> Events stream into Elasticsearch or a data warehouse for real-time search and dashboards:

```
All events → Elasticsearch → Real-time employee search
           → Data Warehouse → Analytics dashboard (headcount trends, dept distribution)
```

#### 5. 🔄 Cache Invalidation
> When employee data changes, a consumer invalidates or updates the Redis cache, ensuring fresh data without polling the database:

```
UPDATED/DELETED event → Redis Cache Invalidation Service
```

#### 6. 🏗 Microservices Decoupling
> In a microservices architecture, services don't call each other directly. Instead, they communicate through events:

```
Employee Service ──publishes──▶ Kafka ──consumes──▶ Onboarding Service
                                                  ▶ Badge/Access Service
                                                  ▶ Equipment Service
                                                  ▶ Training Service
```

#### 7. 📊 Real-Time Dashboards
> Stream employee events to a real-time dashboard showing:
> - New hires this week/month
> - Department headcount changes
> - Salary distribution shifts
> - Employee turnover rate (from `DELETED` events)

---

## 🔑 Default Credentials

| Username | Password   | Role         |
| -------- | ---------- | ------------ |
| `admin`  | `admin123` | `ROLE_ADMIN` |

You can also register new users via the **Register** page or the `/api/auth/register` endpoint.

---

## 📡 API Endpoints

### Authentication (Public)

| Method | Endpoint             | Description                |
| ------ | -------------------- | -------------------------- |
| POST   | `/api/auth/register` | Register a new user        |
| POST   | `/api/auth/login`    | Login and receive JWT token|

### Employees (Requires JWT)

| Method | Endpoint              | Description            |
| ------ | --------------------- | ---------------------- |
| GET    | `/api/employees`      | Get all employees      |
| GET    | `/api/employees/{id}` | Get employee by ID     |
| POST   | `/api/employees`      | Create a new employee  |
| PUT    | `/api/employees/{id}` | Update an employee     |
| DELETE | `/api/employees/{id}` | Delete an employee     |

### Kafka (Requires JWT)

| Method | Endpoint            | Description              |
| ------ | ------------------- | ------------------------ |
| GET    | `/api/kafka/status` | Check Kafka connectivity |

### Using the API with cURL

```bash
# Login and get token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Use the token to access protected endpoints
curl http://localhost:8080/api/employees \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>"

# Check Kafka status
curl http://localhost:8080/api/kafka/status \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>"

# Create an employee (triggers Kafka CREATED event)
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -d '{"name":"Alice Johnson","email":"alice@company.com","department":"Engineering","salary":95000}'
```

> 💡 After creating/updating/deleting an employee, check the **backend console logs** to see Kafka events and Redis cache hits/misses in real-time!

---

## 📖 Swagger / OpenAPI

Once the backend is running, access the interactive API docs at:

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **API Docs (JSON):** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

> Click the **Authorize** 🔒 button in Swagger UI, paste your JWT token, and you can test all endpoints directly from the browser.

---

## 🗄 H2 Database Console

Access the in-memory database console at: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

| Setting     | Value                    |
| ----------- | ------------------------ |
| JDBC URL    | `jdbc:h2:mem:employeedb` |
| Username    | `sa`                     |
| Password    | *(leave empty)*          |

> ⚠️ Data is **not persisted** — it resets every time the backend restarts (in-memory H2).

---

## ⚙️ Configuration

Key settings in `backend/src/main/resources/application.properties`:

| Property                              | Default Value                            | Description                |
| ------------------------------------- | ---------------------------------------- | -------------------------- |
| `server.port`                         | `8080`                                   | Backend server port        |
| `spring.datasource.url`              | `jdbc:h2:mem:employeedb`                 | Database URL               |
| `spring.h2.console.enabled`          | `true`                                   | Enable H2 web console      |
| `jwt.secret`                          | *(pre-configured)*                       | JWT signing key            |
| `jwt.expiration`                      | `86400000` (24 hours)                    | Token expiry in ms         |
| `spring.data.redis.host`             | `localhost`                              | Redis server host          |
| `spring.data.redis.port`             | `6379`                                   | Redis server port          |
| `spring.cache.redis.time-to-live`    | `600000` (10 min)                        | Default cache TTL in ms    |
| `spring.kafka.bootstrap-servers`     | `localhost:9092`                          | Kafka broker address       |
| `spring.kafka.consumer.group-id`     | `employee-management-group`              | Kafka consumer group       |

---

## ❓ Troubleshooting

| Issue                              | Solution                                                                                     |
| ---------------------------------- | -------------------------------------------------------------------------------------------- |
| `java: command not found`          | Install JDK 21+ and add to PATH                                                             |
| Backend won't start on 8080        | Check if port 8080 is already in use: `netstat -ano \| findstr :8080` (Windows)               |
| Frontend can't reach backend       | Verify `API_BASE_URL` in `frontend/src/api/axios.js` matches the running backend port        |
| CORS errors in browser             | Backend allows origins `localhost:3000` and `localhost:5173` — make sure frontend runs on 5173|
| `npm install` fails                | Delete `node_modules` and `package-lock.json`, then run `npm install` again                  |
| Kong won't start                   | Ensure Docker is running: `docker info`                                                      |
| Port already allocated             | Find & stop the conflicting process: `netstat -ano \| findstr :<PORT>`, then `taskkill /PID <PID> /F` |
| Redis connection refused           | Make sure Redis container is running: `docker-compose ps` — should show `redis-cache` as Up  |
| Cache not working (all MISS)       | Verify Redis is reachable: `docker exec redis-cache redis-cli ping` should return `PONG`     |
| Kafka broker not reachable         | Make sure Docker services are running: `docker-compose ps` in the `kong/` directory          |
| Kafka events not appearing         | Check backend logs for Kafka errors; verify Kafka is running on `localhost:9092`              |
| Login returns 401                  | Confirm backend is running and the admin user was seeded (check backend startup logs)        |
| Kafdrop shows no topics            | Create/update/delete an employee first — the topic is auto-created on first event            |

---

## 📝 Quick Start Summary

```bash
# Terminal 1 — Start Docker services (Kafka, Kong, Redis, Kafdrop)
cd kong
docker-compose up -d

# Terminal 2 — Start Backend
cd backend
.\gradlew.bat bootRun          # Windows
# ./gradlew bootRun            # Linux/macOS

# Terminal 3 — Start Frontend
cd frontend
npm install                     # first time only
npm run dev

# Open browser
# → http://localhost:5173       (App)
# → Login with admin / admin123
# → http://localhost:9000       (Kafdrop - Kafka monitoring)
# → http://localhost:8080/swagger-ui.html  (Swagger API docs)
```

---

**Built with ❤️ using Spring Boot, React, Redis & Apache Kafka**
