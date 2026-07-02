# IRCTC Backend

A highly scalable, microservices-based backend implementation of a railway reservation system modeled after IRCTC, engineered to handle concurrent booking loads under Tatkal hour bursts.

---

## System Architecture

The project is structured as a decoupled, database-per-service microservices architecture to eliminate lock contention, ensure database isolation, and support independent service scaling.

### Microservice Interaction Flow
```mermaid
graph TD
    Client[Angular UI] -->|API Calls on Port 8080| Gateway[API Gateway Router]
    Gateway -->|Register & Locate| Eureka[Eureka Server Registry]
    Gateway -->|Authenticate / JWT| Auth[Auth Service]
    Gateway -->|Route Traffic| User[User Service]
    Gateway -->|Initiate Bookings| Booking[Booking Service]
    
    Booking -->|Sync check / Feign| Fare[Fare Service]
    Booking -->|Sync Lock / Feign| Avail[Availability Service]
    Avail -->|Atomic Seat Lock| Redis[(Redis Cache)]
    
    Gateway -->|Process Payment| Pay[Payment Service]
    Pay -->|Publish payment.success| MQ[RabbitMQ Broker]
    
    MQ -->|Consume event| PNR[PNR Service]
    MQ -->|Consume event| Notification[Notification Service]
    PNR -->|Generate Ticket Chart| MySQL[(MySQL DB)]
```

### Key Engineering Features
*   **Atomic Concurrency Engine:** Employs an in-memory Redis seat reservation pipeline executed via atomic Lua scripts to prevent race conditions and guarantee zero double-bookings during Tatkal booking periods.
*   **Event-Driven Saga Pattern:** Integrates RabbitMQ for asynchronous domain-event propagation (notifying booking completions, PNR processing, payment success webhooks, and SMS/Email ticket notifications).
*   **Decoupled Domain Datastores:** Uses the database-per-service pattern (MySQL) to isolate write operations, with inter-service queries coordinated via Spring Cloud OpenFeign.

---

## 1. Platform Infrastructure (Phase 1 Completed)

The centralized platform infrastructure services have been configured and verified locally.

### Config Repository Layout
Configurations for all microservices are managed centrally using the `native` filesystem profile in the `config-server` classpath repository under `config-server/src/main/resources/config/`:

*   **`application.yml`**: Shared parameters (Eureka client zone, IP address registration preference).
*   **`eureka-server.yml`**: Service Discovery registry configurations.
*   **`api-gateway.yml`**: Routing definitions forwarding `/api/v1/...` requests to load-balanced Eureka instances.
*   **`admin-server.yml`**: Actuator telemetry configurations.

### Services Registry & Ports

| Service Name | Port | Base Path | Scope | Status |
| :--- | :--- | :--- | :--- | :--- |
| **`config-server`** | `8888` | `/` | Central Configurations | Active |
| **`eureka-server`** | `8761` | `/` | Service Discovery Console | Active |
| **`api-gateway`** | `8080` | `/api/v1/*` | Load Balancer & Gateway Router | Active |
| **`admin-server`** | `9090` | `/` | JVM Metrics & Logs Dashboard | Active |

---

## 2. Core Business Services (Planned)

The core business services communicate dynamically through the API Gateway:

*   **`auth-service` (Port `8081`):** Authentication, registration, JWT token generation, and CAPTCHA validation.
*   **`user-service` (Port `8082`):** User profiles, passenger lists, and concessions.
*   **`train-service` (Port `8083`):** Trains schedules, halts, stations stops, and route distances.
*   **`fare-service` (Port `8084`):** Journey pricing, dynamic Tatkal multipliers, and taxes.
*   **`availability-service` (Port `8085`):** Seat inventory maps, quota rules, and waiting list/RAC positions.
*   **`booking-service` (Port `8086`):** Coordinates booking transactions, initiates Redis seat locks, and manages saga orchestrations.
*   **`payment-service` (Port `8087`):** Razorpay gateway payment processing and webhook callback validation.
*   **`pnr-service` (Port `8088`):** PNR generation, travel state tracking, and charts compiling.
*   **`cancellation-service` (Port `8089`):** Cancellations refunds calculations and manual Ticket Deposit Receipt (TDR) filings.
*   **`notification-service` (Port `8090`):** Consumer of RabbitMQ event queues, dispatching SMS, Email, and WhatsApp tickets.

---

## 3. System Dependencies

To run the full suite of microservices, ensure the following local dependencies are installed and active on your system:

*   **Java SE Development Kit (JDK) 17**
*   **MySQL Server** (`localhost:3306`)
*   **Redis Server** (`localhost:6379`)
*   **RabbitMQ Server** (`localhost:5672` | Management console at `localhost:15672`)

---

## 4. Local Startup Guide

Run the Maven wrapper commands in each service's directory in the following order:

1.  **Config Server**
    ```bash
    cd config-server
    .\mvnw spring-boot:run
    ```
