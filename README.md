# SignalTrail

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![React](https://img.shields.io/badge/React-TypeScript-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-PostGIS-336791)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![License](https://img.shields.io/badge/License-MIT-black)

SignalTrail is a full-stack train running-status and mobile network intelligence dashboard. Users search a train, select a carrier, and see the train route, simulated current position, station timeline, tower overlays, route-based network heatmap, and upcoming dead-zone alerts.

## Project Overview

SignalTrail combines a live train status style interface with crowdsourced carrier coverage data. The MVP uses realistic demo train routes and network reports while keeping the backend ready for external Indian Railways and telecom data providers.

## Problem Statement

Passengers on rural and intercity rail corridors often lose mobile connectivity without warning. This affects calls, digital payments, work, safety check-ins, and trip planning. SignalTrail maps where network quality is strong, weak, or unavailable along train routes so travelers can plan before dead zones.

## Features

- Train search by number or name.
- Running-status dashboard with current location, next station, delay, ETA, and journey progress.
- Carrier selector for `JIO`, `AIRTEL`, `VI`, and `BSNL`.
- Route heatmap drawn directly on train route segments.
- Crowdsourced report submission with route snapping.
- Upcoming dead-zone and network-return prediction.
- Tower markers and approximate tower coverage overlay.
- JWT authentication with `USER` and `ADMIN` roles.
- Admin report moderation and tower management.
- Analytics dashboard for carrier comparison and worst affected routes.
- Swagger/OpenAPI documentation.
- Docker Compose setup for frontend, backend, PostgreSQL/PostGIS, and Redis.

## Screenshots

Add production screenshots in `docs/screenshots/`.

| Page | Placeholder |
| --- | --- |
| Map dashboard | `docs/screenshots/main-map-heatmap.png` |
| Journey simulator | `docs/screenshots/journey-simulator.png` |
| Analytics | `docs/screenshots/analytics-dashboard.png` |
| Admin management | `docs/screenshots/admin-management.png` |

## Architecture

```mermaid
flowchart LR
  UI["React + Vite Frontend"] --> API["Spring Boot REST API"]
  API --> AUTH["JWT Security + RBAC"]
  API --> TRAIN["Train Data Provider Layer"]
  TRAIN --> DEMO["Demo Provider"]
  TRAIN --> EXT["External Provider"]
  API --> SVC["Service Layer"]
  SVC --> JPA["Spring Data JPA"]
  JPA --> PG["PostgreSQL / PostGIS"]
  API --> REDIS["Redis"]
  API --> DOCS["Swagger / OpenAPI"]
```

## Folder Structure

```text
.
├── backend/                 # Java 21 Spring Boot API
├── frontend/                # React + Vite + TypeScript UI
├── docs/screenshots/        # Screenshot placeholders
├── docker-compose.yml       # Full local stack
├── .env.example             # Runtime configuration template
├── CONTRIBUTING.md
├── RELEASE_CHECKLIST.md
├── LICENSE
└── README.md
```

## Tech Stack

- Backend: Java 21, Spring Boot 3.x, Spring Web, Spring Security, JWT, Spring Data JPA, Validation, Maven
- Database: PostgreSQL with PostGIS image, Redis
- Frontend: React, Vite, TypeScript, Tailwind CSS, React Router, Axios, React Leaflet, Recharts
- Documentation: Springdoc OpenAPI / Swagger
- DevOps: Docker, Docker Compose

## Installation Guide

Prerequisites:

- Java 21
- Node.js 20+
- Docker Desktop
- Git

Clone and configure:

```bash
git clone https://github.com/YOUR_USERNAME/signaltrail.git
cd signaltrail
cp .env.example .env
```

Edit `.env` and replace placeholder passwords/secrets before starting the app.

## Docker Setup

```bash
docker compose up --build -d
docker compose ps
```

Open:

- Frontend: `http://localhost:5173`
- Backend API: `http://localhost:8080/api`
- Swagger: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Stop:

```bash
docker compose down
```

Reset local database:

```bash
docker compose down -v
docker compose up --build -d
```

## Local Setup

Start infrastructure:

```bash
docker compose up -d postgres redis
```

Run backend:

```bash
cd backend
./mvnw spring-boot:run
```

Run frontend:

```bash
cd frontend
npm install
npm run dev
```

## API Documentation

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

Core endpoints:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/carriers`
- `GET /api/trains`
- `GET /api/trains/search?q=Lucknow`
- `GET /api/trains/{trainNumber}`
- `GET /api/trains/{trainNumber}/route`
- `GET /api/trains/{trainNumber}/status?progressPercent=42`
- `GET /api/network/route-heatmap?trainNumber=11055&carrier=JIO`
- `POST /api/reports`
- `GET /api/towers?carrier=JIO`
- `GET /api/predictions/route-alerts?trainNumber=11055&carrier=JIO&currentSegmentIndex=2`
- `GET /api/analytics/summary`
- `GET /api/analytics/carrier-comparison`
- `GET /api/analytics/route-dead-zones`

API example:

```bash
curl "http://localhost:8080/api/network/route-heatmap?trainNumber=11055&carrier=JIO"
```

## Demo Credentials

Demo users are seeded from `.env` values:

- `SEED_USER_EMAIL` / `SEED_USER_PASSWORD`
- `SEED_ADMIN_EMAIL` / `SEED_ADMIN_PASSWORD`

Use the values you place in `.env` to log in.

## Sample Train Numbers

- `11055` Lucknow to Mumbai
- `12103` Lucknow to Pune
- `12533` Kanpur to Mumbai
- `14163` Kanpur to Pune
- `12229` Lucknow to New Delhi
- `12034` Kanpur to New Delhi

## Route Heatmap Model

SignalTrail converts ordered station points into route segments. Reports submitted near a route are snapped to the nearest segment and aggregated by carrier. The frontend renders each segment as a colored polyline:

- Green: good network
- Amber: weak network
- Red: no network
- Gray: unknown

## Future Scope

- Android background signal logging app.
- Live GPS tracking.
- External Indian Railways API integration.
- Real telecom tower data integration.
- Offline map and PWA support.
- ML-based signal prediction.
- Device-specific signal analysis.
- Public open-data API.

## Project Description (50 Words)

SignalTrail is a full-stack train route and mobile network intelligence platform. It combines simulated train running status with carrier-specific route heatmaps, crowdsourced signal reports, tower overlays, route snapping, dead-zone alerts, JWT authentication, admin moderation, analytics, and Dockerized local deployment for a polished civic-tech MVP.

## Project Description (100 Words)

SignalTrail is a production-style full-stack web application that helps rail passengers anticipate mobile network loss on rural and intercity train routes. Users search a train, select a carrier, and view current train position, station timeline, tower overlays, and network quality drawn directly on the route as colored heatmap segments. The backend supports JWT authentication, admin workflows, route snapping for crowdsourced reports, dead-zone prediction, analytics APIs, Swagger documentation, PostgreSQL/PostGIS-ready persistence, Redis, and Docker Compose. The MVP ships with realistic demo data while keeping provider architecture ready for external railway and telecom integrations.

## Resume Highlights

- Built a full-stack geospatial network intelligence platform using Spring Boot, React, PostgreSQL/PostGIS, Redis, and Docker Compose.
- Implemented JWT authentication, role-based admin workflows, report moderation, and tower management with clean layered backend architecture.
- Designed route-segment heatmap aggregation by snapping crowdsourced signal reports to train route polylines.
- Created analytics APIs and dashboard views for carrier comparison, route dead-zone severity, and signal strength trends.
- Added provider architecture for demo and external train data integrations, enabling MVP operation without third-party API keys.

## ATS Keywords

Java 21, Spring Boot, Spring Security, JWT, REST API, Spring Data JPA, PostgreSQL, PostGIS, Redis, Docker, Docker Compose, React, TypeScript, Vite, Tailwind CSS, Leaflet, OpenStreetMap, Recharts, Swagger, OpenAPI, Geospatial, Full Stack Development, Microservice Architecture, API Design, Authentication, Role-Based Access Control, Analytics Dashboard, Data Visualization.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
