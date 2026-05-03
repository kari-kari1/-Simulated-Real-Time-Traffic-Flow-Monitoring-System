# Simulated Real-Time Traffic Flow Monitoring System

> A distributed microservice system for simulating and monitoring real-time vehicle data using TCP/Netty communication, REST APIs, and a Vue.js frontend.

## Architecture Overview

```
┌──────────────────┐      TCP       ┌──────────────────┐
│  Traffic         │ ────────────── │  Traffic         │
│  Simulator       │   Port 8090    │  Receiver        │
│  (maven)         │                │  (server)        │
└──────────────────┘                └────────┬─────────┘
                                             │
                                             │ JDBC
                                             ▼
┌──────────────────┐                ┌──────────────────┐
│  Vue.js          │ ────────────── │   MySQL 8.x      │
│  Frontend        │   Port 8081    │   Database       │
│  (vue2)          │                │   (car_data)     │
└────────┬─────────┘                └────────┬─────────┘
         │                                   │
         │ HTTP                              │
         ▼                                   │
┌──────────────────┐                         │
│  Spring Boot     │ ────────────────────────┘
│  REST API        │    Port 8080
└──────────────────┘

┌──────────────────┐
│  Map Server      │ ────────────────────────┘
│  (mappp)         │    Port 8085
└──────────────────┘
```

## Components

| Component | Technology | Port | Description |
|-----------|------------|------|-------------|
| **server** | Java + Netty | 8090 | TCP server that receives vehicle data and persists to database |
| **maven** | Java + Netty | - | Traffic data simulator that generates random vehicle data |
| **Spring Initializr** | Spring Boot 3.x | 8080 | REST API for querying vehicle data |
| **mappp** | Java HttpServer | 8085 | Map visualization server serving HTML/GPS data |
| **vue2** | Vue 3 + Vite | 8081 | Frontend dashboard for real-time monitoring |

## Prerequisites

- **Java 17+** (for all Java components)
- **Maven 3.6+** (for building Java projects)
- **Node.js 18+** (for Vue frontend)
- **MySQL 8.x** (for data storage)

## Configuration

> ⚠️ **IMPORTANT**: Before running, you must configure your database credentials. This project uses environment variables with fallback defaults.

### Environment Variables

Set the following environment variables (recommended), or modify the default values in the source files:

| Variable | Description | Default |
|----------|-------------|---------|
| `TRAFFIC_DB_USER` | MySQL username | `YOUR_DB_USER` |
| `TRAFFIC_DB_PASSWORD` | MySQL password | `YOUR_DB_PASSWORD` |
| `TRAFFIC_DB_URL` | JDBC connection URL | `jdbc:mysql://127.0.0.1:3306/car_data?...` |
| `TRAFFIC_API_PORT` | Spring API port | `8080` |

### Files to Modify When Reproducing

| File | What to Change |
|------|---------------|
| `start_all.ps1` | `$DB_USER` and `$DB_PASSWORD` variables (or set env vars) |
| `start_services_hidden.ps1` | `$DB_USER` and `$DB_PASSWORD` variables (or set env vars) |
| `Spring Initializr/src/main/resources/application.properties` | `TRAFFIC_DB_USER` and `TRAFFIC_DB_PASSWORD` defaults |
| `server/src/main/java/org/example/AppConfig.java` | `YOUR_DB_USER` / `YOUR_DB_PASSWORD` defaults |
| `mappp/src/main/java/com/example/MapServer.java` | `YOUR_DB_USER` / `YOUR_DB_PASSWORD` defaults |

### MySQL Setup

Create a database user with permissions for the `car_data` database:

```sql
CREATE DATABASE IF NOT EXISTS car_data DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;
-- Then create your user and grant permissions
```

## Quick Start

### Option 1: One-Click Launcher (Recommended for Windows)

```powershell
# Set your database credentials first (optional, or edit the script)
$env:TRAFFIC_DB_USER = "your_db_user"
$env:TRAFFIC_DB_PASSWORD = "your_db_password"

# Run the launcher (visible windows)
.\start_all.ps1
```

For background services:
```powershell
.\start_services_hidden.ps1
```

### Option 2: Manual Start (Component by Component)

