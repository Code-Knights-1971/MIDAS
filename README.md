# MIDAS — Missile Interception Decision & Analysis System

> Real-time missile telemetry tracking, JWT-secured backend ingestion, and Monte Carlo interception simulation prototype.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.4-brightgreen)
![React](https://img.shields.io/badge/React-18.2.0-blue)
![Python](https://img.shields.io/badge/Python-3.x-yellow)
![MySQL](https://img.shields.io/badge/MySQL-8.x-lightgrey)

---

## Table of Contents

- [Project Overview](#project-overview)
- [Key Features](#key-features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Application Workflows](#application-workflows)
- [Core Technical Implementation](#core-technical-implementation)
- [Database Design](#database-design)
- [API Documentation](#api-documentation)
- [Screenshots and Demo](#screenshots-and-demo)
- [Prerequisites](#prerequisites)
- [Local Installation and Setup](#local-installation-and-setup)
- [Configuration and Environment Variables](#configuration-and-environment-variables)
- [Testing](#testing)
- [Deployment](#deployment)
- [Security Considerations](#security-considerations)
- [Current Limitations](#current-limitations)
- [Future Enhancements](#future-enhancements)
- [Learning Outcomes and Engineering Highlights](#learning-outcomes-and-engineering-highlights)
- [Contribution Guidelines](#contribution-guidelines)
- [License](#license)
- [Maintainers](#maintainers)

---

## Project Overview

**MIDAS (Missile Interception Decision & Analysis System)** is a full-stack defense-simulation prototype originally built for a hackathon and currently evolving into a final-year academic engineering project.

Modern aerial threats—such as high-speed cruise and ballistic missiles—require rapid telemetry ingestion, geospatial situational awareness, and automated interception planning. MIDAS demonstrates an end-to-end architecture that:

1. **Generates and streams** synthetic missile flight telemetry (`latitude`, `longitude`, `speed_mps`, `direction_deg`, `altitude_m`) at 1-second intervals.
2. **Ingests and serves** live positional updates through a **Java 21 / Spring Boot 3.4.4** REST API backed by **MySQL** and **Spring Security (JWT + BCrypt)**.
3. **Visualizes** live missile coordinates on a dark-themed tactical **React + Leaflet** radar dashboard.
4. **Simulates** optimal interception points and risk scores across 11 Indian defense bases using a **Python Monte Carlo simulation engine**, alongside a curated 27-class missile image dataset for future computer-vision classification.

---

## Key Features

### Implemented Features
- **Live Telemetry Ingestion & Serving**: Spring Boot REST endpoint (`POST /api/missile-data`, `GET /api/missile-data`) receiving real-time JSON telemetry and serving the latest tracked position (defaulting to central India `[22.5937, 78.9629]` when idle).
- **Synthetic Missile Telemetry Streamer**: Python simulator (`missile-simulator.py`) that spawns missiles with randomized coordinates, speed (`1000–3000 m/s`), heading (`0–360°`), and altitude (`5000–15000 m`), transmitting 30-second flight updates every second.
- **Tactical Radar Map UI**: React + Leaflet dashboard (`MissileDashboard.jsx`) using CartoDB `dark_all` map tiles, polling the backend every 1,000 ms, and rendering a CSS-animated radar sweep, concentric range rings, and live marker updates.
- **JWT Authentication & Role-Based Access Control**: Stateless HMAC-SHA256 JWT token generation and validation (`jjwt 0.11.5`), `BCryptPasswordEncoder` password hashing, MySQL user persistence via Spring Data JPA, and `@PreAuthorize("hasRole('ADMIN')")` protection on admin endpoints.

### Standalone / Experimental Modules (Not Yet Wired to Live Pipeline)
- **Monte Carlo Interception Engine** (`ml/Path_Pred_Interception/`): Evaluates interception feasibility, time-to-reach, success probability, and geographic risk scores across 11 Indian interceptor bases, exporting structured JSON results (`monte_carlo_real_time_results.json`) and a Matplotlib trajectory plot (`interception_map.png`).
- **27-Class Missile Image Dataset** (`ml/Missile Dataset/`): 450 labeled images split across `train/`, `valid/`, and `test/` covering 27 missile and air-defense systems (e.g., *BrahMos*, *Agni V*, *Prithvi II*, *S-400*, *Patriot MIM-104*, *Kh-47M2 Kinzhal*, *Tomahawk*).

---

## Technology Stack

| Category | Technology | Actual Purpose in Project |
|---|---|---|
| **Frontend** | React 18.2.0, React DOM | Component-based tactical UI (`Header`, `MissileDashboard`) |
| **Mapping & Visualization** | Leaflet 1.9.4, React-Leaflet 4.2.1 | Interactive dark-themed CartoDB map and live missile marker |
| **HTTP Client** | Axios 1.8.4 | 1-second polling against `/api/missile-data` |
| **Backend** | Java 21, Spring Boot 3.4.4 | REST API, dependency injection, embedded Tomcat server |
| **Security & Auth** | Spring Security, `jjwt` 0.11.5, BCrypt | JWT token issuance/validation, filter chain, password hashing, RBAC |
| **Database & ORM** | MySQL 8.x, Spring Data JPA, Hibernate | `users` table persistence and repository abstraction |
| **Validation & Ops** | Spring Boot Validation, Actuator | Bean validation on `User` entity; health/metrics endpoints |
| **Simulation & Data** | Python 3.x, `requests`, `numpy`, `geopy`, `matplotlib` | Telemetry streaming, geodesic trajectory generation, Monte Carlo interception, map plotting |
| **Build & Tooling** | Maven (`mvnw`), npm (`react-scripts` 5.0.1) | Backend and frontend build, dependency management, and test runners |

---

## System Architecture

MIDAS follows a **client-server REST architecture** with a layered Spring Boot backend (Controllers → Services → Repositories → MySQL) and a polling React SPA frontend. The Python Monte Carlo interception engine currently operates as an offline/standalone simulation module.

```mermaid
flowchart LR
    subgraph Telemetry["Telemetry Producer (Python)"]
        SIM["missile-simulator.py\n(1 update/sec)"]
    end

    subgraph Backend["Backend (Spring Boot 3.4.4 / Java 21)"]
        SEC["SecurityConfig &\nJwtAuthenticationFilter"]
        MC["MissileDataController\n/api/missile-data"]
        AC["AuthController\n/api/auth/login"]
        ADC["AdminController\n/api/admin/dashboard"]
        SVC["CustomUserDetailsService &\nUserServices"]
        REPO["UserRepository\n(Spring Data JPA)"]
        MEM[("In-Memory\nlatestMissile")]
    end

    subgraph DB["Database"]
        MYSQL[("MySQL\nmidas.users")]
    end

    subgraph Frontend["Frontend (React 18 + Leaflet)"]
        UI["MissileDashboard.jsx\n(Polls every 1s)"]
        HDR["Header.jsx\n(Clock & Status UI)"]
    end

    subgraph ML["Standalone ML & Simulation (Python)"]
        GEN["missile_generator.py"]
        INT["interception.py\n(Monte Carlo)"]
        OUT["interception_map.png &\nJSON Results"]
    end

    SIM -- "POST /api/missile-data" --> SEC
    UI -- "GET /api/missile-data" --> SEC
    SEC --> MC
    SEC --> AC
    SEC --> ADC
    MC <--> MEM
    AC --> SVC
    SVC --> REPO
    REPO <--> MYSQL
    GEN --> INT --> OUT
```

---

## Project Structure

```text
MIDAS/
├── backend/
│   └── xyntra-midas-springboot/          # Spring Boot 3.4.4 (Java 21) backend
│       ├── pom.xml                       # Maven dependencies & build configuration
│       ├── mvnw / mvnw.cmd               # Maven wrapper scripts
│       └── src/
│           ├── main/
│           │   ├── java/com/hackathon/xyntra_midas_springboot/
│           │   │   ├── XyntraMidasSpringbootApplication.java
│           │   │   ├── controllers/      # AuthController, AdminController, MissileDataController
│           │   │   ├── model/            # User (JPA Entity), MissileData, Position
│           │   │   ├── repository/       # UserRepository (JpaRepository)
│           │   │   ├── security/         # SecurityConfig, JwtAuthenticationFilter, CorsConfig
│           │   │   ├── services/         # CustomUserDetailsService, UserServices
│           │   │   └── utils/            # JWTUtil (HMAC-SHA256)
│           │   └── resources/
│           │       └── application.properties
│           └── test/                     # XyntraMidasSpringbootApplicationTests
├── front-end/
│   └── midas-react/                      # React 18 + Leaflet tactical dashboard
│       ├── package.json
│       ├── public/
│       └── src/
│           ├── App.js                    # Root layout (Header + MissileDashboard)
│           ├── Header.jsx                # Branding, status indicators, live clock
│           ├── MissileDashboard.jsx      # Leaflet map + radar sweep + 1s API polling
│           ├── App.css / index.css       # Radar animations and tactical theme
│           └── images/                   # Missile, satellite, and status dot icons
├── ml/
│   ├── Missile Dataset/                  # Roboflow 27-class missile image dataset (450 files)
│   ├── ml-models/                        # Placeholder directory for trained model weights
│   └── Path_Pred_Interception/           # Standalone Monte Carlo interception simulation
│       ├── missile_generator.py          # Geodesic trajectory generator (around India)
│       ├── interception.py               # Monte Carlo solver, risk estimator, Matplotlib plotter
│       ├── test_interception.py          # Batch runner across 11 Indian interceptor bases
│       ├── interception_map.png          # Generated simulation plot
│       └── monte_carlo_real_time_results.json
├── missile-simulator.py                  # Live HTTP telemetry simulator targeting :8080
├── interception_map.png                  # Simulation output plot (root copy)
├── monte_carlo_real_time_results.json    # Simulation output JSON (root copy)
└── README.md
```

---

## Application Workflows

### 1. Real-Time Telemetry & Radar Visualization Loop

```mermaid
sequenceDiagram
    participant Sim as missile-simulator.py
    participant API as MissileDataController
    participant UI as MissileDashboard.jsx

    loop Every 1 second (30s per missile)
        Sim->>API: POST /api/missile-data (MissileData JSON)
        API-->>API: Store in latestMissile
        API-->>Sim: 200 OK ("Missile data received")
    end

    loop Every 1 second (setInterval)
        UI->>API: GET /api/missile-data
        API-->>UI: Position { latitude, longitude }
        UI-->>UI: Update Leaflet Marker & Map Center
    end
```

### 2. JWT Authentication Flow

```mermaid
sequenceDiagram
    participant Client as API Client
    participant Auth as AuthController
    participant AM as AuthenticationManager
    participant DB as MySQL (users)
    participant Filter as JwtAuthenticationFilter
    participant Admin as AdminController

    Client->>Auth: POST /api/auth/login?username=...&password=...
    Auth->>AM: authenticate(UsernamePasswordAuthenticationToken)
    AM->>DB: loadUserByUsername() + BCrypt verify
    DB-->>AM: UserDetails (ROLE_ADMIN / ROLE_USER)
    AM-->>Auth: Authenticated
    Auth-->>Client: JWT Token (HS256, 24h expiry)

    Client->>Filter: GET /api/admin/dashboard (Authorization: Bearer <token>)
    Filter->>Filter: validateToken() & set SecurityContext
    Filter->>Admin: Forward authenticated request
    Admin-->>Client: 200 OK ("Welcome Admin!")
```

---

## Core Technical Implementation

### 1. Backend Telemetry & Security (`backend/xyntra-midas-springboot`)
- **In-Memory Telemetry State**: `MissileDataController` maintains `latestMissile` in memory. If no missile has been posted yet, `GET /api/missile-data` returns a default `Position` centered on India (`22.5937, 78.9629`).
- **JWT Filter Chain**: `SecurityConfig` enables method-level security (`@EnableMethodSecurity`), disables CSRF for stateless API usage, permits `/api/auth/login`, `/api/auth/register-admin`, and `/api/missile-data`, and requires authentication for all other endpoints. `JwtAuthenticationFilter` intercepts incoming requests, extracts `Bearer <token>` headers, validates signatures via `JWTUtil`, and populates `SecurityContextHolder`.
- **Startup Seeding**: `UserServices` implements `CommandLineRunner` to seed a default `ROLE_ADMIN` account in MySQL on first startup if it does not already exist.

### 2. Tactical Radar Dashboard (`front-end/midas-react`)
- `MissileDashboard.jsx` initializes a `MapContainer` centered at `[22.5937, 78.9629]` with `zoom={4}` and CartoDB `dark_all` tiles.
- A `useEffect` hook polls `http://127.0.0.1:8080/api/missile-data` every `1000` ms using `axios`, validating numeric `latitude` and `longitude` fields before updating React state.
- A non-interactive `.radar-overlay` (`pointer-events: none`) renders a 3-second conic-gradient sweep animation and four concentric range rings over the circular map container.

### 3. Monte Carlo Interception Simulation (`ml/Path_Pred_Interception`)
- `missile_generator.py` samples launch points from four directional zones surrounding India (West, North, East, South), interpolates 30-step trajectories toward Indian target coordinates, adds Gaussian noise (`numpy.random.normal`), and computes geodesic flight distances (`geopy.distance.geodesic`).
- `interception.py` runs `monte_carlo_interception_with_success()` across 11 Indian interceptor bases (Delhi, Mumbai, Chennai, Kolkata, Bengaluru, Ahmedabad, Jaipur, Hyderabad, Surat, Lucknow, Visakhapatnam). For each sampled trajectory point, it evaluates:
  - `success = interceptor_time <= missile_time`
  - `success_probability = round(1 - (interceptor_time / missile_time), 3)`
  - `risk_score = max(0, (18.5 - lat) * 1000) + max(0, (lon - 73.8) * 1000)`
- Top 5 lowest-risk successful interceptions are ranked, exported to `monte_carlo_real_time_results.json`, and plotted to `interception_map.png`.

---

## Database Design

The backend uses **MySQL** with **Spring Data JPA** and Hibernate (`spring.jpa.hibernate.ddl-auto=update`) to manage user accounts for authentication.

### `users` Table (`User.java`)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | Primary Key, `AUTO_INCREMENT` | Unique user identifier |
| `username` | `VARCHAR(20)` | `@NotBlank`, `@Size(min=3, max=20)` | Login username |
| `password` | `VARCHAR` | `@NotBlank`, `@Size(min=6)` | BCrypt-hashed password |
| `email` | `VARCHAR` | `@NotBlank`, `@Email` | User email address |
| `role` | `VARCHAR` | Nullable (defaults to `ROLE_USER` in `CustomUserDetailsService`) | Authority role (e.g., `ROLE_ADMIN`) |

> **Note:** Missile telemetry (`MissileData` and `Position`) is currently held in-memory inside `MissileDataController` and is not persisted to MySQL.

---

## API Documentation

Base URL: `http://127.0.0.1:8080`

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| `POST` | `/api/missile-data` | Ingest latest missile telemetry | Public (`permitAll`) |
| `GET` | `/api/missile-data` | Retrieve latest missile `Position` (or default India coordinates) | Public (`permitAll`) |
| `POST` | `/api/auth/login` | Authenticate user and return raw JWT string | Public (`permitAll`) |
| `GET` | `/api/admin/dashboard` | Protected admin test endpoint | Bearer JWT (`ROLE_ADMIN`) |

### Endpoint Details

#### `POST /api/missile-data`
- **Request Body (`application/json`)**:
  ```json
  {
    "missileId": "MIDAS-1",
    "launchTime": "2026-12-02T05:15:00Z",
    "currentPosition": {
      "latitude": 15.42,
      "longitude": 76.85
    },
    "speed_mps": 2150.5,
    "direction_deg": 45.0,
    "altitude_m": 10200.0
  }
  ```
- **Response (`200 OK`)**: `"Missile data received"`

#### `GET /api/missile-data`
- **Response (`200 OK`, `application/json`)**:
  ```json
  {
    "latitude": 15.42,
    "longitude": 76.85
  }
  ```

#### `POST /api/auth/login`
- **Query Parameters**: `username` (string), `password` (string)
- **Response (`200 OK`)**: Plain-text JWT token string. Invalid credentials throw a `RuntimeException("Invalid Credentials")`.

#### `GET /api/admin/dashboard`
- **Headers**: `Authorization: Bearer <jwt_token>`
- **Response (`200 OK`)**: `"Welcome Admin!"`

---

## Screenshots and Demo

### Monte Carlo Interception Simulation Output
Generated by `ml/Path_Pred_Interception/test_interception.py` showing simulated missile trajectories (red dashed lines), 11 interceptor bases (blue markers), optimal interception paths (green dotted lines), and impact points:

![Monte Carlo Interception Map](interception_map.png)

> **Live Dashboard Screenshot:** A screenshot of the running React + Leaflet tactical radar UI has not yet been committed to the repository. To capture one, run the backend, frontend, and `missile-simulator.py` locally and add the screenshot to `docs/` or `assets/`.

---

## Prerequisites

- **Java Development Kit (JDK)**: 21
- **Maven**: 3.x (or use the included `mvnw` / `mvnw.cmd` wrapper)
- **MySQL Server**: 8.x running on `localhost:3306` with a database named `midas`
- **Node.js & npm**: Node 18+ recommended for React 18 / `react-scripts 5.0.1`
- **Python**: 3.x with packages: `requests`, `numpy`, `geopy`, `matplotlib`

---

## Local Installation and Setup

### 1. Clone the Repository
```bash
git clone https://github.com/iamRaz-01/MIDAS.git
cd MIDAS
```

### 2. Database Setup (MySQL)
Create the `midas` schema in your local MySQL instance:
```sql
CREATE DATABASE midas;
```
Update database credentials in `backend/xyntra-midas-springboot/src/main/resources/application.properties` if your local MySQL username/password differ from the defaults.

### 3. Run the Spring Boot Backend
On Windows (PowerShell / CMD):
```powershell
cd backend\xyntra-midas-springboot
.\mvnw.cmd spring-boot:run
```
On Linux / macOS:
```bash
cd backend/xyntra-midas-springboot
./mvnw spring-boot:run
```
The API server starts on `http://0.0.0.0:8080`.

### 4. Run the React Frontend
In a new terminal:
```bash
cd front-end/midas-react
npm install
npm start
```
The dashboard opens at `http://localhost:3000`.

### 5. Run the Live Missile Simulator
In a new terminal (from the repository root):
```bash
pip install requests
python missile-simulator.py
```
The simulator will begin posting telemetry to `http://127.0.0.1:8080/api/missile-data` every second, and the Leaflet marker on the React dashboard will move in real time.

### 6. Run the Standalone Monte Carlo Interception Simulation (Optional)
```bash
pip install numpy geopy matplotlib
cd ml/Path_Pred_Interception
python test_interception.py
```
This generates `monte_carlo_real_time_results.json` and `interception_map.png`.

---

## Configuration and Environment Variables

The backend currently reads configuration from `backend/xyntra-midas-springboot/src/main/resources/application.properties`. Before deploying or publishing any production build, externalize sensitive values using environment variables:

| Property / Variable | Purpose | Required | Example / Placeholder |
|---|---|---|---|
| `spring.datasource.url` | MySQL JDBC connection string | Yes | `jdbc:mysql://localhost:3306/midas` |
| `spring.datasource.username` | MySQL database username | Yes | `<your-db-username>` |
| `spring.datasource.password` | MySQL database password | Yes | `<your-db-password>` |
| `server.port` | Backend HTTP port | No (default `8080`) | `8080` |
| `server.address` | Bind address (`0.0.0.0` for LAN access) | No | `0.0.0.0` |
| `JWT_SECRET` *(recommended)* | HMAC-SHA256 signing key (currently hardcoded in `JWTUtil.java`) | Recommended | `<256-bit-secret-key>` |

---

## Testing

| Module | Test Setup | Command | Notes |
|---|---|---|---|
| **Backend** | JUnit 5 + `spring-boot-starter-test` (`XyntraMidasSpringbootApplicationTests.java`) | `.\mvnw.cmd test` (Windows) / `./mvnw test` | Verifies Spring context loads; requires a running MySQL instance on `localhost:3306` |
| **Frontend** | Jest + React Testing Library (`@testing-library/react`) | `npm test` (inside `front-end/midas-react`) | Configured via `react-scripts`; no component unit tests are currently written |
| **ML Simulation** | Standalone Python script (`test_interception.py`) | `python test_interception.py` | Runs a 5-missile Monte Carlo batch and writes JSON + PNG outputs |

---

## Deployment

- No `Dockerfile`, `docker-compose.yml`, or CI/CD pipeline is currently configured in the repository.
- The backend binds to `0.0.0.0:8080` (`server.address=0.0.0.0`), enabling local-area-network (LAN) access for offline/private demo setups.

---

## Security Considerations

The repository implements foundational Spring Security primitives, alongside several prototype shortcuts that should be hardened before production use:

- **Implemented**:
  - Passwords are hashed using `BCryptPasswordEncoder` (`SecurityConfig.java`).
  - JWT tokens are signed with HMAC-SHA256 (`jjwt`) and validated on each request via `JwtAuthenticationFilter`.
  - Role-based method security (`@EnableMethodSecurity`, `@PreAuthorize("hasRole('ADMIN')")`) protects `AdminController`.
- **Known Prototype Gaps**:
  - `JWTUtil.java` contains a hardcoded signing secret; this should be moved to an environment variable.
  - `application.properties` and `UserServices.java` contain default development credentials; change these and externalize them before any shared deployment.
  - `SecurityConfig.java` allows wildcard CORS (`setAllowedOrigins(List.of("*"))`) and permits unauthenticated access to `/api/missile-data`.
  - `SecurityConfig.java` references `/api/auth/register-admin` in `permitAll()`, though no registration endpoint is implemented in `AuthController`.

---

## Current Limitations

1. **Single-Missile In-Memory Storage**: `MissileDataController` stores only a single `latestMissile` reference in memory; historical trajectories and concurrent multi-missile tracking are not persisted.
2. **Disconnected ML & Simulation Modules**: The Python Monte Carlo engine (`ml/Path_Pred_Interception/`) and missile image dataset (`ml/Missile Dataset/`) are not yet connected to the Spring Boot backend or React frontend.
3. **Static Header Status Indicators**: `SystemStatus` and `SatelliteStatus` in `Header.jsx` use local `useState(false)` rather than live backend/actuator health checks.
4. **Hardcoded Client URL**: `MissileDashboard.jsx` polls `http://127.0.0.1:8080/api/missile-data` directly instead of reading from `REACT_APP_API_URL`.
5. **Minimal Automated Test Coverage**: Only the default Spring Boot `contextLoads()` test exists.

---

## Future Enhancements

The following enhancements are planned as MIDAS transitions into a final-year academic project:

- **ML Service Integration**: Expose the Monte Carlo interception solver and a trained **YOLOv8** classifier (using the 27-class `ml/Missile Dataset/`) via a Python FastAPI microservice consumed by Spring Boot.
- **Multi-Missile Tracking & Persistence**: Store active and historical missile tracks in MySQL (or a time-series store) and render multiple simultaneous tracks + predicted interception arcs on Leaflet.
- **Real-Time Streaming**: Replace 1-second HTTP polling with WebSockets (STOMP) or Server-Sent Events (SSE) for lower-latency updates.
- **Geodesic Accuracy**: Upgrade `interception.py` from Euclidean degree-space distance (`distance()`) to full geodesic/Haversine calculations (already used in `missile_generator.py`).
- **Hardened Configuration & Containerization**: Externalize secrets via `.env` / Spring profiles, add `Dockerfile` / `docker-compose.yml`, and expand JUnit/Jest test suites.

---

## Learning Outcomes and Engineering Highlights

- **Polyglot System Integration**: Connecting a Python telemetry producer, a Java 21 Spring Boot REST API, a MySQL relational store, and a React + Leaflet geospatial frontend.
- **Spring Security 6 Architecture**: Implementing a custom `OncePerRequestFilter` (`JwtAuthenticationFilter`), `CustomUserDetailsService`, BCrypt hashing, and method-level RBAC.
- **Geospatial & Monte Carlo Modeling**: Sampling interception candidates across 11 geographic bases, balancing time-to-intercept against a spatial risk heuristic, and visualizing results with Matplotlib and CartoDB/Leaflet.

---

## Contribution Guidelines

1. Fork the repository and create a feature branch (`git checkout -b feature/your-feature`).
2. Keep backend, frontend, and ML changes scoped to their respective directories (`backend/`, `front-end/`, `ml/`).
3. Avoid committing local credentials, `.env` files, or generated build artifacts.
4. Open a Pull Request describing the changes and how they were verified locally.

---

## License

No root `LICENSE` file is currently specified in this repository.  
The Roboflow missile image dataset under `ml/Missile Dataset/` is licensed under **CC BY 4.0** as noted in `ml/Missile Dataset/README.dataset.txt`.

---

## Maintainers

- Repository: [iamRaz-01/MIDAS](https://github.com/iamRaz-01/MIDAS) (originally developed for hackathon collaboration via [Code-Knights-1971/MIDAS](https://github.com/Code-Knights-1971/MIDAS)).