2.  **Eureka Registry**
    ```bash
    cd eureka-server
    .\mvnw spring-boot:run
    ```
3.  **API Gateway**
    ```bash
    cd api-gateway
    .\mvnw spring-boot:run
    ```
4.  **Admin Server**
    ```bash
    cd admin-server
    .\mvnw spring-boot:run
    ```

### Console Dashboards
*   **Eureka Discovery Console:** [http://localhost:8761](http://localhost:8761)
*   **Spring Boot Admin Dashboard:** [http://localhost:9090](http://localhost:9090)

---

## 5. Identity Services (Phase 2 Completed)

The core business services handling user registration, authentication, JWT tokens management, and passenger profile tracking have been fully implemented and verified.

### Config Repository Layout
Configurations for the newly added services are managed centrally under `config-server/src/main/resources/config/`:

*   **`auth-service.yml`**: MySQL database credentials for `db_auth`, Redis settings for CAPTCHA & token blacklisting, and JWT parameters (expiration: 15m, refresh token: 30d).
*   **`user-service.yml`**: MySQL database credentials for `db_user` and Eureka registration parameters.

### Services Registry & Ports

| Service Name | Port | Base Path | Scope | Status |
| :--- | :--- | :--- | :--- | :--- |
| **`auth-service`** | `8081` | `/api/v1/auth/*` | Credentials database, JWT issuer, Redis-based CAPTCHA | Active |
| **`user-service`** | `8082` | `/api/v1/users/*` | Profiles, saved passenger list, admin queries | Active |

### Architectural Security Implementation
*   **BCrypt Credentials Hashing:** User passwords stored in `db_auth` are hashed using BCrypt algorithm with a cost factor strength of `12` to prevent brute-force attacks.
*   **Redis CAPTCHA Pipeline:** High-traffic login requests validate a temporary math question generated by `auth-service` and cached in Redis with a 2-minute Time-To-Live (TTL). The session token is invalidated immediately upon check.
*   **Gateway Access Header Propagation:** API Gateway validates JWT signatures and injects unified headers (`X-User-Id`, `X-User-Roles`) into downstream calls, avoiding repetitive JWT decoding overhead.
*   **Active Token Blacklist:** During user logout, the gateway forwards the request to `auth-service` which caches the blacklisted token in Redis until its natural expiration, immediately rejecting any subsequent routes matching that token.

### Database Boundaries Entity Mappings

#### 1. Database `db_auth` (auth-service) - Table: `users_credentials`
*   `id` (BIGINT, Primary Key, Auto-increment) - Entry ID.
*   `username` (VARCHAR(50), Unique, Not Null) - User identity.
*   `password_hash` (VARCHAR(255), Not Null) - BCrypt credentials hash.
*   `email` (VARCHAR(100), Unique, Not Null) - Contact details.
*   `roles` (VARCHAR(100), Not Null) - Privilege scopes (e.g. `ROLE_USER`).

#### 2. Database `db_user` (user-service) - Table: `user_profiles`
*   `id` (BIGINT, Primary Key, Auto-increment) - Profile ID.
*   `username` (VARCHAR(50), Unique, Not Null) - Link to credentials lookup.
*   `first_name` (VARCHAR(50), Not Null) - First name.
*   `last_name` (VARCHAR(50), Not Null) - Surname.

#### 3. Database `db_user` (user-service) - Table: `user_passengers`
*   `id` (BIGINT, Primary Key, Auto-increment) - Passenger entry ID.
*   `user_profile_id` (BIGINT, Not Null) - Link back to parent profile ID.
*   `name` (VARCHAR(100), Not Null) - Passenger passenger name.
*   `age` (INTEGER, Not Null) - Passenger age.
*   `gender` (VARCHAR(10), Not Null) - Gender mapping.

### Exposed Rest Endpoints

#### 1. Authentication Service (`auth-service` on port `8081`):
*   `GET /api/v1/auth/captcha` [Public]: Generates math query session and puzzle.
*   `POST /api/v1/auth/register` [Public]: Creates user login credentials and syncs profile.
*   `POST /api/v1/auth/login` [Public]: Validates CAPTCHA, matches hashed credentials and returns JWT tokens.
*   `POST /api/v1/auth/logout` [JWT Authenticated]: Invalidates Access token in Redis.

#### 2. User Service (`user-service` on port `8082`):
*   `POST /api/v1/users/profile/sync` [Internal Only]: Autopopulates profile during auth registration.
*   `GET /api/v1/users/profile` [JWT Authenticated]: Retrieves profile details.
*   `GET /api/v1/users/passengers` [JWT Authenticated]: Fetches master passenger lists.
*   `POST /api/v1/users/passengers` [JWT Authenticated]: Adds travelers to master list.
*   `GET /api/v1/users/admin/list` [JWT Admin Role]: Fetches entire profiles data.