**1. Start Traffic Receiver (TCP Server)**
```bash
cd server
mvn compile exec:java -Dexec.mainClass=org.example.Main
```

**2. Start Traffic Simulator (Data Generator)**
```bash
cd maven
mvn compile exec:java -Dexec.mainClass=org.example.AppClientHello
```

**3. Start Spring Boot API**
```bash
cd "Spring Initializr"
mvn spring-boot:run
```

**4. Start Map Server**
```bash
cd mappp
mvn compile exec:java -Dexec.mainClass=com.example.MapServer
```

**5. Start Vue Frontend**
```bash
cd vue2
npm install
npm run dev
```

## Access Points

| Service | URL |
|---------|-----|
| Vue Dashboard | http://127.0.0.1:8081/ |
| Map Visualization | http://localhost:8085/map.html |
| Spring REST API | http://localhost:8080/api/cars |
| Map API (JSON) | http://localhost:8085/getPoints |

## API Endpoints

### Spring Boot REST API (Port 8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cars` | Get all cars with latest positions |
| GET | `/api/cars/{carId}` | Get history for a specific car |
| GET | `/api/cars/count` | Get total car count |

### Map Server API (Port 8085)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/getPoints` | Get all latest car positions as JSON |
| GET | `/getCarPoints?carId=X` | Get position history for car X |
| GET | `/health` | Health check |

## Database Schema

```sql
CREATE TABLE car (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    car_id VARCHAR(20) NOT NULL,           -- Vehicle identifier
    longitude DECIMAL(11, 6) NOT NULL,     -- GPS longitude
    latitude DECIMAL(10, 6) NOT NULL,      -- GPS latitude
    speed DECIMAL(6, 2) NOT NULL,          -- Speed in km/h
    type VARCHAR(20) NOT NULL,             -- Vehicle type (car/truck/bus/motorcycle)
    timestamp TIMESTAMP(3) DEFAULT NOW(3), -- Record timestamp
    INDEX idx_car_latest (car_id, id),
    INDEX idx_car_time (timestamp),
    INDEX idx_car_type (type)
);
```

## Environment Variable Setup Example

### Windows (PowerShell)
```powershell
$env:TRAFFIC_DB_USER = "your_username"
$env:TRAFFIC_DB_PASSWORD = "your_password"
```

### Windows (Command Prompt)
```cmd
set TRAFFIC_DB_USER=your_username
set TRAFFIC_DB_PASSWORD=your_password
```

### Linux/macOS
```bash
export TRAFFIC_DB_USER=your_username
export TRAFFIC_DB_PASSWORD=your_password
```

## Project Structure

```
模拟实时车流监测系统/
├── server/                    # Traffic receiver (Netty TCP server)
│   └── src/main/java/org/example/
│       ├── Main.java
│       ├── AppServer.java
│       ├── AppConfig.java
│       └── ...
├── maven/                     # Traffic data simulator
│   └── src/main/java/org/example/
│       └── ...
├── Spring Initializr/         # Spring Boot REST API
│   └── src/main/java/com/example/demo/
│       ├── controller/
│       ├── entity/
│       └── repository/
├── mappp/                     # Map server (HTML + GPS data API)
│   └── src/main/java/com/example/
│       └── ...
├── vue2/                      # Vue 3 frontend
│   ├── src/
│   └── vite.config.js
├── database/
│   └── init.sql               # Database schema
├── start_all.ps1              # One-click launcher (visible)
├── start_services_hidden.ps1  # Background launcher
└── .gitignore
```

## License

This project is for educational purposes. Feel free to modify and use it as you wish.

## Troubleshooting

### MySQL Connection Failed
- Ensure MySQL is running
- Verify your credentials (check `TRAFFIC_DB_USER` and `TRAFFIC_DB_PASSWORD`)
- Make sure the user has access to the `car_data` database

### Port Already in Use
- Check if another application is using ports: 8090, 8080, 8081, 8085
- Windows: `netstat -ano | findstr "8090"`
- Stop conflicting processes or change ports in the configuration

### Vue Build Failed
- Ensure Node.js 18+ is installed
- Run `npm install` in the vue2 directory first