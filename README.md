# Ticketing & Event Microservice

A backend microservice for managing events, ticket pricing, orders, and ticket generation.

## ✅ Features
- Manage events: create, update, publish, activate
- Tiered and fixed ticket pricing
- Create and track orders
- Generate tickets with unique hashes and statuses
- Asynchronous processing with Kafka messaging
- RESTful API for all core operations
- PostgreSQL database persistence
- Comprehensive integration tests included

## 🔧 Tech Stack
- Java 17+ & Spring Boot 3.x
- Spring Data JPA (PostgreSQL)
- Apache Kafka for event-driven processing
- Docker for containerized deployment
- JUnit5, EmbeddedKafka for testing

## 🚗 Kafka Workflow
- User creates an order via REST API
- Payment completion event is sent via Kafka topic
- Service listens to payment events, marks order as paid
- Tickets are generated and assigned unique hashes
- Ticket creation event is published to Kafka for further processing (e.g., email delivery)

## 🚀 How to Run
```bash
git clone git@github.com:qingfan007/ticketing-service.git
cd ticketing-service
docker-compose up --build
```
```bash
Then visit Swagger UI: http://localhost:8080/swagger-ui/index.html
```

## Why Choose This Project?
- Real-world ticketing system example
- Modern microservice architecture
- Ready for cloud deployment and scaling
- Includes end-to-end integration testing
- Easily extendable and customizable