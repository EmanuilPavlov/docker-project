# Docker Compose Exam Project

## 📋 Project Overview
This project demonstrates a multi-service Docker environment with:
- **Public Spring Boot application** (`demo`) - Accessible from host, scalable to multiple instances
- **Internal Spring Boot application** (`iternal-app`) - Private network only, logs to persistent volume
- **PostgreSQL database** - For data persistence
- **Custom base Docker image** (`local-base:1.0`) - Shared base for both applications

## 🏗️ Architecture

    ┌─────────┐
    │ Client  │
    └────┬────┘
         │
         ▼
    ┌─────────┐
    │  demo   │  (public app, port 8081)
    └────┬────┘
         │
         ▼
    ┌────────────┐
    │ iternal-app│  (internal only, port 8080)
    └────┬───────┘
         │
         ▼
    ┌─────────┐
    │ Postgres│
    └─────────┘

## 📁 Project Structure

docker-project/
├── base/ # Custom base Docker image
│ └── Dockerfile # FROM eclipse-temurin:21-jre-alpine
├── demo/ # Public Spring Boot application
│ ├── Dockerfile # FROM local-base:1.0
│ ├── build.gradle # Build configuration
│ ├── src/ # Spring Boot source code
│ └── build/libs/demo-0.0.1-SNAPSHOT.jar
├── iternal-app/ # Internal Spring Boot application
│ ├── Dockerfile # FROM local-base:1.0
│ ├── build.gradle # Build configuration
│ ├── src/ # Spring Boot source code
│ └── build/libs/*.jar
├── docker-compose.yml # Multi-service orchestration
└── README.md # This documentation

## Used Docker Images and Parameters

### Docker Images
| Image | Base Image | Description |
|-------|------------|-------------|
| `local-base:1.0` | `eclipse-temurin:21-jre-alpine` | **My custom base image** |
| `demo-app:latest` | `local-base:1.0` | Public Spring Boot application |
| `internal-app:latest` | `local-base:1.0` | Internal Spring Boot application |
| `postgres:15-alpine` | Official PostgreSQL | Database |

### ARG Parameters (in Dockerfile)
| Service | ARG | Value | Role |
|---------|-----|-------|------|
| **app** | `APP_PORT` | `8080` | Application port |
| **iternal** | `APP_PORT` | `8080` | Internal application port |

### ENV Parameters (in docker-compose.yml)
| Service | ENV | Value | Role |
|---------|-----|-------|------|
| **app** | `SPRING_PROFILES_ACTIVE` | `docker` | Spring profile |
| **app** | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/database` | Database connection |
| **app** | `APP_INTERNAL_HOST` | `iternal` | Internal service hostname |
| **postgres** | `POSTGRES_DB` | `database` | Database name |
| **postgres** | `POSTGRES_USER` | `user` | Database user |
| **postgres** | `POSTGRES_PASSWORD` | `secret` | Database password |

## Networks, Ports and Volumes

### Networks
| Network | Type | Services | Purpose |
|---------|------|----------|---------|
| `public-net` | Public | `app`, `postgres` | Access from host machine |
| `iternal-net` | **Internal** (`internal: true`) | `app`, `iternal` | Communication only between containers |

### Published Ports
| Service | Port (host:container) | Access |
|---------|----------------------|--------|
| **app** | `8081:8080` | `http://localhost:8081` |
| **postgres** | `5432:5432` | `localhost:5432` (for debugging) |
| **iternal** | **No published ports** | Accessible only at `iternal:8080` |

### Volumes
| Volume | Mount Point | Service | What it stores |
|--------|-------------|---------|----------------|
| `postgres_data` | `/var/lib/postgresql/data` | postgres | PostgreSQL data |
| `iternal_logs` | `/data` | iternal | Logs in `/data/output.txt` |

---

## 🚀 Quick Start

### Prerequisites
- Docker 20.10+
- Docker Compose 2.0+
- Java 21 JDK
- Gradle 7+

### Step 1: Build Base Image
```bash
# Build custom base image
docker build -t local-base:1.0 ./base

# Build the public app
cd demo
./gradlew build
cd ..

# Build the internal app  
cd iternal-app
./gradlew build
cd ..

# This starts all 3 services at once
docker-compose up -d

# Note: Services use health checks for startup order
# If you see connection errors, restart all containers:
docker-compose restart

# Check if everything is running
docker-compose ps

# Test the public REST API
curl http://localhost:8081/users/1

# Or in browser: http://localhost:8081/users/1

# View logs in the volume
docker-compose exec iternal cat /data/output.txt

# Direct access from host (should FAIL)
curl http://localhost:8080