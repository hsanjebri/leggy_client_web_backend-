# Legy - Food Delivery Platform

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.x-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Multi--Module-C71A36?logo=apachemaven&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Database-47A248?logo=mongodb&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?logo=redis&logoColor=white)
![Kafka](https://img.shields.io/badge/Kafka-Event_Driven-231F20?logo=apachekafka&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?logo=docker&logoColor=white)
![License](https://img.shields.io/badge/License-Private-informational)

Legy is a **modular monolith** for food delivery, built with **Java 21**, **Spring Boot 3**, and **Domain-Driven Design (DDD)**.  
It is organized into bounded contexts (modules) so each domain can evolve independently while staying in one deployable backend.

---

## Table of Contents
- [Highlights](#highlights)
- [Product Features](#product-features)
- [Role-Based Capabilities](#role-based-capabilities)
- [Why This Project Stands Out](#why-this-project-stands-out)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Architecture Diagram](#architecture-diagram)
- [Screenshots](#screenshots)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
  - [Option A: Run with Docker Compose](#option-a-run-with-docker-compose)
  - [Option B: Run locally with Maven](#option-b-run-locally-with-maven)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Contribution Workflow](#contribution-workflow)
- [Notes](#notes)

---

## Highlights

- DDD-inspired modular monolith with clear bounded contexts
- Real-world stack: Spring Boot + MongoDB + Redis + Kafka
- Supports key food delivery flows (ordering, payment, delivery, restaurant, user)
- Ready for local containerized development with Docker Compose
- OpenAPI/Swagger UI enabled for API exploration

---

## Product Features

Legy covers the full food delivery lifecycle from discovery to order completion and post-order engagement.

### Core Platform Features
- User authentication with role-based authorization
- Restaurant discovery, profile browsing, and menu exploration
- End-to-end order lifecycle management (create, track, update, complete)
- Delivery assignment and real-time order progression
- Payment, refund, and commission-oriented flows
- Ratings, reviews, and social engagement signals
- Notification-ready architecture for user updates and alerts

### Operational and Engineering Features
- Modular DDD architecture with bounded contexts
- Event-driven communication support via Kafka
- Redis-backed caching and performance-oriented data access
- API-first development with Swagger/OpenAPI
- Docker-based local infrastructure bootstrap
- Multi-module Maven setup for maintainable domain separation

---

## Role-Based Capabilities

### Client (End User)
- Browse restaurants, menus, categories, and promotions
- Place orders and follow status transitions in real time
- Manage profile data, addresses, and preferences
- Track delivery progress and estimated arrival flow
- Submit reviews/ratings and interact with social content

### Livreur (Courier)
- Receive delivery assignments
- Follow active delivery workflow and status updates
- Validate handoff/completion flow
- Access role-specific delivery actions

### Restaurant
- Manage restaurant profile and operational availability
- Create/update menu items and media assets
- Configure offers and promotion-related content
- Handle incoming order flow from placement to preparation state

### Admin / Moderator / Support
- Manage user roles and platform-level access control
- Support complaint and moderation workflows
- Monitor abuse/fraud-related platform signals
- Apply policy and safety-oriented actions

### Finance / Business Operations
- Payment visibility for transactional flow
- Refund and commission-related handling
- KPI and analytics-ready architecture through dedicated context

---

## Why This Project Stands Out

- **Business-complete domain:** Covers client, courier, restaurant, support, and analytics concerns in one coherent platform.
- **Production-oriented stack:** Uses patterns and tools commonly found in real delivery products.
- **Architecture maturity:** Modular DDD boundaries reduce coupling and improve long-term maintainability.
- **Scalable evolution path:** Monolith simplicity today with clear separation that supports future service extraction if needed.
- **Team-ready codebase:** Multi-module structure and context ownership model fit collaborative development.

---

## Project Structure

Main modules in this repository:

| Module | Responsibility |
|---|---|
| `leggy-application` | Main Spring Boot app (entry point, wiring, configuration) |
| `ordering` | Order lifecycle: placement, status transitions, cancellation flow |
| `delivery` | Courier assignment, delivery tracking, validation |
| `payment` | Payments, refunds, commissions |
| `restaurant` | Restaurant profiles, menus, promotions, media |
| `user` | Authentication, authorization, roles, user profiles |
| `social` | Social features (stories/reels/interactions) |
| `recommendation` | Recommendation integration and related flows |
| `support` | Support operations, moderation/fraud-related handling |
| `analytics` | Reporting and KPI-focused flows |
| `shared-kernel` | Shared domain concepts/utilities across contexts |
| `shared` | Shared technical/domain support code |

---

## Tech Stack
- **Language:** Java 21
- **Framework:** Spring Boot 3.4.x
- **Build:** Maven (multi-module)
- **Database:** MongoDB
- **Cache:** Redis
- **Messaging:** Kafka + ZooKeeper
- **Containerization:** Docker + Docker Compose

---

## Architecture Diagram

This repository includes architecture source diagrams:

- `leggy-class-diagram.puml`
- `leggy-unused-classes-diagram.puml`

You can render them with PlantUML locally, or export PNG/SVG and embed them in this README.

Example render command (if PlantUML is installed):

```bash
plantuml leggy-class-diagram.puml
```

Embedded architecture preview (replace with your exported image path):

![Legy Architecture Diagram](docs/assets/architecture/leggy-class-diagram.png)

> Tip: Commit exported diagrams under `docs/assets/architecture/` for reliable GitHub/GitLab preview.

---

## Screenshots

Showcase your key product flows here (replace placeholders with real captures):

### Client Flow
![Client - Browse Restaurants](docs/assets/screenshots/client-browse-restaurants.png)
![Client - Place Order](docs/assets/screenshots/client-place-order.png)

### Livreur Flow
![Livreur - Active Delivery](docs/assets/screenshots/livreur-active-delivery.png)

### Restaurant Backoffice
![Restaurant - Manage Menu](docs/assets/screenshots/restaurant-manage-menu.png)

### API Docs
![Swagger UI](docs/assets/screenshots/swagger-ui.png)

> Recommended image size: 1440x900 or 1920x1080 with consistent naming and style.

---

## Prerequisites

Install these before running locally:

- **JDK 21**
- **Maven 3.9+**
- **Docker Desktop** (if using Docker flow)

Optional but recommended:
- IntelliJ IDEA or VS Code with Java support

---

## Quick Start

### Option A: Run with Docker Compose

This starts infrastructure services and a published `leggy-application` image.

```bash
docker compose up -d
```

Check status:

```bash
docker compose ps
```

Stop services:

```bash
docker compose down
```

### Option B: Run locally with Maven

1. Start infrastructure first (MongoDB, Redis, Kafka):

```bash
docker compose up -d mongodb redis zookeeper kafka
```

2. Build all modules:

```bash
mvn clean install
```

3. Run the backend app:

```bash
mvn -pl leggy-application spring-boot:run
```

The application runs on:
- `http://localhost:8080`

---

## Configuration

Main configuration file:
- `leggy-application/src/main/resources/application.properties`

### Recommended setup

Do not keep credentials in source files. Use environment variables for sensitive values:

- Mongo URI
- OAuth client secrets
- Stripe/Twilio/API keys
- AWS credentials
- SMTP password

Example (PowerShell):

```powershell
$env:SPRING_DATA_MONGODB_URI="mongodb://legy:legy123@localhost:27017/leggydb?authSource=admin"
$env:SPRING_KAFKA_BOOTSTRAP_SERVERS="localhost:29092"
$env:SPRING_DATA_REDIS_HOST="localhost"
$env:SPRING_DATA_REDIS_PORT="6379"
```

---

## API Documentation

When the app is running, Swagger UI is available at:

- `http://localhost:8080/swagger-ui.html`

---

## Testing

Run all tests:

```bash
mvn test
```

Run tests for one module:

```bash
mvn -pl ordering test
```

---

## Contribution Workflow

1. Create a feature branch:

```bash
git checkout -b feature/your-feature-name
```

2. Commit with clear messages.
3. Push your branch:

```bash
git push origin feature/your-feature-name
```

4. Open a Pull Request for review.

---

## Notes

- The project follows a DDD-inspired modular architecture.
- Keep module boundaries explicit to avoid tight coupling.
- Prefer application/domain services inside the correct bounded context.
- Replace placeholder screenshots/diagram links with your exported assets.

---

Built with focus on scalability, maintainability, and team collaboration.

