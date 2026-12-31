# E-Commerce Microservices (Java)

An e-commerce platform built with Java 21 and Spring Boot microservices, covering products, orders, payments, inventory and notifications.

## Overview

The system is designed as a set of independently deployable services that together provide a complete online shopping experience, from browsing products and managing a cart to checkout, payment and order tracking.

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Cloud (API Gateway, service discovery and configuration)
- Spring Security with JWT
- Spring Data JPA
- MySQL / PostgreSQL
- Redis for caching and cart storage
- Apache Kafka for event-driven communication
- Docker and Docker Compose
- Maven
- JUnit, Mockito and Testcontainers

## Planned Services

- **API Gateway** — single entry point, routing and cross-cutting concerns
- **Auth Service** — registration, login and JWT-based security
- **Product Service** — product catalogue, categories and search
- **Inventory Service** — stock levels and availability
- **Cart Service** — shopping cart management
- **Order Service** — order placement, status and history
- **Payment Service** — payment processing and refunds
- **Notification Service** — email and in-app notifications

## Architecture

Each service owns its own data and communicates through REST APIs and asynchronous events (for example, order-placed and payment-completed events). The API Gateway routes requests to services discovered through the service registry, with centralised configuration and observability across the system.

## Getting Started

Prerequisites: Java 21, Maven and Docker.

```bash
git clone https://github.com/laxman235/ecommerce-microservices-java.git
cd ecommerce-microservices-java
```

Build and run instructions for each service will be added as the services are implemented.

## Roadmap

- [ ] Project scaffolding and shared configuration
- [ ] Auth, product and inventory services
- [ ] Cart, order and payment services
- [ ] Notification service and event flows
- [ ] Docker Compose setup, CI/CD and deployment

## Author

Built by [laxman235](https://github.com/laxman235).
